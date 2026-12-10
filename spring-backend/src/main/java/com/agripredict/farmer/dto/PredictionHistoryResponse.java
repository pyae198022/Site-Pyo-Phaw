package com.agripredict.farmer.dto;

import java.util.List;

/**
 * Paginated, farmer-scoped prediction history response.
 */
public record PredictionHistoryResponse(
        List<PredictionHistoryItem> items,
        int page,
        int size,
        long totalElements,
        int totalPages) {
}
