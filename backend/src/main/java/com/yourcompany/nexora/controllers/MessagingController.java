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
@RequestMapping("/api")
@Transactional
public class MessagingController {
    record NewConversation(@NotNull UUID workspace_id, @NotBlank @Email String email) {}
    record NewMessage(@NotBlank @Size(max = 5000) String body) {}

    // A conversation is visible only to its members who are still in the workspace
    private static final String MINE = """
        from conversations c
        join conversation_members me on me.conversation_id = c.id and me.user_id = :user
        join workspace_members wm on wm.workspace_id = c.workspace_id and wm.user_id = me.user_id
        """;

    private final JdbcClient db;

    public MessagingController(JdbcClient db) { this.db = db; }

    @GetMapping("/conversations")
    Map<String, Object> conversations(@AuthenticationPrincipal Jwt jwt) {
        return data(db.sql("select c.id, u.display_name as name " + MINE + """
            join conversation_members om on om.conversation_id = c.id and om.user_id <> :user
            join users u on u.id = om.user_id order by u.display_name, c.id""")
            .param("user", user(jwt)).query().listOfRows());
    }

    @PostMapping("/conversations")
    @ResponseStatus(HttpStatus.CREATED)
    Map<String, Object> start(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody NewConversation r) {
        var me = user(jwt);
        var other = db.sql("""
            select u.id from users u
            join workspace_members a on a.user_id = u.id and a.workspace_id = :ws
            join workspace_members b on b.workspace_id = a.workspace_id and b.user_id = :user
            where u.email = :email and u.is_active and u.id <> :user""")
            .param("ws", r.workspace_id()).param("user", me).param("email", r.email().trim().toLowerCase(Locale.ROOT))
            .query(UUID.class).optional().orElseThrow(MessagingController::notFound);
        var pair = me.toString().compareTo(other.toString()) < 0 ? me + ":" + other : other + ":" + me;
        var key = r.workspace_id() + ":" + pair;
        db.sql("insert into conversations values (:id, :ws, 'DIRECT', :key) on conflict (direct_key) do nothing")
            .param("id", UUID.randomUUID()).param("ws", r.workspace_id()).param("key", key).update();
        var id = db.sql("select id from conversations where direct_key = :key").param("key", key).query(UUID.class).single();
        for (var member : List.of(me, other)) {
            db.sql("insert into conversation_members (conversation_id, user_id) values (:id, :user) on conflict do nothing")
                .param("id", id).param("user", member).update();
        }
        return data(Map.of("id", id));
    }

    @GetMapping("/conversations/{id}/messages")
    Map<String, Object> messages(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        authorize(user(jwt), id);
        return data(db.sql("""
            select * from (
              select m.id, u.display_name as author, m.body, m.created_at from messages m
              join users u on u.id = m.sender_id where m.conversation_id = :id
              order by m.created_at desc, m.id desc limit 50) latest
            order by created_at, id""").param("id", id).query().listOfRows());
    }

    @PostMapping("/conversations/{id}/messages")
    @ResponseStatus(HttpStatus.CREATED)
    Map<String, Object> send(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id, @Valid @RequestBody NewMessage r) {
        var me = user(jwt);
        authorize(me, id);
        db.sql("insert into messages (id, conversation_id, sender_id, body) values (:mid, :id, :user, :body)")
            .param("mid", UUID.randomUUID()).param("id", id).param("user", me).param("body", r.body().trim()).update();
        db.sql("""
            insert into notifications (id, user_id, text)
            select gen_random_uuid(), cm.user_id, 'New message from ' || u.display_name
            from conversation_members cm
            join users u on u.id = :user
            join conversations c on c.id = cm.conversation_id
            join workspace_members wm on wm.workspace_id = c.workspace_id and wm.user_id = cm.user_id
            where cm.conversation_id = :id and cm.user_id <> :user""")
            .param("user", me).param("id", id).update();
        return data(true);
    }

    @PostMapping("/conversations/{id}/read")
    Map<String, Object> read(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        authorize(user(jwt), id);
        db.sql("update conversation_members set last_read_at = now() where conversation_id = :id and user_id = :user")
            .param("id", id).param("user", user(jwt)).update();
        return data(true);
    }

    @GetMapping("/notifications")
    Map<String, Object> notifications(@AuthenticationPrincipal Jwt jwt) {
        return data(db.sql("select id, text, read_at from notifications where user_id = :user order by created_at desc, id limit 20")
            .param("user", user(jwt)).query().listOfRows());
    }

    @GetMapping("/notifications/unread-count")
    Map<String, Object> unread(@AuthenticationPrincipal Jwt jwt) {
        return data(db.sql("select count(*) from notifications where user_id = :user and read_at is null")
            .param("user", user(jwt)).query(Long.class).single());
    }

    @PostMapping("/notifications/read-all")
    Map<String, Object> readAll(@AuthenticationPrincipal Jwt jwt) {
        db.sql("update notifications set read_at = now() where user_id = :user and read_at is null")
            .param("user", user(jwt)).update();
        return data(true);
    }

    private void authorize(UUID user, UUID id) {
        db.sql("select c.id " + MINE + " where c.id = :id").param("user", user).param("id", id)
            .query(UUID.class).optional().orElseThrow(MessagingController::notFound);
    }

    private static Map<String, Object> data(Object value) { return Map.of("data", value); }
    private static UUID user(Jwt jwt) { return UUID.fromString(jwt.getSubject()); }
    private static ResponseStatusException notFound() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Not found.");
    }
}
