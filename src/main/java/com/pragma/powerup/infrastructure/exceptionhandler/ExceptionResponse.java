package com.pragma.powerup.infrastructure.exceptionhandler;

import lombok.Getter;

@Getter
public enum ExceptionResponse {
    EMAIL_ALREADY_USED("Ya existe un usuario con ese correo electronico"),
    ID_CARD_NUMBER_ALREADY_USED("Ya existe un usuario con ese numero de identificacion");

    private final String message;

    ExceptionResponse(String message) {
        this.message = message;
    }

}