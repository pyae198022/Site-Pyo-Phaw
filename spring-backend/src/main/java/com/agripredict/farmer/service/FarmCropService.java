package com.agripredict.farmer.service;

import com.agripredict.farmer.dto.FarmCropRequest;
import com.agripredict.farmer.dto.FarmCropResponse;
import com.agripredict.farmer.entity.Crop;
import com.agripredict.farmer.entity.CropStatus;
import com.agripredict.farmer.entity.CropVariety;
import com.agripredict.farmer.entity.FarmCrop;
import com.agripredict.farmer.entity.FarmCropStatus;
import com.agripredict.farmer.entity.Farm;
import com.agripredict.farmer.exception.CropNotFoundException;
import com.agripredict.farmer.exception.CropNotActiveException;
import com.agripredict.farmer.exception.CropVarietyMismatchException;
import com.agripredict.farmer.exception.FarmNotFoundException;
import com.agripredict.farmer.repository.CropRepository;
import com.agripredict.farmer.repository.CropVarietyRepository;
import com.agripredict.farmer.repository.FarmCropRepository;
import com.agripredict.farmer.repository.FarmRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import com.agripredict.auth.security.CustomUserDetails;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class FarmCropService {

    private final FarmCropRepository farmCropRepository;
    private final FarmRepository farmRepository;
    private final CropRepository cropRepository;
    private final CropVarietyRepository cropVarietyRepository;

    public FarmCropService(FarmCropRepository farmCropRepository,
                           FarmRepository farmRepository,
                           CropRepository cropRepository,
                           CropVarietyRepository cropVarietyRepository) {
        this.farmCropRepository = farmCropRepository;
        this.farmRepository = farmRepository;
        this.cropRepository = cropRepository;
        this.cropVarietyRepository = cropVarietyRepository;
    }

    public FarmCropResponse create(@AuthenticationPrincipal CustomUserDetails principal,
                                   FarmCropRequest request) {
        UUID farmerProfileId = principal.getFarmerProfileId();
        if (farmerProfileId == null) {
            throw new SecurityException("Farmer profile not found for authenticated user");
        }

        // Validate that the farm belongs to the authenticated farmer
        UUID farmId = request.farmId;
        if (farmId == null) {
            throw new IllegalArgumentException("farmId is required");
        }
        Farm farm = farmRepository.findByIdAndFarmerId(farmId, farmerProfileId)
                .orElseThrow(() -> new SecurityException(
                        "Farm not found or does not belong to authenticated farmer"));

        // Resolve and validate the requested crop
        Crop crop = cropRepository.findById(request.cropId)
                .orElseThrow(() -> new CropNotFoundException(request.cropId));
        if (crop.getStatus() != CropStatus.ACTIVE) {
            throw new CropNotActiveException(request.cropId);
        }

        // Validate optional crop variety belongs to the same crop
        CropVariety variety = null;
        if (request.cropVarietyId != null) {
            variety = cropVarietyRepository.findById(request.cropVarietyId)
                    .orElseThrow(() -> new CropVarietyMismatchException(
                            request.cropVarietyId, request.cropId));
            if (!variety.getCropId().equals(request.cropId)) {
                throw new CropVarietyMismatchException(
                        request.cropVarietyId, request.cropId);
            }
        }

        FarmCrop farmCrop = new FarmCrop(farm, crop, request.sownAreaAcres);
        farmCrop.setCropVariety(variety);
        farmCrop.setSownAreaAcres(request.sownAreaAcres);
        farmCrop.setSowingDate(request.sowingDate);
        farmCrop.setHarvestDate(request.harvestDate);
        farmCrop.setStatus(FarmCropStatus.PLANNED);
        FarmCrop saved = farmCropRepository.save(farmCrop);
        return toResponse(saved);
    }

    public List<FarmCropResponse> listByFarm(@AuthenticationPrincipal CustomUserDetails principal,
                                             UUID farmId) {
        UUID farmerProfileId = principal.getFarmerProfileId();
        if (farmerProfileId == null) {
            throw new SecurityException("Farmer profile not found for authenticated user");
        }
        // Validate that the farm belongs to the authenticated farmer.
        // Not-found and not-owned are intentionally indistinguishable (404).
        farmRepository.findByIdAndFarmerId(farmId, farmerProfileId)
                .orElseThrow(() -> new FarmNotFoundException(farmId));

        return farmCropRepository.findByFarm_IdOrderByCreatedAtDesc(farmId).stream()
                .map(this::toResponse).collect(Collectors.toList());
    }

    public FarmCropResponse getById(@AuthenticationPrincipal CustomUserDetails principal,
                                    UUID id) {
        UUID farmerProfileId = principal.getFarmerProfileId();
        if (farmerProfileId == null) {
            throw new SecurityException("Farmer profile not found for authenticated user");
        }
        // First find the farm crop, then verify ownership through its farm
        FarmCrop farmCrop = farmCropRepository.findById(id)
                .orElseThrow(() -> new FarmNotFoundException(id));

        // Verify the farm belongs to the authenticated farmer
        farmRepository.findByIdAndFarmerId(farmCrop.getFarm().getId(), farmerProfileId)
                .orElseThrow(() -> new SecurityException(
                        "FarmCrop does not belong to authenticated farmer"));

        return toResponse(farmCrop);
    }

    public FarmCropResponse update(@AuthenticationPrincipal CustomUserDetails principal,
                                   UUID id, FarmCropRequest request) {
        UUID farmerProfileId = principal.getFarmerProfileId();
        if (farmerProfileId == null) {
            throw new SecurityException("Farmer profile not found for authenticated user");
        }
        // First find the farm crop, then verify ownership
        FarmCrop existing = farmCropRepository.findById(id)
                .orElseThrow(() -> new FarmNotFoundException(id));

        // Verify the farm belongs to the authenticated farmer
        farmRepository.findByIdAndFarmerId(existing.getFarm().getId(), farmerProfileId)
                .orElseThrow(() -> new SecurityException(
                        "FarmCrop does not belong to authenticated farmer"));

        // Resolve optional crop variety; omitted/null preserves the existing association.
        // The variety must belong to this FarmCrop's crop.
        if (request.cropVarietyId != null) {
            CropVariety variety = cropVarietyRepository.findById(request.cropVarietyId)
                    .orElseThrow(() -> new CropVarietyMismatchException(
                            request.cropVarietyId, existing.getCropId()));
            if (!variety.getCropId().equals(existing.getCropId())) {
                throw new CropVarietyMismatchException(
                        request.cropVarietyId, existing.getCropId());
            }
            existing.setCropVariety(variety);
        }

        existing.setSownAreaAcres(request.sownAreaAcres);
        existing.setSowingDate(request.sowingDate);
        existing.setHarvestDate(request.harvestDate);
        FarmCrop saved = farmCropRepository.save(existing);
        return toResponse(saved);
    }

    public FarmCropResponse changeStatus(@AuthenticationPrincipal CustomUserDetails principal,
                                         UUID id, String newStatus) {
        UUID farmerProfileId = principal.getFarmerProfileId();
        if (farmerProfileId == null) {
            throw new SecurityException("Farmer profile not found for authenticated user");
        }
        FarmCrop farmCrop = farmCropRepository.findById(id)
                .orElseThrow(() -> new FarmNotFoundException(id));

        // Verify the farm belongs to the authenticated farmer
        farmRepository.findByIdAndFarmerId(farmCrop.getFarm().getId(), farmerProfileId)
                .orElseThrow(() -> new SecurityException(
                        "FarmCrop does not belong to authenticated farmer"));

        try {
            farmCrop.setStatus(FarmCropStatus.valueOf(newStatus));
        } catch (IllegalArgumentException e) {
            // ignore invalid status
        }
        FarmCrop saved = farmCropRepository.save(farmCrop);
        return toResponse(saved);
    }

    private FarmCropResponse toResponse(FarmCrop farmCrop) {
        return new FarmCropResponse(
                farmCrop.getId(),
                farmCrop.getFarmId(),
                farmCrop.getCropId(),
                farmCrop.getCropVarietyId(),
                farmCrop.getCrop() != null ? farmCrop.getCrop().getName() : null,
                farmCrop.getCropVariety() != null ? farmCrop.getCropVariety().getName() : null,
                farmCrop.getSownAreaAcres(),
                farmCrop.getSowingDate(),
                farmCrop.getHarvestDate(),
                farmCrop.getStatus().toString(),
                farmCrop.getCreatedAt(),
                farmCrop.getUpdatedAt()
        );
    }
}