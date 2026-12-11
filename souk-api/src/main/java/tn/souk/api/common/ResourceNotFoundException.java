package tn.souk.api.common;

/** La ressource demandée n'existe pas. Traduite en 404 par GlobalExceptionHandler. */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
