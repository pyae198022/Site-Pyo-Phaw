package com.agripredict.farmer.exception;

/**
 * Thrown when a CropVariety duplicate name is detected within the same crop.
 * Distinct from IllegalArgumentException to allow precise HTTP 409 mapping
 * in GlobalExceptionHandler, separate from other business validation errors.
 */
public class DuplicateVarietyNameException extends RuntimeException {

    public DuplicateVarietyNameException(String message) {
        super(message);
    }
}