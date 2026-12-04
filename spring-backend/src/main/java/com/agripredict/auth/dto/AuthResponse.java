package com.agripredict.auth.dto;

/**
 * Successful authentication payload. Token type is always normalized to
 * {@code Bearer}; token generation itself belongs to the JWT/service layer.
 */
public record AuthResponse(
        String accessToken,
        String tokenType,
        long expiresIn,
        UserResponse user
) {

    public AuthResponse {
        tokenType = "Bearer";
    }

    public static AuthResponse of(String accessToken, long expiresIn, UserResponse user) {
        return new AuthResponse(accessToken, "Bearer", expiresIn, user);
    }
}
