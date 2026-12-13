package tn.epi.olivecoop.notification.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import tn.epi.olivecoop.notification.entity.Notification;
import tn.epi.olivecoop.notification.entity.StatutNotification;
import tn.epi.olivecoop.notification.entity.TypeNotification;
import tn.epi.olivecoop.notification.repository.NotificationRepository;

import java.time.LocalDateTime;

/**
 * Envoie un email puis enregistre la notification (statut ENVOYEE ou ECHEC).
 * En local, les emails sont capturés par Mailpit : http://localhost:8025
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;
    private final NotificationRepository repository;

    @Value("${olivecoop.mail.from}")
    private String from;

    public Notification envoyer(TypeNotification type, String email, String nom, String sujet,
                                String contenu, String reference) {
        Notification n = Notification.builder()
                .type(type)
                .destinataireEmail(email)
                .destinataireNom(nom)
                .sujet(sujet)
                .contenu(contenu)
                .referenceMetier(reference)
                .dateCreation(LocalDateTime.now())
                .build();
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(from);
            message.setTo(email);
            message.setSubject(sujet);
            message.setText(contenu);
            mailSender.send(message);
            n.setStatut(StatutNotification.ENVOYEE);
            log.info("Email '{}' envoyé à {}", sujet, email);
        } catch (MailException e) {
            // L'échec est tracé en base au lieu de perdre l'information
            n.setStatut(StatutNotification.ECHEC);
            n.setMessageErreur(e.getMessage() == null ? "Erreur SMTP"
                    : e.getMessage().substring(0, Math.min(500, e.getMessage().length())));
            log.error("Échec de l'envoi de l'email à {} : {}", email, e.getMessage());
        }
        return repository.save(n);
    }
}
