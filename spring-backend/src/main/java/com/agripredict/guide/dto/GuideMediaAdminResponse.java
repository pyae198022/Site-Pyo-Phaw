package com.agripredict.guide.dto;

import java.util.UUID;

/**
 * Admin view of a media reference (bilingual captions).
 */
public record GuideMediaAdminResponse(
        UUID id,
        UUID cropGuideId,
        UUID stageId,
        String mediaType,
        String mediaUrl,
        String caption,
        String captionMm,
        int displayOrder) {
}
