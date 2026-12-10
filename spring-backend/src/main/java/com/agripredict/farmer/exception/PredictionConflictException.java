package com.agripredict.farmer.exception;

/**
 * Thrown when an idempotent prediction request conflicts with an existing
 * attempt for the same (farmer, idempotency key): a fresh PENDING attempt is
 * already running, or the retry limit for a FAILED attempt is exhausted.
 */
public class PredictionConflictException extends RuntimeException {

    public PredictionConflictException(String message) {
        super(message);
    }
}
