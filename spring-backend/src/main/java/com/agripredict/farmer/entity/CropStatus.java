package com.agripredict.farmer.entity;

/**
 * CropStatus enum mapped to the status column in the crops table.
 * Values must exactly match the database CHECK constraint: 'ACTIVE' or 'INACTIVE'.
 */
public enum CropStatus {

    ACTIVE,
    INACTIVE
}