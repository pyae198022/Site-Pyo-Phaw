package com.agripredict.farmer.service;

import com.agripredict.farmer.dto.CropVarietyRequest;
import com.agripredict.farmer.dto.CropVarietyResponse;
import com.agripredict.farmer.entity.CropVariety;
import com.agripredict.farmer.repository.CropRepository;
import com.agripredict.farmer.repository.CropVarietyRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CropVarietyServiceTest {

    @Mock
    private CropVarietyRepository varietyRepository;

    @Mock
    private CropRepository cropRepository;

    @InjectMocks
    private CropVarietyService cropVarietyService;

    @Test
    void createCropVarietyAssignsGeneratedId() {
        UUID cropId = UUID.randomUUID();
        CropVarietyRequest request = new CropVarietyRequest();
        request.setCropId(cropId);
        request.setName("RR29");
        request.setDescription("Improved variety");

        when(cropRepository.findById(cropId))
                .thenReturn(Optional.of(com.agripredict.farmer.entity.Crop.official(
                        UUID.randomUUID(), "Paddy", com.agripredict.farmer.entity.CropStatus.ACTIVE)));
        when(varietyRepository.existsByCropIdAndNameIgnoreCase(cropId, "RR29")).thenReturn(false);
        when(varietyRepository.save(any(CropVariety.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CropVarietyResponse response = cropVarietyService.createCropVariety(request, UUID.randomUUID());

        ArgumentCaptor<CropVariety> captor = ArgumentCaptor.forClass(CropVariety.class);
        verify(varietyRepository).save(captor.capture());
        CropVariety saved = captor.getValue();

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getCropId()).isEqualTo(cropId);
        assertThat(saved.getName()).isEqualTo("RR29");
        assertThat(saved.getStatus()).isEqualTo("ACTIVE");
        assertThat(saved.getCropType()).isEqualTo("OFFICIAL");
        assertThat(response.getId()).isEqualTo(saved.getId());
    }

    @Test
    void updateCropVarietyWithSameCropIdSucceeds() {
        UUID varietyId = UUID.randomUUID();
        UUID cropId = UUID.randomUUID();

        CropVariety existing = new CropVariety(cropId, "RR29", "Old description");
        existing.setId(varietyId);

        CropVarietyRequest request = new CropVarietyRequest();
        request.setCropId(cropId);
        request.setName("RR29 Updated");
        request.setDescription("Updated description");

        when(varietyRepository.findById(varietyId)).thenReturn(Optional.of(existing));
        when(varietyRepository.existsByCropIdAndNameIgnoreCaseAndIdNot(cropId, "RR29 Updated", varietyId))
                .thenReturn(false);
        when(varietyRepository.save(any(CropVariety.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CropVarietyResponse response = cropVarietyService.updateCropVariety(varietyId, request);

        ArgumentCaptor<CropVariety> captor = ArgumentCaptor.forClass(CropVariety.class);
        verify(varietyRepository).save(captor.capture());
        CropVariety saved = captor.getValue();

        assertThat(saved.getCropId()).isEqualTo(cropId);
        assertThat(saved.getName()).isEqualTo("RR29 Updated");
        assertThat(saved.getDescription()).isEqualTo("Updated description");
        assertThat(response.getName()).isEqualTo("RR29 Updated");
        assertThat(response.getCropId()).isEqualTo(cropId);
    }

    @Test
    void updateCropVarietyWithChangedCropIdIsRejected() {
        UUID varietyId = UUID.randomUUID();
        UUID originalCropId = UUID.randomUUID();
        UUID differentCropId = UUID.randomUUID();

        CropVariety existing = new CropVariety(originalCropId, "RR29", "description");
        existing.setId(varietyId);

        CropVarietyRequest request = new CropVarietyRequest();
        request.setCropId(differentCropId);
        request.setName("RR29");
        request.setDescription("description");

        when(varietyRepository.findById(varietyId)).thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> cropVarietyService.updateCropVariety(varietyId, request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("cropId must not be changed");

        verify(varietyRepository, org.mockito.Mockito.never()).save(any(CropVariety.class));
    }

    @Test
    void updateCropVarietyNotFoundThrowsEntityNotFound() {
        UUID varietyId = UUID.randomUUID();

        when(varietyRepository.findById(varietyId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> cropVarietyService.updateCropVariety(varietyId, new CropVarietyRequest()))
                .isInstanceOf(jakarta.persistence.EntityNotFoundException.class);
    }
}
