package com.carrefour.kata.web.rest.errors;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class AccountPendingActivationException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public AccountPendingActivationException() {
        super("Account is created but not activated. A new activation email has been sent.");
    }
}
