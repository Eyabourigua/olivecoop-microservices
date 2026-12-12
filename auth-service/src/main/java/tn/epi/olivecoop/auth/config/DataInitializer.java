package tn.epi.olivecoop.auth.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tn.epi.olivecoop.auth.entity.Utilisateur;
import tn.epi.olivecoop.auth.repository.RoleRepository;
import tn.epi.olivecoop.auth.repository.UtilisateurRepository;

import java.util.HashSet;
import java.util.List;

/**
 * Crée le compte administrateur par défaut au premier démarrage
 * (identifiants : admin / Admin@2026). Le mot de passe est haché à l'exécution
 * avec BCrypt, c'est pourquoi ce compte n'est pas inséré par un script Flyway.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UtilisateurRepository utilisateurRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        if (utilisateurRepository.existsByUsername("admin")) {
            return;
        }
        Utilisateur admin = Utilisateur.builder()
                .username("admin")
                .email("admin@olivecoop.tn")
                .password(passwordEncoder.encode("Admin@2026"))
                .nomComplet("Gérant de la coopérative")
                .roles(new HashSet<>(roleRepository.findAll()))
                .build();
        utilisateurRepository.save(admin);
        log.info("Compte administrateur créé : admin / Admin@2026 avec les rôles {}",
                List.of("ROLE_ADMIN", "ROLE_AGENT"));
    }
}
