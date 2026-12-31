package com.yourcompany.nexora.services;

import com.yourcompany.nexora.models.Attachment;
import com.yourcompany.nexora.repositories.AttachmentRepository;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class AttachmentService {
    public record Download(Attachment meta, Path path) {}

    private final AttachmentRepository attachments;
    private final TicketService tickets;
    private final Path root;

    public AttachmentService(AttachmentRepository attachments, TicketService tickets, @Value("${app.upload-dir}") Path root) {
        this.attachments = attachments; this.tickets = tickets; this.root = root;
    }

    public List<Attachment> list(UUID userId, UUID ticketId) {
        tickets.requireAccess(userId, ticketId, false);
        return attachments.findByTicketIdOrderByFilenameAscIdAsc(ticketId);
    }

    public Attachment upload(UUID userId, UUID ticketId, MultipartFile file) throws IOException {
        tickets.requireAccess(userId, ticketId, true);
        var a = new Attachment();
        a.ticketId = ticketId;
        a.uploadedById = userId;
        a.filename = safeName(file.getOriginalFilename());
        a.contentType = detect(file);
        a.sizeBytes = file.getSize();
        attachments.saveAndFlush(a);
        Files.createDirectories(root);
        try (var in = file.getInputStream()) {
            Files.copy(in, root.resolve(a.id.toString())); // the client never chooses the path
        }
        return a;
    }

    public Download download(UUID userId, UUID id) {
        var a = attachments.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Not found."));
        tickets.requireAccess(userId, a.ticketId, false);
        return new Download(a, root.resolve(a.id.toString()));
    }

    private static String safeName(String name) {
        var clean = name == null ? "" : name.replaceAll("[\\p{Cntrl}/\\\\]", "_").trim();
        if (clean.isEmpty()) return "file";
        return clean.length() > 200 ? clean.substring(clean.length() - 200) : clean;
    }

    // Decided from the file's first bytes, not from what the client claims
    private static String detect(MultipartFile file) throws IOException {
        byte[] head;
        try (InputStream in = file.getInputStream()) {
            head = in.readNBytes(8);
        }
        var hex = HexFormat.of().formatHex(head);
        if (hex.equals("89504e470d0a1a0a")) return "image/png";
        if (hex.startsWith("ffd8ff")) return "image/jpeg";
        if (hex.startsWith("255044462d")) return "application/pdf";
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only PNG, JPEG and PDF files are allowed.");
    }
}
