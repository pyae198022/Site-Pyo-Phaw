package com.agripredict.auth.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** New accounts sign in by phone; the phone field also accepts legacy email IDs. */
public record LoginRequest(
        @NotBlank(message = "Phone number is required")
        @Size(max = 255, message = "Phone number must be at most 255 characters")
        @JsonAlias("email") String phone,

        @NotBlank(message = "Password is required")
        String password
) {
}
