package com.yourcompany.nexora.repositories;

import com.yourcompany.nexora.models.Project;
import java.util.*;
import org.springframework.data.jpa.repository.*;

public interface ProjectRepository extends JpaRepository<Project, UUID> {
    @Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Project p where p.id = :id")
    Optional<Project> lock(UUID id);

    @Query("""
        select p from Project p where p.workspaceId = :workspaceId and (
          :admin = true or (:guest = false and p.visibility = 'WORKSPACE')
          or exists (select 1 from ProjectMember m where m.projectId = p.id and m.userId = :userId))
        order by p.name, p.id""")
    List<Project> findVisible(UUID workspaceId, UUID userId, boolean admin, boolean guest);
}
