package com.agripredict.farmer.exception;

import java.util.UUID;

/**
 * Thrown when a farm references a township id that does not exist.
 */
public class TownshipNotFoundException extends RuntimeException {

    public TownshipNotFoundException(UUID townshipId) {
        super("Township not found: " + townshipId);
    }
}
