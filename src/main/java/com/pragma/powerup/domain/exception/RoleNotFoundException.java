package com.pragma.powerup.domain.exception;

public class RoleNotFoundException extends RuntimeException {
    public RoleNotFoundException() {
        super("El rol requerido no fue encontrado en el sistema");
    }
}