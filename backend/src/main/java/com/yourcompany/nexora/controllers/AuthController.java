package com.yourcompany.nexora.controllers;

import com.yourcompany.nexora.services.AuthService;
import com.yourcompany.nexora.services.AuthService.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.Duration;
import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    record Register(@NotBlank @Email @Size(max = 320) String email, @NotNull @Size(min = 12, max = 72) String password,
                    @NotBlank @Size(max = 120) String display_name) {}
    record Login(@NotBlank String email, @NotBlank String password) {}

    // A custom header forces a CORS preflight, which blocks cross-site cookie requests
    private static final String CSRF = "X-Nexora-Client";
    private final AuthService auth;
    private final boolean secure;

    public AuthController(AuthService auth, @Value("${app.secure-cookie}") boolean secure) {
        this.auth = auth; this.secure = secure;
    }

    @PostMapping("/register")
    ResponseEntity<?> register(@Valid @RequestBody Register r) {
        return session(HttpStatus.CREATED, auth.register(r.email(), r.password(), r.display_name()));
    }

    @PostMapping("/login")
    ResponseEntity<?> login(@Valid @RequestBody Login r) {
        return session(HttpStatus.OK, auth.login(r.email(), r.password()));
    }

    @PostMapping("/refresh")
    ResponseEntity<?> refresh(@RequestHeader(CSRF) String client, @CookieValue(name = "refresh", defaultValue = "") String token) {
        return session(HttpStatus.OK, auth.refresh(token));
    }

    @PostMapping("/logout")
    ResponseEntity<Void> logout(@RequestHeader(CSRF) String client, @CookieValue(name = "refresh", defaultValue = "") String token) {
        auth.logout(token);
        return ResponseEntity.noContent().header(HttpHeaders.SET_COOKIE, cookie("", 0)).build();
    }

    @GetMapping("/me")
    Map<String, Profile> me(@AuthenticationPrincipal Jwt jwt) {
        return Map.of("data", auth.me(UUID.fromString(jwt.getSubject())));
    }

    private ResponseEntity<?> session(HttpStatus status, Session s) {
        return ResponseEntity.status(status).header(HttpHeaders.SET_COOKIE, cookie(s.refreshToken(), 30))
            .body(Map.of("data", Map.of("access_token", s.access_token(), "user", s.user())));
    }

    private String cookie(String value, int days) {
        return ResponseCookie.from("refresh", value).httpOnly(true).secure(secure).sameSite("Strict")
            .path("/api/auth").maxAge(Duration.ofDays(days)).build().toString();
    }
}
