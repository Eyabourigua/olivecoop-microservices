package tn.epi.olivecoop.auth.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.epi.olivecoop.auth.dto.*;
import tn.epi.olivecoop.auth.entity.Role;
import tn.epi.olivecoop.auth.entity.Utilisateur;
import tn.epi.olivecoop.auth.exception.BusinessException;
import tn.epi.olivecoop.auth.repository.RoleRepository;
import tn.epi.olivecoop.auth.repository.UtilisateurRepository;

import java.util.List;
import java.util.Set;

/** Logique métier de l'inscription et de la connexion. */
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UtilisateurRepository utilisateurRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    /**
     * SIGN UP : crée un compte avec le rôle ROLE_AGENT (le rôle ADMIN n'est jamais
     * attribuable par inscription publique). Le mot de passe est haché avec BCrypt.
     */
    @Transactional
    public UtilisateurResponse signup(SignupRequest request) {
        if (utilisateurRepository.existsByUsername(request.username())) {
            throw new BusinessException("Ce nom d'utilisateur est déjà utilisé");
        }
        if (utilisateurRepository.existsByEmail(request.email())) {
            throw new BusinessException("Cet email est déjà utilisé");
        }
        Role agent = roleRepository.findByName("ROLE_AGENT")
                .orElseThrow(() -> new IllegalStateException("ROLE_AGENT absent (script Flyway V1)"));

        Utilisateur u = Utilisateur.builder()
                .username(request.username())
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .nomComplet(request.nomComplet())
                .roles(Set.of(agent))
                .build();
        return toResponse(utilisateurRepository.save(u));
    }

    /**
     * SIGN IN : l'AuthenticationManager vérifie le couple username / mot de passe
     * (lève BadCredentialsException sinon), puis on génère le JWT.
     */
    @Transactional(readOnly = true)
    public AuthResponse signin(SigninRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password()));

        Utilisateur u = utilisateurRepository.findByUsername(request.username()).orElseThrow();
        Jwt jwt = jwtService.generateToken(u);
        return new AuthResponse(jwt.getTokenValue(), "Bearer", jwt.getExpiresAt(),
                u.getUsername(), jwt.getClaimAsStringList("roles"));
    }

    @Transactional(readOnly = true)
    public UtilisateurResponse findByUsername(String username) {
        return toResponse(utilisateurRepository.findByUsername(username)
                .orElseThrow(() -> new BusinessException("Utilisateur introuvable")));
    }

    @Transactional(readOnly = true)
    public List<UtilisateurResponse> findAll() {
        return utilisateurRepository.findAll().stream().map(this::toResponse).toList();
    }

    private UtilisateurResponse toResponse(Utilisateur u) {
        return new UtilisateurResponse(u.getId(), u.getUsername(), u.getEmail(), u.getNomComplet(),
                u.isEnabled(), u.getDateCreation(),
                u.getRoles().stream().map(Role::getName).sorted().toList());
    }
}
