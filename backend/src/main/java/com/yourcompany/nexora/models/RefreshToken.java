package com.yourcompany.nexora.models;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity @Table(name = "refresh_tokens")
public class RefreshToken {
    @Id public UUID id = UUID.randomUUID();
    @Column(name = "user_id") public UUID userId;
    @Column(name = "family_id") public UUID familyId;
    @Column(name = "token_hash") public String tokenHash;
    @Column(name = "expires_at") public Instant expiresAt;
    @Column(name = "revoked_at") public Instant revokedAt;
}
