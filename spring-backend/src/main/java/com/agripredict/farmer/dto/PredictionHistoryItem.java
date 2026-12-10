package com.agripredict.farmer.dto;

import com.agripredict.farmer.enumeration.PredictionStatus;
import com.agripredict.farmer.enumeration.PredictionType;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * One page item of a farmer's prediction history. Snapshots are returned as
 * parsed JSON objects (already stored as JSONB server side).
 */
public record PredictionHistoryItem(
        UUID id,
        PredictionType predictionType,
        PredictionStatus status,
        UUID farmId,
        String modelVariant,
        Instant createdAt,
        Instant completedAt,
        int retryCount,
        String errorCode,
        String errorMessage,
        Map<String, Object> inputSnapshot,
        Map<String, Object> resultSnapshot) {
}
