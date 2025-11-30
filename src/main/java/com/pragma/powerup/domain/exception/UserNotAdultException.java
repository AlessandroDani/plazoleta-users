package com.pragma.powerup.domain.exception;

public class UserNotAdultException extends RuntimeException {
    public UserNotAdultException(String message) {
        super(message);
    }
}
