package tn.epi.olivecoop.production.dto;

import tn.epi.olivecoop.production.entity.QualiteHuile;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** DTO de sortie d'un lot d'huile. */
public record LotHuileResponseDTO(
        Long id, String codeLot, Long livraisonId, String livraisonReference, Long agriculteurId,
        LocalDateTime dateTrituration, BigDecimal poidsOlivesKg, BigDecimal quantiteHuileLitres,
        BigDecimal aciditePourcent, BigDecimal rendementPourcent, QualiteHuile qualite) {
}
