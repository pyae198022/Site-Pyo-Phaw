package com.agripredict.guide.entity;

/**
 * Category of fertilizer described in a fertilizer guide. Stored as
 * VARCHAR(20) with a CHECK constraint in V18.
 */
public enum FertilizerType {
    ORGANIC,
    NITROGEN,
    PHOSPHORUS,
    POTASSIUM,
    COMPOUND,
    OTHER
}
