package tn.souk.api.common;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Une règle métier n'est pas respectée : la requête est bien formée,
 * mais elle n'a pas de sens pour le métier. Renvoie 400 au client.
 */
@ResponseStatus(HttpStatus.BAD_REQUEST)
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
