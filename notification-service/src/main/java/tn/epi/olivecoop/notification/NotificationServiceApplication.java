package tn.epi.olivecoop.notification;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Service de notification : CONSOMMATEUR des événements RabbitMQ publiés par
 * livraison-service et production-service. Pour chaque événement, il envoie un email
 * à l'agriculteur et enregistre la notification en base (consultable via l'API).
 */
@SpringBootApplication
public class NotificationServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(NotificationServiceApplication.class, args);
    }
}
