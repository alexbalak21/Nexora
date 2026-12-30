package com.yourcompany.nexora.exceptions;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        Map<String, List<String>> details = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(f ->
            details.computeIfAbsent(f.getField(), k -> new ArrayList<>()).add(f.getDefaultMessage()));
        return ResponseEntity.status(status)
            .body(envelope("VALIDATION_ERROR", "One or more fields are invalid.", details));
    }

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(
            Exception ex, Object body, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        String code = switch (status.value()) {
            case 404 -> "NOT_FOUND";
            case 413 -> "FILE_TOO_LARGE";
            default -> status.is5xxServerError() ? "INTERNAL_ERROR" : "BAD_REQUEST";
        };
        return ResponseEntity.status(status).headers(headers)
            .body(envelope(code, "The request could not be processed.", Map.of()));
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<Object> unexpected(Exception ex) {
        Map<String, Object> body = envelope("INTERNAL_ERROR", "Something went wrong.", Map.of());
        log.error("Unhandled error {}", body, ex);
        return ResponseEntity.internalServerError().body(body);
    }

    private Map<String, Object> envelope(String code, String message, Object details) {
        return Map.of("error", Map.of(
            "code", code, "message", message, "details", details,
            "request_id", UUID.randomUUID().toString()));
    }
}
