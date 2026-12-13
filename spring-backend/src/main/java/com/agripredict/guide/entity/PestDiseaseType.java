package com.agripredict.guide.entity;

/**
 * Whether a pest/disease record describes an animal pest or a plant disease.
 * Stored as VARCHAR(10) with a CHECK constraint in V18.
 */
public enum PestDiseaseType {
    PEST,
    DISEASE
}
