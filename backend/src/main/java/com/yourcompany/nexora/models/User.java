package com.yourcompany.nexora.models;

import jakarta.persistence.*;
import java.util.UUID;

@Entity @Table(name = "users")
public class User {
    @Id public UUID id = UUID.randomUUID();
    public String email;
    @Column(name = "password_hash") public String passwordHash;
    @Column(name = "display_name") public String displayName;
    @Column(name = "is_active") public boolean active = true;
}
