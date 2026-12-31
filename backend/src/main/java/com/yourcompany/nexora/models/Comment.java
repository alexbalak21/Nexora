package com.yourcompany.nexora.models;

import jakarta.persistence.*;
import java.util.UUID;
import java.time.Instant;

@Entity @Table(name = "comments")
public class Comment {
    @Id public UUID id = UUID.randomUUID();
    @Column(name = "ticket_id") public UUID ticketId;
    @Column(name = "author_id") public UUID authorId;
    public String body;
    @Column(name = "created_at") public Instant createdAt = Instant.now();
}
