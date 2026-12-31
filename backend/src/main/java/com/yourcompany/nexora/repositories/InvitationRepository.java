package com.yourcompany.nexora.repositories;

import com.yourcompany.nexora.models.Invitation;
import jakarta.persistence.LockModeType;
import java.util.*;
import org.springframework.data.jpa.repository.*;

public interface InvitationRepository extends JpaRepository<Invitation, UUID> {
    List<Invitation> findByWorkspaceIdOrderByExpiresAtDescIdAsc(UUID workspaceId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Invitation> findByTokenHash(String tokenHash);
}
