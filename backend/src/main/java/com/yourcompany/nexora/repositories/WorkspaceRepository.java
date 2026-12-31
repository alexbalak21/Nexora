package com.yourcompany.nexora.repositories;

import com.yourcompany.nexora.models.Workspace;
import java.util.*;
import org.springframework.data.jpa.repository.*;

public interface WorkspaceRepository extends JpaRepository<Workspace, UUID> {
    @Query("select w from Workspace w where exists (select 1 from WorkspaceMember m where m.workspaceId = w.id and m.userId = :userId) order by w.name, w.id")
    List<Workspace> findVisible(UUID userId);
}
