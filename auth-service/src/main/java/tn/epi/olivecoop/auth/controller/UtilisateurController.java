package tn.epi.olivecoop.auth.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import tn.epi.olivecoop.auth.dto.UtilisateurResponse;
import tn.epi.olivecoop.auth.service.AuthService;

import java.util.List;

/** Points d'entrée PROTÉGÉS par JWT. */
@RestController
@RequiredArgsConstructor
public class UtilisateurController {

    private final AuthService authService;

    /** Profil de l'utilisateur connecté, déduit du "sub" de son token. */
    @GetMapping("/api/me")
    public UtilisateurResponse me(@AuthenticationPrincipal Jwt jwt) {
        return authService.findByUsername(jwt.getSubject());
    }

    /** Liste des comptes : réservé à l'administrateur. */
    @GetMapping("/api/users")
    @PreAuthorize("hasRole('ADMIN')")
    public List<UtilisateurResponse> findAll() {
        return authService.findAll();
    }
}
