package com.mstiniofoodplant.mstone.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Configuration
public class CorsConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource(
            @Value("${app.cors.allowed-origins}") String allowedOrigins,
            @Value("${app.cors.dev-ip:}") String devIp) {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOriginPatterns(buildAllowedOriginPatterns(allowedOrigins, devIp));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    List<String> buildAllowedOriginPatterns(String allowedOrigins, String devIp) {
        Set<String> patterns = new LinkedHashSet<>(parseOrigins(allowedOrigins));
        String trimmedIp = devIp == null ? "" : devIp.trim();
        if (!trimmedIp.isEmpty()) {
            String normalized = trimmedIp.endsWith("/")
                    ? trimmedIp.substring(0, trimmedIp.length() - 1)
                    : trimmedIp;
            if (normalized.startsWith("http://") || normalized.startsWith("https://")) {
                patterns.add(normalized);
                if (!hasExplicitPort(normalized)) {
                    patterns.add(normalized + ":*");
                }
            } else {
                patterns.add("http://" + normalized);
                patterns.add("https://" + normalized);
                if (!normalized.contains(":")) {
                    patterns.add("http://" + normalized + ":*");
                    patterns.add("https://" + normalized + ":*");
                }
            }
            patterns.add("capacitor://localhost");
            patterns.add("ionic://localhost");
            patterns.add("http://localhost");
            patterns.add("https://localhost");
        }
        return new ArrayList<>(patterns);
    }

    private boolean hasExplicitPort(String url) {
        int schemeEnd = url.indexOf("://");
        String authority = schemeEnd >= 0 ? url.substring(schemeEnd + 3) : url;
        return authority.contains(":");
    }

    private List<String> parseOrigins(String allowedOrigins) {
        return Arrays.stream(allowedOrigins.split(","))
                .map(String::trim)
                .filter(origin -> !origin.isEmpty())
                .toList();
    }
}
