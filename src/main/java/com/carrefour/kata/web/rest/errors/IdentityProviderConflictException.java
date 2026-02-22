package com.carrefour.kata.web.rest.errors;

public class IdentityProviderConflictException extends RuntimeException {

    private final String field;

    public IdentityProviderConflictException(String field) {
        super("Conflict in Identity Provider on field: " + field);
        this.field = field;
    }

    public String getField() {
        return field;
    }
}
