package com.yourcompany.nexora.exceptions;

import java.util.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

@RestControllerAdvice
public class ApiExceptionHandler {
    public record Error(String code, String message, Map<String, List<String>> details, String request_id) {}

    @ExceptionHandler(org.springframework.web.multipart.MaxUploadSizeExceededException.class)
    ResponseEntity<Map<String, Error>> tooLarge() {
        return ResponseEntity.status(413).body(Map.of("error", new Error(
            "PAYLOAD_TOO_LARGE", "Files must be 10 MB or smaller.", Map.of(), UUID.randomUUID().toString())));
    }

    @ExceptionHandler({org.springframework.dao.DataIntegrityViolationException.class,
        org.springframework.dao.OptimisticLockingFailureException.class})
    ResponseEntity<Map<String, Error>> conflict() {
        return ResponseEntity.status(409).body(Map.of("error", new Error(
            "CONFLICT", "Conflicting change. Reload and try again.", Map.of(), UUID.randomUUID().toString())));
    }

    @ExceptionHandler(org.springframework.web.server.ResponseStatusException.class)
    ResponseEntity<Map<String, Error>> status(org.springframework.web.server.ResponseStatusException ex) {
        var code = org.springframework.http.HttpStatus.valueOf(ex.getStatusCode().value()).name();
        return ResponseEntity.status(ex.getStatusCode()).body(Map.of("error",
            new Error(code, ex.getReason(), Map.of(), UUID.randomUUID().toString())));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<Map<String, Error>> invalid(MethodArgumentNotValidException ex) {
        var details = new LinkedHashMap<String, List<String>>();
        ex.getBindingResult().getFieldErrors().forEach(f ->
            details.computeIfAbsent(f.getField(), k -> new ArrayList<>()).add(f.getDefaultMessage()));
        return ResponseEntity.badRequest().body(Map.of("error", new Error(
            "VALIDATION_ERROR", "One or more fields are invalid.", details, UUID.randomUUID().toString())));
    }
}
