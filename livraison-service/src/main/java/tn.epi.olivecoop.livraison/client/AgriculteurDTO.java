package tn.epi.olivecoop.livraison.client;

/** Copie locale des champs utiles d'agriculteur-service (les autres champs JSON sont ignorés). */
public record AgriculteurDTO(Long id, String nomComplet, String email, String telephone,
                             String region, boolean actif) {
}