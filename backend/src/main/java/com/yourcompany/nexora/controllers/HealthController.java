package com.yourcompany.nexora.controllers;

import java.util.Map;
import javax.sql.DataSource;
import java.sql.SQLException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/health")
public class HealthController {
    private final DataSource dataSource;

    public HealthController(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @GetMapping("/live")
    Map<String, String> live() {
        return Map.of("status", "UP");
    }

    @GetMapping("/ready")
    ResponseEntity<Map<String, String>> ready() {
        try (var c = dataSource.getConnection()) {
            if (c.isValid(2)) return ResponseEntity.ok(Map.of("status", "UP"));
        } catch (SQLException ignored) {
            // details are deliberately not exposed
        }
        return ResponseEntity.status(503).body(Map.of("status", "DOWN"));
    }
}
