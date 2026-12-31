package com.yourcompany.nexora.repositories;

import com.yourcompany.nexora.models.Comment;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CommentRepository extends JpaRepository<Comment, UUID> {
    List<Comment> findByTicketIdOrderByCreatedAtAscIdAsc(UUID ticketId);
}
