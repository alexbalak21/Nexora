package com.yourcompany.nexora.repositories;

import com.yourcompany.nexora.models.WorkspaceMember;
import java.util.*;
import org.springframework.data.jpa.repository.*;

public interface WorkspaceMemberRepository extends JpaRepository<WorkspaceMember, UUID> {
    Optional<WorkspaceMember> findByWorkspaceIdAndUserId(UUID workspaceId, UUID userId);
}
