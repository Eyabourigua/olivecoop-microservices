package tn.epi.olivecoop.livraison.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Livraison d'olives. L'agriculteur est stocké par son id seulement : il appartient
 * à un autre micro-service (autre base), donc pas de @ManyToOne. On le récupère par OpenFeign.
 */
@Entity
@Table(name = "livraisons")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Livraison {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String reference;

    @Column(name = "agriculteur_id", nullable = false)
    private Long agriculteurId;

    @Column(name = "date_livraison", nullable = false)
    private LocalDateTime dateLivraison;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Variete variete;

    @Column(name = "poids_kg", nullable = false, precision = 10, scale = 2)
    private BigDecimal poidsKg;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutLivraison statut;

    @Column(length = 255)
    private String observations;
}