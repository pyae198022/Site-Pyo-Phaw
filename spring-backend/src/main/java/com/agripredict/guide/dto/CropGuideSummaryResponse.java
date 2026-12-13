package com.agripredict.guide.dto;

import java.time.Instant;
import java.util.UUID;

/**
 * Summary row for the farmer-facing guide list. Text fields are already
 * localized by the service (Myanmar-first with explicit English fallback).
 *
 * @param contentLanguage which language the localized text was taken from
 *                       ({@code MYANMAR} or {@code ENGLISH})
 */
public record CropGuideSummaryResponse(
        UUID id,
        UUID cropId,
        String cropName,
        String title,
        String description,
        String season,
        UUID regionId,
        String regionName,
        String difficultyLevel,
        String contentLanguage,
        Instant publishedAt,
        Instant lastReviewedAt) {
}
