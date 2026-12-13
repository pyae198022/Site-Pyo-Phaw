package com.agripredict.guide.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Full farmer-facing guide detail: header, crop context, and every child
 * section in one response (stages, calendar, fertilizers, pests, media,
 * sources). Child text is localized the same way as the header.
 */
public record CropGuideDetailResponse(
        UUID id,
        UUID cropId,
        String cropName,
        String title,
        String description,
        String season,
        UUID regionId,
        String regionName,
        String difficultyLevel,
        String language,
        String contentLanguage,
        String status,
        Instant publishedAt,
        Instant lastReviewedAt,
        List<CropGuideStageResponse> stages,
        List<CropCalendarResponse> calendar,
        List<FertilizerGuideResponse> fertilizers,
        List<PestDiseaseGuideResponse> pests,
        List<GuideMediaResponse> media,
        List<GuideSourceResponse> sources) {
}
