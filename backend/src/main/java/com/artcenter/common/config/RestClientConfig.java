package com.artcenter.common.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

/**
 * Configures HTTP clients for internal service integration (e.g., Python Discovery).
 */
@Configuration
public class RestClientConfig {

    @Bean
    public RestClient discoveryRestClient(
            @Value("${artcenter.discovery.base-url}") String baseUrl,
            @Value("${artcenter.discovery.internal-token}") String internalToken,
            @Value("${artcenter.discovery.timeout-ms:2500}") int timeoutMs
    ) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(timeoutMs);
        factory.setReadTimeout(timeoutMs);

        return RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(factory)
                .defaultHeader("X-Internal-Token", internalToken)
                .build();
    }
}
