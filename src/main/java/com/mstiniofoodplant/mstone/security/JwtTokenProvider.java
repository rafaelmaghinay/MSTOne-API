package com.mstiniofoodplant.mstone.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Component
public class JwtTokenProvider {

    private final SecretKey signingKey;
    private final long expirationTime;

    public JwtTokenProvider(
            @Value("${app.jwt.secret:mstone-default-super-secret-jwt-signing-key-mst-inio-food-plant-2026-secure-key}") String secret,
            @Value("${app.jwt.expiration-ms:86400000}") long expirationTime) {
        this.expirationTime = expirationTime;
        byte[] keyBytes = secret.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        if (keyBytes.length < 32) {
            byte[] padded = new byte[32];
            System.arraycopy(keyBytes, 0, padded, 0, keyBytes.length);
            this.signingKey = Keys.hmacShaKeyFor(padded);
        } else {
            this.signingKey = Keys.hmacShaKeyFor(keyBytes);
        }
    }

    public String generateToken(UUID userId, String email) {
        return generateToken(userId, email, null);
    }

    public String generateToken(UUID userId, String email, List<String> roles) {
        Date issuedAt = new Date();
        Date expiration = new Date(issuedAt.getTime() + expirationTime);

        var builder = Jwts.builder()
                .subject(userId.toString())
                .claim("email", email)
                .issuedAt(issuedAt)
                .expiration(expiration);

        if (roles != null && !roles.isEmpty()) {
            List<String> cleanRoles = roles.stream()
                    .filter(r -> r != null && !r.isBlank())
                    .distinct()
                    .toList();
            if (!cleanRoles.isEmpty()) {
                builder.claim("roles", cleanRoles);
                builder.claim("role", cleanRoles.get(0));
            }
        }

        return builder
                .signWith(signingKey)
                .compact();
    }

    public boolean validateToken(String token) {
        try {
            Jwts.parser().verifyWith(signingKey).build().parseSignedClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    public UUID getUserIdFromToken(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
        return UUID.fromString(claims.getSubject());
    }

    public String getEmailFromToken(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
        return claims.get("email", String.class);
    }

    public long getExpirationTime() {
        return expirationTime;
    }
}
