package com.loyalty.backend.exception;

import java.util.Map;

public class AbonnementValidationException extends RuntimeException {
    private final Map<String, String> errors;

    public AbonnementValidationException(Map<String, String> errors) {
        super("Validation abonnement échouée");
        this.errors = errors;
    }

    public Map<String, String> getErrors() {
        return errors;
    }
}