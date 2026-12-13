package tn.epi.olivecoop.notification.dto;

import tn.epi.olivecoop.notification.entity.StatutNotification;
import tn.epi.olivecoop.notification.entity.TypeNotification;

import java.time.LocalDateTime;

/** DTO de sortie d'une notification. */
public record NotificationResponseDTO(Long id, TypeNotification type, String destinataireEmail,
                                      String destinataireNom, String sujet, String contenu,
                                      String referenceMetier, StatutNotification statut,
                                      String messageErreur, LocalDateTime dateCreation) {
}
