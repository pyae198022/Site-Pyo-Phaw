package com.agripredict.guide.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Create request for a cultivation stage (admin only).
 */
public record CropGuideStageRequest(
        @NotNull(message = "stageNumber is required")
        @Min(value = 1, message = "stageNumber must be at least 1")
        Integer stageNumber,

        @NotBlank(message = "stageName is required")
        @Size(max = 150, message = "stageName must be at most 150 characters")
        String stageName,

        @Size(max = 150, message = "stageNameMm must be at most 150 characters")
        String stageNameMm,

        @NotBlank(message = "description is required")
        String description,

        String descriptionMm,

        @Min(value = 1, message = "recommendedDurationDays must be at least 1")
        @Max(value = 365, message = "recommendedDurationDays must be at most 365")
        Integer recommendedDurationDays,

        @NotBlank(message = "recommendedActions is required")
        String recommendedActions,

        String recommendedActionsMm,

        String warningNotes,

        String warningNotesMm) {
}
