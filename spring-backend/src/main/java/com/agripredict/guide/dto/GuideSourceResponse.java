package com.agripredict.guide.dto;

import java.util.UUID;

/**
 * Source reference for farmer-facing responses. Always shown with published
 * guides so readers can trace the content.
 */
public record GuideSourceResponse(
        UUID id,
        String organizationName,
        String documentTitle,
        String sourceUrl,
        Integer publicationYear,
        String referenceNotes) {
}
