package tn.epi.olivecoop.agriculteur.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/** DTO de SORTIE (Métier -> Présentation) avec champs calculés (nomComplet, densité). */
public record AgriculteurResponseDTO(
        Long id, String cin, String nom, String prenom, String nomComplet,
        String telephone, String email, String region,
        BigDecimal superficieHa, Integer nombreOliviers, BigDecimal densiteOliviersParHa,
        LocalDate dateAdhesion, boolean actif) {
}