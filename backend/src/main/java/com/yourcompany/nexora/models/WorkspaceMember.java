package com.yourcompany.nexora.models;

import jakarta.persistence.*;
import java.util.UUID;

@Entity @Table(name = "workspace_members")
public class WorkspaceMember {
    @Id public UUID id = UUID.randomUUID();
    @Column(name = "workspace_id") public UUID workspaceId;
    @Column(name = "user_id") public UUID userId;
    public String role;
}
