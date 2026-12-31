package com.yourcompany.nexora.controllers;

import com.yourcompany.nexora.services.TicketService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class TicketController {
    record NewTicket(@NotBlank @Size(max = 200) String title,
                     @NotNull @Pattern(regexp = "LOW|MEDIUM|HIGH|URGENT") String priority) {}
    record Move(@NotNull @Pattern(regexp = "BACKLOG|TODO|IN_PROGRESS|IN_REVIEW|DONE") String status, @NotNull Long version) {}
    record NewComment(@NotBlank @Size(max = 5000) String body) {}

    private final TicketService service;

    public TicketController(TicketService service) { this.service = service; }

    @GetMapping("/projects/{id}/tickets")
    Map<String, Object> list(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        return Map.of("data", service.list(user(jwt), id));
    }

    @PostMapping("/projects/{id}/tickets")
    @ResponseStatus(HttpStatus.CREATED)
    Map<String, Object> create(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id, @Valid @RequestBody NewTicket r) {
        return Map.of("data", service.create(user(jwt), id, r.title(), r.priority()));
    }

    @PatchMapping("/tickets/{id}")
    Map<String, Object> move(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id, @Valid @RequestBody Move r) {
        return Map.of("data", service.move(user(jwt), id, r.status(), r.version()));
    }

    @GetMapping("/tickets/{id}/comments")
    Map<String, Object> comments(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        return Map.of("data", service.comments(user(jwt), id));
    }

    @PostMapping("/tickets/{id}/comments")
    @ResponseStatus(HttpStatus.CREATED)
    Map<String, Object> comment(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id, @Valid @RequestBody NewComment r) {
        return Map.of("data", service.comment(user(jwt), id, r.body()));
    }

    private static UUID user(Jwt jwt) { return UUID.fromString(jwt.getSubject()); }
}
