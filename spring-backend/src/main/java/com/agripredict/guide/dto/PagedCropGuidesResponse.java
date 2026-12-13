package com.agripredict.guide.dto;

import java.util.List;

/**
 * Paged farmer-facing guide list. Shaped like
 * {@link com.agripredict.farmer.dto.PredictionHistoryResponse}.
 */
public record PagedCropGuidesResponse(
        List<CropGuideSummaryResponse> items,
        int page,
        int size,
        long totalElements,
        int totalPages) {
}
