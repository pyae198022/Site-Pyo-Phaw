package com.agripredict.guide.dto;

import java.util.UUID;

/**
 * Media reference for farmer-facing responses (external URL only).
 */
public record GuideMediaResponse(
        UUID id,
        UUID stageId,
        String mediaType,
        String mediaUrl,
        String caption,
        int displayOrder) {
}
