package tn.epi.olivecoop.auth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Micro-service de sécurité.
 * <p>
 * Il gère les comptes utilisateurs (entités {@code Utilisateur} et {@code Role}),
 * l'inscription (sign up), la connexion (sign in) et la génération des JWT signés
 * qui protègent ensuite les API des autres micro-services.
 */
@SpringBootApplication
public class AuthServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(AuthServiceApplication.class, args);
    }
}
