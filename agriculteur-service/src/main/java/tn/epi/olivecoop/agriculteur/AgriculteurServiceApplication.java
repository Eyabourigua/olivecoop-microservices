package tn.epi.olivecoop.agriculteur;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Gestion des agriculteurs adhérents. Appelé en synchrone (OpenFeign) par livraison-service. */
@SpringBootApplication
public class AgriculteurServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(AgriculteurServiceApplication.class, args);
    }
}