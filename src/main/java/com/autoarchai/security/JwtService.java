package com.autoarchai.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.UUID;

@Service
public class JwtService {

    private final SecretKey accessSecretKey;
    private final SecretKey refreshSecretKey;
    private final long accessTokenExpiration;
    private final long refreshTokenExpiration;

    public JwtService(
            @Value("${jwt.access-secret:defaultAccessSecretKeyThatIsLongEnoughForHS256Algorithm}") String accessSecret,
            @Value("${jwt.refresh-secret:defaultRefreshSecretKeyThatIsLongEnoughForHS256Algorithm}") String refreshSecret,
            @Value("${jwt.access-token-expiration:900000}") long accessTokenExpiration,
            @Value("${jwt.refresh-token-expiration:604800000}") long refreshTokenExpiration) {
        this.accessSecretKey = Keys.hmacShaKeyFor(accessSecret.getBytes(StandardCharsets.UTF_8));
        this.refreshSecretKey = Keys.hmacShaKeyFor(refreshSecret.getBytes(StandardCharsets.UTF_8));
        this.accessTokenExpiration = accessTokenExpiration;
        this.refreshTokenExpiration = refreshTokenExpiration;
    }

    public String generateAccessToken(UUID userId, String email) {
        return Jwts.builder()
                .subject(userId.toString())
                .claim("email", email)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + accessTokenExpiration))
                .signWith(accessSecretKey)
                .compact();
    }

    public String generateRefreshToken(UUID userId) {
        return Jwts.builder()
                .subject(userId.toString())
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + refreshTokenExpiration))
                .signWith(refreshSecretKey)
                .compact();
    }

    public UUID extractUserIdFromAccessToken(String token) {
        return UUID.fromString(extractClaims(token, accessSecretKey).getSubject());
    }

    public UUID extractUserIdFromRefreshToken(String token) {
        return UUID.fromString(extractClaims(token, refreshSecretKey).getSubject());
    }

    public String extractEmailFromAccessToken(String token) {
        return extractClaims(token, accessSecretKey).get("email", String.class);
    }

    public boolean isAccessTokenValid(String token) {
        return isValid(token, accessSecretKey);
    }

    public boolean isRefreshTokenValid(String token) {
        return isValid(token, refreshSecretKey);
    }

    public long getRefreshTokenExpirationMs() {
        return refreshTokenExpiration;
    }

    private Claims extractClaims(String token, SecretKey secretKey) {
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    private boolean isValid(String token, SecretKey secretKey) {
        try {
            extractClaims(token, secretKey);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

}
