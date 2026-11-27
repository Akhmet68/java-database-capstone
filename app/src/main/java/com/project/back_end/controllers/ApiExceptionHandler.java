package com.project.back_end.controllers;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.ResponseEntity;

import java.util.Map;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, Object>> handleStatus(
        ResponseStatusException e
    ) {
        return ResponseEntity.status(e.getStatusCode()).body(
            Map.of(
                "success", false,
                "message", e.getReason() == null
                    ? "Request failed" : e.getReason()
            )
        );
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(
        MethodArgumentNotValidException e
    ) {
        return ResponseEntity.badRequest().body(Map.of(
            "success", false,
            "message", "Validation failed",
            "errors", e.getBindingResult().getFieldErrors()
                .stream().map(error ->
                    error.getField() + ": " +
                    error.getDefaultMessage()
                ).toList()
        ));
    }
}
