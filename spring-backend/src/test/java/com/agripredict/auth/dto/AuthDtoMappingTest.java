package com.agripredict.auth.dto;

import com.agripredict.user.entity.User;
import com.agripredict.user.entity.UserRole;
import com.agripredict.user.entity.UserStatus;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.lang.reflect.RecordComponent;
import java.time.Instant;
import java.util.Arrays;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

class AuthDtoMappingTest {

    @Test
    void userResponseNeverContainsPasswordHash() {
        User user = new User("farmer@example.com", "$2a$12$super-secret-hash", UserRole.FARMER);

        UserResponse response = UserResponse.from(user);

        Set<String> components = Arrays.stream(UserResponse.class.getRecordComponents())
                .map(RecordComponent::getName)
                .collect(Collectors.toSet());

        assertThat(components)
                .containsExactlyInAnyOrder("id", "phone", "email", "role", "status", "createdAt")
                .doesNotContain("passwordHash");
        assertThat(response.toString()).doesNotContain("super-secret-hash");
    }

    @Test
    void userResponseMapsApprovedFields() {
        UUID id = UUID.randomUUID();
        Instant createdAt = Instant.parse("2026-01-02T03:04:05Z");

        User user = new User("+959123456789", "farmer@example.com", "hash", UserRole.ADMIN);
        ReflectionTestUtils.setField(user, "id", id);
        ReflectionTestUtils.setField(user, "createdAt", createdAt);
        user.setStatus(UserStatus.INACTIVE);

        UserResponse response = UserResponse.from(user);

        assertThat(response.id()).isEqualTo(id);
        assertThat(response.phone()).isEqualTo("+959123456789");
        assertThat(response.email()).isEqualTo("farmer@example.com");
        assertThat(response.role()).isEqualTo(UserRole.ADMIN);
        assertThat(response.status()).isEqualTo(UserStatus.INACTIVE);
        assertThat(response.createdAt()).isEqualTo(createdAt);
    }

    @Test
    void userResponseKeepsNullPhoneForLegacyEmailAccounts() {
        User user = new User("farmer@example.com", "hash", UserRole.FARMER);

        UserResponse response = UserResponse.from(user);

        assertThat(response.phone()).isNull();
        assertThat(response.email()).isEqualTo("farmer@example.com");
    }

    @Test
    void authResponseMapsFieldsAndAlwaysUsesBearerTokenType() {
        UserResponse user = new UserResponse(
                UUID.randomUUID(), "farmer@example.com", UserRole.FARMER, UserStatus.ACTIVE, Instant.now());

        AuthResponse response = AuthResponse.of("jwt-token", 1800, user);

        assertThat(response.accessToken()).isEqualTo("jwt-token");
        assertThat(response.tokenType()).isEqualTo("Bearer");
        assertThat(response.expiresIn()).isEqualTo(1800);
        assertThat(response.user()).isSameAs(user);
    }

    @Test
    void authResponseConstructorNormalizesTokenTypeToBearer() {
        UserResponse user = new UserResponse(
                UUID.randomUUID(), "farmer@example.com", UserRole.FARMER, UserStatus.ACTIVE, Instant.now());

        AuthResponse response = new AuthResponse("jwt-token", "bearer", 1800, user);

        assertThat(response.tokenType()).isEqualTo("Bearer");
    }
}
