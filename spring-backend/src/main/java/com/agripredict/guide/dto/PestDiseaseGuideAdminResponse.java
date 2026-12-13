package com.agripredict.guide.dto;

import java.util.UUID;

/**
 * Admin view of a pest/disease guidance row (bilingual).
 */
public record PestDiseaseGuideAdminResponse(
        UUID id,
        UUID cropGuideId,
        String name,
        String nameMm,
        String type,
        String symptoms,
        String symptomsMm,
        String preventionMethods,
        String preventionMethodsMm,
        String treatmentMethods,
        String treatmentMethodsMm,
        String severityLevel,
        String pesticideGuidance,
        String pesticideGuidanceMm,
        UUID sourceReferenceId) {
}
