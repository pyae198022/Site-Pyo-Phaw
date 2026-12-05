package com.agripredict.farmer.dto;

import com.agripredict.farmer.entity.FarmerProfile;
import com.agripredict.farmer.entity.FarmerProfileStatus;

import java.time.Instant;
import java.util.UUID;

/**
 * Public representation of a farmer profile. Intentionally excludes the
 * owning {@code User} and any security fields such as {@code passwordHash}.
 */
public record FarmerProfileResponse(
        UUID id,
        String fullName,
        String phoneNumber,
        String addressLine1,
        String addressLine2,
        FarmerProfileStatus status,
        Instant createdAt,
        Instant updatedAt) {

    public static FarmerProfileResponse from(FarmerProfile profile) {
        return new FarmerProfileResponse(
                profile.getId(),
                profile.getFullName(),
                profile.getPhoneNumber(),
                profile.getAddressLine1(),
                profile.getAddressLine2(),
                profile.getStatus(),
                profile.getCreatedAt(),
                profile.getUpdatedAt());
    }
}
