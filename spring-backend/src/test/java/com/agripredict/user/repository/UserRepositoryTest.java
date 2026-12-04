package com.agripredict.user.repository;

import com.agripredict.user.entity.User;
import com.agripredict.user.entity.UserRole;
import com.agripredict.user.entity.UserStatus;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void persistsUserAndGeneratesUuidWithoutDatabaseDefault() {
        User saved = userRepository.saveAndFlush(
                new User("farmer@example.com", "hashed-password", UserRole.FARMER));

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getStatus()).isEqualTo(UserStatus.ACTIVE);
        assertThat(saved.getCreatedAt()).isNotNull();
        assertThat(saved.getUpdatedAt()).isNotNull();
        assertThat(saved.getDeletedAt()).isNull();
    }

    @Test
    void persistsRoleAndStatusAsStrings() {
        User saved = userRepository.saveAndFlush(
                new User("admin@example.com", "hashed-password", UserRole.ADMIN));

        Object role = entityManager
                .createNativeQuery("select role from users where id = :id")
                .setParameter("id", saved.getId())
                .getSingleResult();
        Object status = entityManager
                .createNativeQuery("select status from users where id = :id")
                .setParameter("id", saved.getId())
                .getSingleResult();

        assertThat(role).isEqualTo("ADMIN");
        assertThat(status).isEqualTo("ACTIVE");
    }

    @Test
    void findsByEmailCaseInsensitively() {
        userRepository.saveAndFlush(
                new User("farmer@example.com", "hashed-password", UserRole.FARMER));

        Optional<User> found = userRepository.findByEmailIgnoreCase("FARMER@EXAMPLE.COM");

        assertThat(found).isPresent();
        assertThat(found.get().getEmail()).isEqualTo("farmer@example.com");
    }

    @Test
    void checksEmailExistenceCaseInsensitively() {
        userRepository.saveAndFlush(
                new User("farmer@example.com", "hashed-password", UserRole.FARMER));

        assertThat(userRepository.existsByEmailIgnoreCase("Farmer@Example.Com")).isTrue();
        assertThat(userRepository.existsByEmailIgnoreCase("other@example.com")).isFalse();
    }

    @Test
    void findsByUuid() {
        User saved = userRepository.saveAndFlush(
                new User("farmer@example.com", "hashed-password", UserRole.FARMER));

        UUID id = saved.getId();
        entityManager.flush();
        entityManager.clear();

        assertThat(userRepository.findById(id)).isPresent();
    }
}
