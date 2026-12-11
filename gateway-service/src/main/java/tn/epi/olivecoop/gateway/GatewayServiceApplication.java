package tn.epi.olivecoop.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Gateway : point d'entrée unique (port 8080).
 * Routage DYNAMIQUE : /xxx-service/** est redirigé vers lb://XXX-SERVICE via Eureka.
 */
@SpringBootApplication
public class GatewayServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(GatewayServiceApplication.class, args);
    }
}