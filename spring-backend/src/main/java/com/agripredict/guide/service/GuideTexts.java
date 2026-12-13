package com.agripredict.guide.service;

/**
 * Shared text helpers for the crop-guide feature.
 *
 * <p>Farmer-facing API responses must return Myanmar-language content when
 * available, with an explicit English fallback instead of silently returning
 * empty text. When the caller asks for English, the English column is
 * preferred with a Myanmar fallback.</p>
 */
public final class GuideTexts {

    private GuideTexts() {
    }

    /** Returns true when the language parameter asks for English. */
    public static boolean prefersEnglish(String lang) {
        return lang != null && "en".equalsIgnoreCase(lang.trim());
    }

    /**
     * Localizes a bilingual column pair.
     *
     * @param mm  Myanmar-language value (may be null/blank)
     * @param en  English value (may be null/blank)
     * @param lang raw request parameter ({@code my} or {@code en})
     * @return the preferred non-blank value, or null when both are blank
     */
    public static String localize(String mm, String en, String lang) {
        if (prefersEnglish(lang)) {
            return isNotBlank(en) ? en : blankToNull(mm);
        }
        return isNotBlank(mm) ? mm : blankToNull(en);
    }

    /**
     * Which language {@link #localize} actually selected for the response.
     */
    public static String contentLanguage(String mm, String en, String lang) {
        String chosen = localize(mm, en, lang);
        if (chosen == null) {
            return "ENGLISH";
        }
        boolean fromMm = isNotBlank(mm) && chosen.equals(mm);
        boolean preferMm = !prefersEnglish(lang);
        if (preferMm) {
            return fromMm ? "MYANMAR" : "ENGLISH";
        }
        return fromMm ? "MYANMAR" : "ENGLISH";
    }

    private static boolean isNotBlank(String value) {
        return value != null && !value.isBlank();
    }

    private static String blankToNull(String value) {
        return isNotBlank(value) ? value : null;
    }
}
