package com.agripredict.guide.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

/**
 * Create/update request for a cultivation guide (admin only).
 * Bilingual fields are stored as-is; no localization happens on write.
 */
public record CropGuideRequest(
        @NotNull(message = "cropId is required")
        UUID cropId,

        @NotBlank(message = "title is required")
        @Size(max = 200, message = "title must be at most 200 characters")
        String title,

        @Size(max = 200, message = "titleMm must be at most 200 characters")
        String titleMm,

        @NotBlank(message = "description is required")
        String description,

        String descriptionMm,

        @NotNull(message = "season is required")
        com.agripredict.guide.entity.GuideSeason season,

        UUID regionId,

        @NotNull(message = "language is required")
        com.agripredict.guide.entity.GuideLanguage language,

        @NotNull(message = "difficultyLevel is required")
        com.agripredict.guide.entity.GuideDifficultyLevel difficultyLevel) {
}
