package tn.epi.olivecoop.notification.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/** Trace d'une notification envoyée (ou tentée) à un agriculteur. */
@Entity
@Table(name = "notifications")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TypeNotification type;

    @Column(name = "destinataire_email", nullable = false, length = 120)
    private String destinataireEmail;

    @Column(name = "destinataire_nom", length = 120)
    private String destinataireNom;

    @Column(nullable = false, length = 200)
    private String sujet;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String contenu;

    @Column(name = "reference_metier", length = 30)
    private String referenceMetier;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private StatutNotification statut;

    @Column(name = "message_erreur", length = 500)
    private String messageErreur;

    @Column(name = "date_creation", nullable = false)
    private LocalDateTime dateCreation;
}
