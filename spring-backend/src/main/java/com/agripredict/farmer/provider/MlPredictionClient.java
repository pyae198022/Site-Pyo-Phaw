package com.agripredict.farmer.provider;

import com.agripredict.farmer.config.MlServiceProperties;
import com.agripredict.farmer.dto.*;
import jakarta.annotation.PostConstruct;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public interface MlPredictionClient {

    /**
     * Predict crop type from input features.
     * Returns the predicted crop, confidence, and top 5 predictions.
     */
    CropTypePredictionResponse predictCropType(CropTypePredictionRequest request);

    /**
     * Predict yield level (Low/High) from input features.
     * Returns the predicted level and probabilities.
     */
    YieldLevelPredictionResponse predictYieldLevel(YieldLevelPredictionRequest request);

    /**
     * Predict crop yield (regression) from input features.
     * Returns the predicted yield value and feature importances.
     */
    CropYieldPredictionResponse predictCropYield(CropYieldPredictionRequest request);

    /**
     * Check if the ML service is available.
     */
    boolean isAvailable();

    /**
     * Get the ML service source URL.
     */
    String getSource();
}
