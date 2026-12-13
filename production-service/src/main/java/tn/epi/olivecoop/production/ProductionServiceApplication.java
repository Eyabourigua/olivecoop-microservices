package tn.epi.olivecoop.production;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * Production d'huile : transforme une livraison d'olives en lot d'huile (trituration).
 * Appelle livraison-service en synchrone (OpenFeign) et publie un événement RabbitMQ
 * pour que l'agriculteur soit notifié par email.
 */
@SpringBootApplication
@EnableFeignClients
public class ProductionServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(ProductionServiceApplication.class, args);
    }
}
