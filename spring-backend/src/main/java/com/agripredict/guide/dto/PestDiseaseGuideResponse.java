package com.agripredict.guide.dto;

import java.util.UUID;

/**
 * Localized pest/disease guidance for farmer-facing responses.
 * IPM-first: prevention and treatment are always present; pesticide guidance
 * may be null when no safe chemical advice is recorded.
 */
public record PestDiseaseGuideResponse(
        UUID id,
        String name,
        String type,
        String severityLevel,
        String symptoms,
        String preventionMethods,
        String treatmentMethods,
        String pesticideGuidance) {
}
