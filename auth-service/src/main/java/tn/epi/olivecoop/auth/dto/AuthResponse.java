package tn.epi.olivecoop.auth.dto;

import java.time.Instant;
import java.util.List;

/**
 * Réponse renvoyée après une connexion réussie : le client doit ensuite envoyer
 * {@code accessToken} dans l'en-tête {@code Authorization: Bearer <token>} de chaque requête.
 */
public record AuthResponse(String accessToken, String tokenType, Instant expiresAt,
                           String username, List<String> roles) {
}
