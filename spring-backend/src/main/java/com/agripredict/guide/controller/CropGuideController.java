package com.agripredict.guide.controller;

import com.agripredict.guide.dto.CropCalendarResponse;
import com.agripredict.guide.dto.CropGuideDetailResponse;
import com.agripredict.guide.dto.CropGuideStageResponse;
import com.agripredict.guide.dto.FertilizerGuideResponse;
import com.agripredict.guide.dto.PagedCropGuidesResponse;
import com.agripredict.guide.dto.PestDiseaseGuideResponse;
import com.agripredict.guide.entity.GuideSeason;
import com.agripredict.guide.service.CropGuideService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/**
 * Farmer-facing cultivation-guide endpoints.
 *
 * <p>Protected by the general {@code /api/v1/** → authenticated()} rule in
 * {@link com.agripredict.config.SecurityConfig}. Only published guides are
 * returned; text is localized Myanmar-first ({@code lang} defaults to
 * {@code my}) with explicit English fallback.</p>
 */
@RestController
@RequestMapping("/api/v1/crop-guides")
@RequiredArgsConstructor
public class CropGuideController {

    private final CropGuideService cropGuideService;

    @GetMapping
    public PagedCropGuidesResponse listGuides(
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) UUID cropId,
            @RequestParam(required = false) GuideSeason season,
            @RequestParam(required = false) UUID regionId,
            @RequestParam(name = "lang", defaultValue = "my") String lang,
            @RequestParam(required = false) List<UUID> cropIds) {
        return cropGuideService.searchGuides(
                cropId, season, regionId, search, page, size, lang, cropIds);
    }

    @GetMapping("/{guideId}")
    public CropGuideDetailResponse getGuide(
            @PathVariable UUID guideId,
            @RequestParam(name = "lang", defaultValue = "my") String lang) {
        return cropGuideService.getGuideDetail(guideId, lang);
    }

    @GetMapping("/{guideId}/stages")
    public List<CropGuideStageResponse> getStages(
            @PathVariable UUID guideId,
            @RequestParam(name = "lang", defaultValue = "my") String lang) {
        return cropGuideService.getStages(guideId, lang);
    }

    @GetMapping("/{guideId}/calendar")
    public List<CropCalendarResponse> getCalendar(
            @PathVariable UUID guideId,
            @RequestParam(name = "lang", defaultValue = "my") String lang) {
        return cropGuideService.getCalendar(guideId, lang);
    }

    @GetMapping("/{guideId}/pests")
    public List<PestDiseaseGuideResponse> getPests(
            @PathVariable UUID guideId,
            @RequestParam(name = "lang", defaultValue = "my") String lang) {
        return cropGuideService.getPests(guideId, lang);
    }

    @GetMapping("/{guideId}/fertilizers")
    public List<FertilizerGuideResponse> getFertilizers(
            @PathVariable UUID guideId,
            @RequestParam(name = "lang", defaultValue = "my") String lang) {
        return cropGuideService.getFertilizers(guideId, lang);
    }
}
