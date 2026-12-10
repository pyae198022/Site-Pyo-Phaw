package com.agripredict.location.service;

import com.agripredict.location.dto.RegionResponse;
import com.agripredict.location.dto.TownshipResponse;
import com.agripredict.location.entity.RegionStatus;
import com.agripredict.location.entity.TownshipStatus;
import com.agripredict.location.exception.RegionNotFoundException;
import com.agripredict.location.repository.RegionRepository;
import com.agripredict.location.repository.TownshipRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Read-only lookups for location reference data.
 *
 * <p>Only {@code ACTIVE} regions and townships are exposed. Results are sorted
 * by name at the repository level so ordering is deterministic.</p>
 */
@Service
public class LocationQueryService {

    private final RegionRepository regionRepository;
    private final TownshipRepository townshipRepository;

    public LocationQueryService(
            RegionRepository regionRepository,
            TownshipRepository townshipRepository) {
        this.regionRepository = regionRepository;
        this.townshipRepository = townshipRepository;
    }

    @Transactional(readOnly = true)
    public List<RegionResponse> listActiveRegions() {
        return regionRepository.findByStatusOrderByName(RegionStatus.ACTIVE)
                .stream()
                .map(RegionResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<TownshipResponse> listActiveTownships(UUID regionId) {
        if (!regionRepository.existsById(regionId)) {
            throw new RegionNotFoundException(regionId);
        }

        return townshipRepository
                .findByRegionIdAndStatusOrderByName(regionId, TownshipStatus.ACTIVE)
                .stream()
                .map(TownshipResponse::from)
                .toList();
    }
}
