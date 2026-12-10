package com.agripredict.farmer.enumeration;

import jakarta.persistence.Enumerated;

/**
 * Prediction status enum mapped to the predictions table.
 * PENDING, SUCCESS, and FAILED are the supported statuses.
 */
public enum PredictionStatus {

    PENDING,

    SUCCESS,

    FAILED
}