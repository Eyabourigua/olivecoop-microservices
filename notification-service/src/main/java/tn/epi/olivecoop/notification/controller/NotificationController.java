package tn.epi.olivecoop.notification.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import tn.epi.olivecoop.notification.dto.NotificationResponseDTO;
import tn.epi.olivecoop.notification.entity.Notification;
import tn.epi.olivecoop.notification.repository.NotificationRepository;

import java.util.List;

/** Historique des notifications. Via la Gateway : /notification-service/api/notifications */
@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationRepository repository;

    @GetMapping
    @Transactional(readOnly = true)
    public List<NotificationResponseDTO> findAll(@RequestParam(required = false) String destinataire) {
        List<Notification> liste = destinataire == null
                ? repository.findAllByOrderByDateCreationDesc()
                : repository.findByDestinataireEmailOrderByDateCreationDesc(destinataire);
        return liste.stream().map(n -> new NotificationResponseDTO(n.getId(), n.getType(),
                n.getDestinataireEmail(), n.getDestinataireNom(), n.getSujet(), n.getContenu(),
                n.getReferenceMetier(), n.getStatut(), n.getMessageErreur(), n.getDateCreation())).toList();
    }
}
