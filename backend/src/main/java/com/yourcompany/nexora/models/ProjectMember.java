package com.yourcompany.nexora.models;

import jakarta.persistence.*;
import java.util.UUID;

@Entity @Table(name = "project_members")
public class ProjectMember {
    @Id public UUID id = UUID.randomUUID();
    @Column(name = "project_id") public UUID projectId;
    @Column(name = "user_id") public UUID userId;
    public String role;
}
