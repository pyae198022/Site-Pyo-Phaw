package com.agripredict.guide.dto;

import java.time.Instant;
import java.util.UUID;

/**
 * Admin view of a guide: bilingual columns plus workflow fields
 * (status, reviewedBy, publishedAt) and timestamps.
 */
public record CropGuideAdminResponse(
        UUID id,
        UUID cropId,
        String cropName,
        String title,
        String titleMm,
        String description,
        String descriptionMm,
        String season,
        UUID regionId,
        String regionName,
        String language,
        String difficultyLevel,
        String status,
        String reviewedBy,
        Instant publishedAt,
        Instant lastReviewedAt,
        Instant createdAt,
        Instant updatedAt) {
}
