package com.yourcompany.nexora.repositories;

import com.yourcompany.nexora.models.Ticket;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TicketRepository extends JpaRepository<Ticket, UUID> {
    List<Ticket> findByProjectIdOrderByNumber(UUID projectId);
}
