package com.pragma.powerup.infrastructure.exceptionhandler;

import com.pragma.powerup.domain.exception.DomainValidateException;
import com.pragma.powerup.domain.exception.UserNotAdultException;
import com.pragma.powerup.infrastructure.exception.UserAlreadyExistException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.Collections;
import java.util.Map;

@ControllerAdvice
public class ControllerAdvisor {

    private static final String MESSAGE = "message";

    @ExceptionHandler(UserAlreadyExistException.class)
    public ResponseEntity<Map<String, String>> handleUserAlreadyExistException(UserAlreadyExistException userAlreadyExistException) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Collections.singletonMap(MESSAGE, userAlreadyExistException.getMessage()));
    }

    @ExceptionHandler(UserNotAdultException.class)
    public ResponseEntity<Map<String, String>> handleUserNotAdultException (UserNotAdultException userNotAdultException) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap(MESSAGE, userNotAdultException.getMessage()));
    }

    @ExceptionHandler(DomainValidateException.class)
    public ResponseEntity<Map<String, String>> handleDomainValidateException (DomainValidateException domainValidateException) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap(MESSAGE, domainValidateException.getMessage()));
    }

}