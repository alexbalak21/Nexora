package com.yourcompany.nexora.services;

import com.yourcompany.nexora.models.*;
import com.yourcompany.nexora.repositories.*;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.time.*;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class InvitationService {
    public record Created(Invitation invitation, String token) {}

    private final InvitationRepository invitations;
    private final WorkspaceMemberRepository members;
    private final UserRepository users;

    public InvitationService(InvitationRepository invitations, WorkspaceMemberRepository members, UserRepository users) {
        this.invitations = invitations; this.members = members; this.users = users;
    }

    public Created create(UUID userId, UUID workspaceId, String email, String role) {
        var inviter = manager(userId, workspaceId);
        if (role.equals("ADMIN") && !inviter.equals("OWNER"))
            throw error(HttpStatus.FORBIDDEN, "Only the owner can invite administrators.");
        var bytes = new byte[32];
        new SecureRandom().nextBytes(bytes);
        var token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        var i = new Invitation();
        i.workspaceId = workspaceId;
        i.email = email.trim().toLowerCase(Locale.ROOT);
        i.role = role;
        i.tokenHash = hash(token);
        i.invitedById = userId;
        i.expiresAt = Instant.now().plus(Duration.ofDays(7));
        return new Created(invitations.save(i), token);
    }

    public List<Invitation> list(UUID userId, UUID workspaceId) {
        manager(userId, workspaceId);
        return invitations.findByWorkspaceIdOrderByExpiresAtDescIdAsc(workspaceId);
    }

    public void revoke(UUID userId, UUID workspaceId, UUID id) {
        manager(userId, workspaceId);
        var i = invitations.findById(id).filter(x -> x.workspaceId.equals(workspaceId))
            .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "Not found."));
        i.revokedAt = Instant.now();
    }

    public void accept(UUID userId, String token) {
        var user = users.findById(userId).filter(u -> u.active).orElseThrow(() -> error(HttpStatus.UNAUTHORIZED, "Please sign in again."));
        // One message for every failure, so tokens cannot be probed
        var i = invitations.findByTokenHash(hash(token))
            .filter(x -> x.acceptedAt == null && x.revokedAt == null && x.expiresAt.isAfter(Instant.now()) && x.email.equals(user.email))
            .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "This invitation is not valid for your account."));
        if (members.findByWorkspaceIdAndUserId(i.workspaceId, userId).isEmpty()) {
            var m = new WorkspaceMember();
            m.workspaceId = i.workspaceId;
            m.userId = userId;
            m.role = i.role;
            members.save(m);
        }
        i.acceptedAt = Instant.now();
    }

    private String manager(UUID userId, UUID workspaceId) {
        var role = members.findByWorkspaceIdAndUserId(workspaceId, userId)
            .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "Workspace not found.")).role;
        if (!role.equals("OWNER") && !role.equals("ADMIN"))
            throw error(HttpStatus.FORBIDDEN, "Only owners and administrators can manage invitations.");
        return role;
    }

    private static ResponseStatusException error(HttpStatus status, String message) {
        return new ResponseStatusException(status, message);
    }

    private static String hash(String token) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
