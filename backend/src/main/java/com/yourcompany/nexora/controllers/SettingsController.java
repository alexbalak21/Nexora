package com.yourcompany.nexora.controllers;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.io.IOException;
import java.util.*;
import org.springframework.http.*;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/users/me")
public class SettingsController {
    record Changes(@NotBlank @Size(max = 120) String display_name,
                   @NotBlank @Email @Size(max = 320) String email,
                   @NotNull @Pattern(regexp = "SYSTEM|LIGHT|DARK") String theme,
                   String current_password) {}

    private final JdbcClient db;
    private final PasswordEncoder passwords;

    public SettingsController(JdbcClient db, PasswordEncoder passwords) {
        this.db = db; this.passwords = passwords;
    }

    @GetMapping
    Map<String, Object> get(@AuthenticationPrincipal Jwt jwt) {
        return Map.of("data", db.sql("select display_name, email, theme, avatar is not null as has_avatar from users where id = :id and is_active")
            .param("id", id(jwt)).query().singleRow());
    }

    @PatchMapping
    Map<String, Object> update(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody Changes c) {
        var current = db.sql("select email, password_hash from users where id = :id and is_active")
            .param("id", id(jwt)).query().singleRow();
        var email = c.email().trim().toLowerCase(Locale.ROOT);
        // Changing the sign-in email needs the password again
        if (!email.equals(current.get("email")) && (c.current_password() == null || c.current_password().length() > 72
                || !passwords.matches(c.current_password(), (String) current.get("password_hash"))))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Enter your current password to change email.");
        db.sql("update users set display_name = :name, email = :email, theme = :theme, updated_at = now() where id = :id")
            .param("name", c.display_name().trim()).param("email", email).param("theme", c.theme()).param("id", id(jwt)).update();
        return get(jwt);
    }

    @PostMapping("/avatar")
    Map<String, Object> upload(@AuthenticationPrincipal Jwt jwt, @RequestParam MultipartFile file) throws IOException {
        var bytes = file.getBytes();
        var hex = HexFormat.of().formatHex(bytes, 0, Math.min(8, bytes.length));
        var type = hex.equals("89504e470d0a1a0a") ? "image/png" : hex.startsWith("ffd8ff") ? "image/jpeg" : null;
        if (type == null || bytes.length > 2 * 1024 * 1024)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Use a PNG or JPEG of 2 MB or less.");
        db.sql("update users set avatar = :avatar, avatar_type = :type where id = :id")
            .param("avatar", bytes).param("type", type).param("id", id(jwt)).update();
        return get(jwt);
    }

    @GetMapping("/avatar")
    ResponseEntity<byte[]> avatar(@AuthenticationPrincipal Jwt jwt) {
        return db.sql("select avatar, avatar_type from users where id = :id and avatar is not null")
            .param("id", id(jwt)).query().listOfRows().stream().findFirst()
            .map(r -> ResponseEntity.ok().contentType(MediaType.parseMediaType((String) r.get("avatar_type"))).body((byte[]) r.get("avatar")))
            .orElseGet(() -> ResponseEntity.notFound().build());
    }

    private static UUID id(Jwt jwt) { return UUID.fromString(jwt.getSubject()); }
}
