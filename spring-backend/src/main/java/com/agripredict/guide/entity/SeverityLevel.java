package com.agripredict.guide.entity;

/**
 * Relative severity of a pest or disease. Stored as VARCHAR(10) with a CHECK
 * constraint in V18.
 */
public enum SeverityLevel {
    LOW,
    MEDIUM,
    HIGH
}
