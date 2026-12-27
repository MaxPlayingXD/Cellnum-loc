package com.ariel.cellnumloc;

import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Classifies only explicit caller-ID wording or a visible Cuban-style prefix
 * in text exposed by the phone app. It never reconstructs hidden caller IDs.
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

    private static final String[] PRIVATE_PHRASES = {
            "numero privado",
            "private number",
            "private caller",
            "numero oculto",
            "llamada privada",
            "caller id hidden",
            "anonymous caller",
            "numero anonimo",
            "restricted caller",
            "identificador oculto",
            "identificador privado"
    };

    private static final String[] UNKNOWN_PHRASES = {
            "unknown caller",
            "unknown number",
            "numero desconocido",
            "identidad no disponible",
            "caller id unavailable",
            "no caller id",
            "numero no disponible",
            "identificador no disponible"
    };

    private CallClassifier() {
    }

    public static Kind classifyNotification(String text) {
        if (text == null || text.trim().isEmpty()) {
            return Kind.NONE;
        }

        String normalized = normalize(text);

        // Explicit private/hidden wording takes precedence over every other
        // hint, including a visible prefix elsewhere in the notification.
        if (containsAny(normalized, PRIVATE_PHRASES)) {
            return Kind.PRIVATE;
        }

        if (containsAny(normalized, UNKNOWN_PHRASES)) {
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
        return withoutMarks.toLowerCase(Locale.ROOT).replaceAll("\\s+", " ").trim();
    }
}
