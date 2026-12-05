package com.agripredict.farmer.exception;

import java.util.UUID;

/**
 * Thrown when a farm references a township that exists but is not ACTIVE.
 */
public class TownshipNotActiveException extends RuntimeException {

    public TownshipNotActiveException(UUID townshipId) {
        super("Township is not active: " + townshipId);
    }
}
