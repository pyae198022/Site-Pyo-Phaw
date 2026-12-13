package com.agripredict.guide.dto;

import java.util.UUID;

/**
 * Localized cultivation stage for farmer-facing responses.
 */
public record CropGuideStageResponse(
        UUID id,
        int stageNumber,
        String stageName,
        String description,
        Integer recommendedDurationDays,
        String recommendedActions,
        String warningNotes) {
}
