package tn.epi.olivecoop.livraison.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Client OpenFeign : COMMUNICATION SYNCHRONE vers agriculteur-service.
 * On écrit seulement l'interface, Spring génère l'appel HTTP.
 * "agriculteur-service" = nom Eureka : l'adresse IP:port est trouvée dynamiquement (load balancing).
 */
@FeignClient(name = "agriculteur-service")
public interface AgriculteurClient {

    @GetMapping("/api/agriculteurs/{id}")
    AgriculteurDTO findById(@PathVariable("id") Long id);
}