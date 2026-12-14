package com.mstiniofoodplant.mstone.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthResponse {
    private String jwtToken;
    private UUID userId;
    private String email;
    private String firstName;
    private String role;
    private List<String> roles;
    private long expiresIn; // Token expiration time in milliseconds
    private String tokenType; // Usually "Bearer"

    public static AuthResponse of(String jwtToken, UUID userId, String email, String firstName, long expiresIn) {
        return of(jwtToken, userId, email, firstName, "Employee", List.of("Employee"), expiresIn);
    }

    public static AuthResponse of(String jwtToken, UUID userId, String email, String firstName, String role, long expiresIn) {
        List<String> roleList = (role != null && !role.isBlank()) ? List.of(role) : List.of("Employee");
        return of(jwtToken, userId, email, firstName, role, roleList, expiresIn);
    }

    public static AuthResponse of(
            String jwtToken,
            UUID userId,
            String email,
            String firstName,
            String role,
            List<String> roles,
            long expiresIn) {
        List<String> normalizedRoles = (roles != null && !roles.isEmpty())
                ? roles.stream().filter(r -> r != null && !r.isBlank()).distinct().toList()
                : ((role != null && !role.isBlank()) ? List.of(role) : List.of("Employee"));
        String primaryRole = (role != null && !role.isBlank())
                ? role
                : normalizedRoles.get(0);
        return AuthResponse.builder()
                .jwtToken(jwtToken)
                .userId(userId)
                .email(email)
                .firstName(firstName)
                .role(primaryRole)
                .roles(normalizedRoles)
                .expiresIn(expiresIn)
                .tokenType("Bearer")
                .build();
    }
}