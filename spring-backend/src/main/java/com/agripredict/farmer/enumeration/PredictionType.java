package com.agripredict.farmer.enumeration;

import jakarta.persistence.Enumerated;

/**
 * Prediction type enum mapped to the predictions table.
 * CROP_RECOMMENDATION and YIELD_PREDICTION are the supported types.
 */
public enum PredictionType {

    CROP_RECOMMENDATION,

    YIELD_PREDICTION
}