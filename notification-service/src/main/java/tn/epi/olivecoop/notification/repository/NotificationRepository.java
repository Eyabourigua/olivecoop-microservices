package tn.epi.olivecoop.notification.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.epi.olivecoop.notification.entity.Notification;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findAllByOrderByDateCreationDesc();
    List<Notification> findByDestinataireEmailOrderByDateCreationDesc(String email);
}
