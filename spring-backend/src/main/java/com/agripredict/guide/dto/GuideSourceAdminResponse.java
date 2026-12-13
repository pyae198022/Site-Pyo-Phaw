package com.agripredict.guide.dto;

import java.time.Instant;
import java.util.UUID;

/**
 * Admin view of a guide source reference.
 */
public record GuideSourceAdminResponse(
        UUID id,
        UUID cropGuideId,
        String organizationName,
        String documentTitle,
        String sourceUrl,
        Integer publicationYear,
        String referenceNotes,
        String language,
        Instant createdAt) {
}
