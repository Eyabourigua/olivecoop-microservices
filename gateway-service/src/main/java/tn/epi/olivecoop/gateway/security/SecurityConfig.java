package tn.epi.olivecoop.gateway.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.NimbusReactiveJwtDecoder;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.oauth2.server.resource.authentication.ReactiveJwtAuthenticationConverterAdapter;
import org.springframework.security.web.server.SecurityWebFilterChain;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

/**
 * Sécurité de la Gateway (première ligne de défense).
 * <p>
 * Toute requête entrante doit porter un en-tête {@code Authorization: Bearer <jwt>},
 * sauf les routes publiques d'inscription/connexion. La Gateway vérifie :
 * <ol>
 *   <li>la signature HMAC-SHA256 du token (avec la clé secrète partagée avec auth-service) ;</li>
 *   <li>sa date d'expiration ;</li>
 *   <li>les rôles contenus dans le claim "roles" pour les opérations sensibles.</li>
 * </ol>
 * Si le contrôle échoue, la Gateway répond 401 (non authentifié) ou 403 (interdit)
 * sans même transmettre la requête au micro-service.
 */
@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    @Value("${olivecoop.jwt.secret}")
    private String jwtSecret;

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
        return http
                // API REST sans état (stateless) : pas de session ni de cookie, donc pas de CSRF
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .httpBasic(ServerHttpSecurity.HttpBasicSpec::disable)
                .formLogin(ServerHttpSecurity.FormLoginSpec::disable)
                .authorizeExchange(ex -> ex
                        // Routes publiques : inscription et connexion
                        .pathMatchers("/auth-service/auth/**").permitAll()
                        .pathMatchers("/actuator/health/**", "/actuator/info").permitAll()
                        // Les services techniques ne doivent jamais être exposés à l'extérieur
                        // (le Config Server contient par exemple la clé secrète JWT !)
                        .pathMatchers("/config-service/**", "/discovery-service/**", "/gateway-service/**").denyAll()
                        // Gestion des comptes réservée à l'administrateur
                        .pathMatchers("/auth-service/api/users/**").hasRole("ADMIN")
                        // Toute suppression est réservée à l'administrateur de la coopérative
                        .pathMatchers(HttpMethod.DELETE, "/**").hasRole("ADMIN")
                        // Tout le reste exige simplement un utilisateur authentifié
                        .anyExchange().authenticated())
                // La Gateway agit comme "Resource Server" OAuth2 : elle valide les JWT
                .oauth2ResourceServer(oauth -> oauth.jwt(jwt -> jwt
                        .jwtDecoder(jwtDecoder())
                        .jwtAuthenticationConverter(jwtAuthenticationConverter())))
                .build();
    }

    /** Décodeur JWT basé sur la clé secrète symétrique (HS256) partagée avec auth-service. */
    @Bean
    public ReactiveJwtDecoder jwtDecoder() {
        SecretKey key = new SecretKeySpec(jwtSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        return NimbusReactiveJwtDecoder.withSecretKey(key).macAlgorithm(MacAlgorithm.HS256).build();
    }

    /**
     * Transforme le claim "roles" du JWT (ex : ["ROLE_ADMIN"]) en autorités Spring Security,
     * ce qui permet d'utiliser hasRole("ADMIN") dans les règles ci-dessus.
     */
    private ReactiveJwtAuthenticationConverterAdapter jwtAuthenticationConverter() {
        JwtGrantedAuthoritiesConverter authorities = new JwtGrantedAuthoritiesConverter();
        authorities.setAuthoritiesClaimName("roles");
        authorities.setAuthorityPrefix(""); // les rôles contiennent déjà le préfixe ROLE_
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(authorities);
        return new ReactiveJwtAuthenticationConverterAdapter(converter);
    }
}
