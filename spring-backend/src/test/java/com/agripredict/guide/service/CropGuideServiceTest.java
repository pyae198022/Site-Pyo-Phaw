package com.agripredict.guide.service;

import com.agripredict.farmer.entity.Crop;
import com.agripredict.farmer.repository.CropRepository;
import com.agripredict.guide.dto.CropGuideDetailResponse;
import com.agripredict.guide.dto.CropGuideStageResponse;
import com.agripredict.guide.dto.PagedCropGuidesResponse;
import com.agripredict.guide.entity.CropGuide;
import com.agripredict.guide.entity.CropGuideStage;
import com.agripredict.guide.entity.GuideDifficultyLevel;
import com.agripredict.guide.entity.GuideLanguage;
import com.agripredict.guide.entity.GuideSeason;
import com.agripredict.guide.entity.GuideStatus;
import com.agripredict.guide.exception.CropGuideNotFoundException;
import com.agripredict.guide.repository.CropCalendarRepository;
import com.agripredict.guide.repository.CropGuideRepository;
import com.agripredict.guide.repository.CropGuideStageRepository;
import com.agripredict.guide.repository.FertilizerGuideRepository;
import com.agripredict.guide.repository.GuideMediaRepository;
import com.agripredict.guide.repository.GuideSourceRepository;
import com.agripredict.guide.repository.PestDiseaseGuideRepository;
import com.agripredict.location.repository.RegionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for the farmer-facing crop-guide read service:
 * published-only visibility, pagination clamping, and Myanmar-first
 * localization with explicit English fallback.
 */
@ExtendWith(MockitoExtension.class)
class CropGuideServiceTest {

    @Mock private CropGuideRepository cropGuideRepository;
    @Mock private CropGuideStageRepository stageRepository;
    @Mock private CropCalendarRepository calendarRepository;
    @Mock private FertilizerGuideRepository fertilizerRepository;
    @Mock private PestDiseaseGuideRepository pestRepository;
    @Mock private GuideMediaRepository mediaRepository;
    @Mock private GuideSourceRepository sourceRepository;
    @Mock private CropRepository cropRepository;
    @Mock private RegionRepository regionRepository;

    @InjectMocks private CropGuideService cropGuideService;

    private static final UUID GUIDE_ID = UUID.randomUUID();
    private static final UUID CROP_ID = UUID.randomUUID();

    private CropGuide publishedGuide() {
        CropGuide guide = new CropGuide();
        guide.setId(GUIDE_ID);
        guide.setCropId(CROP_ID);
        guide.setTitle("Rice Cultivation Guide");
        guide.setTitleMm("စပါးစိုက်ပျိုးနည်းလမ်းညွှန်");
        guide.setDescription("English description");
        guide.setDescriptionMm("မြန်မာဖော်ပြချက်");
        guide.setSeason(GuideSeason.RAINY);
        guide.setLanguage(GuideLanguage.MYANMAR);
        guide.setDifficultyLevel(GuideDifficultyLevel.BEGINNER);
        guide.setStatus(GuideStatus.PUBLISHED);
        guide.setPublishedAt(Instant.parse("2026-01-01T00:00:00Z"));
        return guide;
    }

    @Test
    void searchAlwaysFiltersToPublishedGuides() {
        CropGuide guide = publishedGuide();
        Page<CropGuide> page = new PageImpl<>(List.of(guide));
        when(cropGuideRepository.searchGuides(
                eq(GuideStatus.PUBLISHED), any(), any(), any(), any(), any()))
                .thenReturn(page);
        when(cropRepository.findAllById(List.of(CROP_ID))).thenReturn(List.of());

        PagedCropGuidesResponse response = cropGuideService.searchGuides(
                null, null, null, null, 0, 10, "my", null);

        verify(cropGuideRepository).searchGuides(
                eq(GuideStatus.PUBLISHED), any(), any(), any(), any(), any());
        assertThat(response.items()).hasSize(1);
        assertThat(response.totalElements()).isEqualTo(1);
    }

    @Test
    void searchClampsOversizedPageSizeToMax() {
        when(cropGuideRepository.searchGuides(
                eq(GuideStatus.PUBLISHED), any(), any(), any(), any(), any()))
                .thenReturn(new PageImpl<>(List.of()));

        cropGuideService.searchGuides(null, null, null, null, -3, 9_999, "my", null);

        PageRequest captured = capturePageable();
        assertThat(captured.getPageNumber()).isZero();
        assertThat(captured.getPageSize()).isEqualTo(CropGuideService.MAX_PAGE_SIZE);
    }

    @Test
    void searchTermIsLowercasedAndWrappedAsLikePattern() {
        when(cropGuideRepository.searchGuides(
                eq(GuideStatus.PUBLISHED), any(), any(), any(), any(), any()))
                .thenReturn(new PageImpl<>(List.of()));

        cropGuideService.searchGuides(null, null, null, "  Rice ", 0, 10, "my", null);

        verify(cropGuideRepository).searchGuides(
                eq(GuideStatus.PUBLISHED), isNull(), isNull(), isNull(),
                eq("%rice%"), any());
    }

    @Test
    void blankSearchBecomesNullPattern() {
        when(cropGuideRepository.searchGuides(
                eq(GuideStatus.PUBLISHED), any(), any(), any(), any(), any()))
                .thenReturn(new PageImpl<>(List.of()));

        cropGuideService.searchGuides(null, null, null, "   ", 0, 10, "my", null);

        verify(cropGuideRepository).searchGuides(
                eq(GuideStatus.PUBLISHED), isNull(), isNull(), isNull(),
                isNull(), any());
    }

    @Test
    void searchReturnsMyanmarTitleAndEnglishFallbackWhenMyanmarMissing() {
        CropGuide withMm = publishedGuide();

        CropGuide withoutMm = publishedGuide();
        withoutMm.setId(UUID.randomUUID());
        withoutMm.setTitleMm(null);
        withoutMm.setDescriptionMm(null);
        withoutMm.setTitle("English only title");

        when(cropGuideRepository.searchGuides(
                eq(GuideStatus.PUBLISHED), any(), any(), any(), any(), any()))
                .thenReturn(new PageImpl<>(List.of(withMm, withoutMm)));
        when(cropRepository.findAllById(any())).thenReturn(List.of());

        PagedCropGuidesResponse response = cropGuideService.searchGuides(
                null, null, null, null, 0, 10, "my", null);

        assertThat(response.items().get(0).title()).isEqualTo("စပါးစိုက်ပျိုးနည်းလမ်းညွှန်");
        assertThat(response.items().get(0).contentLanguage()).isEqualTo("MYANMAR");
        // Explicit fallback: English text returned instead of blank Myanmar.
        assertThat(response.items().get(1).title()).isEqualTo("English only title");
        assertThat(response.items().get(1).contentLanguage()).isEqualTo("ENGLISH");
    }

    @Test
    void searchWithLangEnReturnsEnglishTextFirst() {
        CropGuide guide = publishedGuide();
        when(cropGuideRepository.searchGuides(
                eq(GuideStatus.PUBLISHED), any(), any(), any(), any(), any()))
                .thenReturn(new PageImpl<>(List.of(guide)));
        when(cropRepository.findAllById(any())).thenReturn(List.of());

        PagedCropGuidesResponse response = cropGuideService.searchGuides(
                null, null, null, null, 0, 10, "en", null);

        assertThat(response.items().get(0).title()).isEqualTo("Rice Cultivation Guide");
        assertThat(response.items().get(0).contentLanguage()).isEqualTo("ENGLISH");
    }

    @Test
    void detailOfDraftGuideIsNotFoundForFarmers() {
        CropGuide draft = publishedGuide();
        draft.setStatus(GuideStatus.DRAFT);
        draft.setPublishedAt(null);
        when(cropGuideRepository.findById(GUIDE_ID)).thenReturn(Optional.of(draft));

        assertThatThrownBy(() -> cropGuideService.getGuideDetail(GUIDE_ID, "my"))
                .isInstanceOf(CropGuideNotFoundException.class);

        verify(stageRepository, never()).findByCropGuideIdOrderByStageNumberAsc(any());
    }

    @Test
    void detailOfUnknownGuideIsNotFound() {
        when(cropGuideRepository.findById(any())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> cropGuideService.getGuideDetail(GUIDE_ID, "my"))
                .isInstanceOf(CropGuideNotFoundException.class);
    }

    @Test
    void detailLocalizesHeaderAndStagesMyanmarFirst() {
        CropGuide guide = publishedGuide();
        when(cropGuideRepository.findById(GUIDE_ID)).thenReturn(Optional.of(guide));
        when(cropRepository.findById(CROP_ID)).thenReturn(Optional.of(cropWithId()));

        CropGuideStage stage = new CropGuideStage();
        stage.setId(UUID.randomUUID());
        stage.setCropGuideId(GUIDE_ID);
        stage.setStageNumber(1);
        stage.setStageName("Land Preparation");
        stage.setStageNameMm("မြေပြင်ပြင်ဆင်ခြင်း");
        stage.setDescription("English stage description");
        stage.setDescriptionMm("မြေပြင်ဆင်ခြင်းဖော်ပြချက်");
        stage.setRecommendedActions("English actions");
        stage.setRecommendedActionsMm("လုပ်ဆောင်ချက်များ");
        when(stageRepository.findByCropGuideIdOrderByStageNumberAsc(GUIDE_ID))
                .thenReturn(List.of(stage));
        when(calendarRepository.findByCropGuideIdOrderByStartMonthAscEndMonthAsc(any()))
                .thenReturn(List.of());
        when(fertilizerRepository.findByCropGuideIdOrderByGrowthStageAscFertilizerNameAsc(any()))
                .thenReturn(List.of());
        when(pestRepository.findByCropGuideIdOrderBySeverityLevelDescNameAsc(any()))
                .thenReturn(List.of());
        when(mediaRepository.findByCropGuideIdOrderByDisplayOrderAscIdAsc(any()))
                .thenReturn(List.of());
        when(sourceRepository.findByCropGuideIdOrderByCreatedAtAsc(any()))
                .thenReturn(List.of());

        CropGuideDetailResponse detail = cropGuideService.getGuideDetail(GUIDE_ID, "my");

        assertThat(detail.title()).isEqualTo("စပါးစိုက်ပျိုးနည်းလမ်းညွှန်");
        assertThat(detail.contentLanguage()).isEqualTo("MYANMAR");
        assertThat(detail.stages()).hasSize(1);
        CropGuideStageResponse firstStage = detail.stages().get(0);
        assertThat(firstStage.stageName()).isEqualTo("မြေပြင်ပြင်ဆင်ခြင်း");
        assertThat(firstStage.description()).isEqualTo("မြေပြင်ဆင်ခြင်းဖော်ပြချက်");
        assertThat(firstStage.warningNotes()).isNull();
    }

    @Test
    void stagesEndpointRejectsDraftGuide() {
        CropGuide draft = publishedGuide();
        draft.setStatus(GuideStatus.DRAFT);
        when(cropGuideRepository.findById(GUIDE_ID)).thenReturn(Optional.of(draft));

        assertThatThrownBy(() -> cropGuideService.getStages(GUIDE_ID, "my"))
                .isInstanceOf(CropGuideNotFoundException.class);
    }

    private Crop cropWithId() {
        Crop crop = Crop.official(UUID.randomUUID(), "Paddy",
                com.agripredict.farmer.entity.CropStatus.ACTIVE);
        // Crop has no setter for id; identity is irrelevant for these assertions.
        return crop;
    }

    @SuppressWarnings("unchecked")
    private PageRequest capturePageable() {
        org.mockito.ArgumentCaptor<PageRequest> captor =
                org.mockito.ArgumentCaptor.forClass(PageRequest.class);
        verify(cropGuideRepository).searchGuides(
                eq(GuideStatus.PUBLISHED), any(), any(), any(), any(), captor.capture());
        return captor.getValue();
    }
}
