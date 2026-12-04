package com.agripredict.auth.dto;

import com.agripredict.auth.dto.validation.MaxUtf8Bytes;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Registration input. Role and status are intentionally absent: the client
 * cannot supply them, and the service layer always assigns FARMER / ACTIVE.
 *
 * <p>The email is not normalized here; trim + lowercase happens in the service
 * layer after validation.</p>
 */
public record RegisterRequest(

        @NotBlank(message = "Email is required")
        @Email(message = "Email must be a valid address")
        @Size(max = 255, message = "Email must be at most 255 characters")
        String email,

        @NotBlank(message = "Password is required")
        @Size(min = 8, message = "Password must be at least 8 characters")
        @MaxUtf8Bytes(value = 72, message = "Password must be at most 72 UTF-8 bytes")
        String password
) {
}
