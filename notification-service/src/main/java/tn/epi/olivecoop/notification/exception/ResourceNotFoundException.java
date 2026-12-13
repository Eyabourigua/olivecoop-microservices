package tn.epi.olivecoop.notification.exception;

/** Ressource introuvable en base. Renvoyée en HTTP 404. */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
