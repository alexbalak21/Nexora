package com.yourcompany.nexora.repositories;

import com.yourcompany.nexora.models.Attachment;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AttachmentRepository extends JpaRepository<Attachment, UUID> {
    List<Attachment> findByTicketIdOrderByFilenameAscIdAsc(UUID ticketId);
}
