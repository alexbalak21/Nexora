package com.yourcompany.nexora.models;

import jakarta.persistence.*;
import java.util.UUID;

@Entity @Table(name = "projects")
public class Project {
    @Id public UUID id = UUID.randomUUID();
    @Column(name = "workspace_id") public UUID workspaceId;
    public String name;
    public String key;
    public String visibility;
    @Column(name = "next_ticket_number") public int nextTicketNumber = 1;
    @Column(name = "created_by_id") public UUID createdById;
}
