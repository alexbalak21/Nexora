package com.yourcompany.nexora.exceptions;

import java.util.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

@RestControllerAdvice
public class ApiExceptionHandler {
    public record Error(String code, String message, Map<String, List<String>> details, String request_id) {}

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<Map<String, Error>> invalid(MethodArgumentNotValidException ex) {
        var details = new LinkedHashMap<String, List<String>>();
        ex.getBindingResult().getFieldErrors().forEach(f ->
            details.computeIfAbsent(f.getField(), k -> new ArrayList<>()).add(f.getDefaultMessage()));
        return ResponseEntity.badRequest().body(Map.of("error", new Error(
            "VALIDATION_ERROR", "One or more fields are invalid.", details, UUID.randomUUID().toString())));
    }
}
