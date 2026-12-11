package tn.epi.olivecoop.config;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.config.server.EnableConfigServer;

/**
 * Serveur de configuration centralisée : tous les micro-services récupèrent leur
 * configuration ici au démarrage (spring.config.import=configserver:...).
 * Les fichiers sont dans src/main/resources/config-repo (profil "native").
 */
@SpringBootApplication
@EnableConfigServer
public class ConfigServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(ConfigServiceApplication.class, args);
    }
}