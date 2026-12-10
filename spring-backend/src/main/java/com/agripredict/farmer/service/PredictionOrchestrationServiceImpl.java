package com.agripredict.farmer.service;

import com.agripredict.farmer.dto.*;
import com.agripredict.farmer.entity.*;
import com.agripredict.farmer.enumeration.PredictionStatus;
import com.agripredict.farmer.enumeration.PredictionType;
import com.agripredict.farmer.exception.PredictionConflictException;
import com.agripredict.farmer.provider.FastApiMlPredictionClient;
import com.agripredict.farmer.repository.FarmRepository;
import com.agripredict.farmer.repository.PredictionRepository;
import com.agripredict.farmer.repository.WeatherRecordRepository;
import com.agripredict.farmer.config.MlServiceProperties;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClientException;
import java.math.BigDecimal;
import java.time.Duration;
import java.util.*;
import java.util.Optional;
import java.util.function.Supplier;

import static java.time.Instant.now;

@Service
@Transactional
public class PredictionOrchestrationServiceImpl implements PredictionOrchestrationService {

    /**
     * A PENDING attempt older than this is considered abandoned (e.g. the
     * process crashed mid-call) and may be re-attempted with the same key.
     */
    private static final Duration STALE_PENDING_ATTEMPT = Duration.ofMinutes(10);
    private static final int MAX_ERROR_MESSAGE_LENGTH = 4000;

    private final FastApiMlPredictionClient mlClient;
    private final FarmRepository farmRepository;
    private final WeatherRecordRepository weatherRecordRepository;
    private final MlServiceProperties mlProperties;
    private final PredictionRepository predictionRepository;
    private final PredictionPersistenceService persistenceService;
    private final ObjectMapper objectMapper;

    @Value("${agripredict.weather.freshness-days:30}")
    private int weatherFreshnessDays;

    public PredictionOrchestrationServiceImpl(
            FastApiMlPredictionClient mlClient,
            FarmRepository farmRepository,
            WeatherRecordRepository weatherRecordRepository,
            MlServiceProperties mlProperties,
            PredictionRepository predictionRepository,
            PredictionPersistenceService persistenceService,
            ObjectMapper objectMapper) {
        this.mlClient = mlClient;
        this.farmRepository = farmRepository;
        this.weatherRecordRepository = weatherRecordRepository;
        this.mlProperties = mlProperties;
        this.predictionRepository = predictionRepository;
        this.persistenceService = persistenceService;
        this.objectMapper = objectMapper;
    }

    @PostConstruct
    public void init() {
        if (!mlClient.isAvailable()) {
            System.out.println("WARNING: ML service not available at orchestration startup: " + mlClient.getSource());
        }
    }

    private void validateModelVariant(String modelVariant) {
        if (modelVariant == null || !"feature_engineering".equals(modelVariant)) {
            throw new IllegalArgumentException(
                    "Unsupported model variant: '" + (modelVariant != null ? modelVariant : "null") + "'. " +
                            "Only 'feature_engineering' is supported for farmer-facing predictions. " +
                            "baseline and advanced variants are not available.");
        }
    }

    @Override
    public CropTypePredictionResponse predictCropType(UUID farmerId, UUID farmId, CropTypePredictionRequest request) {
        Farm farm = farmRepository.findById(farmId)
                .orElseThrow(() -> new IllegalArgumentException("Farm not found: " + farmId));

        if (!farm.getFarmer().getId().equals(farmerId)) {
            throw new SecurityException("Access denied: Farm ID " + farmId + " does not belong to farmer ID " + farmerId);
        }

        // Validate model variant - only feature_engineering supported
        validateModelVariant(request.getModelVariant());

        // Assemble input features
        Map<String, Object> inputs = assembleInputFeatures(farmId, request);

        // Check for missing required inputs
        List<String> missing = new ArrayList<>();
        for (Map.Entry<String, Object> entry : inputs.entrySet()) {
            if (entry.getValue() == null) {
                missing.add(entry.getKey());
            }
        }
        if (!missing.isEmpty()) {
            throw new IllegalArgumentException(
                    "Missing required ML inputs: " + String.join(", ", missing) +
                            ". Cannot call Python service with incomplete data.");
        }

        // Persist the attempt, call the ML adapter, and record the outcome.
        return executeWithPersistence(farmerId, farmId, PredictionType.CROP_RECOMMENDATION,
                request, request.getIdempotencyKey(), CropTypePredictionResponse.class,
                () -> mlClient.predictCropType(request));
    }

    @Override
    public CropYieldPredictionResponse predictCropYield(UUID farmerId, UUID farmId, CropYieldPredictionRequest request) {
        Farm farm = farmRepository.findById(farmId)
                .orElseThrow(() -> new IllegalArgumentException("Farm not found: " + farmId));

        if (!farm.getFarmer().getId().equals(farmerId)) {
            throw new SecurityException("Access denied: Farm ID " + farmId + " does not belong to farmer ID " + farmerId);
        }

        // Validate model variant - only feature_engineering supported
        validateModelVariant(request.getModelVariant());

        // Assemble input features
        Map<String, Object> inputs = assembleInputFeatures(farmId, request);

        // Check for missing required inputs
        List<String> missing = new ArrayList<>();
        for (Map.Entry<String, Object> entry : inputs.entrySet()) {
            if (entry.getValue() == null) {
                missing.add(entry.getKey());
            }
        }
        if (!missing.isEmpty()) {
            throw new IllegalArgumentException(
                    "Missing required ML inputs: " + String.join(", ", missing) +
                            ". Cannot call Python service with incomplete data.");
        }

        // Persist the attempt, call the ML adapter, and record the outcome.
        return executeWithPersistence(farmerId, farmId, PredictionType.YIELD_PREDICTION,
                request, request.getIdempotencyKey(), CropYieldPredictionResponse.class,
                () -> mlClient.predictCropYield(request));
    }

    @Override
    public YieldLevelPredictionResponse predictYieldLevel(UUID farmerId, UUID farmId, YieldLevelPredictionRequest request) {
        Farm farm = farmRepository.findById(farmId)
                .orElseThrow(() -> new IllegalArgumentException("Farm not found: " + farmId));

        if (!farm.getFarmer().getId().equals(farmerId)) {
            throw new SecurityException("Access denied: Farm ID " + farmId + " does not belong to farmer ID " + farmerId);
        }

        // Validate model variant - only feature_engineering supported
        validateModelVariant(request.getModelVariant());

        // Assemble input features
        Map<String, Object> inputs = assembleInputFeatures(farmId, request);

        // Check for missing required inputs
        List<String> missing = new ArrayList<>();
        for (Map.Entry<String, Object> entry : inputs.entrySet()) {
            if (entry.getValue() == null) {
                missing.add(entry.getKey());
            }
        }
        if (!missing.isEmpty()) {
            throw new IllegalArgumentException(
                    "Missing required ML inputs: " + String.join(", ", missing) +
                            ". Cannot call Python service with incomplete data.");
        }

        // Persist the attempt, call the ML adapter, and record the outcome.
        return executeWithPersistence(farmerId, farmId, PredictionType.YIELD_PREDICTION,
                request, request.getIdempotencyKey(), YieldLevelPredictionResponse.class,
                () -> mlClient.predictYieldLevel(request));
    }

    @Override
    public CropTypePredictionResponse predictCropType(UUID farmerId, CropTypePredictionRequest request) {
        validateModelVariant(request.getModelVariant());
        requireCompleteRequestInputs(request);
        return executeWithPersistence(farmerId, null, PredictionType.CROP_RECOMMENDATION,
                request, request.getIdempotencyKey(), CropTypePredictionResponse.class,
                () -> mlClient.predictCropType(request));
    }

    @Override
    public CropYieldPredictionResponse predictCropYield(UUID farmerId, CropYieldPredictionRequest request) {
        validateModelVariant(request.getModelVariant());
        requireCompleteRequestInputs(request);
        return executeWithPersistence(farmerId, null, PredictionType.YIELD_PREDICTION,
                request, request.getIdempotencyKey(), CropYieldPredictionResponse.class,
                () -> mlClient.predictCropYield(request));
    }

    @Override
    public YieldLevelPredictionResponse predictYieldLevel(UUID farmerId, YieldLevelPredictionRequest request) {
        validateModelVariant(request.getModelVariant());
        requireCompleteRequestInputs(request);
        return executeWithPersistence(farmerId, null, PredictionType.YIELD_PREDICTION,
                request, request.getIdempotencyKey(), YieldLevelPredictionResponse.class,
                () -> mlClient.predictYieldLevel(request));
    }

    /**
     * Shared persistence wrapper for every supported prediction workflow:
     * idempotent replay of a stored SUCCESS result, PENDING insert before the
     * ML call, SUCCESS/FAILED recording after it, and preservation of the
     * existing error contract when the ML call fails.
     */
    private <T> T executeWithPersistence(UUID farmerId, UUID farmId, PredictionType predictionType,
                                        AgriInputBase request, String rawIdempotencyKey,
                                        Class<T> responseType, Supplier<T> mlCall) {
        UUID key = resolveIdempotencyKey(rawIdempotencyKey);

        Optional<Prediction> existing =
                predictionRepository.findByFarmerIdAndIdempotencyKey(farmerId, key);

        Prediction attempt;
        if (existing.isPresent()) {
            Prediction previous = existing.get();
            if (previous.getStatus() == PredictionStatus.SUCCESS) {
                return fromJson(previous.getResultSnapshot(), responseType, key);
            }
            if (previous.getStatus() == PredictionStatus.PENDING && !isStalePending(previous)) {
                throw new PredictionConflictException(
                        "A prediction with idempotency key " + key + " is already in progress");
            }
            attempt = persistenceService.retryAttempt(previous.getId());
        } else {
            try {
                attempt = persistenceService.beginAttempt(
                        farmerId, farmId, predictionType, toJson(request), key);
            } catch (DataIntegrityViolationException e) {
                throw new PredictionConflictException(
                        "A prediction with idempotency key " + key + " is already in progress");
            }
        }

        T response;
        try {
            response = mlCall.get();
        } catch (Exception e) {
            persistenceService.markFailed(attempt.getId(),
                    e.getClass().getSimpleName(), truncate(e.getMessage()));
            throw new IllegalStateException("ML service unavailable: " + e.getMessage());
        }
        persistenceService.markSuccess(attempt.getId(), toJson(response));
        return response;
    }

    /**
     * Farm-less predictions use the manually entered request fields as the
     * model inputs, mirroring the direct ML contract.
     */
    private void requireCompleteRequestInputs(AgriInputBase request) {
        Map<String, Object> inputs = new LinkedHashMap<>();
        inputs.put("region", request.getRegion());
        inputs.put("year", request.getYear());
        inputs.put("cropType", request.getCropType());
        inputs.put("sownAcre", request.getSownAcre());
        inputs.put("soilType", request.getSoilType());
        inputs.put("avgTemperature", request.getAvgTemperature());
        inputs.put("totalRainfall", request.getTotalRainfall());
        inputs.put("avgHumidity", request.getAvgHumidity());
        inputs.put("waterSource", request.getWaterSource());
        inputs.put("seedingSeason", request.getSeedingSeason());

        List<String> missing = new ArrayList<>();
        for (Map.Entry<String, Object> entry : inputs.entrySet()) {
            if (entry.getValue() == null) {
                missing.add(entry.getKey());
            }
        }
        if (!missing.isEmpty()) {
            throw new IllegalArgumentException(
                    "Missing required ML inputs: " + String.join(", ", missing) +
                            ". Cannot call Python service with incomplete data.");
        }
    }

    private UUID resolveIdempotencyKey(String rawIdempotencyKey) {
        if (rawIdempotencyKey == null || rawIdempotencyKey.isBlank()) {
            return UUID.randomUUID();
        }
        try {
            return UUID.fromString(rawIdempotencyKey.trim());
        } catch (IllegalArgumentException e) {
            // Non-UUID keys never affected the call before; keep that contract
            // and treat this attempt as non-idempotent instead of failing it.
            return UUID.randomUUID();
        }
    }

    private boolean isStalePending(Prediction prediction) {
        return prediction.getStartedAt() == null
                || prediction.getStartedAt().isBefore(now().minus(STALE_PENDING_ATTEMPT));
    }

    private <T> T fromJson(String json, Class<T> responseType, UUID key) {
        try {
            return objectMapper.readValue(json, responseType);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException(
                    "Stored prediction result for idempotency key " + key + " could not be read", e);
        }
    }

    private String toJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Failed to serialize prediction snapshot", e);
        }
    }

    private String truncate(String message) {
        if (message == null) {
            return "Unknown ML service error";
        }
        return message.length() <= MAX_ERROR_MESSAGE_LENGTH
                ? message
                : message.substring(0, MAX_ERROR_MESSAGE_LENGTH);
    }

    @Override
    public boolean isMlServiceAvailable() {
        return mlClient.isAvailable();
    }

    @Override
    public Optional<WeatherRecord> resolveCurrentEstimate(UUID farmId) {
        return weatherRecordRepository.findTopByFarm_IdOrderByCreatedAtDesc(farmId);
    }

    @Override
    public String resolveFarmRegion(UUID farmId) {
        return farmRepository.findById(farmId)
                .map(f -> f.getTownship().getRegion().getName())
                .orElse(null);
    }

    @Override
    public Map<String, Object> assembleInputFeatures(UUID farmId, CropTypePredictionRequest request) {
        Map<String, Object> inputs = new HashMap<>();

        // 1. region - from farm's township relationship
        String region = resolveFarmRegion(farmId);
        inputs.put("region", region);

        // 2. year - from request
        inputs.put("year", request.getYear());

        // 3. crop_type - from request
        inputs.put("cropType", request.getCropType());

        // 4. sown_acre - from farm
        Farm f = farmRepository.findById(farmId).orElse(null);
        if (f != null) {
            inputs.put("sownAcre", f.getAreaAcres());
        } else {
            inputs.put("sownAcre", request.getSownAcre());
        }

        // 5. soil_type - from request
        inputs.put("soilType", request.getSoilType());

        // 5. avg_temperature - from weather record or request
        Optional<WeatherRecord> currentEstimate = resolveCurrentEstimate(farmId);
        if (currentEstimate.isPresent() && currentEstimate.get().getTemperature() != null) {
            inputs.put("avgTemperature", currentEstimate.get().getTemperature());
        } else {
            inputs.put("avgTemperature", request.getAvgTemperature());
        }

        // 7. total_rainfall - from weather record or request
        if (currentEstimate.isPresent() && currentEstimate.get().getPrecipitation() != null) {
            inputs.put("totalRainfall", currentEstimate.get().getPrecipitation());
        } else {
            inputs.put("totalRainfall", request.getTotalRainfall());
        }

        // 8. avg_humidity - from weather record or request
        if (currentEstimate.isPresent() && currentEstimate.get().getRelativeHumidity() != null) {
            inputs.put("avgHumidity", currentEstimate.get().getRelativeHumidity());
        } else {
            inputs.put("avgHumidity", request.getAvgHumidity());
        }

        // 9. water_source - from request
        inputs.put("waterSource", request.getWaterSource());

        // 10. seeding_season - from request
        inputs.put("seedingSeason", request.getSeedingSeason());

        return inputs;
    }

    @Override
    public Map<String, Object> assembleInputFeatures(UUID farmId, CropYieldPredictionRequest request) {
        // CropYieldPredictionRequest has same base fields as CropTypePredictionRequest
        Map<String, Object> inputs = new HashMap<>();

        // 1. region - from farm's township relationship
        String region = resolveFarmRegion(farmId);
        inputs.put("region", region);

        // 2. year - from request
        inputs.put("year", request.getYear());

        // 3. crop_type - from request
        inputs.put("cropType", request.getCropType());

        // 4. sown_acre - from farm
        Farm f = farmRepository.findById(farmId).orElse(null);
        if (f != null) {
            inputs.put("sownAcre", f.getAreaAcres());
        } else {
            inputs.put("sownAcre", request.getSownAcre());
        }

        // 5. soil_type - from request
        inputs.put("soilType", request.getSoilType());

        // 5. avg_temperature - from weather record or request
        Optional<WeatherRecord> currentEstimate = resolveCurrentEstimate(farmId);
        if (currentEstimate.isPresent() && currentEstimate.get().getTemperature() != null) {
            inputs.put("avgTemperature", currentEstimate.get().getTemperature());
        } else {
            inputs.put("avgTemperature", request.getAvgTemperature());
        }

        // 7. total_rainfall - from weather record or request
        if (currentEstimate.isPresent() && currentEstimate.get().getPrecipitation() != null) {
            inputs.put("totalRainfall", currentEstimate.get().getPrecipitation());
        } else {
            inputs.put("totalRainfall", request.getTotalRainfall());
        }

        // 8. avg_humidity - from weather record or request
        if (currentEstimate.isPresent() && currentEstimate.get().getRelativeHumidity() != null) {
            inputs.put("avgHumidity", currentEstimate.get().getRelativeHumidity());
        } else {
            inputs.put("avgHumidity", request.getAvgHumidity());
        }

        // 9. water_source - from request
        inputs.put("waterSource", request.getWaterSource());

        // 10. seeding_season - from request
        inputs.put("seedingSeason", request.getSeedingSeason());

        return inputs;
    }

    @Override
    public Map<String, Object> assembleInputFeatures(UUID farmId, YieldLevelPredictionRequest request) {
        Map<String, Object> inputs = new HashMap<>();

        // 1. region - from farm's township relationship
        String region = resolveFarmRegion(farmId);
        inputs.put("region", region);

        // 2. year - from request
        inputs.put("year", request.getYear());

        // 3. crop_type - from request
        inputs.put("cropType", request.getCropType());

        // 4. sown_acre - from farm
        Farm f = farmRepository.findById(farmId).orElse(null);
        if (f != null) {
            inputs.put("sownAcre", f.getAreaAcres());
        } else {
            inputs.put("sownAcre", request.getSownAcre());
        }

        // 5. soil_type - from request
        inputs.put("soilType", request.getSoilType());

        // 5. avg_temperature - from weather record or request
        Optional<WeatherRecord> currentEstimate = resolveCurrentEstimate(farmId);
        if (currentEstimate.isPresent() && currentEstimate.get().getTemperature() != null) {
            inputs.put("avgTemperature", currentEstimate.get().getTemperature());
        } else {
            inputs.put("avgTemperature", request.getAvgTemperature());
        }

        // 7. total_rainfall - from weather record or request
        if (currentEstimate.isPresent() && currentEstimate.get().getPrecipitation() != null) {
            inputs.put("totalRainfall", currentEstimate.get().getPrecipitation());
        } else {
            inputs.put("totalRainfall", request.getTotalRainfall());
        }

        // 8. avg_humidity - from weather record or request
        if (currentEstimate.isPresent() && currentEstimate.get().getRelativeHumidity() != null) {
            inputs.put("avgHumidity", currentEstimate.get().getRelativeHumidity());
        } else {
            inputs.put("avgHumidity", request.getAvgHumidity());
        }

        // 9. water_source - from request
        inputs.put("waterSource", request.getWaterSource());

        // 10. seeding_season - from request
        inputs.put("seedingSeason", request.getSeedingSeason());

        return inputs;
    }
}
