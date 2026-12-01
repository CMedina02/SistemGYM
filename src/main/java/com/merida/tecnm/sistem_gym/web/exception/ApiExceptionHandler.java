package com.merida.tecnm.sistem_gym.web.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authentication.AccountStatusException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler({BadCredentialsException.class, AccountStatusException.class})
    public ResponseEntity<ApiError> handleAuthentication(AuthenticationException exception,
                                                        HttpServletRequest request) {
        return error(401, "Credenciales incorrectas o usuario inactivo", request);
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ApiError> handleStatus(ResponseStatusException exception, HttpServletRequest request) {
        String message = exception.getReason() == null ? "Operación no disponible" : exception.getReason();
        return error(exception.getStatusCode().value(), message, request);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidation(MethodArgumentNotValidException exception,
                                                    HttpServletRequest request) {
        var fieldError = exception.getBindingResult().getFieldError();
        String message = fieldError == null ? "Datos inválidos"
                : fieldError.getField() + ": " + fieldError.getDefaultMessage();
        return error(400, message, request);
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class,
            HandlerMethodValidationException.class})
    public ResponseEntity<ApiError> handleInvalidRequest(Exception exception, HttpServletRequest request) {
        return error(400, "Cuerpo o parámetros inválidos; comprueba los tipos y valores", request);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiError> handleIntegrity(DataIntegrityViolationException exception,
                                                   HttpServletRequest request) {
        return error(409, "La operación entra en conflicto con datos existentes o registros relacionados", request);
    }

    private ResponseEntity<ApiError> error(int status, String message, HttpServletRequest request) {
        return ResponseEntity.status(status).body(new ApiError(status, message, request.getRequestURI()));
    }
}
