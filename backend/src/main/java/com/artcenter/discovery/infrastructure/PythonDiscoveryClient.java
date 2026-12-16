package com.artcenter.discovery.infrastructure;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/**
 * Non-blocking HTTP adapter for the separate Python discovery component (ART-106).
 * Core marketplace features remain operational when the Python service is unreachable.
 */
@Component
public class PythonDiscoveryClient {

    private static final Logger log = LoggerFactory.getLogger(PythonDiscoveryClient.class);
    private final RestClient discoveryRestClient;

    public PythonDiscoveryClient(RestClient discoveryRestClient) {
        this.discoveryRestClient = discoveryRestClient;
    }

    public boolean isHealthy() {
        try {
            discoveryRestClient.get()
                    .uri("/health")
                    .retrieve()
                    .toBodilessEntity();
            return true;
        } catch (Exception ex) {
            log.debug("Discovery service unavailable; falling back to PostgreSQL discovery: {}", ex.getMessage());
            return false;
        }
    }
}
