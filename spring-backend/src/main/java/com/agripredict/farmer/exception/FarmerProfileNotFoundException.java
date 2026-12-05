package com.agripredict.farmer.exception;

/**
 * Thrown when the authenticated farmer has no profile.
 */
public class FarmerProfileNotFoundException extends RuntimeException {

    public FarmerProfileNotFoundException() {
        super("Farmer profile not found");
    }
}
