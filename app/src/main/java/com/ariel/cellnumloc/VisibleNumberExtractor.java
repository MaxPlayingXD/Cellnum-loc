package com.ariel.cellnumloc;

import android.net.Uri;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Extracts only phone numbers that Android/Phone visibly exposes. */
final class VisibleNumberExtractor {
    private static final Pattern CANDIDATE = Pattern.compile(
            "(?<![\\p{L}\\d])(?:\\+|00)?[0-9][0-9(). \\-]{5,}[0-9](?![\\p{L}\\d])"
    );

    private VisibleNumberExtractor() { }

    static String fromTelUri(Uri handle) {
        if (handle == null || !"tel".equalsIgnoreCase(handle.getScheme())) {
            return null;
        }
        String raw = Uri.decode(handle.getSchemeSpecificPart());
        if (raw == null) return null;
        String candidate = raw.trim();
        String digits = candidate.replaceAll("[^0-9]", "");
        if (digits.length() < 7 || digits.length() > 15) return null;
        return candidate;
    }

    static String fromNotificationText(String text) {
        if (text == null || text.isEmpty()) return null;
        Matcher matcher = CANDIDATE.matcher(text);
        while (matcher.find()) {
            String candidate = matcher.group().trim().replaceAll("\\s+", " ");
            String digits = candidate.replaceAll("[^0-9]", "");
            if (digits.length() >= 7 && digits.length() <= 15) {
                return candidate;
            }
        }
        return null;
    }
}
