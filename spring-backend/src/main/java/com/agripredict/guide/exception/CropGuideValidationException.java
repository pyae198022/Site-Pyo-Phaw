package com.agripredict.guide.exception;

/**
 * Business-rule violation on crop-guide admin writes (e.g. duplicate stage
 * number, source reference from another guide). Mapped to HTTP 400 by
 * {@link com.agripredict.common.web.GlobalExceptionHandler}.
 */
public class CropGuideValidationException extends RuntimeException {

    public CropGuideValidationException(String message) {
        super(message);
    }
}
