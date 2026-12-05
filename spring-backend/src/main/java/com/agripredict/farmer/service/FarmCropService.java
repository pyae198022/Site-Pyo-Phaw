package com.agripredict.farmer.service;

import com.agripredict.farmer.dto.FarmCropRequest;
import com.agripredict.farmer.dto.FarmCropResponse;
import com.agripredict.farmer.entity.FarmCrop;
import com.agripredict.farmer.entity.FarmCropStatus;
import com.agripredict.farmer.repository.FarmCropRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class FarmCropService {

    private final FarmCropRepository farmCropRepository;

    public FarmCropService(FarmCropRepository farmCropRepository) {
        this.farmCropRepository = farmCropRepository;
    }

    public FarmCropResponse create(FarmCropRequest request) {
        FarmCrop farmCrop = new FarmCrop(null, null, request.sownAreaAcres);
        farmCrop.setSownAreaAcres(request.sownAreaAcres);
        farmCrop.setSowingDate(request.sowingDate);
        farmCrop.setHarvestDate(request.harvestDate);
        farmCrop.setStatus(FarmCropStatus.PLANNED);
        FarmCrop saved = farmCropRepository.save(farmCrop);
        return new FarmCropResponse(
                saved.getId(),
                saved.getFarmId(),
                saved.getCropId(),
                saved.getCropVarietyId(),
                null, // cropName
                null, // varietyName
                saved.getSownAreaAcres(),
                saved.getSowingDate(),
                saved.getHarvestDate(),
                saved.getStatus().toString(),
                saved.getCreatedAt(),
                saved.getUpdatedAt()
        );
    }

    public List<FarmCropResponse> listByFarm(UUID farmId) {
        return farmCropRepository.findByFarmIdOrderByCreatedAtDesc(farmId).stream()
                .map(f -> new FarmCropResponse(
                        f.getId(),
                        f.getFarmId(),
                        f.getCropId(),
                        f.getCropVarietyId(),
                        null,
                        null,
                        f.getSownAreaAcres(),
                        f.getSowingDate(),
                        f.getHarvestDate(),
                        f.getStatus().toString(),
                        f.getCreatedAt(),
                        f.getUpdatedAt()
                )).collect(Collectors.toList());
    }

    public FarmCropResponse getById(UUID id) {
        return farmCropRepository.findById(id).map(f -> new FarmCropResponse(
                f.getId(),
                f.getFarmId(),
                f.getCropId(),
                f.getCropVarietyId(),
                null,
                null,
                f.getSownAreaAcres(),
                f.getSowingDate(),
                f.getHarvestDate(),
                f.getStatus().toString(),
                f.getCreatedAt(),
                f.getUpdatedAt()
        )).orElse(null);
    }

    public FarmCropResponse update(UUID id, FarmCropRequest request) {
        FarmCrop existing = farmCropRepository.findById(id).orElse(new FarmCrop());
        existing.setSownAreaAcres(request.sownAreaAcres);
        existing.setSowingDate(request.sowingDate);
        existing.setHarvestDate(request.harvestDate);
        FarmCrop saved = farmCropRepository.save(existing);
        return new FarmCropResponse(
                saved.getId(),
                saved.getFarmId(),
                saved.getCropId(),
                saved.getCropVarietyId(),
                null,
                null,
                saved.getSownAreaAcres(),
                saved.getSowingDate(),
                saved.getHarvestDate(),
                saved.getStatus().toString(),
                saved.getCreatedAt(),
                saved.getUpdatedAt()
        );
    }

    public FarmCropResponse changeStatus(UUID id, String newStatus) {
        FarmCrop farmCrop = farmCropRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("FarmCrop not found with id: " + id));
        try {
            farmCrop.setStatus(FarmCropStatus.valueOf(newStatus));
        } catch (IllegalArgumentException e) {
            // ignore invalid status
        }
        FarmCrop saved = farmCropRepository.save(farmCrop);
        return new FarmCropResponse(
                saved.getId(),
                saved.getFarmId(),
                saved.getCropId(),
                saved.getCropVarietyId(),
                null, // cropName
                null, // varietyName
                saved.getSownAreaAcres(),
                saved.getSowingDate(),
                saved.getHarvestDate(),
                saved.getStatus().toString(),
                saved.getCreatedAt(),
                saved.getUpdatedAt()
        );
    }
}