package com.agripredict.guide.entity;

/**
 * Growing season for a cultivation guide. Stored as VARCHAR(20) with a CHECK
 * constraint in V18. Keys align with the frontend SEASON_LABELS map.
 */
public enum GuideSeason {
    RAINY,
    SUMMER,
    WINTER
}
