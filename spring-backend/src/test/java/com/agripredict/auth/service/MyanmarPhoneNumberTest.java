package com.agripredict.auth.service;

import com.agripredict.auth.exception.PhoneNumberInvalidException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MyanmarPhoneNumberTest {

    @Test
    void normalizesLocalFormatWithSeparators() {
        assertThat(MyanmarPhoneNumber.normalize("09 123 456 789"))
                .isEqualTo("+959123456789");
        assertThat(MyanmarPhoneNumber.normalize("09-123-456-789"))
                .isEqualTo("+959123456789");
    }

    @Test
    void normalizesLocalFormatWithoutLeadingZero() {
        assertThat(MyanmarPhoneNumber.normalize("9123456789"))
                .isEqualTo("+959123456789");
    }

    @Test
    void normalizesCountryCodePrefix() {
        assertThat(MyanmarPhoneNumber.normalize("959123456789"))
                .isEqualTo("+959123456789");
        assertThat(MyanmarPhoneNumber.normalize("+95 9 123 456 789"))
                .isEqualTo("+959123456789");
        assertThat(MyanmarPhoneNumber.normalize("00959123456789"))
                .isEqualTo("+959123456789");
    }

    @Test
    void keepsAlreadyNormalizedValue() {
        assertThat(MyanmarPhoneNumber.normalize("+959123456789"))
                .isEqualTo("+959123456789");
    }

    @Test
    void rejectsBlankInput() {
        assertThatThrownBy(() -> MyanmarPhoneNumber.normalize(null))
                .isInstanceOf(PhoneNumberInvalidException.class)
                .hasMessage("Phone number is required");
        assertThatThrownBy(() -> MyanmarPhoneNumber.normalize("   "))
                .isInstanceOf(PhoneNumberInvalidException.class);
    }

    @Test
    void rejectsNonNumericInput() {
        assertThatThrownBy(() -> MyanmarPhoneNumber.normalize("not-a-phone"))
                .isInstanceOf(PhoneNumberInvalidException.class)
                .hasMessage("Enter a valid phone number");
    }

    @Test
    void rejectsNumbersThatAreTooShort() {
        assertThatThrownBy(() -> MyanmarPhoneNumber.normalize("12345"))
                .isInstanceOf(PhoneNumberInvalidException.class)
                .hasMessageContaining("Enter a valid phone number");
    }
}
