package com.agripredict.farmer.service;

import com.agripredict.farmer.dto.FarmerProfileRequest;
import com.agripredict.farmer.dto.FarmerProfileResponse;
import com.agripredict.farmer.entity.FarmerProfile;
import com.agripredict.farmer.entity.FarmerProfileStatus;
import com.agripredict.farmer.exception.FarmerProfileAlreadyExistsException;
import com.agripredict.farmer.exception.FarmerProfileNotFoundException;
import com.agripredict.farmer.repository.FarmerProfileRepository;
import com.agripredict.user.entity.User;
import com.agripredict.user.entity.UserRole;
import com.agripredict.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FarmerProfileServiceTest {

    @Mock
    private FarmerProfileRepository farmerProfileRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private FarmerProfileService farmerProfileService;

    @Test
    void createPersistsProfileForAuthenticatedUser() {
        UUID userId = UUID.randomUUID();
        User user = new User("farmer@example.com", "hash", UserRole.FARMER);
        FarmerProfileRequest request = new FarmerProfileRequest(
                "Aung Aung", "+959123456789", "No. 1", "Hlaing");

        when(farmerProfileRepository.existsByUserId(userId)).thenReturn(false);
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(farmerProfileRepository.saveAndFlush(any(FarmerProfile.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        FarmerProfileResponse response = farmerProfileService.create(userId, request);

        ArgumentCaptor<FarmerProfile> captor = ArgumentCaptor.forClass(FarmerProfile.class);
        verify(farmerProfileRepository).saveAndFlush(captor.capture());
        FarmerProfile saved = captor.getValue();

        assertThat(saved.getUser()).isSameAs(user);
        assertThat(saved.getStatus()).isEqualTo(FarmerProfileStatus.ACTIVE);
        assertThat(saved.getFullName()).isEqualTo("Aung Aung");
        assertThat(saved.getPhoneNumber()).isEqualTo("+959123456789");
        assertThat(saved.getAddressLine1()).isEqualTo("No. 1");
        assertThat(saved.getAddressLine2()).isEqualTo("Hlaing");
        assertThat(response.fullName()).isEqualTo("Aung Aung");
        assertThat(response.status()).isEqualTo(FarmerProfileStatus.ACTIVE);
    }

    @Test
    void createRejectsDuplicateProfile() {
        UUID userId = UUID.randomUUID();
        when(farmerProfileRepository.existsByUserId(userId)).thenReturn(true);

        assertThatThrownBy(() -> farmerProfileService.create(
                userId, new FarmerProfileRequest(null, null, null, null)))
                .isInstanceOf(FarmerProfileAlreadyExistsException.class);

        verify(userRepository, never()).findById(any());
        verify(farmerProfileRepository, never()).saveAndFlush(any());
    }

    @Test
    void createRejectsMissingAuthenticatedUser() {
        UUID userId = UUID.randomUUID();
        when(farmerProfileRepository.existsByUserId(userId)).thenReturn(false);
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> farmerProfileService.create(
                userId, new FarmerProfileRequest(null, null, null, null)))
                .isInstanceOf(UsernameNotFoundException.class);

        verify(farmerProfileRepository, never()).saveAndFlush(any());
    }

    @Test
    void getReturnsOwnedProfile() {
        UUID userId = UUID.randomUUID();
        UUID profileId = UUID.randomUUID();
        Instant createdAt = Instant.parse("2026-01-01T00:00:00Z");
        FarmerProfile profile = profile(profileId, createdAt);
        when(farmerProfileRepository.findByUserId(userId)).thenReturn(Optional.of(profile));

        FarmerProfileResponse response = farmerProfileService.get(userId);

        assertThat(response.id()).isEqualTo(profileId);
        assertThat(response.fullName()).isEqualTo("Aung Aung");
        assertThat(response.createdAt()).isEqualTo(createdAt);
        assertThat(response.status()).isEqualTo(FarmerProfileStatus.ACTIVE);
    }

    @Test
    void getRejectsMissingProfile() {
        UUID userId = UUID.randomUUID();
        when(farmerProfileRepository.findByUserId(userId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> farmerProfileService.get(userId))
                .isInstanceOf(FarmerProfileNotFoundException.class);
    }

    @Test
    void updateReplacesOptionalFieldsAndKeepsImmutableFields() {
        UUID userId = UUID.randomUUID();
        UUID profileId = UUID.randomUUID();
        Instant createdAt = Instant.parse("2026-01-01T00:00:00Z");
        FarmerProfile profile = profile(profileId, createdAt);
        profile.setStatus(FarmerProfileStatus.ARCHIVED);
        when(farmerProfileRepository.findByUserId(userId)).thenReturn(Optional.of(profile));
        when(farmerProfileRepository.saveAndFlush(any(FarmerProfile.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        FarmerProfileRequest request =
                new FarmerProfileRequest("New Name", null, "New Address", null);

        FarmerProfileResponse response = farmerProfileService.update(userId, request);

        assertThat(profile.getId()).isEqualTo(profileId);
        assertThat(profile.getCreatedAt()).isEqualTo(createdAt);
        assertThat(profile.getStatus()).isEqualTo(FarmerProfileStatus.ARCHIVED);
        assertThat(profile.getFullName()).isEqualTo("New Name");
        assertThat(profile.getPhoneNumber()).isNull();
        assertThat(profile.getAddressLine1()).isEqualTo("New Address");
        assertThat(profile.getAddressLine2()).isNull();
        assertThat(response.fullName()).isEqualTo("New Name");
    }

    @Test
    void updateRejectsMissingProfile() {
        UUID userId = UUID.randomUUID();
        when(farmerProfileRepository.findByUserId(userId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> farmerProfileService.update(
                userId, new FarmerProfileRequest(null, null, null, null)))
                .isInstanceOf(FarmerProfileNotFoundException.class);

        verify(farmerProfileRepository, never()).saveAndFlush(any());
    }

    private FarmerProfile profile(UUID profileId, Instant createdAt) {
        FarmerProfile profile = new FarmerProfile(
                new User("farmer@example.com", "hash", UserRole.FARMER));
        profile.setId(profileId);
        profile.setCreatedAt(createdAt);
        profile.setFullName("Aung Aung");
        profile.setPhoneNumber("+959123456789");
        profile.setAddressLine1("No. 1");
        profile.setAddressLine2("Hlaing");
        return profile;
    }
}
