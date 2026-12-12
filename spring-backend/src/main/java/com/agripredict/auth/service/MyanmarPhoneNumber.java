package com.agripredict.auth.service;

import com.agripredict.auth.exception.PhoneNumberInvalidException;
import java.util.regex.Pattern;

/**
 * Normalizes Myanmar local phone formats to E.164 before storing or looking up.
 * Only Myanmar mobile numbers are accepted: {@code +959} followed by 8–9 digits
 * (national formats such as {@code 09XXXXXXXXX} / {@code 9XXXXXXXXX}).
 */
public final class MyanmarPhoneNumber {
    private static final Pattern MYANMAR_MOBILE = Pattern.compile("\\+959[0-9]{8,9}");

    private MyanmarPhoneNumber() {}

    public static String normalize(String raw) {
        if (raw == null || raw.isBlank()) throw new PhoneNumberInvalidException("Phone number is required");
        StringBuilder digits = new StringBuilder();
        boolean plus = false;
        for (int offset = 0; offset < raw.length();) {
            int codePoint = raw.codePointAt(offset);
            offset += Character.charCount(codePoint);
            if (codePoint == '+' && digits.isEmpty() && !plus) { plus = true; continue; }
            int digit = Character.digit(codePoint, 10);
            if (digit >= 0) digits.append((char) ('0' + digit));
            else if (!Character.isWhitespace(codePoint) && codePoint != '-' && codePoint != '(' && codePoint != ')' && codePoint != '.') {
                throw new PhoneNumberInvalidException("Enter a valid Myanmar phone number starting with 09");
            }
        }

        String value = digits.toString();
        String normalized;
        if (plus) normalized = "+" + value;
        else if (value.startsWith("00")) normalized = "+" + value.substring(2);
        else if (value.startsWith("95")) normalized = "+" + value;
        else if (value.startsWith("0")) normalized = "+95" + value.substring(1);
        else if (value.startsWith("9")) normalized = "+95" + value;
        else normalized = "+" + value;

        if (!MYANMAR_MOBILE.matcher(normalized).matches()) {
            throw new PhoneNumberInvalidException("Enter a Myanmar phone number starting with 09");
        }
        return normalized;
    }
}
