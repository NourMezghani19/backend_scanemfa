package com.loyalty.backend.exception;

public class AvisAccessDeniedException extends RuntimeException {
    public AvisAccessDeniedException(String message) {
        super(message);
    }
}