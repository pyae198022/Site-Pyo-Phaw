package com.agripredict.auth.service;

import com.agripredict.auth.exception.PhoneNumberInvalidException;
import java.util.regex.Pattern;

/** Converts Myanmar local phone formats to E.164 before storing or looking up. */
public final class MyanmarPhoneNumber {
    private static final Pattern E164 = Pattern.compile("\\+[1-9][0-9]{7,14}");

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
                throw new PhoneNumberInvalidException("Enter a valid phone number");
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

        if (!E164.matcher(normalized).matches()) throw new PhoneNumberInvalidException("Enter a valid phone number, including its country code if outside Myanmar");
        return normalized;
    }
}
