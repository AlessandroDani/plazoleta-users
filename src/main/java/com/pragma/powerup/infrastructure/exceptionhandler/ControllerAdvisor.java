package com.pragma.powerup.infrastructure.exceptionhandler;

import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import com.pragma.powerup.domain.exception.BusinessRuleException;
import com.pragma.powerup.domain.exception.ConflictException;
import com.pragma.powerup.domain.exception.DomainException;
import com.pragma.powerup.domain.exception.ErrorMessage;
import com.pragma.powerup.domain.exception.NotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.lang.Nullable;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import javax.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.Map;

@Slf4j
@RestControllerAdvice
public class ControllerAdvisor extends ResponseEntityExceptionHandler {

    private static final String MALFORMED_REQUEST = "MALFORMED_REQUEST";
    private static final String INTERNAL_ERROR = "INTERNAL_ERROR";

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(NotFoundException ex, HttpServletRequest request) {
        return domainError(HttpStatus.NOT_FOUND, ex, request);
    }

    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<ErrorResponse> handleConflict(ConflictException ex, HttpServletRequest request) {
        return domainError(HttpStatus.CONFLICT, ex, request);
    }

    @ExceptionHandler(BusinessRuleException.class)
    public ResponseEntity<ErrorResponse> handleBusinessRule(BusinessRuleException ex, HttpServletRequest request) {
        return domainError(HttpStatus.UNPROCESSABLE_ENTITY, ex, request);
    }

    // Red de seguridad del índice único de correo y documento: si dos registros iguales llegan a la vez, ambos pasan
    // la validación del caso de uso y la BD rechaza el segundo. Otros errores de datos (texto más largo que la columna)
    // también llegan como DataIntegrityViolationException, pero no significan que el usuario exista.
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDataIntegrityViolation(DataIntegrityViolationException ex, HttpServletRequest request) {
        if (!(ex.getCause() instanceof ConstraintViolationException)) {
            return handleUnexpected(ex, request);
        }
        ErrorMessage error = ErrorMessage.USER_ALREADY_EXISTS;
        return respond(ErrorResponse.of(HttpStatus.CONFLICT, error.name(), error.format(), request.getRequestURI()));
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponse> handleAuthentication(AuthenticationException ex, HttpServletRequest request) {
        ErrorMessage error = ErrorMessage.INVALID_CREDENTIALS;
        return respond(ErrorResponse.of(HttpStatus.UNAUTHORIZED, error.name(), error.format(), request.getRequestURI()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpected(Exception ex, HttpServletRequest request) {
        log.error("Error inesperado en {} {}", request.getMethod(), request.getRequestURI(), ex);
        return respond(ErrorResponse.of(HttpStatus.INTERNAL_SERVER_ERROR, INTERNAL_ERROR,
                "Ocurrió un error inesperado.", request.getRequestURI()));
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex, HttpHeaders headers,
                                                                  HttpStatus status, WebRequest request) {
        Map<String, String> errors = new LinkedHashMap<>();
        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            errors.putIfAbsent(fieldError.getField(), fieldError.getDefaultMessage());
        }
        ErrorMessage error = ErrorMessage.INVALID_FIELDS;
        ErrorResponse body = ErrorResponse.of(HttpStatus.BAD_REQUEST, error.name(), error.format(), path(request), errors);
        return new ResponseEntity<>(body, headers, HttpStatus.BAD_REQUEST);
    }

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException ex, HttpHeaders headers,
                                                                  HttpStatus status, WebRequest request) {
        String message = "Error en el formato de la petición JSON. Verifique la sintaxis.";
        if (ex.getCause() instanceof InvalidFormatException) {
            InvalidFormatException cause = (InvalidFormatException) ex.getCause();
            String field = cause.getPath().isEmpty() ? "un campo" : cause.getPath().get(cause.getPath().size() - 1).getFieldName();
            message = String.format("El valor '%s' del campo '%s' no tiene el formato esperado (%s).",
                    cause.getValue(), field, cause.getTargetType().getSimpleName());
        }
        ErrorResponse body = ErrorResponse.of(HttpStatus.BAD_REQUEST, MALFORMED_REQUEST, message, path(request));
        return new ResponseEntity<>(body, headers, HttpStatus.BAD_REQUEST);
    }

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception ex, @Nullable Object body, HttpHeaders headers,
                                                             HttpStatus status, WebRequest request) {
        Object errorBody = body != null ? body : ErrorResponse.of(status, status.name(), ex.getMessage(), path(request));
        return super.handleExceptionInternal(ex, errorBody, headers, status, request);
    }

    private ResponseEntity<ErrorResponse> domainError(HttpStatus status, DomainException ex, HttpServletRequest request) {
        return respond(ErrorResponse.of(status, ex.getError().name(), ex.getMessage(), request.getRequestURI()));
    }

    private ResponseEntity<ErrorResponse> respond(ErrorResponse body) {
        return ResponseEntity.status(body.getStatus()).body(body);
    }

    private String path(WebRequest request) {
        return ((ServletWebRequest) request).getRequest().getRequestURI();
    }
}
