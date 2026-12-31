package com.yourcompany.nexora.services;

import com.yourcompany.nexora.models.*;
import com.yourcompany.nexora.repositories.*;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class WorkspaceService {
    private final WorkspaceRepository workspaces;
    private final WorkspaceMemberRepository members;
    private final ProjectRepository projects;
    private final ProjectMemberRepository projectMembers;

    public WorkspaceService(WorkspaceRepository workspaces, WorkspaceMemberRepository members,
                            ProjectRepository projects, ProjectMemberRepository projectMembers) {
        this.workspaces = workspaces; this.members = members;
        this.projects = projects; this.projectMembers = projectMembers;
    }

    public List<Workspace> list(UUID userId) {
        return workspaces.findVisible(userId);
    }

    public Workspace create(UUID userId, String name) {
        var w = new Workspace();
        w.name = name.trim();
        w.slug = w.id.toString();
        w.createdById = userId;
        workspaces.save(w);
        var m = new WorkspaceMember();
        m.workspaceId = w.id;
        m.userId = userId;
        m.role = "OWNER";
        members.save(m);
        return w;
    }

    public List<Project> projects(UUID userId, UUID workspaceId) {
        var role = membership(userId, workspaceId).role;
        return projects.findVisible(workspaceId, userId, role.equals("OWNER") || role.equals("ADMIN"), role.equals("GUEST"));
    }

    public Project createProject(UUID userId, UUID workspaceId, String name, String key, String visibility) {
        if (membership(userId, workspaceId).role.equals("GUEST"))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Guests cannot create projects.");
        var p = new Project();
        p.workspaceId = workspaceId;
        p.name = name.trim();
        p.key = key;
        p.visibility = visibility;
        p.createdById = userId;
        projects.save(p);
        var m = new ProjectMember();
        m.projectId = p.id;
        m.userId = userId;
        m.role = "PROJECT_ADMIN";
        projectMembers.save(m);
        return p;
    }

    // 404 rather than 403, so outsiders cannot tell that a workspace exists
    private WorkspaceMember membership(UUID userId, UUID workspaceId) {
        return members.findByWorkspaceIdAndUserId(workspaceId, userId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Workspace not found."));
    }
}
