package com.agripredict.guide.dto;

import java.util.UUID;

/**
 * Localized calendar activity for farmer-facing responses.
 */
public record CropCalendarResponse(
        UUID id,
        String activityName,
        String season,
        UUID regionId,
        int startMonth,
        int endMonth,
        String description) {
}
