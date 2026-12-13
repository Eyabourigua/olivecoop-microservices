package tn.epi.olivecoop.notification.event;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Copie, côté consommateur, de l'événement publié par livraison-service.
 * Les deux classes n'ont pas besoin d'être identiques en Java : seul le format JSON
 * (noms des champs) compte, ce qui garde les micro-services indépendants.
 */
public record LivraisonEnregistreeEvent(String reference, Long agriculteurId, String agriculteurNom,
                                        String agriculteurEmail, String variete, BigDecimal poidsKg,
                                        LocalDateTime dateLivraison) {
}
