package com.fincore.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/health")
public class HealthCheckController {

    @Value("${spring.application.name}")
    private String appName;

    @GetMapping
    public Map<String, Object> checkStatus() {
        return Map.of(
                "service", appName,
                "status", "UP",
                "database", "PostgreSQL 16 (port 5434)",
                "timestamp", LocalDateTime.now()
        );
    }
}