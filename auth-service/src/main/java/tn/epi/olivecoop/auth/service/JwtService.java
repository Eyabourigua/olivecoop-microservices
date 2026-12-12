package tn.epi.olivecoop.auth.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;
import tn.epi.olivecoop.auth.entity.Role;
import tn.epi.olivecoop.auth.entity.Utilisateur;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Génération des JSON Web Tokens.
 * <p>
 * Structure d'un token OliveCoop (partie "payload") :
 * <pre>
 * {
 *   "iss":   "olivecoop-auth-service",   émetteur
 *   "sub":   "admin",                     nom d'utilisateur
 *   "uid":   1,                           identifiant en base
 *   "email": "admin@olivecoop.tn",
 *   "roles": ["ROLE_ADMIN", "ROLE_AGENT"],
 *   "iat":   ..., "exp": ...              dates d'émission et d'expiration
 * }
 * </pre>
 * Le token est signé en HMAC-SHA256 avec la clé secrète partagée (propriété olivecoop.jwt.secret).
 * Toute modification du contenu par un client invalide la signature : la Gateway et les
 * micro-services le rejetteront.
 */
@Service
public class JwtService {

    private final JwtEncoder jwtEncoder;
    private final long expirationMinutes;

    public JwtService(JwtEncoder jwtEncoder,
                      @Value("${olivecoop.jwt.expiration-minutes:120}") long expirationMinutes) {
        this.jwtEncoder = jwtEncoder;
        this.expirationMinutes = expirationMinutes;
    }

    public Jwt generateToken(Utilisateur utilisateur) {
        Instant now = Instant.now();
        List<String> roles = utilisateur.getRoles().stream().map(Role::getName).sorted().toList();

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("olivecoop-auth-service")
                .subject(utilisateur.getUsername())
                .issuedAt(now)
                .expiresAt(now.plus(expirationMinutes, ChronoUnit.MINUTES))
                .claim("uid", utilisateur.getId())
                .claim("email", utilisateur.getEmail())
                .claim("roles", roles)
                .build();

        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        return jwtEncoder.encode(JwtEncoderParameters.from(header, claims));
    }
}
