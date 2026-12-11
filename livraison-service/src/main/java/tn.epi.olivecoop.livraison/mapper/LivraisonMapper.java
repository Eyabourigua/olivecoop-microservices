package tn.epi.olivecoop.livraison.mapper;

import org.springframework.stereotype.Component;
import tn.epi.olivecoop.livraison.client.AgriculteurDTO;
import tn.epi.olivecoop.livraison.dto.LivraisonRequestDTO;
import tn.epi.olivecoop.livraison.dto.LivraisonResponseDTO;
import tn.epi.olivecoop.livraison.entity.Livraison;
import tn.epi.olivecoop.livraison.entity.StatutLivraison;
import java.time.LocalDateTime;

/** Conversion Entité <-> DTO. */
@Component
public class LivraisonMapper {

    public Livraison toEntity(LivraisonRequestDTO dto) {
        return Livraison.builder()
                .agriculteurId(dto.agriculteurId())
                .variete(dto.variete())
                .poidsKg(dto.poidsKg())
                .dateLivraison(dto.dateLivraison() != null ? dto.dateLivraison() : LocalDateTime.now())
                .observations(dto.observations())
                .statut(StatutLivraison.EN_ATTENTE)
                .build();
    }

    public LivraisonResponseDTO toResponse(Livraison l, AgriculteurDTO agriculteur) {
        return new LivraisonResponseDTO(l.getId(), l.getReference(), l.getDateLivraison(), l.getVariete(),
                l.getPoidsKg(), l.getStatut(), l.getObservations(), l.getAgriculteurId(), agriculteur);
    }
}