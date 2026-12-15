package com.mstiniofoodplant.mstone.config;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class CorsConfigTest {

    private static final String DEFAULT_ORIGINS =
            "http://localhost:3000,http://localhost:4200,http://localhost:5173";

    private final CorsConfig corsConfig = new CorsConfig();

    @Test
    void allowsConfiguredDevIpAcrossPortsAndMobileWebViews() {
        CorsConfigurationSource source = corsConfig.corsConfigurationSource(DEFAULT_ORIGINS, "198.51.100.10");
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/auth/login");
        CorsConfiguration config = source.getCorsConfiguration(request);

        assertNotNull(config);
        assertEquals("http://localhost:4200", config.checkOrigin("http://localhost:4200"));
        assertEquals("http://198.51.100.10", config.checkOrigin("http://198.51.100.10"));
        assertEquals("http://198.51.100.10:8080", config.checkOrigin("http://198.51.100.10:8080"));
        assertEquals("http://198.51.100.10:4200", config.checkOrigin("http://198.51.100.10:4200"));
        assertEquals("https://198.51.100.10:5173", config.checkOrigin("https://198.51.100.10:5173"));
        assertEquals("capacitor://localhost", config.checkOrigin("capacitor://localhost"));
        assertEquals("ionic://localhost", config.checkOrigin("ionic://localhost"));
        assertNull(config.checkOrigin("http://untrusted.example.com"));
    }

    @Test
    void omitsDevIpAndMobileOriginsWhenDevIpIsBlank() {
        CorsConfigurationSource source = corsConfig.corsConfigurationSource(DEFAULT_ORIGINS, "");
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/auth/login");
        CorsConfiguration config = source.getCorsConfiguration(request);

        assertNotNull(config);
        assertEquals("http://localhost:4200", config.checkOrigin("http://localhost:4200"));
        assertNull(config.checkOrigin("http://198.51.100.10:8080"));
        assertNull(config.checkOrigin("capacitor://localhost"));
    }
}
