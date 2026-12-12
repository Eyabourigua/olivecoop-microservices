package tn.epi.olivecoop.auth.dto;

import java.time.LocalDateTime;
import java.util.List;

/** Vue publique d'un utilisateur (le mot de passe n'est jamais exposé). */
public record UtilisateurResponse(Long id, String username, String email, String nomComplet,
                                  boolean enabled, LocalDateTime dateCreation, List<String> roles) {
}
