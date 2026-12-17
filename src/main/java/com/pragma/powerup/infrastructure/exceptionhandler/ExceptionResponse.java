package com.pragma.powerup.infrastructure.exceptionhandler;

import lombok.Getter;

@Getter
public enum ExceptionResponse {
    EMAIL_ALREADY_USED("Ya existe un usuario con ese correo electronico"),
    ID_CARD_NUMBER_ALREADY_USED("Ya existe un usuario con ese numero de identificacion"),
    USER_ALREADY_EXISTS("Ya existe un usuario con ese correo o numero de documento"),
    ROLE_NOT_FOUND("El rol requerido no fue encontrado en el sistema"),
    USER_NOT_ADULT("El usuario debe ser mayor de edad"),
    USER_NOT_FOUND("El usuario con ese id no existe");

    private final String message;

    ExceptionResponse(String message) {
        this.message = message;
    }

}