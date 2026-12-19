package com.autoarchai.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class JwtServiceTest {

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService(
                "testAccessSecretKeyThatIsLongEnoughForHS256Algorithm12345678",
                "testRefreshSecretKeyThatIsLongEnoughForHS256Algorithm12345678",
                3600000L,
                7200000L);
    }

    @Test
    void generateAndValidateAccessToken() {
        UUID userId = UUID.randomUUID();
        String email = "test@example.com";

        String token = jwtService.generateAccessToken(userId, email);

        assertThat(token).isNotBlank();
        assertThat(jwtService.isAccessTokenValid(token)).isTrue();
        assertThat(jwtService.extractUserIdFromAccessToken(token)).isEqualTo(userId);
        assertThat(jwtService.extractEmailFromAccessToken(token)).isEqualTo(email);
    }

    @Test
    void generateAndValidateRefreshToken() {
        UUID userId = UUID.randomUUID();

        String token = jwtService.generateRefreshToken(userId);

        assertThat(token).isNotBlank();
        assertThat(jwtService.isRefreshTokenValid(token)).isTrue();
        assertThat(jwtService.extractUserIdFromRefreshToken(token)).isEqualTo(userId);
    }

    @Test
    void rejectInvalidToken() {
        assertThat(jwtService.isAccessTokenValid("invalid-token")).isFalse();
        assertThat(jwtService.isRefreshTokenValid("invalid-token")).isFalse();
    }

    @Test
    void getRefreshTokenExpirationMs() {
        assertThat(jwtService.getRefreshTokenExpirationMs()).isEqualTo(7200000L);
    }

}
