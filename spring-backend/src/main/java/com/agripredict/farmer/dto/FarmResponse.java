package com.agripredict.farmer.dto;

import com.agripredict.farmer.entity.Farm;
import com.agripredict.farmer.entity.FarmStatus;
import com.agripredict.location.entity.Region;
import com.agripredict.location.entity.Township;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Public representation of a farm. Intentionally excludes {@code farmerId}
 * and any internal/security information; the owner is implied by the
 * authenticated caller.
 *
 * <p>Relationships are read inside the service transaction so lazy loading is
 * safe and N+1 queries are avoided on list/detail through the repository fetch
 * graph.</p>
 */
public record FarmResponse(
        UUID id,
        String name,
        BigDecimal areaAcres,
        BigDecimal latitude,
        BigDecimal longitude,
        FarmStatus status,
        UUID townshipId,
        String townshipName,
        String townshipNameMm,
        UUID regionId,
        String regionName,
        Instant createdAt,
        Instant updatedAt) {

    public static FarmResponse from(Farm farm) {
        Township township = farm.getTownship();
        Region region = township.getRegion();
        return new FarmResponse(
                farm.getId(),
                farm.getName(),
                farm.getAreaAcres(),
                farm.getLatitude(),
                farm.getLongitude(),
                farm.getStatus(),
                township.getId(),
                township.getName(),
                township.getNameMm(),
                region.getId(),
                region.getName(),
                farm.getCreatedAt(),
                farm.getUpdatedAt());
    }
}
