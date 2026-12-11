package tn.epi.olivecoop.livraison.service;

import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.epi.olivecoop.livraison.client.AgriculteurClient;
import tn.epi.olivecoop.livraison.client.AgriculteurDTO;
import tn.epi.olivecoop.livraison.dto.LivraisonRequestDTO;
import tn.epi.olivecoop.livraison.dto.LivraisonResponseDTO;
import tn.epi.olivecoop.livraison.entity.Livraison;
import tn.epi.olivecoop.livraison.entity.StatutLivraison;
import tn.epi.olivecoop.livraison.exception.BusinessException;
import tn.epi.olivecoop.livraison.exception.ResourceNotFoundException;
import tn.epi.olivecoop.livraison.mapper.LivraisonMapper;
import tn.epi.olivecoop.livraison.repository.LivraisonRepository;
import java.time.Year;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class LivraisonServiceImpl implements LivraisonService {

    private final LivraisonRepository repository;
    private final LivraisonMapper mapper;
    private final AgriculteurClient agriculteurClient;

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