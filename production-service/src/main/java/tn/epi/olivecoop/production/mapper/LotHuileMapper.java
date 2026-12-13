package tn.epi.olivecoop.production.mapper;

import org.springframework.stereotype.Component;
import tn.epi.olivecoop.production.dto.LotHuileResponseDTO;
import tn.epi.olivecoop.production.entity.LotHuile;

/** Conversion Entité -> DTO. */
@Component
public class LotHuileMapper {

    public LotHuileResponseDTO toResponse(LotHuile l) {
        return new LotHuileResponseDTO(l.getId(), l.getCodeLot(), l.getLivraisonId(), l.getLivraisonReference(),
                l.getAgriculteurId(), l.getDateTrituration(), l.getPoidsOlivesKg(), l.getQuantiteHuileLitres(),
                l.getAciditePourcent(), l.getRendementPourcent(), l.getQualite());
    }
}
