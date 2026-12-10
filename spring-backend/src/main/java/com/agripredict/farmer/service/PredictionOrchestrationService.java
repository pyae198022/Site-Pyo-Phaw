package com.agripredict.farmer.service;

import com.agripredict.farmer.dto.*;
import com.agripredict.farmer.entity.Farm;
import com.agripredict.farmer.entity.WeatherDataClassification;
import com.agripredict.farmer.entity.WeatherRecord;
import com.agripredict.farmer.entity.WeatherSource;
import com.agripredict.farmer.provider.FastApiMlPredictionClient;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import java.util.Optional;

import static java.time.Instant.now;

@Service
@Transactional
public interface PredictionOrchestrationService {

    /**
     * Orchestrate a crop type prediction for the specified farm.
     * Verifies farm ownership, assembles inputs from verified sources,
     * resolves weather context, and calls the ML adapter.
     */
    CropTypePredictionResponse predictCropType(UUID farmerId, UUID farmId, CropTypePredictionRequest request);

    /**
     * Orchestrate a crop type prediction from manually entered inputs.
     * Does not require a registered farm. Persists the attempt (input and
     * result snapshots, idempotency) before and after the ML call.
     */
    CropTypePredictionResponse predictCropType(UUID farmerId, CropTypePredictionRequest request);

    /**
     * Orchestrate a crop yield prediction for the specified farm.
     * Verifies farm ownership, assembles inputs from verified sources,
     * resolves weather context, and calls the ML adapter.
     * Rejects guarded baseline variant for normal farmer-facing use.
     */
    CropYieldPredictionResponse predictCropYield(UUID farmerId, UUID farmId, CropYieldPredictionRequest request);

    /**
     * Orchestrate a crop yield prediction from manually entered inputs.
     * Does not require a registered farm. Persists the attempt.
     */
    CropYieldPredictionResponse predictCropYield(UUID farmerId, CropYieldPredictionRequest request);

    /**
     * Orchestrate a yield level prediction for the specified farm.
     * Verifies farm ownership, assembles inputs from verified sources,
     * resolves weather context, and calls the ML adapter.
     * Rejects guarded baseline variant for normal farmer-facing use.
     */
    YieldLevelPredictionResponse predictYieldLevel(UUID farmerId, UUID farmId, YieldLevelPredictionRequest request);

    /**
     * Orchestrate a yield level prediction from manually entered inputs.
     * Does not require a registered farm. Persists the attempt.
     */
    YieldLevelPredictionResponse predictYieldLevel(UUID farmerId, YieldLevelPredictionRequest request);

    /**
     * Check if the ML service is available.
     */
    boolean isMlServiceAvailable();

    /**
     * Resolve the latest CURRENT_ESTIMATE weather record for a farm.
     * Returns null if no valid record exists.
     */
    Optional<WeatherRecord> resolveCurrentEstimate(UUID farmId);

    /**
     * Resolve the farm's region name from its township relationship.
     */
    String resolveFarmRegion(UUID farmId);

    /**
     * Map required ML input features from verified sources.
     * Returns a map of feature name to value, plus a list of missing inputs.
     */
    Map<String, Object> assembleInputFeatures(UUID farmId, CropTypePredictionRequest request);
    Map<String, Object> assembleInputFeatures(UUID farmId, CropYieldPredictionRequest request);
    Map<String, Object> assembleInputFeatures(UUID farmId, YieldLevelPredictionRequest request);
}
