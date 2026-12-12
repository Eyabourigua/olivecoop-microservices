package tn.epi.olivecoop.auth.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.epi.olivecoop.auth.dto.*;
import tn.epi.olivecoop.auth.service.AuthService;

/**
 * Points d'entrée PUBLICS (accessibles sans token) :
 * <ul>
 *   <li>POST /auth/signup : inscription</li>
 *   <li>POST /auth/signin : connexion, renvoie le JWT</li>
 * </ul>
 * Via la Gateway : http://localhost:8080/auth-service/auth/signin
 */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/signup")
    @ResponseStatus(HttpStatus.CREATED)
    public UtilisateurResponse signup(@Valid @RequestBody SignupRequest request) {
        return authService.signup(request);
    }

    @PostMapping("/signin")
    public AuthResponse signin(@Valid @RequestBody SigninRequest request) {
        return authService.signin(request);
    }
}
