package com.agripredict.farmer.service;

import com.agripredict.farmer.dto.MyCropResponse;
import com.agripredict.farmer.entity.Crop;
import com.agripredict.farmer.entity.CropStatus;
import com.agripredict.farmer.entity.Farm;
import com.agripredict.farmer.entity.FarmCropStatus;
import com.agripredict.farmer.repository.CropRepository;
import com.agripredict.farmer.repository.FarmCropRepository;
import com.agripredict.farmer.repository.FarmRepository;
import com.agripredict.farmer.repository.FarmerProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

/**
 * Read service for the authenticated farmer's own crops.
 *
 * <p>Combines two sources the cultivation-guides page personalizes with:</p>
 * <ul>
 *   <li><b>Planting crops</b> — farm-crop rows on any of the farmer's farms
 *   with status {@link FarmCropStatus#PLANNED} or
 *   {@link FarmCropStatus#GROWING} (harvested/cancelled crops are
 *   excluded);</li>
 *   <li><b>Profile crops</b> — active custom crops the farmer added under
 *   their own profile ({@code crops.farmer_id}).</li>
 * </ul>
 *
 * <p>Users without a farmer profile simply get an empty list.</p>
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MyCropService {

    private static final Set<FarmCropStatus> PLANTING_STATUSES =
            EnumSet.of(FarmCropStatus.PLANNED, FarmCropStatus.GROWING);

    private final FarmerProfileRepository farmerProfileRepository;
    private final FarmRepository farmRepository;
    private final FarmCropRepository farmCropRepository;
    private final CropRepository cropRepository;

    public List<MyCropResponse> listForUser(UUID userId) {
        var profile = farmerProfileRepository.findByUserId(userId).orElse(null);
        if (profile == null) {
            return List.of();
        }

        List<UUID> farmIds = farmRepository.findByFarmerId(profile.getId()).stream()
                .map(Farm::getId)
                .toList();

        Set<UUID> plantedIds = farmIds.isEmpty()
                ? Set.of()
                : farmCropRepository.findByFarm_IdInAndStatusIn(farmIds, PLANTING_STATUSES)
                        .stream()
                        .map(farmCrop -> farmCrop.getCrop().getId())
                        .collect(java.util.stream.Collectors.toSet());

        Set<UUID> profileCropIds = cropRepository.findAllByFarmerId(profile.getId()).stream()
                .filter(crop -> crop.getStatus() == CropStatus.ACTIVE)
                .map(Crop::getId)
                .collect(java.util.stream.Collectors.toSet());

        Set<UUID> allIds = new LinkedHashSet<>(plantedIds);
        allIds.addAll(profileCropIds);
        if (allIds.isEmpty()) {
            return List.of();
        }

        Map<UUID, Crop> cropsById = new HashMap<>();
        cropRepository.findAllById(allIds).forEach(crop -> cropsById.put(crop.getId(), crop));

        return allIds.stream()
                .map(cropsById::get)
                .filter(Objects::nonNull)
                .map(crop -> new MyCropResponse(
                        crop.getId(),
                        crop.getName(),
                        plantedIds.contains(crop.getId()),
                        profileCropIds.contains(crop.getId())))
                .sorted(Comparator.comparing(MyCropResponse::planted).reversed()
                        .thenComparing(response -> response.name().toLowerCase(Locale.ROOT)))
                .toList();
    }
}
