package tn.epi.olivecoop.auth.entity;

import jakarta.persistence.*;
import lombok.*;

/** Rôle applicatif (ROLE_ADMIN ou ROLE_AGENT), inséré par le script Flyway V1. */
@Entity
@Table(name = "roles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Role {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String name;
}
