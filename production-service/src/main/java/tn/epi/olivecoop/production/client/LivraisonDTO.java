package tn.epi.olivecoop.production.client;

import java.math.BigDecimal;

/** Champs utiles de la réponse de livraison-service (agriculteur inclus). */
public record LivraisonDTO(Long id, String reference, String variete, BigDecimal poidsKg,
                           String statut, Long agriculteurId, Agriculteur agriculteur) {

    /** Agriculteur imbriqué, renvoyé par livraison-service (lui-même obtenu par Feign). */
    public record Agriculteur(Long id, String nomComplet, String email) {
    }
}
