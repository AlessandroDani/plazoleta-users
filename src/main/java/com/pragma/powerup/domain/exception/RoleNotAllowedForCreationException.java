package com.pragma.powerup.domain.exception;

public class RoleNotAllowedForCreationException extends RuntimeException {
    public RoleNotAllowedForCreationException(String message) {
        super(message);
    }
}
