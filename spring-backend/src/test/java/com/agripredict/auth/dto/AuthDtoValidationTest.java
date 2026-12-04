package com.agripredict.auth.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.Set;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

class AuthDtoValidationTest {

    private static final Validator VALIDATOR =
            Validation.buildDefaultValidatorFactory().getValidator();

    private static Set<String> violatedProperties(Set<? extends ConstraintViolation<?>> violations) {
        return violations.stream()
                .map(v -> v.getPropertyPath().toString())
                .collect(Collectors.toSet());
    }

    @Test
    void acceptsValidRegistrationRequest() {
        RegisterRequest request = new RegisterRequest("farmer@example.com", "secret123");

        assertThat(VALIDATOR.validate(request)).isEmpty();
    }

    @Test
    void rejectsMissingRegistrationEmail() {
        assertThat(violatedProperties(VALIDATOR.validate(new RegisterRequest(null, "secret123"))))
                .contains("email");
        assertThat(violatedProperties(VALIDATOR.validate(new RegisterRequest("   ", "secret123"))))
                .contains("email");
    }

    @Test
    void rejectsInvalidRegistrationEmailFormat() {
        assertThat(violatedProperties(VALIDATOR.validate(new RegisterRequest("not-an-email", "secret123"))))
                .contains("email");
    }

    @Test
    void rejectsMissingRegistrationPassword() {
        assertThat(violatedProperties(VALIDATOR.validate(new RegisterRequest("farmer@example.com", null))))
                .contains("password");
    }

    @Test
    void rejectsRegistrationPasswordShorterThanEightCharacters() {
        assertThat(violatedProperties(VALIDATOR.validate(new RegisterRequest("farmer@example.com", "short12"))))
                .contains("password");
    }

    @Test
    void acceptsRegistrationPasswordAt72Utf8ByteBoundary() {
        String password = "\u00e9".repeat(36); // "é" = 2 UTF-8 bytes -> 72 bytes, 36 chars
        assertThat(password.getBytes(StandardCharsets.UTF_8)).hasSize(72);
        assertThat(password).hasSize(36);

        assertThat(VALIDATOR.validate(new RegisterRequest("farmer@example.com", password))).isEmpty();
    }

    @Test
    void rejectsRegistrationPasswordExceeding72Utf8Bytes() {
        String password = "\u00e9".repeat(37); // 74 bytes, 37 chars
        assertThat(password.getBytes(StandardCharsets.UTF_8)).hasSize(74);
        assertThat(password).hasSize(37);

        Set<ConstraintViolation<RegisterRequest>> violations =
                VALIDATOR.validate(new RegisterRequest("farmer@example.com", password));

        assertThat(violatedProperties(violations)).contains("password");
        assertThat(violations).anyMatch(v -> v.getMessage().contains("72 UTF-8 bytes"));
    }

    @Test
    void rejectsAsciiPasswordExceeding72BytesEvenWhenOnly73Characters() {
        String password = "a".repeat(73);

        assertThat(violatedProperties(VALIDATOR.validate(new RegisterRequest("farmer@example.com", password))))
                .contains("password");
    }

    @Test
    void loginAcceptsShortButPresentPassword() {
        LoginRequest request = new LoginRequest("farmer@example.com", "short");

        assertThat(VALIDATOR.validate(request)).isEmpty();
    }

    @Test
    void loginRejectsMissingPasswordAndInvalidEmail() {
        assertThat(violatedProperties(VALIDATOR.validate(new LoginRequest("farmer@example.com", null))))
                .contains("password");
        assertThat(violatedProperties(VALIDATOR.validate(new LoginRequest("not-an-email", "secret123"))))
                .contains("email");
    }
}
