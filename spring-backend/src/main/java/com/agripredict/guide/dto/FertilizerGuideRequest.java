package com.agripredict.guide.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Create request for a fertilizer guidance row (admin only).
 * Dosage fields are free text and must not contain invented rates.
 */
public record FertilizerGuideRequest(
        @NotBlank(message = "fertilizerName is required")
        @Size(max = 150, message = "fertilizerName must be at most 150 characters")
        String fertilizerName,

        @Size(max = 150, message = "fertilizerNameMm must be at most 150 characters")
        String fertilizerNameMm,

        @NotNull(message = "fertilizerType is required")
        com.agripredict.guide.entity.FertilizerType fertilizerType,

        @NotBlank(message = "growthStage is required")
        @Size(max = 150, message = "growthStage must be at most 150 characters")
        String growthStage,

        @Size(max = 150, message = "growthStageMm must be at most 150 characters")
        String growthStageMm,

        @NotBlank(message = "applicationMethod is required")
        String applicationMethod,

        String applicationMethodMm,

        String dosageGuidance,

        String dosageGuidanceMm,

        String warningNotes,

        String warningNotesMm,

        java.util.UUID sourceReferenceId) {
}
