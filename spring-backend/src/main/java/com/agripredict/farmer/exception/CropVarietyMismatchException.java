package com.agripredict.farmer.exception;

import java.util.UUID;

/**
 * Thrown when a crop variety does not belong to the specified crop.
 */
public class CropVarietyMismatchException extends RuntimeException {

    public CropVarietyMismatchException(UUID varietyId, UUID cropId) {
        super("Crop variety " + varietyId + " does not belong to crop " + cropId);
    }
}
