package com.autoarchai.repository;

import com.autoarchai.entity.AccountStatus;
import com.autoarchai.entity.RefreshToken;
import com.autoarchai.entity.Role;
import com.autoarchai.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
class RefreshTokenRepositoryTest {

    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    @Autowired
    private UserRepository userRepository;

    private User user;

    @BeforeEach
    void setUp() {
        user = userRepository.save(User.builder()
                .firstName("Token")
                .lastName("User")
                .email("token@test.com")
                .password("encoded")
                .role(Role.ROLE_USER)
                .accountStatus(AccountStatus.ACTIVE)
                .emailVerified(false)
                .build());
    }

    @Test
    void saveAndFindByToken() {
        RefreshToken rt = RefreshToken.builder()
                .user(user)
                .token("test-token-value")
                .expiryDate(LocalDateTime.now().plusDays(1))
                .revoked(false)
                .build();
        refreshTokenRepository.save(rt);

        Optional<RefreshToken> found = refreshTokenRepository.findByToken("test-token-value");
        assertThat(found).isPresent();
        assertThat(found.get().getRevoked()).isFalse();
    }

    @Test
    void findByTokenReturnsEmptyForUnknown() {
        Optional<RefreshToken> found = refreshTokenRepository.findByToken("unknown-token");
        assertThat(found).isEmpty();
    }

}
