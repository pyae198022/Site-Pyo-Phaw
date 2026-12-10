package com.agripredict.farmer.exception;

import java.util.UUID;

/**
 * Thrown when a crop exists but is not ACTIVE and cannot be used.
 */
public class CropNotActiveException extends RuntimeException {

    public CropNotActiveException(UUID cropId) {
        super("Crop is not active: " + cropId);
    }
}
