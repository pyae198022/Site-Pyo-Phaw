package com.agripredict.farmer.exception;

import java.util.UUID;

/**
 * Thrown when a crop with the given ID does not exist.
 */
public class CropNotFoundException extends RuntimeException {

    public CropNotFoundException(UUID cropId) {
        super("Crop not found: " + cropId);
    }
}
