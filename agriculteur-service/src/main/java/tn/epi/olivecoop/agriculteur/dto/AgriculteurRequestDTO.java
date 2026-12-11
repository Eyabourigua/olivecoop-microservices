package tn.epi.olivecoop.agriculteur.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

/** DTO d'ENTRÉE (Présentation -> Métier), validé par @Valid dans le contrôleur. */
public record AgriculteurRequestDTO(
        @NotBlank @Pattern(regexp = "\\d{8}", message = "Le CIN doit contenir exactement 8 chiffres") String cin,
        @NotBlank @Size(max = 60) String nom,
        @NotBlank @Size(max = 60) String prenom,
        @NotBlank @Size(max = 20) String telephone,
        @NotBlank @Email String email,
        @NotBlank @Size(max = 60) String region,
        @NotNull @Positive BigDecimal superficieHa,
        @NotNull @PositiveOrZero Integer nombreOliviers,
        @PastOrPresent LocalDate dateAdhesion,
        Boolean actif) {
}