package com.mstiniofoodplant.mstone.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {
        http
                .cors(cors -> {
                })
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .formLogin(formLogin -> formLogin.disable())
                .httpBasic(httpBasic -> httpBasic.disable())
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers("/api/auth/**", "/api/users/**", "/api/roles/**", "/api/employees/**", "/api/departments/**", "/api/leave/**", "/api/inventory/**", "/api/projects/**", "/api/notifications/**", "/api/production/**", "/api/bird-custody/**", "/api/attendance/**", "/api/gate/**", "/api/face/**", "/actuator/health", "/error").permitAll()
                        .anyRequest().authenticated());

                return http.build();
        }
}
