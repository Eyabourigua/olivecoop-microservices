package tn.epi.olivecoop.notification.exception;

/** Violation d'une règle métier (ex : doublon, état incohérent). Renvoyée en HTTP 400. */
public class BusinessException extends RuntimeException {
    public BusinessException(String message) {
        super(message);
    }
}
