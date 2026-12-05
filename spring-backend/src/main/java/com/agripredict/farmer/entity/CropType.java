package com.agripredict.farmer.entity;

/**
 * CropType enum mapped to the crop_type column in the crops table.
 * Values must exactly match the database CHECK constraint: 'OFFICIAL' or 'CUSTOM'.
 */
public enum CropType {

    OFFICIAL,
    CUSTOM
}