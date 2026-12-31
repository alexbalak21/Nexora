package com.yourcompany.nexora.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity @Table(name = "invitations")
public class Invitation {
    @Id public UUID id = UUID.randomUUID();
    @Column(name = "workspace_id") public UUID workspaceId;
    public String email;
    public String role;
    @JsonIgnore @Column(name = "token_hash") public String tokenHash;
    @Column(name = "invited_by_id") public UUID invitedById;
    @Column(name = "expires_at") public Instant expiresAt;
    @Column(name = "accepted_at") public Instant acceptedAt;
    @Column(name = "revoked_at") public Instant revokedAt;
}
