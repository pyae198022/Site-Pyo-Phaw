package com.agripredict.guide.dto;

import java.util.List;
import java.util.UUID;

/**
 * Admin detail view of a guide: bilingual header plus every child section so
 * draft content can be reviewed before publishing.
 */
public record CropGuideAdminDetailResponse(
        CropGuideAdminResponse guide,
        List<CropGuideStageAdminResponse> stages,
        List<CropCalendarAdminResponse> calendar,
        List<FertilizerGuideAdminResponse> fertilizers,
        List<PestDiseaseGuideAdminResponse> pests,
        List<GuideMediaAdminResponse> media,
        List<GuideSourceAdminResponse> sources) {
}
