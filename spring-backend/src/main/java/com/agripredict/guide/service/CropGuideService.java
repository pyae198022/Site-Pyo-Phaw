package com.agripredict.guide.service;

import com.agripredict.farmer.entity.Crop;
import com.agripredict.farmer.repository.CropRepository;
import com.agripredict.guide.dto.CropCalendarResponse;
import com.agripredict.guide.dto.CropGuideDetailResponse;
import com.agripredict.guide.dto.CropGuideStageResponse;
import com.agripredict.guide.dto.CropGuideSummaryResponse;
import com.agripredict.guide.dto.FertilizerGuideResponse;
import com.agripredict.guide.dto.GuideMediaResponse;
import com.agripredict.guide.dto.GuideSourceResponse;
import com.agripredict.guide.dto.PagedCropGuidesResponse;
import com.agripredict.guide.dto.PestDiseaseGuideResponse;
import com.agripredict.guide.entity.CropCalendar;
import com.agripredict.guide.entity.CropGuide;
import com.agripredict.guide.entity.CropGuideStage;
import com.agripredict.guide.entity.FertilizerGuide;
import com.agripredict.guide.entity.GuideMedia;
import com.agripredict.guide.entity.GuideSeason;
import com.agripredict.guide.entity.GuideSource;
import com.agripredict.guide.entity.GuideStatus;
import com.agripredict.guide.entity.PestDiseaseGuide;
import com.agripredict.guide.exception.CropGuideNotFoundException;
import com.agripredict.guide.repository.CropCalendarRepository;
import com.agripredict.guide.repository.CropGuideRepository;
import com.agripredict.guide.repository.CropGuideStageRepository;
import com.agripredict.guide.repository.FertilizerGuideRepository;
import com.agripredict.guide.repository.GuideMediaRepository;
import com.agripredict.guide.repository.GuideSourceRepository;
import com.agripredict.guide.repository.PestDiseaseGuideRepository;
import com.agripredict.location.entity.Region;
import com.agripredict.location.repository.RegionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * Farmer-facing read service for cultivation guides.
 *
 * <p>Only {@link GuideStatus#PUBLISHED} guides are visible; drafts and
 * archived guides surface as 404 so their existence is not leaked. All text
 * is localized Myanmar-first with explicit English fallback
 * (see {@link GuideTexts}).</p>
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CropGuideService {

    static final int DEFAULT_PAGE_SIZE = 10;
    static final int MAX_PAGE_SIZE = 100;

    private final CropGuideRepository cropGuideRepository;
    private final CropGuideStageRepository stageRepository;
    private final CropCalendarRepository calendarRepository;
    private final FertilizerGuideRepository fertilizerRepository;
    private final PestDiseaseGuideRepository pestRepository;
    private final GuideMediaRepository mediaRepository;
    private final GuideSourceRepository sourceRepository;
    private final CropRepository cropRepository;
    private final RegionRepository regionRepository;

    /**
     * Paged, published-only guide search with optional filters.
     *
     * <p>When {@code cropIds} is non-empty the query is restricted to that
     * set of crops (used by the personalized "guides for my crops"
     * section); the other filters still apply on top.</p>
     */
    public PagedCropGuidesResponse searchGuides(
            UUID cropId,
            GuideSeason season,
            UUID regionId,
            String search,
            int page,
            int size,
            String lang,
            List<UUID> cropIds) {

        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        String pattern = (search == null || search.isBlank())
                ? null
                : "%" + search.trim().toLowerCase(Locale.ROOT) + "%";

        Pageable pageable = PageRequest.of(safePage, safeSize,
                Sort.by(Sort.Direction.DESC, "publishedAt").and(
                        Sort.by(Sort.Direction.ASC, "id")));

        Page<CropGuide> result = (cropIds == null || cropIds.isEmpty())
                ? cropGuideRepository.searchGuides(
                        GuideStatus.PUBLISHED, cropId, season, regionId, pattern, pageable)
                : cropGuideRepository.searchGuidesByCropIds(
                        GuideStatus.PUBLISHED, cropIds, season, regionId, pattern, pageable);

        List<UUID> guideIds = result.getContent().stream().map(CropGuide::getId).toList();
        Map<UUID, Crop> cropsById = loadCrops(result.getContent());
        Map<UUID, String> regionNames = loadRegionNames(result.getContent());

        List<CropGuideSummaryResponse> items = result.getContent().stream()
                .map(guide -> toSummary(guide, cropsById, regionNames, lang))
                .toList();

        return new PagedCropGuidesResponse(
                items,
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages());
    }

    /**
     * Full published guide detail in one transaction (header + all children).
     */
    public CropGuideDetailResponse getGuideDetail(UUID guideId, String lang) {
        CropGuide guide = requirePublished(guideId);

        Crop crop = cropRepository.findById(guide.getCropId()).orElse(null);
        String regionName = guide.getRegionId() == null
                ? null
                : regionRepository.findById(guide.getRegionId())
                        .map(Region::getName).orElse(null);

        return new CropGuideDetailResponse(
                guide.getId(),
                guide.getCropId(),
                crop != null ? crop.getName() : null,
                GuideTexts.localize(guide.getTitleMm(), guide.getTitle(), lang),
                GuideTexts.localize(guide.getDescriptionMm(), guide.getDescription(), lang),
                guide.getSeason().name(),
                guide.getRegionId(),
                regionName,
                guide.getDifficultyLevel().name(),
                guide.getLanguage().name(),
                GuideTexts.contentLanguage(guide.getTitleMm(), guide.getTitle(), lang),
                guide.getStatus().name(),
                guide.getPublishedAt(),
                guide.getLastReviewedAt(),
                getStages(guideId, lang),
                getCalendar(guideId, lang),
                getFertilizers(guideId, lang),
                getPests(guideId, lang),
                getMedia(guideId, lang),
                getSources(guideId));
    }

    public List<CropGuideStageResponse> getStages(UUID guideId, String lang) {
        requirePublished(guideId);
        return stageRepository.findByCropGuideIdOrderByStageNumberAsc(guideId).stream()
                .map(stage -> toStageResponse(stage, lang))
                .toList();
    }

    public List<CropCalendarResponse> getCalendar(UUID guideId, String lang) {
        requirePublished(guideId);
        return calendarRepository.findByCropGuideIdOrderByStartMonthAscEndMonthAsc(guideId)
                .stream()
                .map(item -> new CropCalendarResponse(
                        item.getId(),
                        GuideTexts.localize(item.getActivityNameMm(), item.getActivityName(), lang),
                        item.getSeason().name(),
                        item.getRegionId(),
                        item.getStartMonth(),
                        item.getEndMonth(),
                        GuideTexts.localize(item.getDescriptionMm(), item.getDescription(), lang)))
                .toList();
    }

    public List<FertilizerGuideResponse> getFertilizers(UUID guideId, String lang) {
        requirePublished(guideId);
        return fertilizerRepository
                .findByCropGuideIdOrderByGrowthStageAscFertilizerNameAsc(guideId)
                .stream()
                .map(item -> new FertilizerGuideResponse(
                        item.getId(),
                        GuideTexts.localize(item.getFertilizerNameMm(),
                                item.getFertilizerName(), lang),
                        item.getFertilizerType().name(),
                        GuideTexts.localize(item.getGrowthStageMm(),
                                item.getGrowthStage(), lang),
                        GuideTexts.localize(item.getApplicationMethodMm(),
                                item.getApplicationMethod(), lang),
                        GuideTexts.localize(item.getDosageGuidanceMm(),
                                item.getDosageGuidance(), lang),
                        GuideTexts.localize(item.getWarningNotesMm(),
                                item.getWarningNotes(), lang)))
                .toList();
    }

    public List<PestDiseaseGuideResponse> getPests(UUID guideId, String lang) {
        requirePublished(guideId);
        return pestRepository.findByCropGuideIdOrderBySeverityLevelDescNameAsc(guideId)
                .stream()
                .map(item -> new PestDiseaseGuideResponse(
                        item.getId(),
                        GuideTexts.localize(item.getNameMm(), item.getName(), lang),
                        item.getType().name(),
                        item.getSeverityLevel().name(),
                        GuideTexts.localize(item.getSymptomsMm(), item.getSymptoms(), lang),
                        GuideTexts.localize(item.getPreventionMethodsMm(),
                                item.getPreventionMethods(), lang),
                        GuideTexts.localize(item.getTreatmentMethodsMm(),
                                item.getTreatmentMethods(), lang),
                        GuideTexts.localize(item.getPesticideGuidanceMm(),
                                item.getPesticideGuidance(), lang)))
                .toList();
    }

    private List<GuideMediaResponse> getMedia(UUID guideId, String lang) {
        return mediaRepository.findByCropGuideIdOrderByDisplayOrderAscIdAsc(guideId)
                .stream()
                .map(item -> new GuideMediaResponse(
                        item.getId(),
                        item.getStageId(),
                        item.getMediaType().name(),
                        item.getMediaUrl(),
                        GuideTexts.localize(item.getCaptionMm(), item.getCaption(), lang),
                        item.getDisplayOrder()))
                .toList();
    }

    private List<GuideSourceResponse> getSources(UUID guideId) {
        return sourceRepository.findByCropGuideIdOrderByCreatedAtAsc(guideId)
                .stream()
                .map(item -> new GuideSourceResponse(
                        item.getId(),
                        item.getOrganizationName(),
                        item.getDocumentTitle(),
                        item.getSourceUrl(),
                        item.getPublicationYear(),
                        item.getReferenceNotes()))
                .toList();
    }

    /**
     * Loads a guide and enforces published-only visibility for farmers.
     */
    CropGuide requirePublished(UUID guideId) {
        CropGuide guide = cropGuideRepository.findById(guideId)
                .orElseThrow(() -> CropGuideNotFoundException.forId(guideId));
        if (guide.getStatus() != GuideStatus.PUBLISHED) {
            // Draft/archived guides are invisible to farmers.
            throw CropGuideNotFoundException.forId(guideId);
        }
        return guide;
    }

    private CropGuideSummaryResponse toSummary(
            CropGuide guide,
            Map<UUID, Crop> cropsById,
            Map<UUID, String> regionNames,
            String lang) {

        Crop crop = cropsById.get(guide.getCropId());
        String regionName = guide.getRegionId() == null
                ? null
                : regionNames.get(guide.getRegionId());

        return new CropGuideSummaryResponse(
                guide.getId(),
                guide.getCropId(),
                crop != null ? crop.getName() : null,
                GuideTexts.localize(guide.getTitleMm(), guide.getTitle(), lang),
                GuideTexts.localize(guide.getDescriptionMm(), guide.getDescription(), lang),
                guide.getSeason().name(),
                guide.getRegionId(),
                regionName,
                guide.getDifficultyLevel().name(),
                GuideTexts.contentLanguage(guide.getTitleMm(), guide.getTitle(), lang),
                guide.getPublishedAt(),
                guide.getLastReviewedAt());
    }

    private CropGuideStageResponse toStageResponse(CropGuideStage stage, String lang) {
        return new CropGuideStageResponse(
                stage.getId(),
                stage.getStageNumber(),
                GuideTexts.localize(stage.getStageNameMm(), stage.getStageName(), lang),
                GuideTexts.localize(stage.getDescriptionMm(), stage.getDescription(), lang),
                stage.getRecommendedDurationDays(),
                GuideTexts.localize(stage.getRecommendedActionsMm(),
                        stage.getRecommendedActions(), lang),
                GuideTexts.localize(stage.getWarningNotesMm(),
                        stage.getWarningNotes(), lang));
    }

    /** Batch-loads crops for a page of guides (avoids N+1). */
    private Map<UUID, Crop> loadCrops(List<CropGuide> guides) {
        if (guides.isEmpty()) {
            return Collections.emptyMap();
        }
        List<UUID> cropIds = guides.stream().map(CropGuide::getCropId).distinct().toList();
        Map<UUID, Crop> byId = new LinkedHashMap<>();
        cropRepository.findAllById(cropIds).forEach(crop -> byId.put(crop.getId(), crop));
        return byId;
    }

    /** Batch-loads regions for a page of guides (avoids N+1). */
    private Map<UUID, String> loadRegionNames(List<CropGuide> guides) {
        List<UUID> regionIds = guides.stream()
                .map(CropGuide::getRegionId)
                .filter(java.util.Objects::nonNull)
                .distinct()
                .toList();
        if (regionIds.isEmpty()) {
            return Collections.emptyMap();
        }
        Map<UUID, String> byId = new LinkedHashMap<>();
        regionRepository.findAllById(regionIds)
                .forEach(region -> byId.put(region.getId(), region.getName()));
        return byId;
    }
}
