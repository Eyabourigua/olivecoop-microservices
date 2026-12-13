package tn.epi.olivecoop.livraison.event;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Événement publié dans RabbitMQ quand une livraison est enregistrée.
 * Il contient tout ce dont le consommateur (notification-service) a besoin pour écrire
 * l'email, afin qu'il n'ait pas à rappeler d'autres micro-services.
 */
public record LivraisonEnregistreeEvent(
        String reference,
        Long agriculteurId,
        String agriculteurNom,
        String agriculteurEmail,
        String variete,
        BigDecimal poidsKg,
        LocalDateTime dateLivraison) {
}
