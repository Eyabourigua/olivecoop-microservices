package tn.epi.olivecoop.production.config;

import feign.RequestInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * Propagation du JWT lors des appels OpenFeign.
 * <p>
 * Les micro-services appelés exigent eux aussi un JWT. Cet intercepteur recopie donc
 * l'en-tête Authorization de la requête HTTP en cours dans chaque appel Feign sortant :
 * l'appel inter-services s'exécute ainsi avec l'identité de l'utilisateur connecté.
 */
@Configuration
public class FeignTokenRelayConfig {

    @Bean
    public RequestInterceptor bearerTokenRelayInterceptor() {
        return template -> {
            if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attrs) {
                String authorization = attrs.getRequest().getHeader(HttpHeaders.AUTHORIZATION);
                if (authorization != null) {
                    template.header(HttpHeaders.AUTHORIZATION, authorization);
                }
            }
        };
    }
}
