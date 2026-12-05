package com.agripredict.farmer.dto;

import jakarta.validation.constraints.Size;

/**
 * Optional profile fields accepted by the Farmer Profile API. Length limits
 * mirror the V2 {@code farmer_profiles} column definitions; all fields are
 * optional and null is allowed.
 */
public record FarmerProfileRequest(
        @Size(max = 150) String fullName,
        @Size(max = 30) String phoneNumber,
        @Size(max = 255) String addressLine1,
        @Size(max = 255) String addressLine2) {
}
