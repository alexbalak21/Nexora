package com.yourcompany.nexora.models;

import jakarta.persistence.*;
import java.util.UUID;

@Entity @Table(name = "workspaces")
public class Workspace {
    @Id public UUID id = UUID.randomUUID();
    public String name;
    public String slug;
    @Column(name = "created_by_id") public UUID createdById;
}
