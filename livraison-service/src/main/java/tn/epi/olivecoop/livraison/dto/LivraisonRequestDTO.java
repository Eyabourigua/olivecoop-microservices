package tn.epi.olivecoop.livraison.dto;

import jakarta.validation.constraints.*;
import tn.epi.olivecoop.livraison.entity.Variete;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** DTO d'entrée : enregistrement d'une livraison. */
public record LivraisonRequestDTO(
        @NotNull Long agriculteurId,
        @NotNull Variete variete,
        @NotNull @Positive @DecimalMax(value = "50000", message = "Poids maximal : 50 tonnes") BigDecimal poidsKg,
        @PastOrPresent LocalDateTime dateLivraison,
        @Size(max = 255) String observations) {
}