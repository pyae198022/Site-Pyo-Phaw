package com.agripredict.guide.dto;

import java.util.UUID;

/**
 * Admin view of a cultivation stage (bilingual).
 */
public record CropGuideStageAdminResponse(
        UUID id,
        UUID cropGuideId,
        int stageNumber,
        String stageName,
        String stageNameMm,
        String description,
        String descriptionMm,
        Integer recommendedDurationDays,
        String recommendedActions,
        String recommendedActionsMm,
        String warningNotes,
        String warningNotesMm) {
}
