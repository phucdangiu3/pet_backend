package com.example.backend_project.service;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.security.Key;
import java.util.Date;
import java.util.Map;

@Service
public class JwtService {

    @Value("${app.jwt.access-secret}")
    private String accessSecret;

    @Value("${app.jwt.refresh-secret}")
    private String refreshSecret;

    @Value("${app.jwt.access-expiration-ms}")
    private long accessExpirationMs;

    @Value("${app.jwt.refresh-expiration-ms}")
    private long refreshExpirationMs;


    public String genAccessToken(Long id, Boolean isAdmin) {
        return generateToken(
                Map.of("id", id, "isAdmin", isAdmin),
                accessSecret,
                accessExpirationMs
        );
    }


    public String genRefreshToken(Long id, Boolean isAdmin) {
        return generateToken(
                Map.of("id", id, "isAdmin", isAdmin),
                refreshSecret,
                refreshExpirationMs
        );
    }


    public String refreshAccessTokenFromRefreshToken(String refreshTokenRaw) {
        Claims claims = parseToken(refreshTokenRaw, refreshSecret);

        Long userId   = claims.get("id", Number.class).longValue();
        Boolean admin = claims.get("isAdmin", Boolean.class);

        return genAccessToken(userId, admin);
    }

    // helpers
    private String generateToken(Map<String, Object> payload, String secret, long ttlMs) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + ttlMs);
        Key key = Keys.hmacShaKeyFor(secret.getBytes());

        return Jwts.builder()
                .setClaims(payload)
                .setIssuedAt(now)
                .setExpiration(expiry)
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    private Claims parseToken(String token, String secret) {
        try {
            Key key = Keys.hmacShaKeyFor(secret.getBytes());
            return Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        } catch (JwtException e) {
            // sai chữ ký / hết hạn / token rác -> 401
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid or expired token"
            );
        }
    }


    // JwtService.java
    public Long extractUserIdFromAccessToken(String accessTokenRaw) {
        Claims claims = parseToken(accessTokenRaw, accessSecret);
        return claims.get("id", Number.class).longValue();
    }

    public Boolean extractIsAdminFromAccessToken(String accessTokenRaw) {
        Claims claims = parseToken(accessTokenRaw, accessSecret);
        return claims.get("isAdmin", Boolean.class);
    }

}
