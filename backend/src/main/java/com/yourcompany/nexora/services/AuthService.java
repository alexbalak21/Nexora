package com.yourcompany.nexora.services;

import com.yourcompany.nexora.models.*;
import com.yourcompany.nexora.repositories.*;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.time.*;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional(noRollbackFor = ResponseStatusException.class) // reuse detection must commit
public class AuthService {
    public record Profile(UUID id, String email, String display_name) {}
    public record Session(String access_token, Profile user, String refreshToken) {}

    private final UserRepository users;
    private final RefreshTokenRepository tokens;
    private final PasswordEncoder passwords;
    private final JwtEncoder jwt;
    private final SecureRandom random = new SecureRandom();

    public AuthService(UserRepository users, RefreshTokenRepository tokens, PasswordEncoder passwords, JwtEncoder jwt) {
        this.users = users; this.tokens = tokens; this.passwords = passwords; this.jwt = jwt;
    }

    public Session register(String email, String password, String name) {
        if (password.getBytes(StandardCharsets.UTF_8).length > 72)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password is too long.");
        if (users.findByEmail(normalize(email)).isPresent())
            throw new ResponseStatusException(HttpStatus.CONFLICT, "That email is already registered.");
        var user = new User();
        user.email = normalize(email);
        user.passwordHash = passwords.encode(password);
        user.displayName = name.trim();
        return issue(users.save(user), UUID.randomUUID());
    }

    public Session login(String email, String password) {
        var user = users.findByEmail(normalize(email))
            .filter(u -> u.active && password.getBytes(StandardCharsets.UTF_8).length <= 72 && passwords.matches(password, u.passwordHash))
            .orElseThrow(() -> unauthorized("Invalid email or password."));
        return issue(user, UUID.randomUUID());
    }

    public Session refresh(String raw) {
        var token = tokens.findByTokenHash(hash(raw)).orElseThrow(() -> unauthorized("Please sign in again."));
        if (token.revokedAt != null) {
            tokens.revokeFamily(token.familyId, Instant.now());
            throw unauthorized("Please sign in again.");
        }
        var user = users.findById(token.userId).filter(u -> u.active && token.expiresAt.isAfter(Instant.now()))
            .orElseThrow(() -> unauthorized("Please sign in again."));
        token.revokedAt = Instant.now();
        return issue(user, token.familyId);
    }

    public void logout(String raw) {
        tokens.findByTokenHash(hash(raw)).ifPresent(t -> tokens.revokeFamily(t.familyId, Instant.now()));
    }

    public Profile me(UUID id) {
        return users.findById(id).filter(u -> u.active).map(this::profile)
            .orElseThrow(() -> unauthorized("Please sign in again."));
    }

    private Session issue(User user, UUID family) {
        var bytes = new byte[32];
        random.nextBytes(bytes);
        var raw = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        var token = new RefreshToken();
        token.userId = user.id;
        token.familyId = family;
        token.tokenHash = hash(raw);
        token.expiresAt = Instant.now().plus(Duration.ofDays(30));
        tokens.save(token);
        var claims = JwtClaimsSet.builder().subject(user.id.toString())
            .issuedAt(Instant.now()).expiresAt(Instant.now().plusSeconds(900)).build();
        var access = jwt.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();
        return new Session(access, profile(user), raw);
    }

    private Profile profile(User u) { return new Profile(u.id, u.email, u.displayName); }
    private static String normalize(String email) { return email.trim().toLowerCase(Locale.ROOT); }
    private static ResponseStatusException unauthorized(String m) { return new ResponseStatusException(HttpStatus.UNAUTHORIZED, m); }

    private static String hash(String raw) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(raw.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
