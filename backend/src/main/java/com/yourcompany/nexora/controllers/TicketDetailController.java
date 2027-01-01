package com.yourcompany.nexora.controllers;

import com.yourcompany.nexora.services.TicketService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/tickets/{id}")
public class TicketDetailController {
    record Details(@NotBlank @Size(max = 200) String title, @NotNull @Size(max = 10000) String description,
                   @NotNull @Pattern(regexp = "LOW|MEDIUM|HIGH|URGENT") String priority,
                   UUID assignee_id, LocalDate due_date, @NotNull Long version) {}

    // Everyone who can currently see the ticket's project
    private static final String ASSIGNABLE = """
        select u.id, u.display_name from tickets t
        join projects p on p.id = t.project_id
        join workspace_members wm on wm.workspace_id = p.workspace_id
        join users u on u.id = wm.user_id and u.is_active
        left join project_members pm on pm.project_id = p.id and pm.user_id = u.id
        where t.id = :id and (wm.role in ('OWNER','ADMIN') or pm.user_id is not null
            or (wm.role = 'MEMBER' and p.visibility = 'WORKSPACE'))
        """;

    private final JdbcClient db;
    private final TicketService tickets;
    private final Path uploads;

    public TicketDetailController(JdbcClient db, TicketService tickets, @Value("${app.upload-dir}") Path uploads) {
        this.db = db; this.tickets = tickets; this.uploads = uploads;
    }

    @GetMapping
    Map<String, Object> get(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        tickets.requireAccess(user(jwt), id, false);
        var ticket = db.sql("""
            select title, description, priority, assignee_id, cast(due_date as text) as due_date, version
            from tickets where id = :id""").param("id", id).query().singleRow();
        var people = db.sql(ASSIGNABLE + " order by u.display_name, u.id").param("id", id).query().listOfRows();
        return Map.of("data", Map.of("ticket", ticket, "people", people));
    }

    @PutMapping("/details")
    Map<String, Object> update(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id, @Valid @RequestBody Details d) {
        tickets.requireAccess(user(jwt), id, true);
        if (d.assignee_id() != null && db.sql(ASSIGNABLE + " and u.id = :assignee")
                .param("id", id).param("assignee", d.assignee_id()).query().listOfRows().isEmpty())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "That person cannot access this project.");
        int changed = db.sql("""
            update tickets set title = :title, description = :description, priority = :priority,
              assignee_id = :assignee, due_date = :due, version = version + 1
            where id = :id and version = :version""")
            .param("title", d.title().trim()).param("description", d.description()).param("priority", d.priority())
            .param("assignee", d.assignee_id()).param("due", d.due_date()).param("id", id).param("version", d.version())
            .update();
        if (changed == 0) throw new ResponseStatusException(HttpStatus.CONFLICT, "Ticket changed. Reload and try again.");
        return Map.of("data", true);
    }

    @DeleteMapping
    Map<String, Object> delete(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) throws IOException {
        tickets.requireAccess(user(jwt), id, true);
        var files = db.sql("select id from attachments where ticket_id = :id").param("id", id).query(UUID.class).list();
        db.sql("delete from tickets where id = :id").param("id", id).update();
        for (var file : files) Files.deleteIfExists(uploads.resolve(file.toString()));
        return Map.of("data", true);
    }

    private static UUID user(Jwt jwt) { return UUID.fromString(jwt.getSubject()); }
}
