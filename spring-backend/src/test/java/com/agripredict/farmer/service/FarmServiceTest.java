package com.agripredict.farmer.service;

import com.agripredict.farmer.dto.FarmRequest;
import com.agripredict.farmer.dto.FarmResponse;
import com.agripredict.farmer.entity.Farm;
import com.agripredict.farmer.entity.FarmStatus;
import com.agripredict.farmer.entity.FarmerProfile;
import com.agripredict.farmer.entity.FarmerProfileStatus;
import com.agripredict.farmer.exception.FarmArchivedException;
import com.agripredict.farmer.exception.FarmNotFoundException;
import com.agripredict.farmer.exception.FarmerProfileNotActiveException;
import com.agripredict.farmer.exception.FarmerProfileNotFoundException;
import com.agripredict.farmer.exception.TownshipNotActiveException;
import com.agripredict.farmer.exception.TownshipNotFoundException;
import com.agripredict.farmer.repository.FarmRepository;
import com.agripredict.farmer.repository.FarmerProfileRepository;
import com.agripredict.location.entity.Region;
import com.agripredict.location.entity.Township;
import com.agripredict.location.entity.TownshipStatus;
import com.agripredict.location.repository.TownshipRepository;
import com.agripredict.user.entity.User;
import com.agripredict.user.entity.UserRole;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FarmServiceTest {

    @Mock
    private FarmRepository farmRepository;

    @Mock
    private FarmerProfileRepository farmerProfileRepository;

    @Mock
    private TownshipRepository townshipRepository;

    @InjectMocks
    private FarmService farmService;

    @Test
    void createPersistsFarmForAuthenticatedProfile() {
        UUID userId = UUID.randomUUID();
        FarmerProfile profile = activeProfile();
        Township township = activeTownship();
        FarmRequest request = new FarmRequest(
                "Home Farm", township.getId(), new BigDecimal("5.500"),
                new BigDecimal("16.8409000"), new BigDecimal("96.1735000"));

        when(farmerProfileRepository.findByUserId(userId)).thenReturn(Optional.of(profile));
        when(townshipRepository.findById(township.getId())).thenReturn(Optional.of(township));
        when(farmRepository.saveAndFlush(any(Farm.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        FarmResponse response = farmService.create(userId, request);

        ArgumentCaptor<Farm> captor = ArgumentCaptor.forClass(Farm.class);
        verify(farmRepository).saveAndFlush(captor.capture());
        Farm saved = captor.getValue();

        assertThat(saved.getFarmer()).isSameAs(profile);
        assertThat(saved.getTownship()).isSameAs(township);
        assertThat(saved.getName()).isEqualTo("Home Farm");
        assertThat(saved.getAreaAcres()).isEqualByComparingTo("5.500");
        assertThat(saved.getLatitude()).isEqualByComparingTo("16.8409000");
        assertThat(saved.getLongitude()).isEqualByComparingTo("96.1735000");
        assertThat(saved.getStatus()).isEqualTo(FarmStatus.ACTIVE);

        assertThat(response.name()).isEqualTo("Home Farm");
        assertThat(response.status()).isEqualTo(FarmStatus.ACTIVE);
        assertThat(response.townshipId()).isEqualTo(township.getId());
        assertThat(response.townshipName()).isEqualTo("Hlaing");
        assertThat(response.regionName()).isEqualTo("Yangon");
    }

    @Test
    void createRejectsMissingProfile() {
        UUID userId = UUID.randomUUID();
        when(farmerProfileRepository.findByUserId(userId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> farmService.create(userId, request()))
                .isInstanceOf(FarmerProfileNotFoundException.class);

        verifyNoInteractions(townshipRepository);
        verify(farmRepository, never()).saveAndFlush(any());
    }

    @Test
    void createRejectsInactiveProfile() {
        UUID userId = UUID.randomUUID();
        FarmerProfile profile = activeProfile();
        profile.setStatus(FarmerProfileStatus.ARCHIVED);
        when(farmerProfileRepository.findByUserId(userId)).thenReturn(Optional.of(profile));

        assertThatThrownBy(() -> farmService.create(userId, request()))
                .isInstanceOf(FarmerProfileNotActiveException.class);

        verifyNoInteractions(townshipRepository);
        verify(farmRepository, never()).saveAndFlush(any());
    }

    @Test
    void createRejectsMissingTownship() {
        UUID userId = UUID.randomUUID();
        FarmerProfile profile = activeProfile();
        UUID townshipId = UUID.randomUUID();
        when(farmerProfileRepository.findByUserId(userId)).thenReturn(Optional.of(profile));
        when(townshipRepository.findById(townshipId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> farmService.create(
                userId, request(townshipId)))
                .isInstanceOf(TownshipNotFoundException.class);

        verify(farmRepository, never()).saveAndFlush(any());
    }

    @Test
    void createRejectsInactiveTownship() {
        UUID userId = UUID.randomUUID();
        FarmerProfile profile = activeProfile();
        Township township = activeTownship();
        township.setStatus(TownshipStatus.INACTIVE);
        when(farmerProfileRepository.findByUserId(userId)).thenReturn(Optional.of(profile));
        when(townshipRepository.findById(township.getId())).thenReturn(Optional.of(township));

        assertThatThrownBy(() -> farmService.create(
                userId, request(township.getId())))
                .isInstanceOf(TownshipNotActiveException.class);

        verify(farmRepository, never()).saveAndFlush(any());
    }

    @Test
    void listDefaultsToActiveStatusAndMapsOwnFarms() {
        UUID userId = UUID.randomUUID();
        FarmerProfile profile = activeProfile();
        Farm farm = activeFarm(profile);
        when(farmerProfileRepository.findByUserId(userId)).thenReturn(Optional.of(profile));
        when(farmRepository.findByFarmerIdAndStatusOrderByCreatedAtDesc(
                profile.getId(), FarmStatus.ACTIVE)).thenReturn(List.of(farm));

        List<FarmResponse> result = farmService.list(userId, FarmStatus.ACTIVE);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).id()).isEqualTo(farm.getId());
        verify(farmRepository)
                .findByFarmerIdAndStatusOrderByCreatedAtDesc(profile.getId(), FarmStatus.ACTIVE);
    }

    @Test
    void listReturnsArchivedWhenRequested() {
        UUID userId = UUID.randomUUID();
        FarmerProfile profile = activeProfile();
        Farm farm = activeFarm(profile);
        farm.setStatus(FarmStatus.ARCHIVED);
        when(farmerProfileRepository.findByUserId(userId)).thenReturn(Optional.of(profile));
        when(farmRepository.findByFarmerIdAndStatusOrderByCreatedAtDesc(
                profile.getId(), FarmStatus.ARCHIVED)).thenReturn(List.of(farm));

        List<FarmResponse> result = farmService.list(userId, FarmStatus.ARCHIVED);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).status()).isEqualTo(FarmStatus.ARCHIVED);
        verify(farmRepository)
                .findByFarmerIdAndStatusOrderByCreatedAtDesc(profile.getId(), FarmStatus.ARCHIVED);
    }

    @Test
    void getReturnsOwnedFarm() {
        UUID userId = UUID.randomUUID();
        FarmerProfile profile = activeProfile();
        Farm farm = activeFarm(profile);
        when(farmerProfileRepository.findByUserId(userId)).thenReturn(Optional.of(profile));
        when(farmRepository.findByIdAndFarmerId(farm.getId(), profile.getId()))
                .thenReturn(Optional.of(farm));

        FarmResponse response = farmService.get(userId, farm.getId());

        assertThat(response.id()).isEqualTo(farm.getId());
        assertThat(response.name()).isEqualTo("Home Farm");
    }

    @Test
    void getRejectsOtherOwnerFarm() {
        UUID userId = UUID.randomUUID();
        FarmerProfile profile = activeProfile();
        UUID farmId = UUID.randomUUID();
        when(farmerProfileRepository.findByUserId(userId)).thenReturn(Optional.of(profile));
        when(farmRepository.findByIdAndFarmerId(farmId, profile.getId()))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> farmService.get(userId, farmId))
                .isInstanceOf(FarmNotFoundException.class);
    }

    @Test
    void updateReplacesEditableFieldsAndPreservesImmutableFields() {
        UUID userId = UUID.randomUUID();
        FarmerProfile profile = activeProfile();
        Farm farm = activeFarm(profile);
        UUID farmId = farm.getId();
        Instant createdAt = farm.getCreatedAt();
        Township newTownship = activeTownship();
        when(farmerProfileRepository.findByUserId(userId)).thenReturn(Optional.of(profile));
        when(farmRepository.findByIdAndFarmerId(farmId, profile.getId()))
                .thenReturn(Optional.of(farm));
        when(townshipRepository.findById(newTownship.getId()))
                .thenReturn(Optional.of(newTownship));
        when(farmRepository.saveAndFlush(any(Farm.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        FarmRequest request = new FarmRequest(
                "Updated Farm", newTownship.getId(), new BigDecimal("9.250"),
                new BigDecimal("16.0000000"), new BigDecimal("96.0000000"));

        FarmResponse response = farmService.update(userId, farmId, request);

        assertThat(farm.getId()).isEqualTo(farmId);
        assertThat(farm.getCreatedAt()).isEqualTo(createdAt);
        assertThat(farm.getStatus()).isEqualTo(FarmStatus.ACTIVE);
        assertThat(farm.getFarmer()).isSameAs(profile);
        assertThat(farm.getName()).isEqualTo("Updated Farm");
        assertThat(farm.getTownship()).isSameAs(newTownship);
        assertThat(farm.getAreaAcres()).isEqualByComparingTo("9.250");
        assertThat(farm.getLatitude()).isEqualByComparingTo("16.0000000");
        assertThat(farm.getLongitude()).isEqualByComparingTo("96.0000000");
        assertThat(response.name()).isEqualTo("Updated Farm");
    }

    @Test
    void updateRejectsArchivedFarm() {
        UUID userId = UUID.randomUUID();
        FarmerProfile profile = activeProfile();
        Farm farm = activeFarm(profile);
        farm.setStatus(FarmStatus.ARCHIVED);
        when(farmerProfileRepository.findByUserId(userId)).thenReturn(Optional.of(profile));
        when(farmRepository.findByIdAndFarmerId(farm.getId(), profile.getId()))
                .thenReturn(Optional.of(farm));

        assertThatThrownBy(() -> farmService.update(userId, farm.getId(), request()))
                .isInstanceOf(FarmArchivedException.class);

        verify(farmRepository, never()).saveAndFlush(any());
    }

    @Test
    void updateRejectsInactiveProfile() {
        UUID userId = UUID.randomUUID();
        FarmerProfile profile = activeProfile();
        profile.setStatus(FarmerProfileStatus.ARCHIVED);
        when(farmerProfileRepository.findByUserId(userId)).thenReturn(Optional.of(profile));

        assertThatThrownBy(() -> farmService.update(userId, UUID.randomUUID(), request()))
                .isInstanceOf(FarmerProfileNotActiveException.class);

        verify(farmRepository, never()).saveAndFlush(any());
    }

    @Test
    void updateRejectsInactiveTownship() {
        UUID userId = UUID.randomUUID();
        FarmerProfile profile = activeProfile();
        Farm farm = activeFarm(profile);
        Township township = activeTownship();
        township.setStatus(TownshipStatus.INACTIVE);
        when(farmerProfileRepository.findByUserId(userId)).thenReturn(Optional.of(profile));
        when(farmRepository.findByIdAndFarmerId(farm.getId(), profile.getId()))
                .thenReturn(Optional.of(farm));
        when(townshipRepository.findById(township.getId())).thenReturn(Optional.of(township));

        assertThatThrownBy(() -> farmService.update(
                userId, farm.getId(), request(township.getId())))
                .isInstanceOf(TownshipNotActiveException.class);

        verify(farmRepository, never()).saveAndFlush(any());
    }

    @Test
    void archiveSetsStatusArchivedWithoutDeleting() {
        UUID userId = UUID.randomUUID();
        FarmerProfile profile = activeProfile();
        Farm farm = activeFarm(profile);
        when(farmerProfileRepository.findByUserId(userId)).thenReturn(Optional.of(profile));
        when(farmRepository.findByIdAndFarmerId(farm.getId(), profile.getId()))
                .thenReturn(Optional.of(farm));
        when(farmRepository.saveAndFlush(any(Farm.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        farmService.archive(userId, farm.getId());

        assertThat(farm.getStatus()).isEqualTo(FarmStatus.ARCHIVED);
        verify(farmRepository).saveAndFlush(farm);
        verify(farmRepository, never()).delete(any(Farm.class));
        verify(farmRepository, never()).deleteById(any());
        verify(farmRepository, never()).deleteAll();
    }

    @Test
    void archiveIsIdempotentForAlreadyArchivedFarm() {
        UUID userId = UUID.randomUUID();
        FarmerProfile profile = activeProfile();
        Farm farm = activeFarm(profile);
        farm.setStatus(FarmStatus.ARCHIVED);
        when(farmerProfileRepository.findByUserId(userId)).thenReturn(Optional.of(profile));
        when(farmRepository.findByIdAndFarmerId(farm.getId(), profile.getId()))
                .thenReturn(Optional.of(farm));

        farmService.archive(userId, farm.getId());

        assertThat(farm.getStatus()).isEqualTo(FarmStatus.ARCHIVED);
        verify(farmRepository, never()).saveAndFlush(any());
        verify(farmRepository, never()).delete(any(Farm.class));
        verify(farmRepository, never()).deleteById(any());
    }

    @Test
    void archiveDoesNotRequireActiveProfile() {
        UUID userId = UUID.randomUUID();
        FarmerProfile profile = activeProfile();
        profile.setStatus(FarmerProfileStatus.ARCHIVED);
        Farm farm = activeFarm(profile);
        when(farmerProfileRepository.findByUserId(userId)).thenReturn(Optional.of(profile));
        when(farmRepository.findByIdAndFarmerId(farm.getId(), profile.getId()))
                .thenReturn(Optional.of(farm));
        when(farmRepository.saveAndFlush(any(Farm.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        farmService.archive(userId, farm.getId());

        assertThat(farm.getStatus()).isEqualTo(FarmStatus.ARCHIVED);
        verify(farmRepository).saveAndFlush(farm);
    }

    private FarmRequest request() {
        return request(UUID.randomUUID());
    }

    private FarmRequest request(UUID townshipId) {
        return new FarmRequest(
                "Home Farm", townshipId, new BigDecimal("5.500"), null, null);
    }

    private FarmerProfile activeProfile() {
        FarmerProfile profile = new FarmerProfile(
                new User("farmer@example.com", "hash", UserRole.FARMER));
        profile.setId(UUID.randomUUID());
        profile.setStatus(FarmerProfileStatus.ACTIVE);
        return profile;
    }

    private Township activeTownship() {
        Region region = new Region("Yangon");
        region.setId(UUID.randomUUID());
        Township township = new Township(region, "Hlaing", "လှိုင်", "MMR013040");
        township.setId(UUID.randomUUID());
        township.setStatus(TownshipStatus.ACTIVE);
        return township;
    }

    private Farm activeFarm(FarmerProfile profile) {
        Farm farm = new Farm(profile, activeTownship(), "Home Farm", new BigDecimal("5.500"));
        farm.setId(UUID.randomUUID());
        farm.setCreatedAt(Instant.parse("2026-01-01T00:00:00Z"));
        farm.setUpdatedAt(Instant.parse("2026-01-01T00:00:00Z"));
        farm.setStatus(FarmStatus.ACTIVE);
        return farm;
    }
}
