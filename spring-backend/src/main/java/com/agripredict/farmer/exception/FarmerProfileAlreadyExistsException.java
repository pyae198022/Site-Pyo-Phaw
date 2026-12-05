package com.agripredict.farmer.exception;

/**
 * Thrown when a farmer already owns a profile. The {@code user_id} unique
 * constraint allows exactly one profile per user.
 */
public class FarmerProfileAlreadyExistsException extends RuntimeException {

    public FarmerProfileAlreadyExistsException() {
        super("Farmer profile already exists");
    }
}
