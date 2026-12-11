package tn.souk.api.common;

/** Une règle métier n'est pas respectée. Traduite en 400 par GlobalExceptionHandler. */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
