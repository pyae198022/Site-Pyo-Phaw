package com.agripredict.farmer;

import com.agripredict.auth.security.JwtService;
import com.agripredict.farmer.dto.CropTypePredictionResponse;
import com.agripredict.farmer.dto.CropYieldPredictionResponse;
import com.agripredict.farmer.dto.YieldLevelPredictionResponse;
import com.agripredict.farmer.entity.FarmerProfile;
import com.agripredict.farmer.entity.Prediction;
import com.agripredict.farmer.enumeration.PredictionStatus;
import com.agripredict.farmer.enumeration.PredictionType;
import com.agripredict.farmer.provider.FastApiMlPredictionClient;
import com.agripredict.farmer.repository.FarmerProfileRepository;
import com.agripredict.farmer.repository.PredictionRepository;
import com.agripredict.user.entity.User;
import com.agripredict.user.entity.UserRole;
import com.agripredict.user.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class PredictionPersistenceIntegrationTest {

    private static final String CROP_TYPE_URL = "/api/v1/predictions/crop-type";
    private static final String CROP_YIELD_URL = "/api/v1/predictions/crop-yield";
    private static final String YIELD_LEVEL_URL = "/api/v1/predictions/yield-level";
    private static final String HISTORY_URL = "/api/v1/predictions/history";
    private static final String PROFILE_URL = "/api/v1/farmer/profile";
    private static final String AUTH = HttpHeaders.AUTHORIZATION;
    private static final MediaType JSON = MediaType.APPLICATION_JSON;

    private static final String CROP_TYPE_BODY = """
            {"region":"Ayeyarwady","year":2026,"cropType":"Maize","sownAcre":5.0,
             "soilType":"Cambisols / Fluvisols / Loam","avgTemperature":27.5,
             "totalRainfall":1200.0,"avgHumidity":70.0,"waterSource":"Rainfed",
             "seedingSeason":"Rainy","modelVariant":"feature_engineering"}
            """;

    private static final String CROP_YIELD_BODY = """
            {"region":"Ayeyarwady","year":2026,"cropType":"Paddy","sownAcre":5.0,
             "soilType":"Cambisols / Fluvisols / Loam","avgTemperature":27.5,
             "totalRainfall":1200.0,"avgHumidity":70.0,"waterSource":"Rainfed",
             "seedingSeason":"Rainy","modelVariant":"feature_engineering"}
            """;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private FarmerProfileRepository farmerProfileRepository;

    @Autowired
    private PredictionRepository predictionRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    @MockBean
    private FastApiMlPredictionClient mlClient;

    private User farmerA;
    private User farmerB;
    private String tokenA;
    private String tokenB;
    private UUID profileA;
    private UUID profileB;

    @BeforeEach
    void setUp() throws Exception {
        predictionRepository.deleteAll();
        farmerProfileRepository.deleteAll();
        userRepository.deleteAll();

        farmerA = saveUser("prediction.farmer.a@example.com");
        farmerB = saveUser("prediction.farmer.b@example.com");
        tokenA = bearer(farmerA);
        tokenB = bearer(farmerB);

        createProfile(tokenA, "Aung Aung");
        createProfile(tokenB, "Mya Mya");
        profileA = farmerProfileRepository.findByUserId(farmerA.getId())
                .map(FarmerProfile::getId).orElseThrow();
        profileB = farmerProfileRepository.findByUserId(farmerB.getId())
                .map(FarmerProfile::getId).orElseThrow();

        when(mlClient.predictCropType(any())).thenReturn(cropTypeFixture());
        when(mlClient.predictCropYield(any())).thenReturn(cropYieldFixture());
        when(mlClient.predictYieldLevel(any())).thenReturn(yieldLevelFixture());
    }

    @AfterEach
    void tearDown() {
        predictionRepository.deleteAll();
        farmerProfileRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void cropTypePredictionPersistsSuccessWithSnapshots() throws Exception {
        mockMvc.perform(post(CROP_TYPE_URL)
                        .header(AUTH, tokenA)
                        .contentType(JSON)
                        .content(CROP_TYPE_BODY))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(JSON))
                .andExpect(jsonPath("$.predictedCrop").value("Paddy"))
                .andExpect(jsonPath("$.confidence").value(0.92))
                .andExpect(jsonPath("$.topPredictions.length()").value(5));

        List<Prediction> rows = predictionRepository.findByFarmerIdOrderByCreatedAtDesc(profileA);
        assertThat(rows).hasSize(1);
        Prediction saved = rows.get(0);
        assertThat(saved.getStatus()).isEqualTo(PredictionStatus.SUCCESS);
        assertThat(saved.getPredictionType()).isEqualTo(PredictionType.CROP_RECOMMENDATION);
        assertThat(saved.getFarmerId()).isEqualTo(profileA);
        assertThat(saved.getFarmId()).isNull();
        assertThat(saved.getInputSnapshot()).contains("Maize").contains("feature_engineering");
        assertThat(saved.getResultSnapshot()).contains("Paddy");
        assertThat(saved.getCompletedAt()).isNotNull();
        assertThat(saved.getErrorCode()).isNull();
        assertThat(saved.getIdempotencyKey()).isNotNull();

        // JSONB round trip through the history API
        mockMvc.perform(get(HISTORY_URL).header(AUTH, tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.items[0].predictionType").value("CROP_RECOMMENDATION"))
                .andExpect(jsonPath("$.items[0].status").value("SUCCESS"))
                .andExpect(jsonPath("$.items[0].modelVariant").value("feature_engineering"))
                .andExpect(jsonPath("$.items[0].inputSnapshot.cropType").value("Maize"))
                .andExpect(jsonPath("$.items[0].resultSnapshot.predictedCrop").value("Paddy"));
    }

    @Test
    void failedPredictionIsNeverMarkedSuccessful() throws Exception {
        when(mlClient.predictCropType(any()))
                .thenThrow(new IllegalStateException("model exploded"));

        Throwable thrown = catchThrowable(() ->
                mockMvc.perform(post(CROP_TYPE_URL)
                        .header(AUTH, tokenA)
                        .contentType(JSON)
                        .content(CROP_TYPE_BODY)));

        // The original failure contract must be preserved (propagates to the
        // container error dispatch in production, surfaces here as thrown).
        assertThat(thrown).isNotNull();
        assertThat(thrown).hasRootCauseInstanceOf(IllegalStateException.class);

        List<Prediction> rows = predictionRepository.findByFarmerIdOrderByCreatedAtDesc(profileA);
        assertThat(rows).hasSize(1);
        Prediction saved = rows.get(0);
        assertThat(saved.getStatus()).isEqualTo(PredictionStatus.FAILED);
        // H2 (test profile) maps SQL NULL in a JSON column to the literal
        // "null"; PostgreSQL stores a real SQL NULL. Either way the row must
        // not carry any result payload.
        assertThat(saved.getResultSnapshot() == null
                || "null".equals(saved.getResultSnapshot())).isTrue();
        assertThat(saved.getErrorCode()).isEqualTo("IllegalStateException");
        assertThat(saved.getErrorMessage()).contains("model exploded");
        assertThat(saved.getCompletedAt()).isNotNull();
        assertThat(saved.getRetryCount()).isZero();
    }

    @Test
    void idempotentReplayReturnsStoredResultWithoutSecondMlCall() throws Exception {
        String key = UUID.randomUUID().toString();

        mockMvc.perform(post(CROP_TYPE_URL)
                        .header(AUTH, tokenA)
                        .contentType(JSON)
                        .content(withKey(CROP_TYPE_BODY, key)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.predictedCrop").value("Paddy"));

        mockMvc.perform(post(CROP_TYPE_URL)
                        .header(AUTH, tokenA)
                        .contentType(JSON)
                        .content(withKey(CROP_TYPE_BODY, key)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.predictedCrop").value("Paddy"));

        verify(mlClient, times(1)).predictCropType(any());
        assertThat(predictionRepository.count()).isEqualTo(1);
        Prediction saved = predictionRepository.findByFarmerIdOrderByCreatedAtDesc(profileA).get(0);
        assertThat(saved.getStatus()).isEqualTo(PredictionStatus.SUCCESS);
        assertThat(saved.getIdempotencyKey()).isEqualTo(UUID.fromString(key));
    }

    @Test
    void freshPendingAttemptWithSameKeyConflicts() throws Exception {
        UUID key = UUID.randomUUID();
        Prediction pending = new Prediction(
                null, profileA, null, PredictionType.CROP_RECOMMENDATION,
                PredictionStatus.PENDING, "{}", key);
        pending.setStartedAt(Instant.now());
        predictionRepository.saveAndFlush(pending);

        mockMvc.perform(post(CROP_TYPE_URL)
                        .header(AUTH, tokenA)
                        .contentType(JSON)
                        .content(withKey(CROP_TYPE_BODY, key.toString())))
                .andExpect(status().isConflict());

        verify(mlClient, never()).predictCropType(any());
        assertThat(predictionRepository.count()).isEqualTo(1);
    }

    @Test
    void retryLimitExhaustedConflicts() throws Exception {
        UUID key = UUID.randomUUID();
        Prediction failed = new Prediction(
                null, profileA, null, PredictionType.CROP_RECOMMENDATION,
                PredictionStatus.FAILED, "{}", key);
        failed.setRetryCount(failed.getMaxRetries());
        predictionRepository.saveAndFlush(failed);

        mockMvc.perform(post(CROP_TYPE_URL)
                        .header(AUTH, tokenA)
                        .contentType(JSON)
                        .content(withKey(CROP_TYPE_BODY, key.toString())))
                .andExpect(status().isConflict());

        verify(mlClient, never()).predictCropType(any());
        assertThat(predictionRepository.count()).isEqualTo(1);
    }

    @Test
    void failedAttemptIsRetriedWithSameKeyAndCanSucceed() throws Exception {
        UUID key = UUID.randomUUID();
        Prediction failed = new Prediction(
                null, profileA, null, PredictionType.CROP_RECOMMENDATION,
                PredictionStatus.FAILED, "{}", key);
        predictionRepository.saveAndFlush(failed);

        mockMvc.perform(post(CROP_TYPE_URL)
                        .header(AUTH, tokenA)
                        .contentType(JSON)
                        .content(withKey(CROP_TYPE_BODY, key.toString())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.predictedCrop").value("Paddy"));

        List<Prediction> rows = predictionRepository.findByFarmerIdOrderByCreatedAtDesc(profileA);
        assertThat(rows).hasSize(1);
        Prediction retried = rows.get(0);
        assertThat(retried.getStatus()).isEqualTo(PredictionStatus.SUCCESS);
        assertThat(retried.getRetryCount()).isEqualTo(1);
        assertThat(retried.getResultSnapshot()).contains("Paddy");
        assertThat(retried.getErrorCode()).isNull();
        verify(mlClient, times(1)).predictCropType(any());
    }

    @Test
    void yieldEndpointsPersistAsYieldPrediction() throws Exception {
        mockMvc.perform(post(CROP_YIELD_URL)
                        .header(AUTH, tokenA)
                        .contentType(JSON)
                        .content(CROP_YIELD_BODY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.predictedYield").value(0.9));

        mockMvc.perform(post(YIELD_LEVEL_URL)
                        .header(AUTH, tokenA)
                        .contentType(JSON)
                        .content(CROP_YIELD_BODY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.predictedLevel").value("High"));

        List<Prediction> rows = predictionRepository.findByFarmerIdOrderByCreatedAtDesc(profileA);
        assertThat(rows).hasSize(2);
        assertThat(rows)
                .extracting(Prediction::getPredictionType)
                .containsOnly(PredictionType.YIELD_PREDICTION);
    }

    @Test
    void historyIsEmptyForFarmerWithoutPredictions() throws Exception {
        mockMvc.perform(get(HISTORY_URL).header(AUTH, tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items").isArray())
                .andExpect(jsonPath("$.totalElements").value(0))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(10))
                .andExpect(jsonPath("$.totalPages").value(0));
    }

    @Test
    void historyIsOrderedPaginatedAndFarmerScoped() throws Exception {
        Prediction oldest = seed(profileA, Instant.now().minusSeconds(3600));
        Prediction middle = seed(profileA, Instant.now().minusSeconds(1800));
        Prediction newest = seed(profileA, Instant.now().minusSeconds(60));
        Prediction otherFarmers = seed(profileB, Instant.now().minusSeconds(120));

        mockMvc.perform(get(HISTORY_URL + "?page=0&size=2").header(AUTH, tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.items.length()").value(2))
                .andExpect(jsonPath("$.items[0].id").value(newest.getId().toString()))
                .andExpect(jsonPath("$.items[1].id").value(middle.getId().toString()));

        mockMvc.perform(get(HISTORY_URL + "?page=1&size=2").header(AUTH, tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(1))
                .andExpect(jsonPath("$.items[0].id").value(oldest.getId().toString()));

        mockMvc.perform(get(HISTORY_URL).header(AUTH, tokenB))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.items[0].id").value(otherFarmers.getId().toString()));
    }

    @Test
    void historyIsRejectedWithoutAuthentication() throws Exception {
        mockMvc.perform(get(HISTORY_URL))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void historyRequiresFarmerProfile() throws Exception {
        User noProfile = saveUser("prediction.noprofile@example.com");
        String token = bearer(noProfile);

        mockMvc.perform(get(HISTORY_URL).header(AUTH, token))
                .andExpect(status().isForbidden());
    }

    @Test
    void predictionsRequireFarmerProfile() throws Exception {
        User noProfile = saveUser("prediction.noprofile.predict@example.com");
        String token = bearer(noProfile);

        mockMvc.perform(post(CROP_TYPE_URL)
                        .header(AUTH, token)
                        .contentType(JSON)
                        .content(CROP_TYPE_BODY))
                .andExpect(status().isForbidden());

        assertThat(predictionRepository.count()).isZero();
    }

    private Prediction seed(UUID farmerId, Instant createdAt) {
        Prediction prediction = new Prediction(
                null, farmerId, null, PredictionType.CROP_RECOMMENDATION,
                PredictionStatus.SUCCESS, "{\"modelVariant\":\"feature_engineering\"}",
                UUID.randomUUID());
        prediction.setResultSnapshot("{\"predictedCrop\":\"Paddy\"}");
        prediction.setStatus(PredictionStatus.SUCCESS);
        prediction.setCreatedAt(createdAt);
        prediction.setStartedAt(createdAt);
        prediction.setCompletedAt(createdAt);
        return predictionRepository.saveAndFlush(prediction);
    }

    private String withKey(String body, String key) {
        return body.replaceFirst("\\{", "{\"idempotencyKey\":\"" + key + "\",");
    }

    private User saveUser(String email) {
        return userRepository.saveAndFlush(
                new User(email, passwordEncoder.encode("secret123"), UserRole.FARMER));
    }

    private String bearer(User user) {
        return "Bearer " + jwtService.generateAccessToken(user);
    }

    private void createProfile(String token, String fullName) throws Exception {
        mockMvc.perform(post(PROFILE_URL)
                        .header(AUTH, token)
                        .contentType(JSON)
                        .content("{\"fullName\":\"" + fullName +
                                "\",\"phoneNumber\":\"+959123456789\"}"))
                .andExpect(status().isCreated());
    }

    private CropTypePredictionResponse cropTypeFixture() {
        CropTypePredictionResponse response = new CropTypePredictionResponse();
        response.setPredictedCrop("Paddy");
        response.setConfidence(0.92);
        response.setTopPredictions(List.of(
                Map.of("crop", "Paddy", "confidence", 0.92),
                Map.of("crop", "Maize", "confidence", 0.03),
                Map.of("crop", "Wheat", "confidence", 0.02),
                Map.of("crop", "Sugarcane", "confidence", 0.02),
                Map.of("crop", "Tea", "confidence", 0.01)));
        response.setModelMetrics(Map.of("variant", "feature_engineering"));
        return response;
    }

    private CropYieldPredictionResponse cropYieldFixture() {
        CropYieldPredictionResponse response = new CropYieldPredictionResponse();
        response.setPredictedYield(0.9);
        response.setModelMetrics(Map.of("variant", "feature_engineering"));
        return response;
    }

    private YieldLevelPredictionResponse yieldLevelFixture() {
        YieldLevelPredictionResponse response = new YieldLevelPredictionResponse();
        response.setPredictedLevel("High");
        response.setProbabilityHigh(0.8);
        response.setProbabilityLow(0.2);
        response.setModelMetrics(Map.of("variant", "feature_engineering"));
        return response;
    }
}
