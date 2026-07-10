package com.autoarchai.repository;

import com.autoarchai.entity.AccountStatus;
import com.autoarchai.entity.Role;
import com.autoarchai.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Test
    void saveAndFindByEmail() {
        User user = User.builder()
                .firstName("John")
                .lastName("Doe")
                .email("john@test.com")
                .password("encoded-pass")
                .role(Role.ROLE_USER)
                .accountStatus(AccountStatus.ACTIVE)
                .emailVerified(false)
                .build();

        userRepository.save(user);

        Optional<User> found = userRepository.findByEmail("john@test.com");
        assertThat(found).isPresent();
        assertThat(found.get().getFirstName()).isEqualTo("John");
        assertThat(found.get().getEmail()).isEqualTo("john@test.com");
    }

    @Test
    void existsByEmail() {
        User user = User.builder()
                .firstName("Jane")
                .lastName("Doe")
                .email("jane@test.com")
                .password("encoded-pass")
                .role(Role.ROLE_USER)
                .accountStatus(AccountStatus.ACTIVE)
                .emailVerified(false)
                .build();

        userRepository.save(user);

        assertThat(userRepository.existsByEmail("jane@test.com")).isTrue();
        assertThat(userRepository.existsByEmail("nonexistent@test.com")).isFalse();
    }

    @Test
    void findByEmailReturnsEmptyForNonExistent() {
        Optional<User> found = userRepository.findByEmail("nonexistent@test.com");
        assertThat(found).isEmpty();
    }

}
