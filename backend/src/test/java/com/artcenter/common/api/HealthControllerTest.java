package com.artcenter.common.api;

import com.artcenter.common.config.SecurityConfig;
import com.artcenter.discovery.infrastructure.PythonDiscoveryClient;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(HealthController.class)
@Import(SecurityConfig.class)
class HealthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PythonDiscoveryClient discoveryClient;

    @Test
    void healthEndpointIsPublicAndReportsDegradedFallbackWhenDiscoveryDown() throws Exception {
        when(discoveryClient.isHealthy()).thenReturn(false);

        mockMvc.perform(get("/api/v1/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.service").value("artcenter-backend"))
                .andExpect(jsonPath("$.discoveryStatus").value("DEGRADED_FALLBACK"));
    }
}
