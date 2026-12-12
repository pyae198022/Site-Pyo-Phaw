package com.agripredict.auth.security;

import com.agripredict.user.entity.User;
import com.agripredict.user.entity.UserRole;
import com.agripredict.user.entity.UserStatus;
import com.agripredict.farmer.repository.FarmerProfileRepository;
import com.agripredict.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class CustomUserDetailsServiceTest {

    private static final UUID USER_ID =
            UUID.fromString("11111111-2222-3333-4444-555555555555");
    private static final String EMAIL = "farmer@example.com";
    private static final String PHONE = "+959123456789";

    private final UserRepository userRepository = mock(UserRepository.class);
    private final FarmerProfileRepository farmerProfileRepository = mock(FarmerProfileRepository.class);
    private final CustomUserDetailsService service =
            new CustomUserDetailsService(userRepository, farmerProfileRepository);

    @Test
    void loadsUserByEmailCaseInsensitively() {
        when(userRepository.findByEmailIgnoreCase("FARMER@EXAMPLE.COM"))
                .thenReturn(Optional.of(user(UserStatus.ACTIVE)));

        UserDetails details = service.loadUserByUsername("FARMER@EXAMPLE.COM");

        assertThat(details).isInstanceOf(CustomUserDetails.class);
        assertThat(details.getUsername()).isEqualTo(EMAIL);
        assertThat(((CustomUserDetails) details).getId()).isEqualTo(USER_ID);
        verify(userRepository).findByEmailIgnoreCase("FARMER@EXAMPLE.COM");
    }

    @Test
    void loadsUserByPhoneNumber() {
        User user = new User(PHONE, EMAIL, "$2a$12$abcdefghijklmnopqrstuv", UserRole.FARMER);
        ReflectionTestUtils.setField(user, "id", USER_ID);
        user.setStatus(UserStatus.ACTIVE);
        when(userRepository.findByPhoneNumber(PHONE)).thenReturn(Optional.of(user));

        UserDetails details = service.loadUserByUsername(PHONE);

        assertThat(details).isInstanceOf(CustomUserDetails.class);
        assertThat(details.getUsername()).isEqualTo(PHONE);
        assertThat(((CustomUserDetails) details).getId()).isEqualTo(USER_ID);
        verify(userRepository).findByPhoneNumber(PHONE);
        verify(userRepository, never()).findByEmailIgnoreCase(anyString());
    }

    @Test
    void unknownPhoneThrowsUsernameNotFound() {
        when(userRepository.findByPhoneNumber(PHONE)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.loadUserByUsername(PHONE))
                .isInstanceOf(UsernameNotFoundException.class)
                .hasMessage("User not found");
    }

    @Test
    void loadsUserById() {
        when(userRepository.findById(USER_ID))
                .thenReturn(Optional.of(user(UserStatus.ACTIVE)));

        UserDetails details = service.loadUserById(USER_ID);

        assertThat(details).isInstanceOf(CustomUserDetails.class);
        assertThat(((CustomUserDetails) details).getId()).isEqualTo(USER_ID);
        verify(userRepository).findById(USER_ID);
    }

    @Test
    void returnsDisabledDetailsForInactiveUser() {
        when(userRepository.findByEmailIgnoreCase(EMAIL))
                .thenReturn(Optional.of(user(UserStatus.INACTIVE)));

        UserDetails details = service.loadUserByUsername(EMAIL);

        assertThat(details.isEnabled()).isFalse();
    }

    @Test
    void missingEmailUserThrowsUsernameNotFound() {
        when(userRepository.findByEmailIgnoreCase(EMAIL)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.loadUserByUsername(EMAIL))
                .isInstanceOf(UsernameNotFoundException.class)
                .hasMessage("User not found");
    }

    @Test
    void blankOrNullEmailIsRejectedWithoutRepositoryAccess() {
        assertThatThrownBy(() -> service.loadUserByUsername(null))
                .isInstanceOf(UsernameNotFoundException.class);
        assertThatThrownBy(() -> service.loadUserByUsername(""))
                .isInstanceOf(UsernameNotFoundException.class);
        assertThatThrownBy(() -> service.loadUserByUsername("   "))
                .isInstanceOf(UsernameNotFoundException.class);

        verifyNoInteractions(userRepository);
    }

    @Test
    void missingIdThrowsUsernameNotFound() {
        when(userRepository.findById(USER_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.loadUserById(USER_ID))
                .isInstanceOf(UsernameNotFoundException.class)
                .hasMessage("User not found");
    }

    @Test
    void nullIdIsRejectedWithoutRepositoryAccess() {
        assertThatThrownBy(() -> service.loadUserById(null))
                .isInstanceOf(UsernameNotFoundException.class)
                .hasMessage("User not found");

        verifyNoInteractions(userRepository);
    }

    private static User user(UserStatus status) {
        User user = new User(EMAIL, "$2a$12$abcdefghijklmnopqrstuv", UserRole.FARMER);
        ReflectionTestUtils.setField(user, "id", USER_ID);
        user.setStatus(status);
        return user;
    }
}
