package com.agripredict.farmer.exception;

import java.util.UUID;

/**
 * Thrown when an operation that requires an ACTIVE farm targets an archived
 * farm. Archived farms remain readable but are immutable until restored.
 */
public class FarmArchivedException extends RuntimeException {

    public FarmArchivedException(UUID farmId) {
        super("Farm is archived: " + farmId);
    }
}
