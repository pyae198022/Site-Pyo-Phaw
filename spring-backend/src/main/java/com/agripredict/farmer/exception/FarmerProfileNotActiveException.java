package com.agripredict.farmer.exception;

/**
 * Thrown when farm creation or update is attempted by a farmer whose profile
 * is not ACTIVE.
 */
public class FarmerProfileNotActiveException extends RuntimeException {

    public FarmerProfileNotActiveException() {
        super("Farmer profile is not active");
    }
}
