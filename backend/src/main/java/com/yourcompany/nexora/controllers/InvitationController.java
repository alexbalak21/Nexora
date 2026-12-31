package com.yourcompany.nexora.controllers;

import com.yourcompany.nexora.services.InvitationService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class InvitationController {
    record NewInvitation(@NotBlank @Email @Size(max = 320) String email,
                         @NotNull @Pattern(regexp = "ADMIN|MEMBER|GUEST") String role) {}

    private final InvitationService service;

    public InvitationController(InvitationService service) { this.service = service; }

    @PostMapping("/workspaces/{workspaceId}/invitations")
    @ResponseStatus(HttpStatus.CREATED)
    Map<String, Object> create(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID workspaceId, @Valid @RequestBody NewInvitation r) {
        return Map.of("data", service.create(user(jwt), workspaceId, r.email(), r.role()));
    }

    @GetMapping("/workspaces/{workspaceId}/invitations")
    Map<String, Object> list(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID workspaceId) {
        return Map.of("data", service.list(user(jwt), workspaceId));
    }

    @DeleteMapping("/workspaces/{workspaceId}/invitations/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void revoke(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID workspaceId, @PathVariable UUID id) {
        service.revoke(user(jwt), workspaceId, id);
    }

    @PostMapping("/invitations/{token}/accept")
    Map<String, Object> accept(@AuthenticationPrincipal Jwt jwt, @PathVariable String token) {
        service.accept(user(jwt), token);
        return Map.of("data", true);
    }

    private static UUID user(Jwt jwt) { return UUID.fromString(jwt.getSubject()); }
}
