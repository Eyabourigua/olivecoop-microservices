package tn.epi.olivecoop.livraison.service;

import feign.FeignException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.epi.olivecoop.livraison.client.AgriculteurClient;
import tn.epi.olivecoop.livraison.client.AgriculteurDTO;
import tn.epi.olivecoop.livraison.dto.LivraisonRequestDTO;
import tn.epi.olivecoop.livraison.dto.LivraisonResponseDTO;
import tn.epi.olivecoop.livraison.entity.Livraison;
import tn.epi.olivecoop.livraison.entity.StatutLivraison;
import tn.epi.olivecoop.livraison.event.LivraisonEnregistreeEvent;
import tn.epi.olivecoop.livraison.exception.BusinessException;
import tn.epi.olivecoop.livraison.exception.ResourceNotFoundException;
import tn.epi.olivecoop.livraison.mapper.LivraisonMapper;
import tn.epi.olivecoop.livraison.repository.LivraisonRepository;
import java.time.Year;
import java.util.List;

@Service
@Slf4j
@Transactional
public class LivraisonServiceImpl implements LivraisonService {

    private final LivraisonRepository repository;
    private final LivraisonMapper mapper;
    private final AgriculteurClient agriculteurClient;
    private final RabbitTemplate rabbitTemplate;
    private final String exchange;
    private final String routingKey;

    public LivraisonServiceImpl(LivraisonRepository repository, LivraisonMapper mapper,
                                AgriculteurClient agriculteurClient, RabbitTemplate rabbitTemplate,
                                @Value("${olivecoop.rabbit.exchange}") String exchange,
                                @Value("${olivecoop.rabbit.routing-key-livraison}") String routingKey) {
        this.repository = repository;
        this.mapper = mapper;
        this.agriculteurClient = agriculteurClient;
        this.rabbitTemplate = rabbitTemplate;
        this.exchange = exchange;
        this.routingKey = routingKey;
    }

    @Override
    @Transactional(readOnly = true)
    public List<LivraisonResponseDTO> findAll(Long agriculteurId) {
        List<Livraison> liste = agriculteurId == null
                ? repository.findAll()
                : repository.findByAgriculteurIdOrderByDateLivraisonDesc(agriculteurId);
        // Pour une liste, pas d'appel Feign par ligne (performance) : seul l'id est renvoyé
        return liste.stream().map(l -> mapper.toResponse(l, null)).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public LivraisonResponseDTO findById(Long id) {
        Livraison l = getOrThrow(id);
        // Appel synchrone n°2 : RÉFÉRENCEMENT pendant l'affichage
        return mapper.toResponse(l, chercherAgriculteurSansEchec(l.getAgriculteurId()));
    }

    /** Appel synchrone n°1 : VÉRIFICATION D'EXISTENCE de l'agriculteur avant d'enregistrer. */
    @Override
    public LivraisonResponseDTO create(LivraisonRequestDTO dto) {
        AgriculteurDTO agriculteur = verifierAgriculteur(dto.agriculteurId());
        Livraison l = mapper.toEntity(dto);
        l.setReference(genererReference());
        l = repository.save(l);
        log.info("Livraison {} : {} kg de {} pour {}", l.getReference(), l.getPoidsKg(),
                l.getVariete(), agriculteur.nomComplet());

        // COMMUNICATION ASYNCHRONE : publication d'un événement dans RabbitMQ. L'envoi est
        // immédiat (on n'attend pas le consommateur) : si notification-service est arrêté,
        // le message attend dans la file et sera traité à son redémarrage.
        rabbitTemplate.convertAndSend(exchange, routingKey, new LivraisonEnregistreeEvent(
                l.getReference(), agriculteur.id(), agriculteur.nomComplet(), agriculteur.email(),
                l.getVariete().name(), l.getPoidsKg(), l.getDateLivraison()));
        log.info("Événement '{}' publié pour la livraison {}", routingKey, l.getReference());
        return mapper.toResponse(l, agriculteur);
    }

    /** Sera appelé par production-service quand la livraison est triturée. */
    @Override
    public LivraisonResponseDTO changerStatut(Long id, StatutLivraison statut) {
        Livraison l = getOrThrow(id);
        if (l.getStatut() == StatutLivraison.TRITUREE && statut == StatutLivraison.TRITUREE) {
            throw new BusinessException("La livraison " + l.getReference() + " a déjà été triturée");
        }
        l.setStatut(statut);
        return mapper.toResponse(l, null);
    }

    @Override
    public void delete(Long id) {
        repository.delete(getOrThrow(id));
    }

    /** Refuse la livraison si l'agriculteur n'existe pas (404) ou est inactif. */
    private AgriculteurDTO verifierAgriculteur(Long agriculteurId) {
        AgriculteurDTO agriculteur;
        try {
            agriculteur = agriculteurClient.findById(agriculteurId);
        } catch (FeignException.NotFound e) {
            throw new BusinessException("Agriculteur introuvable : id=" + agriculteurId);
        } catch (FeignException e) {
            throw new BusinessException("agriculteur-service indisponible, réessayez plus tard");
        }
        if (!agriculteur.actif()) {
            throw new BusinessException("L'agriculteur " + agriculteur.nomComplet() + " n'est plus actif");
        }
        return agriculteur;
    }

    /** Pour l'affichage : si agriculteur-service est en panne, on affiche quand même la livraison. */
    private AgriculteurDTO chercherAgriculteurSansEchec(Long agriculteurId) {
        try {
            return agriculteurClient.findById(agriculteurId);
        } catch (FeignException e) {
            log.warn("Agriculteur {} indisponible : {}", agriculteurId, e.getMessage());
            return null;
        }
    }

    /** Référence lisible : LIV-<année>-<numéro>. */
    private String genererReference() {
        return "LIV-%d-%05d".formatted(Year.now().getValue(), repository.count() + 1);
    }

    private Livraison getOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Livraison introuvable : id=" + id));
    }
}