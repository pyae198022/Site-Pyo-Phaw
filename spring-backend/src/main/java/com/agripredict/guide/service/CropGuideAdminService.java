package com.agripredict.guide.service;

import com.agripredict.farmer.entity.Crop;
import com.agripredict.farmer.exception.CropNotFoundException;
import com.agripredict.farmer.repository.CropRepository;
import com.agripredict.guide.dto.CropCalendarAdminResponse;
import com.agripredict.guide.dto.CropGuideAdminDetailResponse;
import com.agripredict.guide.dto.CropGuideAdminResponse;
import com.agripredict.guide.dto.CropGuideRequest;
import com.agripredict.guide.dto.CropGuideStageAdminResponse;
import com.agripredict.guide.dto.CropGuideStageRequest;
import com.agripredict.guide.dto.FertilizerGuideAdminResponse;
import com.agripredict.guide.dto.FertilizerGuideRequest;
import com.agripredict.guide.dto.GuideMediaAdminResponse;
import com.agripredict.guide.dto.GuideSourceAdminResponse;
import com.agripredict.guide.dto.GuideSourceRequest;
import com.agripredict.guide.dto.PagedCropGuidesResponse;
import com.agripredict.guide.dto.CropGuideSummaryResponse;
import com.agripredict.guide.dto.PestDiseaseGuideAdminResponse;
import com.agripredict.guide.dto.PestDiseaseGuideRequest;
import com.agripredict.guide.entity.CropCalendar;
import com.agripredict.guide.entity.CropGuide;
import com.agripredict.guide.entity.CropGuideStage;
import com.agripredict.guide.entity.FertilizerGuide;
import com.agripredict.guide.entity.GuideMedia;
import com.agripredict.guide.entity.GuideSource;
import com.agripredict.guide.entity.GuideStatus;
import com.agripredict.guide.entity.PestDiseaseGuide;
import com.agripredict.guide.exception.CropGuideNotFoundException;
import com.agripredict.guide.exception.CropGuideValidationException;
import com.agripredict.guide.repository.CropCalendarRepository;
import com.agripredict.guide.repository.CropGuideRepository;
import com.agripredict.guide.repository.CropGuideStageRepository;
import com.agripredict.guide.repository.FertilizerGuideRepository;
import com.agripredict.guide.repository.GuideMediaRepository;
import com.agripredict.guide.repository.GuideSourceRepository;
import com.agripredict.guide.repository.PestDiseaseGuideRepository;
import com.agripredict.location.entity.Region;
import com.agripredict.location.exception.RegionNotFoundException;
import com.agripredict.location.repository.RegionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Admin write/read service for the cultivation-guide workflow
 * (create, update, publish, archive, and child-row creation).
 *
 * <p>Authorization is enforced by the URL rule
 * {@code /api/v1/admin/** → hasRole("ADMIN")} in
 * {@link com.agripredict.config.SecurityConfig}; this service does not
 * weaken it. Publishing requires an explicit action so unreviewed content
 * is never farmer-visible by default.</p>
 */
@Service
@RequiredArgsConstructor
@Transactional
public class CropGuideAdminService {

    private final CropGuideRepository cropGuideRepository;
    private final CropGuideStageRepository stageRepository;
    private final CropCalendarRepository calendarRepository;
    private final FertilizerGuideRepository fertilizerRepository;
    private final PestDiseaseGuideRepository pestRepository;
    private final GuideMediaRepository mediaRepository;
    private final GuideSourceRepository sourceRepository;
    private final CropRepository cropRepository;
    private final RegionRepository regionRepository;

    // ── Guide CRUD ────────────────────────────────────────────────────────────

    public CropGuideAdminResponse createGuide(CropGuideRequest request) {
        requireCrop(request.cropId());
        requireRegionIfExists(request.regionId());

        CropGuide guide = new CropGuide();
        guide.setCropId(request.cropId());
        guide.setTitle(request.title());
        guide.setTitleMm(request.titleMm());
        guide.setDescription(request.description());
        guide.setDescriptionMm(request.descriptionMm());
        guide.setSeason(request.season());
        guide.setRegionId(request.regionId());
        guide.setLanguage(request.language());
        guide.setDifficultyLevel(request.difficultyLevel());
        guide.setStatus(GuideStatus.DRAFT);
        // publishedAt stays null until an explicit publish action.

        return toAdminResponse(cropGuideRepository.save(guide));
    }

    public CropGuideAdminResponse updateGuide(UUID guideId, CropGuideRequest request) {
        CropGuide guide = requireGuide(guideId);
        requireCrop(request.cropId());
        requireRegionIfExists(request.regionId());

        guide.setCropId(request.cropId());
        guide.setTitle(request.title());
        guide.setTitleMm(request.titleMm());
        guide.setDescription(request.description());
        guide.setDescriptionMm(request.descriptionMm());
        guide.setSeason(request.season());
        guide.setRegionId(request.regionId());
        guide.setLanguage(request.language());
        guide.setDifficultyLevel(request.difficultyLevel());
        // Status is intentionally NOT editable here: publish/archive only.

        return toAdminResponse(cropGuideRepository.save(guide));
    }

    public CropGuideAdminResponse publish(UUID guideId, String reviewedBy) {
        CropGuide guide = requireGuide(guideId);
        Instant now = Instant.now();
        guide.setStatus(GuideStatus.PUBLISHED);
        if (guide.getPublishedAt() == null) {
            guide.setPublishedAt(now);
        }
        guide.setLastReviewedAt(now);
        if (reviewedBy != null && !reviewedBy.isBlank()) {
            guide.setReviewedBy(reviewedBy.trim());
        }
        return toAdminResponse(cropGuideRepository.save(guide));
    }

    public CropGuideAdminResponse archive(UUID guideId) {
        CropGuide guide = requireGuide(guideId);
        guide.setStatus(GuideStatus.ARCHIVED);
        // publishedAt is preserved as historical record.
        return toAdminResponse(cropGuideRepository.save(guide));
    }

    public PagedCropGuidesResponse listAll(int page, int size, String lang) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), CropGuideService.MAX_PAGE_SIZE);

        Page<CropGuide> result = cropGuideRepository.findAll(
                PageRequest.of(safePage, safeSize,
                        Sort.by(Sort.Direction.DESC, "updatedAt").and(
                                Sort.by(Sort.Direction.ASC, "id"))));

        List<CropGuideSummaryResponse> items = result.getContent().stream()
                .map(guide -> {
                    String cropName = cropRepository.findById(guide.getCropId())
                            .map(Crop::getName).orElse(null);
                    String regionName = guide.getRegionId() == null
                            ? null
                            : regionRepository.findById(guide.getRegionId())
                                    .map(Region::getName).orElse(null);
                    return new CropGuideSummaryResponse(
                            guide.getId(),
                            guide.getCropId(),
                            cropName,
                            GuideTexts.localize(guide.getTitleMm(), guide.getTitle(), lang),
                            GuideTexts.localize(guide.getDescriptionMm(),
                                    guide.getDescription(), lang),
                            guide.getSeason().name(),
                            guide.getRegionId(),
                            regionName,
                            guide.getDifficultyLevel().name(),
                            GuideTexts.contentLanguage(guide.getTitleMm(),
                                    guide.getTitle(), lang),
                            guide.getPublishedAt(),
                            guide.getLastReviewedAt());
                })
                .toList();

        return new PagedCropGuidesResponse(
                items,
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages());
    }

    /**
     * Full bilingual detail (all statuses) so drafts can be reviewed before
     * publishing. Admin-only counterpart of the farmer detail endpoint.
     */
    public CropGuideAdminDetailResponse getDetail(UUID guideId) {
        CropGuide guide = requireGuide(guideId);

        List<CropGuideStageAdminResponse> stages = stageRepository
                .findByCropGuideIdOrderByStageNumberAsc(guideId).stream()
                .map(stage -> new CropGuideStageAdminResponse(
                        stage.getId(),
                        stage.getCropGuideId(),
                        stage.getStageNumber(),
                        stage.getStageName(),
                        stage.getStageNameMm(),
                        stage.getDescription(),
                        stage.getDescriptionMm(),
                        stage.getRecommendedDurationDays(),
                        stage.getRecommendedActions(),
                        stage.getRecommendedActionsMm(),
                        stage.getWarningNotes(),
                        stage.getWarningNotesMm()))
                .toList();

        List<CropCalendarAdminResponse> calendar = calendarRepository
                .findByCropGuideIdOrderByStartMonthAscEndMonthAsc(guideId).stream()
                .map(item -> new CropCalendarAdminResponse(
                        item.getId(),
                        item.getCropGuideId(),
                        item.getRegionId(),
                        item.getSeason().name(),
                        item.getActivityName(),
                        item.getActivityNameMm(),
                        item.getStartMonth(),
                        item.getEndMonth(),
                        item.getDescription(),
                        item.getDescriptionMm()))
                .toList();

        List<FertilizerGuideAdminResponse> fertilizers = fertilizerRepository
                .findByCropGuideIdOrderByGrowthStageAscFertilizerNameAsc(guideId).stream()
                .map(item -> new FertilizerGuideAdminResponse(
                        item.getId(),
                        item.getCropGuideId(),
                        item.getFertilizerName(),
                        item.getFertilizerNameMm(),
                        item.getFertilizerType().name(),
                        item.getGrowthStage(),
                        item.getGrowthStageMm(),
                        item.getApplicationMethod(),
                        item.getApplicationMethodMm(),
                        item.getDosageGuidance(),
                        item.getDosageGuidanceMm(),
                        item.getWarningNotes(),
                        item.getWarningNotesMm(),
                        item.getSourceReferenceId()))
                .toList();

        List<PestDiseaseGuideAdminResponse> pests = pestRepository
                .findByCropGuideIdOrderBySeverityLevelDescNameAsc(guideId).stream()
                .map(item -> new PestDiseaseGuideAdminResponse(
                        item.getId(),
                        item.getCropGuideId(),
                        item.getName(),
                        item.getNameMm(),
                        item.getType().name(),
                        item.getSymptoms(),
                        item.getSymptomsMm(),
                        item.getPreventionMethods(),
                        item.getPreventionMethodsMm(),
                        item.getTreatmentMethods(),
                        item.getTreatmentMethodsMm(),
                        item.getSeverityLevel().name(),
                        item.getPesticideGuidance(),
                        item.getPesticideGuidanceMm(),
                        item.getSourceReferenceId()))
                .toList();

        List<GuideMediaAdminResponse> media = mediaRepository
                .findByCropGuideIdOrderByDisplayOrderAscIdAsc(guideId).stream()
                .map(item -> new GuideMediaAdminResponse(
                        item.getId(),
                        item.getCropGuideId(),
                        item.getStageId(),
                        item.getMediaType().name(),
                        item.getMediaUrl(),
                        item.getCaption(),
                        item.getCaptionMm(),
                        item.getDisplayOrder()))
                .toList();

        List<GuideSourceAdminResponse> sources = sourceRepository
                .findByCropGuideIdOrderByCreatedAtAsc(guideId).stream()
                .map(item -> new GuideSourceAdminResponse(
                        item.getId(),
                        item.getCropGuideId(),
                        item.getOrganizationName(),
                        item.getDocumentTitle(),
                        item.getSourceUrl(),
                        item.getPublicationYear(),
                        item.getReferenceNotes(),
                        item.getLanguage().name(),
                        item.getCreatedAt()))
                .toList();

        return new CropGuideAdminDetailResponse(
                toAdminResponse(guide), stages, calendar, fertilizers, pests, media, sources);
    }

    // ── Child rows ────────────────────────────────────────────────────────────

    public CropGuideStageAdminResponse addStage(UUID guideId, CropGuideStageRequest request) {
        requireGuide(guideId);
        if (stageRepository.existsByCropGuideIdAndStageNumber(
                guideId, request.stageNumber())) {
            throw new CropGuideValidationException(
                    "stageNumber " + request.stageNumber() + " already exists for this guide");
        }

        CropGuideStage stage = new CropGuideStage();
        stage.setCropGuideId(guideId);
        stage.setStageNumber(request.stageNumber());
        stage.setStageName(request.stageName());
        stage.setStageNameMm(request.stageNameMm());
        stage.setDescription(request.description());
        stage.setDescriptionMm(request.descriptionMm());
        stage.setRecommendedDurationDays(request.recommendedDurationDays());
        stage.setRecommendedActions(request.recommendedActions());
        stage.setRecommendedActionsMm(request.recommendedActionsMm());
        stage.setWarningNotes(request.warningNotes());
        stage.setWarningNotesMm(request.warningNotesMm());

        CropGuideStage saved = stageRepository.save(stage);
        return new CropGuideStageAdminResponse(
                saved.getId(),
                saved.getCropGuideId(),
                saved.getStageNumber(),
                saved.getStageName(),
                saved.getStageNameMm(),
                saved.getDescription(),
                saved.getDescriptionMm(),
                saved.getRecommendedDurationDays(),
                saved.getRecommendedActions(),
                saved.getRecommendedActionsMm(),
                saved.getWarningNotes(),
                saved.getWarningNotesMm());
    }

    public CropGuideStageAdminResponse updateStage(
            UUID stageId, CropGuideStageRequest request) {
        CropGuideStage stage = stageRepository.findById(stageId)
                .orElseThrow(() -> new CropGuideNotFoundException(
                        "Crop guide stage not found: " + stageId));
        if (stage.getStageNumber() != request.stageNumber()
                && stageRepository.existsByCropGuideIdAndStageNumber(
                        stage.getCropGuideId(), request.stageNumber())) {
            throw new CropGuideValidationException(
                    "stageNumber " + request.stageNumber() + " already exists for this guide");
        }

        stage.setStageNumber(request.stageNumber());
        stage.setStageName(request.stageName());
        stage.setStageNameMm(request.stageNameMm());
        stage.setDescription(request.description());
        stage.setDescriptionMm(request.descriptionMm());
        stage.setRecommendedDurationDays(request.recommendedDurationDays());
        stage.setRecommendedActions(request.recommendedActions());
        stage.setRecommendedActionsMm(request.recommendedActionsMm());
        stage.setWarningNotes(request.warningNotes());
        stage.setWarningNotesMm(request.warningNotesMm());

        CropGuideStage saved = stageRepository.save(stage);
        return new CropGuideStageAdminResponse(
                saved.getId(),
                saved.getCropGuideId(),
                saved.getStageNumber(),
                saved.getStageName(),
                saved.getStageNameMm(),
                saved.getDescription(),
                saved.getDescriptionMm(),
                saved.getRecommendedDurationDays(),
                saved.getRecommendedActions(),
                saved.getRecommendedActionsMm(),
                saved.getWarningNotes(),
                saved.getWarningNotesMm());
    }

    public FertilizerGuideAdminResponse addFertilizer(
            UUID guideId, FertilizerGuideRequest request) {
        requireGuide(guideId);
        requireSourceIfExists(guideId, request.sourceReferenceId());

        FertilizerGuide item = new FertilizerGuide();
        item.setCropGuideId(guideId);
        item.setFertilizerName(request.fertilizerName());
        item.setFertilizerNameMm(request.fertilizerNameMm());
        item.setFertilizerType(request.fertilizerType());
        item.setGrowthStage(request.growthStage());
        item.setGrowthStageMm(request.growthStageMm());
        item.setApplicationMethod(request.applicationMethod());
        item.setApplicationMethodMm(request.applicationMethodMm());
        item.setDosageGuidance(request.dosageGuidance());
        item.setDosageGuidanceMm(request.dosageGuidanceMm());
        item.setWarningNotes(request.warningNotes());
        item.setWarningNotesMm(request.warningNotesMm());
        item.setSourceReferenceId(request.sourceReferenceId());

        FertilizerGuide saved = fertilizerRepository.save(item);
        return toFertilizerAdmin(saved);
    }

    public PestDiseaseGuideAdminResponse addPest(
            UUID guideId, PestDiseaseGuideRequest request) {
        requireGuide(guideId);
        requireSourceIfExists(guideId, request.sourceReferenceId());

        PestDiseaseGuide item = new PestDiseaseGuide();
        item.setCropGuideId(guideId);
        item.setName(request.name());
        item.setNameMm(request.nameMm());
        item.setType(request.type());
        item.setSymptoms(request.symptoms());
        item.setSymptomsMm(request.symptomsMm());
        item.setPreventionMethods(request.preventionMethods());
        item.setPreventionMethodsMm(request.preventionMethodsMm());
        item.setTreatmentMethods(request.treatmentMethods());
        item.setTreatmentMethodsMm(request.treatmentMethodsMm());
        item.setSeverityLevel(request.severityLevel());
        item.setPesticideGuidance(request.pesticideGuidance());
        item.setPesticideGuidanceMm(request.pesticideGuidanceMm());
        item.setSourceReferenceId(request.sourceReferenceId());

        PestDiseaseGuide saved = pestRepository.save(item);
        return toPestAdmin(saved);
    }

    public GuideSourceAdminResponse addSource(UUID guideId, GuideSourceRequest request) {
        requireGuide(guideId);

        GuideSource source = new GuideSource();
        source.setCropGuideId(guideId);
        source.setOrganizationName(request.organizationName());
        source.setDocumentTitle(request.documentTitle());
        source.setSourceUrl(request.sourceUrl());
        source.setPublicationYear(request.publicationYear());
        source.setReferenceNotes(request.referenceNotes());
        source.setLanguage(request.language());

        GuideSource saved = sourceRepository.save(source);
        return new GuideSourceAdminResponse(
                saved.getId(),
                saved.getCropGuideId(),
                saved.getOrganizationName(),
                saved.getDocumentTitle(),
                saved.getSourceUrl(),
                saved.getPublicationYear(),
                saved.getReferenceNotes(),
                saved.getLanguage().name(),
                saved.getCreatedAt());
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private CropGuide requireGuide(UUID guideId) {
        return cropGuideRepository.findById(guideId)
                .orElseThrow(() -> CropGuideNotFoundException.forId(guideId));
    }

    private void requireCrop(UUID cropId) {
        if (!cropRepository.existsById(cropId)) {
            throw new CropNotFoundException(cropId);
        }
    }

    private void requireRegionIfExists(UUID regionId) {
        if (regionId != null && !regionRepository.existsById(regionId)) {
            throw new RegionNotFoundException(regionId);
        }
    }

    private void requireSourceIfExists(UUID guideId, UUID sourceId) {
        if (sourceId != null) {
            GuideSource source = sourceRepository.findById(sourceId)
                    .orElseThrow(() -> new CropGuideNotFoundException(
                            "Guide source not found: " + sourceId));
            if (!source.getCropGuideId().equals(guideId)) {
                throw new CropGuideValidationException(
                        "sourceReferenceId does not belong to this guide");
            }
        }
    }

    private CropGuideAdminResponse toAdminResponse(CropGuide guide) {
        String cropName = cropRepository.findById(guide.getCropId())
                .map(Crop::getName).orElse(null);
        String regionName = guide.getRegionId() == null
                ? null
                : regionRepository.findById(guide.getRegionId())
                        .map(Region::getName).orElse(null);

        return new CropGuideAdminResponse(
                guide.getId(),
                guide.getCropId(),
                cropName,
                guide.getTitle(),
                guide.getTitleMm(),
                guide.getDescription(),
                guide.getDescriptionMm(),
                guide.getSeason().name(),
                guide.getRegionId(),
                regionName,
                guide.getLanguage().name(),
                guide.getDifficultyLevel().name(),
                guide.getStatus().name(),
                guide.getReviewedBy(),
                guide.getPublishedAt(),
                guide.getLastReviewedAt(),
                guide.getCreatedAt(),
                guide.getUpdatedAt());
    }

    private FertilizerGuideAdminResponse toFertilizerAdmin(FertilizerGuide item) {
        return new FertilizerGuideAdminResponse(
                item.getId(),
                item.getCropGuideId(),
                item.getFertilizerName(),
                item.getFertilizerNameMm(),
                item.getFertilizerType().name(),
                item.getGrowthStage(),
                item.getGrowthStageMm(),
                item.getApplicationMethod(),
                item.getApplicationMethodMm(),
                item.getDosageGuidance(),
                item.getDosageGuidanceMm(),
                item.getWarningNotes(),
                item.getWarningNotesMm(),
                item.getSourceReferenceId());
    }

    private PestDiseaseGuideAdminResponse toPestAdmin(PestDiseaseGuide item) {
        return new PestDiseaseGuideAdminResponse(
                item.getId(),
                item.getCropGuideId(),
                item.getName(),
                item.getNameMm(),
                item.getType().name(),
                item.getSymptoms(),
                item.getSymptomsMm(),
                item.getPreventionMethods(),
                item.getPreventionMethodsMm(),
                item.getTreatmentMethods(),
                item.getTreatmentMethodsMm(),
                item.getSeverityLevel().name(),
                item.getPesticideGuidance(),
                item.getPesticideGuidanceMm(),
                item.getSourceReferenceId());
    }
}
