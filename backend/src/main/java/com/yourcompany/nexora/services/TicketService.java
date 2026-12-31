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
public class TicketService {
    private final TicketRepository tickets;
    private final CommentRepository comments;
    private final ProjectRepository projects;
    private final ProjectMemberRepository projectMembers;
    private final WorkspaceMemberRepository members;
    private final UserRepository users;

    public record CommentView(UUID id, String author, String body) {}

    public TicketService(TicketRepository tickets, CommentRepository comments, ProjectRepository projects,
                         ProjectMemberRepository projectMembers, WorkspaceMemberRepository members, UserRepository users) {
        this.tickets = tickets; this.comments = comments; this.projects = projects;
        this.projectMembers = projectMembers; this.members = members; this.users = users;
    }

    public List<Ticket> list(UUID userId, UUID projectId) {
        authorize(userId, projectId, false);
        return tickets.findByProjectIdOrderByNumber(projectId);
    }

    public Ticket create(UUID userId, UUID projectId, String title, String priority) {
        authorize(userId, projectId, true);
        var project = projects.lock(projectId).orElseThrow(TicketService::notFound);
        var t = new Ticket();
        t.projectId = projectId;
        t.number = project.nextTicketNumber++;
        t.title = title.trim();
        t.priority = priority;
        return tickets.save(t);
    }

    public Ticket move(UUID userId, UUID ticketId, String status, long version) {
        var t = ticket(userId, ticketId, true);
        if (t.version != version)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ticket changed. Reload and try again.");
        t.status = status;
        tickets.flush(); // so the response carries the new version
        return t;
    }

    public List<CommentView> comments(UUID userId, UUID ticketId) {
        ticket(userId, ticketId, false);
        return comments.findByTicketIdOrderByCreatedAtAscIdAsc(ticketId).stream().map(this::view).toList();
    }

    public CommentView comment(UUID userId, UUID ticketId, String body) {
        ticket(userId, ticketId, true);
        var c = new Comment();
        c.ticketId = ticketId;
        c.authorId = userId;
        c.body = body.trim();
        return view(comments.save(c));
    }

    private CommentView view(Comment c) {
        return new CommentView(c.id, users.findById(c.authorId).orElseThrow().displayName, c.body);
    }

    public void requireAccess(UUID userId, UUID ticketId, boolean write) {
        ticket(userId, ticketId, write);
    }

    private Ticket ticket(UUID userId, UUID ticketId, boolean write) {
        var t = tickets.findById(ticketId).orElseThrow(TicketService::notFound);
        authorize(userId, t.projectId, write);
        return t;
    }

    private void authorize(UUID userId, UUID projectId, boolean write) {
        var p = projects.findById(projectId).orElseThrow(TicketService::notFound);
        var role = members.findByWorkspaceIdAndUserId(p.workspaceId, userId).orElseThrow(TicketService::notFound).role;
        if (role.equals("OWNER") || role.equals("ADMIN")) return;
        var member = projectMembers.findByProjectIdAndUserId(projectId, userId).orElse(null);
        boolean open = role.equals("MEMBER") && p.visibility.equals("WORKSPACE");
        if (member == null && !open) throw notFound();
        if (write && member != null && member.role.equals("VIEWER"))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You have read-only access.");
    }

    private static ResponseStatusException notFound() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Not found.");
    }
}
