package com.example.employeeapi.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Simple liveness endpoint exposed at {@code GET /api/health}.
 *
 * <p>Returns a small JSON payload {@code {"status":"ok"}} with HTTP 200
 * whenever the application can serve requests. This intentionally avoids
 * pulling in Spring Boot Actuator for a basic readiness/liveness check.</p>
 */
@RestController
public class HealthController {

    /**
     * Liveness probe handler.
     *
     * @return a map containing the single entry {@code status -> "ok"}
     */
    @GetMapping("/api/health")
    public Map<String, String> health() {
        return Map.of("status", "ok");
    }
}
