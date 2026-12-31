package com.yourcompany.nexora.controllers;

import com.yourcompany.nexora.services.AttachmentService;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.*;
import org.springframework.core.io.*;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api")
public class AttachmentController {
    private final AttachmentService service;

    public AttachmentController(AttachmentService service) { this.service = service; }

    @GetMapping("/tickets/{id}/attachments")
    Map<String, Object> list(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        return Map.of("data", service.list(user(jwt), id));
    }

    @PostMapping("/tickets/{id}/attachments")
    @ResponseStatus(HttpStatus.CREATED)
    Map<String, Object> upload(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id,
                               @RequestParam MultipartFile file) throws IOException {
        return Map.of("data", service.upload(user(jwt), id, file));
    }

    @GetMapping("/attachments/{id}/download")
    ResponseEntity<Resource> download(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        var d = service.download(user(jwt), id);
        var disposition = ContentDisposition.attachment().filename(d.meta().filename, StandardCharsets.UTF_8).build();
        return ResponseEntity.ok()
            .contentType(MediaType.parseMediaType(d.meta().contentType))
            .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
            .body(new FileSystemResource(d.path()));
    }

    private static UUID user(Jwt jwt) { return UUID.fromString(jwt.getSubject()); }
}
