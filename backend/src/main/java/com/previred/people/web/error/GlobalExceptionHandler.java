package com.previred.people.web.error;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, Object> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("error", "validation_failed");
        body.put("details", ex.getBindingResult().getFieldErrors().stream().map(fe -> Map.of("field", fe.getField(),
                "rejected", fe.getRejectedValue(), "message", fe.getDefaultMessage())).toList());
        return body;
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiError> handleIllegalArgument(IllegalArgumentException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new ApiError("BusinessError", ex.getMessage()));
    }

    @ExceptionHandler(com.previred.people.web.error.StagedPersistenceException.class)
    public org.springframework.http.ResponseEntity<Object> handleStaged(
            com.previred.people.web.error.StagedPersistenceException ex) {
        return org.springframework.http.ResponseEntity.status(org.springframework.http.HttpStatus.ACCEPTED)
                .body(new ApiError("Staged",
                        Map.of("message", "Guardado temporalmente. Se insertará cuando la BD esté disponible", "rut",
                                ex.getPersona().getRut())));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleGeneric(Exception ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ApiError("ServerError", ex.getMessage()));
    }
}
