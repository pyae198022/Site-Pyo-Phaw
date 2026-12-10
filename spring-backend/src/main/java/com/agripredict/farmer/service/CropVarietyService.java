package com.agripredict.farmer.service;

import com.agripredict.farmer.dto.CropVarietyRequest;
import com.agripredict.farmer.dto.CropVarietyResponse;
import com.agripredict.farmer.entity.Crop;
import com.agripredict.farmer.entity.CropType;
import com.agripredict.farmer.entity.CropVariety;
import com.agripredict.farmer.exception.DuplicateVarietyNameException;
import com.agripredict.farmer.repository.CropRepository;
import com.agripredict.farmer.repository.CropVarietyRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class CropVarietyService {

    private final CropVarietyRepository varietyRepository;
    private final CropRepository cropRepository;

    public CropVarietyResponse createCropVariety(CropVarietyRequest request, UUID currentUser) {
        Crop crop = cropRepository.findById(request.getCropId())
                .orElseThrow(() -> new EntityNotFoundException("Crop with id " + request.getCropId() + " not found"));

        // DB constraint chk_crop_varieties_crop_type enforces OFFICIAL-only;
        // variety creation for CUSTOM crops will be rejected at DB level.

        if (varietyRepository.existsByCropIdAndNameIgnoreCase(request.getCropId(), request.getName())) {
            throw new DuplicateVarietyNameException("Variety name must be unique within the crop.");
        }

        CropVariety variety = new CropVariety();
        variety.setId(UUID.randomUUID());
        variety.setCropId(request.getCropId());
        variety.setName(request.getName());
        variety.setDescription(request.getDescription());
        variety.setStatus("ACTIVE");
        variety.setCropType("OFFICIAL");
        variety.setCreatedAt(Instant.now());
        variety.setUpdatedAt(Instant.now());

        varietyRepository.save(variety);

        return convertToResponse(variety);
    }

    public CropVarietyResponse updateCropVariety(UUID id, CropVarietyRequest request) {
        CropVariety existing = varietyRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Variety with id " + id + " not found"));

        if (!request.getCropId().equals(existing.getCropId())) {
            throw new IllegalArgumentException("cropId must not be changed. Requested: " + request.getCropId() + ", Variety Crop ID: " + existing.getCropId());
        }

        if (varietyRepository.existsByCropIdAndNameIgnoreCaseAndIdNot(request.getCropId(), request.getName(), id)) {
            throw new DuplicateVarietyNameException("Variety name must be unique within the crop.");
        }

        existing.setName(request.getName());
        existing.setDescription(request.getDescription());
        existing.setUpdatedAt(Instant.now());

        varietyRepository.save(existing);

        return convertToResponse(existing);
    }

    public CropVarietyResponse changeVarietyStatus(UUID id, String status) {
        CropVariety variety = varietyRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Variety with id " + id + " not found"));

        if ("INACTIVE".equals(status)) {
            if (varietyRepository.existsByFarmCropVarietyIdAndCropId(id, variety.getCropId())) {
                throw new IllegalStateException("Cannot deactivate variety: referenced by active farm crops.");
            }
        }

        variety.setStatus(status);
        variety.setUpdatedAt(Instant.now());

        varietyRepository.save(variety);

        return convertToResponse(variety);
    }

    public java.util.List<CropVarietyResponse> listVarieties(UUID cropId, String status, String role) {
        if ("FARMER".equals(role)) {
            if (cropId != null) {
                return varietyRepository.findAllByCropIdAndStatusOrderByName(cropId, status)
                        .stream()
                        .filter(v -> "ACTIVE".equals(v.getStatus()))
                        .map(this::convertToResponse)
                        .toList();
            }
            return varietyRepository.findAllByStatusOrderByName("ACTIVE")
                    .stream()
                    .map(this::convertToResponse)
                    .toList();
        } else {
            if (cropId != null) {
                return varietyRepository.findAllByCropIdAndStatusOrderByName(cropId, status)
                        .stream()
                        .map(this::convertToResponse)
                        .toList();
            }
            return varietyRepository.findAllByStatusOrderByName(status)
                    .stream()
                    .map(this::convertToResponse)
                    .toList();
        }
    }

    public CropVarietyResponse getVarietyById(UUID id) {
        CropVariety variety = varietyRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Variety with id " + id + " not found"));
        return convertToResponse(variety);
    }

    private CropVarietyResponse convertToResponse(CropVariety variety) {
        return new CropVarietyResponse(
                variety.getId(),
                variety.getCropId(),
                variety.getName(),
                variety.getDescription(),
                variety.getStatus(),
                variety.getCropType(),
                variety.getCreatedAt(),
                variety.getUpdatedAt()
        );
    }
}