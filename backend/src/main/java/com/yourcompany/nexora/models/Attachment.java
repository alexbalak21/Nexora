package com.yourcompany.nexora.models;

import jakarta.persistence.*;
import java.util.UUID;

@Entity @Table(name = "attachments")
public class Attachment {
    @Id public UUID id = UUID.randomUUID();
    @Column(name = "ticket_id") public UUID ticketId;
    @Column(name = "uploaded_by_id") public UUID uploadedById;
    public String filename;
    @Column(name = "content_type") public String contentType;
    @Column(name = "size_bytes") public long sizeBytes;
}
