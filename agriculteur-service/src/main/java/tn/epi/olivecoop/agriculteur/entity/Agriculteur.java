package tn.epi.olivecoop.agriculteur.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

/** Agriculteur adhérent de la coopérative (table créée par Flyway V1). */
@Entity
@Table(name = "agriculteurs")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Agriculteur {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 8)
    private String cin;

    @Column(nullable = false, length = 60)
    private String nom;

    @Column(nullable = false, length = 60)
    private String prenom;

    @Column(nullable = false, length = 20)
    private String telephone;

    @Column(nullable = false, length = 120)
    private String email;

    @Column(nullable = false, length = 60)
    private String region;

    @Column(name = "superficie_ha", nullable = false, precision = 8, scale = 2)
    private BigDecimal superficieHa;

    @Column(name = "nombre_oliviers", nullable = false)
    private Integer nombreOliviers;

    @Column(name = "date_adhesion", nullable = false)
    private LocalDate dateAdhesion;

    /** Un agriculteur inactif ne peut plus livrer d'olives. */
    @Column(nullable = false)
    private boolean actif;
}