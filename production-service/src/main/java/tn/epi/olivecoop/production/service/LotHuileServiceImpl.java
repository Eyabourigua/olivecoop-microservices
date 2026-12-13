package tn.epi.olivecoop.production.service;

import feign.FeignException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.epi.olivecoop.production.client.LivraisonClient;
import tn.epi.olivecoop.production.client.LivraisonDTO;
import tn.epi.olivecoop.production.dto.LotHuileRequestDTO;
import tn.epi.olivecoop.production.dto.LotHuileResponseDTO;
import tn.epi.olivecoop.production.entity.LotHuile;
import tn.epi.olivecoop.production.entity.QualiteHuile;
import tn.epi.olivecoop.production.event.LotProduitEvent;
import tn.epi.olivecoop.production.exception.BusinessException;
import tn.epi.olivecoop.production.exception.ResourceNotFoundException;
import tn.epi.olivecoop.production.mapper.LotHuileMapper;
import tn.epi.olivecoop.production.repository.LotHuileRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.List;

@Service
@Slf4j
@Transactional
public class LotHuileServiceImpl implements LotHuileService {

    /** Densité de l'huile d'olive (kg/L) : sert à convertir les litres en kg pour le rendement. */
    private static final BigDecimal DENSITE_HUILE = new BigDecimal("0.916");

    private final LotHuileRepository repository;
    private final LotHuileMapper mapper;
    private final LivraisonClient livraisonClient;
    private final RabbitTemplate rabbitTemplate;
    private final String exchange;
    private final String routingKey;

    public LotHuileServiceImpl(LotHuileRepository repository, LotHuileMapper mapper,
                               LivraisonClient livraisonClient, RabbitTemplate rabbitTemplate,
                               @Value("${olivecoop.rabbit.exchange}") String exchange,
                               @Value("${olivecoop.rabbit.routing-key-lot}") String routingKey) {
        this.repository = repository;
        this.mapper = mapper;
        this.livraisonClient = livraisonClient;
        this.rabbitTemplate = rabbitTemplate;
        this.exchange = exchange;
        this.routingKey = routingKey;
    }

    @Override
    @Transactional(readOnly = true)
    public List<LotHuileResponseDTO> findAll(QualiteHuile qualite) {
        List<LotHuile> lots = qualite == null ? repository.findAll() : repository.findByQualite(qualite);
        return lots.stream().map(mapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public LotHuileResponseDTO findById(Long id) {
        return mapper.toResponse(getOrThrow(id));
    }

    /**
     * Trituration d'une livraison :
     * 1. appel synchrone à livraison-service pour vérifier la livraison (existe, pas encore triturée) ;
     * 2. calcul du rendement et de la qualité (règles métier) ;
     * 3. enregistrement du lot puis passage de la livraison au statut TRITUREE (2ème appel Feign) ;
     * 4. publication asynchrone de l'événement "lot.produit" pour notifier l'agriculteur.
     */
    @Override
    public LotHuileResponseDTO triturer(LotHuileRequestDTO dto) {
        if (repository.existsByLivraisonId(dto.livraisonId())) {
            throw new BusinessException("Un lot existe déjà pour la livraison id=" + dto.livraisonId());
        }
        LivraisonDTO livraison = recupererLivraison(dto.livraisonId());
        if ("TRITUREE".equals(livraison.statut())) {
            throw new BusinessException("La livraison " + livraison.reference() + " a déjà été triturée");
        }

        // Rendement = kg d'huile / kg d'olives x 100 (en Tunisie, généralement entre 15 et 25 %)
        BigDecimal rendement = dto.quantiteHuileLitres().multiply(DENSITE_HUILE)
                .multiply(BigDecimal.valueOf(100))
                .divide(livraison.poidsKg(), 2, RoundingMode.HALF_UP);
        if (rendement.compareTo(BigDecimal.valueOf(40)) > 0) {
            throw new BusinessException("Quantité d'huile incohérente : rendement de " + rendement + " %");
        }

        LotHuile lot = LotHuile.builder()
                .codeLot("LOT-%d-%05d".formatted(Year.now().getValue(), repository.count() + 1))
                .livraisonId(livraison.id())
                .livraisonReference(livraison.reference())
                .agriculteurId(livraison.agriculteurId())
                .dateTrituration(LocalDateTime.now())
                .poidsOlivesKg(livraison.poidsKg())
                .quantiteHuileLitres(dto.quantiteHuileLitres())
                .aciditePourcent(dto.aciditePourcent())
                .rendementPourcent(rendement)
                .qualite(QualiteHuile.depuisAcidite(dto.aciditePourcent()))
                .build();
        lot = repository.save(lot);

        livraisonClient.changerStatut(livraison.id(), "TRITUREE");
        publierEvenement(lot, livraison);
        return mapper.toResponse(lot);
    }

    @Override
    public void delete(Long id) {
        repository.delete(getOrThrow(id));
    }

    // ------------------------------------------------------------------ méthodes privées

    private LivraisonDTO recupererLivraison(Long livraisonId) {
        try {
            return livraisonClient.findById(livraisonId);
        } catch (FeignException.NotFound e) {
            throw new BusinessException("Livraison introuvable : id=" + livraisonId);
        } catch (FeignException e) {
            throw new BusinessException("livraison-service indisponible, réessayez plus tard");
        }
    }

    /** COMMUNICATION ASYNCHRONE : notification-service consommera cet événement. */
    private void publierEvenement(LotHuile lot, LivraisonDTO livraison) {
        if (livraison.agriculteur() == null) {
            log.warn("Agriculteur inconnu pour {} : aucune notification envoyée", lot.getCodeLot());
            return;
        }
        rabbitTemplate.convertAndSend(exchange, routingKey, new LotProduitEvent(
                lot.getCodeLot(), lot.getLivraisonReference(), livraison.agriculteur().nomComplet(),
                livraison.agriculteur().email(), lot.getPoidsOlivesKg(), lot.getQuantiteHuileLitres(),
                lot.getAciditePourcent(), lot.getRendementPourcent(), lot.getQualite().name()));
        log.info("Événement '{}' publié pour le lot {}", routingKey, lot.getCodeLot());
    }

    private LotHuile getOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Lot introuvable : id=" + id));
    }
}
