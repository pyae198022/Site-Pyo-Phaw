package com.agripredict.location.dto;

import com.agripredict.location.entity.Township;

import java.util.UUID;

/**
 * Read-only public representation of a {@link Township}. The region is omitted
 * because township lookups are already scoped by {@code regionId}.
 */
public record TownshipResponse(
        UUID id,
        String name,
        String nameMm
) {

    public static TownshipResponse from(Township township) {
        return new TownshipResponse(
                township.getId(),
                township.getName(),
                township.getNameMm()
        );
    }
}
