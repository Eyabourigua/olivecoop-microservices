package tn.epi.olivecoop.livraison.exception;

/** Violation d'une règle métier -> HTTP 400. */
public class BusinessException extends RuntimeException {
    public BusinessException(String message) { super(message); }
}