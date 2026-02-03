package com.backendapi.stocktradeapp.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Health check controller
 * Provides public health status endpoint
 */
@RestController
@RequestMapping("/api/v1")
@Slf4j
public class HealthController {

    /**
     * Health check endpoint - no authentication required
     * Endpoint: GET /api/v1/health
     *
     * @return ResponseEntity with health status
     */
    @GetMapping("/health")
    public ResponseEntity<?> health() {
        log.info("Health check requested");

        Map<String, Object> response = new HashMap<>();
        response.put("status", "UP");
        response.put("timestamp", LocalDateTime.now());
        response.put("service", "Stock Trade API");
        response.put("version", "1.0.0");

        return ResponseEntity.ok(response);
    }
}
