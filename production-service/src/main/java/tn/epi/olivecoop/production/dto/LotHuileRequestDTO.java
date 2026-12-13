package tn.epi.olivecoop.production.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

/**
 * DTO d'entrée : résultat de la trituration saisi par l'agent du moulin.
 * Le rendement et la qualité ne sont PAS saisis : ils sont calculés par la couche Métier.
 */
public record LotHuileRequestDTO(
        @NotNull Long livraisonId,
        @NotNull @Positive BigDecimal quantiteHuileLitres,
        @NotNull @DecimalMin("0.0") @DecimalMax("10.0") BigDecimal aciditePourcent) {
}
