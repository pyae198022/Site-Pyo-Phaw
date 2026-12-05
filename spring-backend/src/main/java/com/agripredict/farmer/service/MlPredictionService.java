package com.agripredict.farmer.service;

import com.agripredict.farmer.dto.*;
import com.agripredict.farmer.provider.FastApiMlPredictionClient;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class MlPredictionService {

    private final FastApiMlPredictionClient mlClient;

    public MlPredictionService(FastApiMlPredictionClient mlClient) {
        this.mlClient = mlClient;
    }

    @PostConstruct
    public void init() {
        // Verify ML service availability at startup
        if (!mlClient.isAvailable()) {
            System.out.println("WARNING: ML service not available at startup: " + mlClient.getSource());
        }
    }

    /**
     * Predict crop type from input features.
     * Only registered farmers can use prediction features.
     */
    public CropTypePredictionResponse predictCropType(UUID farmerId, CropTypePredictionRequest request) {
        // Verify farmer owns at least one farm (ownership checked at controller level)
        // Do not trust farmer ID from request body - use authenticated principal
        return mlClient.predictCropType(request);
    }

    /**
     * Predict yield level (Low/High) from input features.
     * Only registered farmers can use prediction features.
     */
    public YieldLevelPredictionResponse predictYieldLevel(UUID farmerId, YieldLevelPredictionRequest request) {
        return mlClient.predictYieldLevel(request);
    }

    /**
     * Predict crop yield (regression) from input features.
     * Only registered farmers can use prediction features.
     */
    public CropYieldPredictionResponse predictCropYield(UUID farmerId, CropYieldPredictionRequest request) {
        return mlClient.predictCropYield(request);
    }

    /**
     * Check if ML service is available.
     */
    public boolean isMlServiceAvailable() {
        return mlClient.isAvailable();
    }
}
