package com.carrefour.kata.web.rest.errors;

public class EntityNotFoundException extends RuntimeException {

    public EntityNotFoundException(String entityName, String id) {
        super(String.format("%s not found with identifier: %s", entityName, id));
    }
}
