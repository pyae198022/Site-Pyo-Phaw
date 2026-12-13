package com.agripredict.guide;

import com.agripredict.farmer.entity.Crop;
import com.agripredict.farmer.entity.CropCategory;
import com.agripredict.farmer.entity.CropCategoryStatus;
import com.agripredict.farmer.entity.CropStatus;
import com.agripredict.farmer.entity.CropType;
import com.agripredict.farmer.repository.CropCategoryRepository;
import com.agripredict.farmer.repository.CropRepository;
import com.agripredict.guide.entity.CropGuide;
import com.agripredict.guide.entity.GuideDifficultyLevel;
import com.agripredict.guide.entity.GuideLanguage;
import com.agripredict.guide.entity.GuideSeason;
import com.agripredict.guide.entity.GuideStatus;
import com.agripredict.guide.repository.CropGuideRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.RequestAttributeSecurityContextRepository;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * End-to-end tests for the crop-guide REST API against the H2 test profile:
 * authentication, admin authorization, published-only visibility, filters,
 * pagination, localization fallback, and validation errors.
 *
 * <p>Data is created per test and rolled back automatically via
 * {@code @Transactional}.</p>
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class CropGuideControllerIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private CropCategoryRepository cropCategoryRepository;
    @Autowired private CropRepository cropRepository;
    @Autowired private CropGuideRepository cropGuideRepository;

    private UUID cropId;

    @BeforeEach
    void seedCrop() {
        CropCategory category = cropCategoryRepository.save(
                new CropCategory("Test Category " + UUID.randomUUID(), null,
                        CropCategoryStatus.ACTIVE));

        Crop crop = Crop.official(category.getId(), "TestPaddy", CropStatus.ACTIVE);
        cropId = cropRepository.save(crop).getId();
    }

    // ── Authentication & authorization ────────────────────────────────────────

    @Test
    void listRequiresAuthentication() throws Exception {
        mockMvc.perform(get("/api/v1/crop-guides"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void adminEndpointsRejectAnonymousAndFarmer() throws Exception {
        mockMvc.perform(post("/api/v1/admin/crop-guides")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(post("/api/v1/admin/crop-guides")
                        .with(authenticatedAs("FARMER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/v1/admin/crop-guides").with(authenticatedAs("FARMER")))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminEndpointIsReachableForAdminRole() throws Exception {
        mockMvc.perform(get("/api/v1/admin/crop-guides").with(authenticatedAs("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items").isArray());
    }

    // ── Draft visibility ──────────────────────────────────────────────────────

    @Test
    void draftGuidesAreInvisibleToFarmers() throws Exception {
        createGuide(GuideStatus.DRAFT, "Draft Guide", "မူလင်္ကာ");

        mockMvc.perform(get("/api/v1/crop-guides").with(authenticatedAs("FARMER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(0));

        mockMvc.perform(get("/api/v1/crop-guides/" + guideId("Draft Guide"))
                        .with(authenticatedAs("FARMER")))
                .andExpect(status().isNotFound());
    }

    @Test
    void publishedGuideIsListedAndVisibleInDetail() throws Exception {
        UUID guideId = createGuide(GuideStatus.PUBLISHED, "Published Guide", "ထုတ်ပြန်ပြီး");

        mockMvc.perform(get("/api/v1/crop-guides").with(authenticatedAs("FARMER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.items[0].title").value("ထုတ်ပြန်ပြီး"))
                .andExpect(jsonPath("$.items[0].contentLanguage").value("MYANMAR"));

        mockMvc.perform(get("/api/v1/crop-guides/" + guideId)
                        .with(authenticatedAs("FARMER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(guideId.toString()))
                .andExpect(jsonPath("$.cropName").value("TestPaddy"))
                .andExpect(jsonPath("$.stages").isArray());
    }

    // ── Search, filters, pagination ───────────────────────────────────────────

    @Test
    void searchMatchesGuideTitleAndCropName() throws Exception {
        createGuide(GuideStatus.PUBLISHED, "Banana Guide", null);
        createGuide(GuideStatus.PUBLISHED, "Another Guide", null);

        mockMvc.perform(get("/api/v1/crop-guides")
                        .param("search", "banana")
                        .with(authenticatedAs("FARMER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.items[0].title").value("Banana Guide"));

        // Crop-name match: all seeded guides use crop TestPaddy.
        mockMvc.perform(get("/api/v1/crop-guides")
                        .param("search", "TestPaddy")
                        .with(authenticatedAs("FARMER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(2));
    }

    @Test
    void seasonAndCropFiltersApply() throws Exception {
        createGuide(GuideStatus.PUBLISHED, "Rainy Guide", null);       // RAINY
        createGuide(GuideStatus.DRAFT, "Summer Draft", null, GuideSeason.SUMMER);

        mockMvc.perform(get("/api/v1/crop-guides")
                        .param("season", "RAINY")
                        .with(authenticatedAs("FARMER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.items[0].season").value("RAINY"));

        mockMvc.perform(get("/api/v1/crop-guides")
                        .param("cropId", cropId.toString())
                        .with(authenticatedAs("FARMER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1));

        mockMvc.perform(get("/api/v1/crop-guides")
                        .param("season", "NOT_A_SEASON")
                        .with(authenticatedAs("FARMER")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void cropIdsFilterRestrictsToGivenCrops() throws Exception {
        createGuide(GuideStatus.PUBLISHED, "Paddy Guide", null);

        CropCategory otherCategory = cropCategoryRepository.save(
                new CropCategory("Other Category " + UUID.randomUUID(), null,
                        CropCategoryStatus.ACTIVE));
        Crop otherCrop = cropRepository.save(
                Crop.official(otherCategory.getId(), "OtherCrop", CropStatus.ACTIVE));

        CropGuide otherGuide = new CropGuide();
        otherGuide.setCropId(otherCrop.getId());
        otherGuide.setTitle("Other Guide");
        otherGuide.setDescription("Other crop guide");
        otherGuide.setSeason(GuideSeason.RAINY);
        otherGuide.setLanguage(GuideLanguage.MYANMAR);
        otherGuide.setDifficultyLevel(GuideDifficultyLevel.BEGINNER);
        otherGuide.setStatus(GuideStatus.PUBLISHED);
        otherGuide.setPublishedAt(java.time.Instant.now());
        cropGuideRepository.save(otherGuide);

        // Restricting to the seeded crop returns only its guide.
        mockMvc.perform(get("/api/v1/crop-guides")
                        .param("cropIds", cropId.toString())
                        .with(authenticatedAs("FARMER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.items[0].title").value("Paddy Guide"));

        // Restricting to the other crop returns only its guide.
        mockMvc.perform(get("/api/v1/crop-guides")
                        .param("cropIds", otherCrop.getId().toString())
                        .with(authenticatedAs("FARMER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.items[0].title").value("Other Guide"));

        // Both ids together return both; an unknown id returns none.
        mockMvc.perform(get("/api/v1/crop-guides")
                        .param("cropIds", cropId + "," + otherCrop.getId())
                        .with(authenticatedAs("FARMER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(2));

        mockMvc.perform(get("/api/v1/crop-guides")
                        .param("cropIds", UUID.randomUUID().toString())
                        .with(authenticatedAs("FARMER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(0));
    }

    @Test
    void paginationReturnsPageMetadata() throws Exception {
        for (int i = 0; i < 3; i++) {
            createGuide(GuideStatus.PUBLISHED, "Guide " + i, null);
        }

        mockMvc.perform(get("/api/v1/crop-guides")
                        .param("page", "0")
                        .param("size", "2")
                        .with(authenticatedAs("FARMER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(2))
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(2));
    }

    // ── Localization fallback ─────────────────────────────────────────────────

    @Test
    void missingMyanmarContentFallsBackToEnglishExplicitly() throws Exception {
        UUID guideId = createGuide(GuideStatus.PUBLISHED, "English Only Title", null);

        // Default lang=my but no Myanmar title -> English text, flagged as such.
        mockMvc.perform(get("/api/v1/crop-guides/" + guideId)
                        .with(authenticatedAs("FARMER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("English Only Title"))
                .andExpect(jsonPath("$.contentLanguage").value("ENGLISH"));

        // Explicit English request returns the same English text.
        mockMvc.perform(get("/api/v1/crop-guides/" + guideId)
                        .param("lang", "en")
                        .with(authenticatedAs("FARMER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("English Only Title"))
                .andExpect(jsonPath("$.contentLanguage").value("ENGLISH"));
    }

    // ── Admin workflow: create (DRAFT) → publish → farmer sees it ────────────

    @Test
    void adminCreateKeepsGuideDraftUntilPublished() throws Exception {
        String body = """
                {
                  "cropId": "%s",
                  "title": "Admin Created",
                  "titleMm": "စီမံကိန်းလမ်းညွှန်",
                  "description": "Created by admin",
                  "season": "RAINY",
                  "language": "MYANMAR",
                  "difficultyLevel": "BEGINNER"
                }
                """.formatted(cropId);

        mockMvc.perform(post("/api/v1/admin/crop-guides")
                        .with(authenticatedAs("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("DRAFT"))
                .andExpect(jsonPath("$.publishedAt").doesNotExist());

        UUID guideId = guideId("Admin Created");

        // Not visible to farmers while DRAFT.
        mockMvc.perform(get("/api/v1/crop-guides").with(authenticatedAs("FARMER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(0));

        // Admin can read the draft detail.
        mockMvc.perform(get("/api/v1/admin/crop-guides/" + guideId)
                        .with(authenticatedAs("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.guide.status").value("DRAFT"));

        // Publish, then farmers see it.
        mockMvc.perform(patch("/api/v1/admin/crop-guides/" + guideId + "/publish")
                        .param("reviewedBy", "test-reviewer")
                        .with(authenticatedAs("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PUBLISHED"))
                .andExpect(jsonPath("$.publishedAt").isNotEmpty())
                .andExpect(jsonPath("$.reviewedBy").value("test-reviewer"));

        mockMvc.perform(get("/api/v1/crop-guides").with(authenticatedAs("FARMER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.items[0].title").value("စီမံကိန်းလမ်းညွှန်"))
                .andExpect(jsonPath("$.items[0].contentLanguage").value("MYANMAR"));
    }

    @Test
    void archiveRemovesGuideFromFarmerList() throws Exception {
        UUID guideId = createGuide(GuideStatus.PUBLISHED, "To Archive", null);

        mockMvc.perform(patch("/api/v1/admin/crop-guides/" + guideId + "/archive")
                        .with(authenticatedAs("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ARCHIVED"));

        mockMvc.perform(get("/api/v1/crop-guides").with(authenticatedAs("FARMER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(0));
    }

    // ── Validation ────────────────────────────────────────────────────────────

    @Test
    void adminCreateRejectsMissingRequiredFields() throws Exception {
        mockMvc.perform(post("/api/v1/admin/crop-guides")
                        .with(authenticatedAs("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.title").exists())
                .andExpect(jsonPath("$.errors.cropId").exists())
                .andExpect(jsonPath("$.errors.season").exists());
    }

    @Test
    void adminCreateRejectsUnknownCrop() throws Exception {
        String body = """
                {
                  "cropId": "%s",
                  "title": "No such crop",
                  "description": "x",
                  "season": "RAINY",
                  "language": "MYANMAR",
                  "difficultyLevel": "BEGINNER"
                }
                """.formatted(UUID.randomUUID());

        mockMvc.perform(post("/api/v1/admin/crop-guides")
                        .with(authenticatedAs("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isNotFound());
    }

    @Test
    void adminAddStageValidatesAndPersists() throws Exception {
        UUID guideId = createGuide(GuideStatus.DRAFT, "Stage Host", null);

        String validStage = """
                {
                  "stageNumber": 1,
                  "stageName": "Land Preparation",
                  "stageNameMm": "မြေပြင်ဆင်ခြင်း",
                  "description": "Prepare the field",
                  "recommendedActions": "Plough and level"
                }
                """;

        mockMvc.perform(post("/api/v1/admin/crop-guides/" + guideId + "/stages")
                        .with(authenticatedAs("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validStage))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.stageNumber").value(1))
                .andExpect(jsonPath("$.stageNameMm").value("မြေပြင်ဆင်ခြင်း"));

        // Duplicate stage number rejected with 400.
        mockMvc.perform(post("/api/v1/admin/crop-guides/" + guideId + "/stages")
                        .with(authenticatedAs("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validStage))
                .andExpect(status().isBadRequest());

        // Draft stage content is readable through the farmer endpoint only after
        // publish; before publish it must 404.
        mockMvc.perform(get("/api/v1/crop-guides/" + guideId + "/stages")
                        .with(authenticatedAs("FARMER")))
                .andExpect(status().isNotFound());
    }

    // ── Official crop list (filter source) ───────────────────────────────────

    @Test
    void officialCropsEndpointListsActiveOfficialCrops() throws Exception {
        mockMvc.perform(get("/api/v1/crops").with(authenticatedAs("FARMER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.name == 'TestPaddy')]").exists());
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private UUID createGuide(GuideStatus status, String title, String titleMm) {
        return createGuide(status, title, titleMm, GuideSeason.RAINY);
    }

    private UUID createGuide(
            GuideStatus status, String title, String titleMm, GuideSeason season) {
        CropGuide guide = new CropGuide();
        guide.setCropId(cropId);
        guide.setTitle(title);
        guide.setTitleMm(titleMm);
        guide.setDescription("Description for " + title);
        guide.setDescriptionMm(titleMm == null ? null : "ဖော်ပြချက် " + titleMm);
        guide.setSeason(season);
        guide.setLanguage(GuideLanguage.MYANMAR);
        guide.setDifficultyLevel(GuideDifficultyLevel.BEGINNER);
        guide.setStatus(status);
        if (status == GuideStatus.PUBLISHED) {
            guide.setPublishedAt(java.time.Instant.now());
        }
        return cropGuideRepository.save(guide).getId();
    }

    private UUID guideId(String title) {
        return cropGuideRepository.findAll().stream()
                .filter(guide -> title.equals(guide.getTitle()))
                .findFirst()
                .orElseThrow()
                .getId();
    }

    private static RequestPostProcessor authenticatedAs(String role) {
        return request -> {
            SecurityContext context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(new UsernamePasswordAuthenticationToken(
                    "test-" + role,
                    null,
                    List.of(new SimpleGrantedAuthority("ROLE_" + role))));
            request.setAttribute(
                    RequestAttributeSecurityContextRepository.DEFAULT_REQUEST_ATTR_NAME,
                    context);
            return request;
        };
    }
}
