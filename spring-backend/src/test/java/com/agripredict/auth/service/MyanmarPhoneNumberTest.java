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
    void acceptsTenDigitNationalMobile() {
        assertThat(MyanmarPhoneNumber.normalize("0912345678"))
                .isEqualTo("+95912345678");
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
                .hasMessage("Enter a valid Myanmar phone number starting with 09");
    }

    @Test
    void rejectsNumbersThatAreTooShort() {
        assertThatThrownBy(() -> MyanmarPhoneNumber.normalize("12345"))
                .isInstanceOf(PhoneNumberInvalidException.class)
                .hasMessageContaining("Myanmar phone number");
    }

    @Test
    void rejectsForeignNumbers() {
        assertThatThrownBy(() -> MyanmarPhoneNumber.normalize("+14155552671"))
                .isInstanceOf(PhoneNumberInvalidException.class)
                .hasMessage("Enter a Myanmar phone number starting with 09");
        assertThatThrownBy(() -> MyanmarPhoneNumber.normalize("+669699644730"))
                .isInstanceOf(PhoneNumberInvalidException.class);
        assertThatThrownBy(() -> MyanmarPhoneNumber.normalize("0014155552671"))
                .isInstanceOf(PhoneNumberInvalidException.class);
    }

    @Test
    void rejectsNonMyanmarCountryCode() {
        assertThatThrownBy(() -> MyanmarPhoneNumber.normalize("447911123456"))
                .isInstanceOf(PhoneNumberInvalidException.class);
        assertThatThrownBy(() -> MyanmarPhoneNumber.normalize("+44 7911 123456"))
                .isInstanceOf(PhoneNumberInvalidException.class);
    }
}
