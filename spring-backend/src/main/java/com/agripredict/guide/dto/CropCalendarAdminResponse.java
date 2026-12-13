package com.agripredict.guide.dto;

import java.util.UUID;

/**
 * Admin view of a calendar activity (bilingual).
 */
public record CropCalendarAdminResponse(
        UUID id,
        UUID cropGuideId,
        UUID regionId,
        String season,
        String activityName,
        String activityNameMm,
        int startMonth,
        int endMonth,
        String description,
        String descriptionMm) {
}
