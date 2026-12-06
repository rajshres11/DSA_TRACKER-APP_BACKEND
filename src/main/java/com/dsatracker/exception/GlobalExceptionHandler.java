package com.dsatracker.exception;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(AuthApiException.class)
    public ResponseEntity<?> auth(AuthApiException e) {
        return ResponseEntity.status(e.getStatus()).body(Map.of("error", e.getMessage()));
    }

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<?> missing(Exception e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Resource not found"));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<?> bad(Exception e) {
        return ResponseEntity.badRequest()
                .body(Map.of("error", e.getMessage() == null ? "Invalid request" : e.getMessage()));
    }
}
