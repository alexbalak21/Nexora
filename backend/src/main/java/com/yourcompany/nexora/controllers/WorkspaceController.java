package com.yourcompany.nexora.controllers;

import com.yourcompany.nexora.services.WorkspaceService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/workspaces")
public class WorkspaceController {
    record NewWorkspace(@NotBlank @Size(max = 120) String name) {}
    record NewProject(@NotBlank @Size(max = 120) String name,
                      @NotNull @Pattern(regexp = "[A-Z][A-Z0-9]{1,9}") String key,
                      @NotNull @Pattern(regexp = "WORKSPACE|PRIVATE") String visibility) {}

    private final WorkspaceService service;

    public WorkspaceController(WorkspaceService service) { this.service = service; }

    @GetMapping
    Map<String, Object> list(@AuthenticationPrincipal Jwt jwt) {
        return Map.of("data", service.list(user(jwt)));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    Map<String, Object> create(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody NewWorkspace r) {
        return Map.of("data", service.create(user(jwt), r.name()));
    }

    @GetMapping("/{id}/projects")
    Map<String, Object> projects(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        return Map.of("data", service.projects(user(jwt), id));
    }

    @PostMapping("/{id}/projects")
    @ResponseStatus(HttpStatus.CREATED)
    Map<String, Object> createProject(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id, @Valid @RequestBody NewProject r) {
        return Map.of("data", service.createProject(user(jwt), id, r.name(), r.key(), r.visibility()));
    }

    private static UUID user(Jwt jwt) { return UUID.fromString(jwt.getSubject()); }
}
