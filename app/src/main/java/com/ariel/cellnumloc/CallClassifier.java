package com.ariel.cellnumloc;

import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Classifies only text that the phone app has chosen to show in a notification.
 * It never attempts to infer or reconstruct a hidden telephone number.
 */
public final class CallClassifier {
    public enum Kind {
        PRIVATE,
        UNKNOWN,
        CUBA_PREFIX_VISIBLE,
        NONE
    }

    private static final Pattern CUBA_PREFIX = Pattern.compile(
            "(?<![0-9])(?:\\+53|0053)(?:[\\s().-]*[0-9]){7,10}(?![0-9])"
    );

    private CallClassifier() {
    }

    public static Kind classifyNotification(String text) {
        if (text == null || text.trim().isEmpty()) {
            return Kind.NONE;
        }

        String normalized = normalize(text);

        if (containsAny(normalized,
                "numero privado",
                "private number",
                "private caller",
                "numero oculto",
                "llamada privada",
                "caller id hidden",
                "anonymous caller",
                "numero anonimo",
                "restricted caller",
                "restricted")) {
            return Kind.PRIVATE;
        }

        if (containsAny(normalized,
                "unknown caller",
                "unknown number",
                "numero desconocido",
                "identidad no disponible",
                "caller id unavailable",
                "no caller id",
                "unavailable")) {
            return Kind.UNKNOWN;
        }

        if (CUBA_PREFIX.matcher(normalized).find()) {
            return Kind.CUBA_PREFIX_VISIBLE;
        }

        return Kind.NONE;
    }

    private static boolean containsAny(String value, String... candidates) {
        for (String candidate : candidates) {
            if (value.contains(candidate)) {
                return true;
            }
        }
        return false;
    }

    private static String normalize(String value) {
        String withoutMarks = Normalizer.normalize(value, Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "");
        return withoutMarks.toLowerCase(Locale.ROOT);
    }
}
