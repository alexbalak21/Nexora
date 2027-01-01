package com.yourcompany.nexora.controllers;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/projects/{projectId}/members")
@Transactional
public class ProjectMemberController {
    record NewMember(@NotBlank @Email String email,
                     @NotNull @Pattern(regexp = "PROJECT_ADMIN|PROJECT_MANAGER|DEVELOPER|VIEWER") String role) {}

    private final JdbcClient db;

    public ProjectMemberController(JdbcClient db) { this.db = db; }

    @GetMapping
    Map<String, Object> list(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID projectId) {
        requireManager(jwt, projectId);
        return Map.of("data", db.sql("""
            select u.id as user_id, u.display_name, u.email, m.role from project_members m
            join users u on u.id = m.user_id where m.project_id = :project order by u.display_name, u.id""")
            .param("project", projectId).query().listOfRows());
    }

    // Adds a workspace member, or changes the role of an existing project member
    @PostMapping
    Map<String, Object> save(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID projectId, @Valid @RequestBody NewMember r) {
        requireManager(jwt, projectId);
        var user = db.sql("""
            select u.id from users u
            join workspace_members wm on wm.user_id = u.id
            join projects p on p.workspace_id = wm.workspace_id
            where p.id = :project and u.email = :email and u.is_active""")
            .param("project", projectId).param("email", r.email().trim().toLowerCase(Locale.ROOT))
            .query(UUID.class).optional()
            .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "No workspace member has that email."));
        if (!r.role().equals("PROJECT_ADMIN")) keepAnAdmin(projectId, user);
        db.sql("""
            insert into project_members (id, project_id, user_id, role) values (:id, :project, :user, :role)
            on conflict (project_id, user_id) do update set role = excluded.role""")
            .param("id", UUID.randomUUID()).param("project", projectId).param("user", user).param("role", r.role()).update();
        return Map.of("data", true);
    }

    @DeleteMapping("/{userId}")
    Map<String, Object> remove(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID projectId, @PathVariable UUID userId) {
        requireManager(jwt, projectId);
        keepAnAdmin(projectId, userId);
        db.sql("delete from project_members where project_id = :project and user_id = :user")
            .param("project", projectId).param("user", userId).update();
        return Map.of("data", true);
    }

    // Workspace owners and admins, or this project's admins
    private void requireManager(Jwt jwt, UUID projectId) {
        var roles = db.sql("""
            select wm.role as workspace_role, pm.role as project_role from projects p
            join workspace_members wm on wm.workspace_id = p.workspace_id and wm.user_id = :user
            left join project_members pm on pm.project_id = p.id and pm.user_id = wm.user_id
            where p.id = :project""")
            .param("user", UUID.fromString(jwt.getSubject())).param("project", projectId)
            .query().listOfRows().stream().findFirst()
            .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "Not found."));
        var workspaceRole = roles.get("workspace_role");
        if (!"OWNER".equals(workspaceRole) && !"ADMIN".equals(workspaceRole) && !"PROJECT_ADMIN".equals(roles.get("project_role")))
            throw error(HttpStatus.FORBIDDEN, "Only project admins can manage members.");
    }

    private void keepAnAdmin(UUID projectId, UUID userId) {
        // Locking the project stops two admins from removing each other at once
        db.sql("select id from projects where id = :project for update").param("project", projectId).query(UUID.class).single();
        var admins = db.sql("select user_id from project_members where project_id = :project and role = 'PROJECT_ADMIN'")
            .param("project", projectId).query(UUID.class).list();
        if (admins.size() == 1 && admins.contains(userId))
            throw error(HttpStatus.CONFLICT, "A project needs at least one admin.");
    }

    private static ResponseStatusException error(HttpStatus status, String message) {
        return new ResponseStatusException(status, message);
    }
}
