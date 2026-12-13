package com.agripredict.guide.dto;

import java.util.UUID;

/**
 * Localized fertilizer guidance for farmer-facing responses.
 */
public record FertilizerGuideResponse(
        UUID id,
        String fertilizerName,
        String fertilizerType,
        String growthStage,
        String applicationMethod,
        String dosageGuidance,
        String warningNotes) {
}
