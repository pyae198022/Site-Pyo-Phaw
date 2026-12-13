package com.agripredict.guide.dto;

import java.util.UUID;

/**
 * Admin view of a fertilizer guidance row (bilingual).
 */
public record FertilizerGuideAdminResponse(
        UUID id,
        UUID cropGuideId,
        String fertilizerName,
        String fertilizerNameMm,
        String fertilizerType,
        String growthStage,
        String growthStageMm,
        String applicationMethod,
        String applicationMethodMm,
        String dosageGuidance,
        String dosageGuidanceMm,
        String warningNotes,
        String warningNotesMm,
        UUID sourceReferenceId) {
}
