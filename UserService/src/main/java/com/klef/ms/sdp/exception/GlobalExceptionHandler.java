package com.klef.ms.sdp.exception;

import jakarta.validation.ConstraintViolationException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, String>>
    handleRuntimeException(
            RuntimeException exception) {

        String message = exception.getMessage();

        Map<String, String> response =
                new LinkedHashMap<>();

        response.put(
                "error",
                message
        );

        if ("Username already exists".equals(message)
                || "Email already exists".equals(message)) {

            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body(response);
        }

        if ("Invalid username or password"
                .equals(message)) {

            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(response);
        }

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(response);
    }

    @ExceptionHandler(
            MethodArgumentNotValidException.class
    )
    public ResponseEntity<Map<String, String>>
    handleValidationException(
            MethodArgumentNotValidException exception) {

        Map<String, String> response =
                new LinkedHashMap<>();

        exception.getBindingResult()
                .getFieldErrors()
                .stream()
                .findFirst()
                .ifPresent(error ->
                        response.put(
                                "error",
                                error.getDefaultMessage()
                        )
                );

        if (response.isEmpty()) {
            response.put(
                    "error",
                    "Invalid request"
            );
        }

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(response);
    }

    @ExceptionHandler(
            ConstraintViolationException.class
    )
    public ResponseEntity<Map<String, String>>
    handleConstraintViolation(
            ConstraintViolationException exception) {

        Map<String, String> response =
                new LinkedHashMap<>();

        response.put(
                "error",
                exception.getMessage()
        );

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(response);
    }
}