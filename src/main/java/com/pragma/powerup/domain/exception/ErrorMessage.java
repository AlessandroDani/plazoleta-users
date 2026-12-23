package com.pragma.powerup.domain.exception;

public enum ErrorMessage {
    USER_NOT_FOUND("El usuario con id %s no existe."),
    EMAIL_ALREADY_IN_USE("Ya existe un usuario con el correo %s."),
    ID_CARD_NUMBER_ALREADY_IN_USE("Ya existe un usuario con el número de documento %s."),
    USER_ALREADY_EXISTS("Ya existe un usuario con ese correo o número de documento."),
    USER_NOT_ADULT("El usuario debe ser mayor de edad."),
    ROLE_NOT_FOUND("El rol %s no existe en el sistema."),
    INVALID_CREDENTIALS("Credenciales de inicio de sesión inválidas."),
    INVALID_FIELDS("Uno o más campos no son válidos.");

    private final String template;

    ErrorMessage(String template) {
        this.template = template;
    }

    public String format(Object... args) {
        return String.format(template, args);
    }
}
