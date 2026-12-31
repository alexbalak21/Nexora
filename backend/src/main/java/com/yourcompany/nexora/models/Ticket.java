package com.yourcompany.nexora.models;

import jakarta.persistence.*;
import java.util.UUID;

@Entity @Table(name = "tickets")
public class Ticket {
    @Id public UUID id = UUID.randomUUID();
    @Column(name = "project_id") public UUID projectId;
    public int number;
    public String title;
    public String priority;
    public String status = "BACKLOG";
    @Version public Long version;
}
