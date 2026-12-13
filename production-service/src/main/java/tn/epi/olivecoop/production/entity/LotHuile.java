package tn.epi.olivecoop.production.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Lot d'huile obtenu par trituration d'une livraison d'olives.
 * La livraison et l'agriculteur appartiennent à d'autres micro-services : on ne garde que
 * leurs identifiants (et la référence de livraison, pour l'affichage).
 */
@Entity
@Table(name = "lots_huile")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class LotHuile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "code_lot", nullable = false, unique = true, length = 20)
    private String codeLot;

    @Column(name = "livraison_id", nullable = false, unique = true)
    private Long livraisonId;

    @Column(name = "livraison_reference", nullable = false, length = 20)
    private String livraisonReference;

    @Column(name = "agriculteur_id", nullable = false)
    private Long agriculteurId;

    @Column(name = "date_trituration", nullable = false)
    private LocalDateTime dateTrituration;

    @Column(name = "poids_olives_kg", nullable = false, precision = 10, scale = 2)
    private BigDecimal poidsOlivesKg;

    @Column(name = "quantite_huile_litres", nullable = false, precision = 10, scale = 2)
    private BigDecimal quantiteHuileLitres;

    @Column(name = "acidite_pourcent", nullable = false, precision = 4, scale = 2)
    private BigDecimal aciditePourcent;

    @Column(name = "rendement_pourcent", nullable = false, precision = 5, scale = 2)
    private BigDecimal rendementPourcent;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private QualiteHuile qualite;
}
