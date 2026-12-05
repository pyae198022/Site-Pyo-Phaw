package com.agripredict.farmer.entity;

/**
 * Status enum for CropCategory.
 * Mapped to VARCHAR(20) CHECK constraint in the crop_categories table.
 * Values must exactly match: 'ACTIVE' or 'INACTIVE'.
 */
public enum CropCategoryStatus {

    ACTIVE,
    INACTIVE
}