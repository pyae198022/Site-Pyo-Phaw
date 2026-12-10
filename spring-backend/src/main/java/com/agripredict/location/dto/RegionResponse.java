package com.agripredict.location.dto;

import com.agripredict.location.entity.Region;

import java.util.UUID;

/**
 * Read-only public representation of a {@link Region}. Entities are never
 * exposed directly.
 */
public record RegionResponse(
        UUID id,
        String name
) {

    public static RegionResponse from(Region region) {
        return new RegionResponse(
                region.getId(),
                region.getName()
        );
    }
}
