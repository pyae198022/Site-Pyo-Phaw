package com.agripredict.guide.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

/**
 * Create request for a pest/disease guidance row (admin only).
 * IPM-first content: prevention and treatment are required. Pesticide
 * guidance is optional and must never contain invented application rates.
 */
public record PestDiseaseGuideRequest(
        @NotBlank(message = "name is required")
        @Size(max = 150, message = "name must be at most 150 characters")
        String name,

        @Size(max = 150, message = "nameMm must be at most 150 characters")
        String nameMm,

        @NotNull(message = "type is required")
        com.agripredict.guide.entity.PestDiseaseType type,

        @NotBlank(message = "symptoms is required")
        String symptoms,

        String symptomsMm,

        @NotBlank(message = "preventionMethods is required")
        String preventionMethods,

        String preventionMethodsMm,

        @NotBlank(message = "treatmentMethods is required")
        String treatmentMethods,

        String treatmentMethodsMm,

        @NotNull(message = "severityLevel is required")
        com.agripredict.guide.entity.SeverityLevel severityLevel,

        String pesticideGuidance,

        String pesticideGuidanceMm,

        UUID sourceReferenceId) {
}
