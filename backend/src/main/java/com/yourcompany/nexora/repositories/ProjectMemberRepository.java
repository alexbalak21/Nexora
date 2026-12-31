package com.yourcompany.nexora.repositories;

import com.yourcompany.nexora.models.ProjectMember;
import java.util.*;
import org.springframework.data.jpa.repository.*;

public interface ProjectMemberRepository extends JpaRepository<ProjectMember, UUID> {
}
