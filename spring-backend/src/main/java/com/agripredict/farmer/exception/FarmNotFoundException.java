package com.agripredict.farmer.exception;

import java.util.UUID;

/**
 * Thrown when a farm does not exist or is not owned by the authenticated
 * farmer. The two cases are intentionally indistinguishable to avoid leaking
 * the existence of another farmer's records.
 */
public class FarmNotFoundException extends RuntimeException {

    public FarmNotFoundException(UUID farmId) {
        super("Farm not found: " + farmId);
    }
}
