package com.agripredict.auth.security;

import com.agripredict.user.entity.User;
import com.agripredict.user.entity.UserRole;
import com.agripredict.user.entity.UserStatus;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class CustomUserDetailsTest {

    private static final UUID USER_ID =
            UUID.fromString("11111111-2222-3333-4444-555555555555");
    private static final String EMAIL = "farmer@example.com";
    private static final String PASSWORD_HASH = "$2a$12$abcdefghijklmnopqrstuv";

    @Test
    void mapsActiveFarmer() {
        CustomUserDetails details = new CustomUserDetails(
                user(USER_ID, UserRole.FARMER, UserStatus.ACTIVE, null));

        assertThat(details.getId()).isEqualTo(USER_ID);
        assertThat(details.getUsername()).isEqualTo(EMAIL);
        assertThat(details.getPassword()).isEqualTo(PASSWORD_HASH);
        assertThat(details.getAuthorities())
                .extracting(GrantedAuthority::getAuthority)
                .containsExactly("ROLE_FARMER");
        assertThat(details.isEnabled()).isTrue();
        assertThat(details.isAccountNonExpired()).isTrue();
        assertThat(details.isAccountNonLocked()).isTrue();
        assertThat(details.isCredentialsNonExpired()).isTrue();
    }

    @Test
    void mapsAdminAuthority() {
        CustomUserDetails details = new CustomUserDetails(
                user(USER_ID, UserRole.ADMIN, UserStatus.ACTIVE, null));

        assertThat(details.getAuthorities())
                .extracting(GrantedAuthority::getAuthority)
                .containsExactly("ROLE_ADMIN");
    }

    @Test
    void inactiveUserIsDisabled() {
        CustomUserDetails details = new CustomUserDetails(
                user(USER_ID, UserRole.FARMER, UserStatus.INACTIVE, null));

        assertThat(details.isEnabled()).isFalse();
    }

    @Test
    void softDeletedUserIsDisabled() {
        CustomUserDetails details = new CustomUserDetails(
                user(USER_ID, UserRole.FARMER, UserStatus.ACTIVE, Instant.now()));

        assertThat(details.isEnabled()).isFalse();
    }

    @Test
    void deletedStatusUserIsDisabled() {
        CustomUserDetails details = new CustomUserDetails(
                user(USER_ID, UserRole.FARMER, UserStatus.DELETED, Instant.now()));

        assertThat(details.isEnabled()).isFalse();
    }

    private static User user(
            UUID id, UserRole role, UserStatus status, Instant deletedAt) {
        User user = new User(EMAIL, PASSWORD_HASH, role);
        ReflectionTestUtils.setField(user, "id", id);
        user.setStatus(status);
        user.setDeletedAt(deletedAt);
        return user;
    }
}
