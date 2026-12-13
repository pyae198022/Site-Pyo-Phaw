package com.agripredict.guide.exception;

/**
 * Thrown when a crop guide (or a requested sub-resource of it) does not exist
 * or is not visible to the caller. Mapped to HTTP 404 by
 * {@link com.agripredict.common.web.GlobalExceptionHandler}.
 */
public class CropGuideNotFoundException extends RuntimeException {

    public CropGuideNotFoundException(String message) {
        super(message);
    }

    public static CropGuideNotFoundException forId(java.util.UUID guideId) {
        return new CropGuideNotFoundException("Crop guide not found: " + guideId);
    }
}
