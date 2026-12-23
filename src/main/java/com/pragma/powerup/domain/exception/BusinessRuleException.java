package com.pragma.powerup.domain.exception;

public class BusinessRuleException extends DomainException {
    public BusinessRuleException(ErrorMessage error, Object... args) {
        super(error, args);
    }
}
