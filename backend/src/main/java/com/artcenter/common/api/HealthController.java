package com.artcenter.common.api;

import com.artcenter.discovery.infrastructure.PythonDiscoveryClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Map;

/**
 * Public readiness endpoint verifying backend and optional Python discovery connectivity.
 */
@RestController
@RequestMapping("/api/v1/health")
public class HealthController {

    private final PythonDiscoveryClient discoveryClient;

    public HealthController(PythonDiscoveryClient discoveryClient) {
        this.discoveryClient = discoveryClient;
    }

    @GetMapping
    public Map<String, Object> health() {
        boolean discoveryUp = discoveryClient.isHealthy();
        return Map.of(
                "status", "UP",
                "service", "artcenter-backend",
                "timestamp", Instant.now().toString(),
                "discoveryStatus", discoveryUp ? "UP" : "DEGRADED_FALLBACK"
        );
    }
}
