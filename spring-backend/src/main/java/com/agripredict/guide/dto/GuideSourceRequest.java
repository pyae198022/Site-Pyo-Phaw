package com.agripredict.guide.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

/**
 * Create request for a guide source reference (admin only).
 * Sources are shown to farmers alongside published guides.
 */
public record GuideSourceRequest(
        @NotBlank(message = "organizationName is required")
        @Size(max = 200, message = "organizationName must be at most 200 characters")
        String organizationName,

        @NotBlank(message = "documentTitle is required")
        @Size(max = 300, message = "documentTitle must be at most 300 characters")
        String documentTitle,

        @Size(max = 500, message = "sourceUrl must be at most 500 characters")
        String sourceUrl,

        @Min(value = 1900, message = "publicationYear must be 1900 or later")
        @Max(value = 2100, message = "publicationYear must be 2100 or earlier")
        Integer publicationYear,

        String referenceNotes,

        @NotNull(message = "language is required")
        com.agripredict.guide.entity.GuideLanguage language) {
}
