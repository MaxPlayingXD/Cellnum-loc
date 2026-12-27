package com.ariel.cellnumloc;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class CallClassifierTest {
    @Test
    public void detectsSpanishPrivateNumberText() {
        assertEquals(
                CallClassifier.Kind.PRIVATE,
                CallClassifier.classifyNotification("Llamada entrante: Número privado")
        );
    }

    @Test
    public void detectsEnglishPrivateNumberText() {
        assertEquals(
                CallClassifier.Kind.PRIVATE,
                CallClassifier.classifyNotification("Private number")
        );
    }

    @Test
    public void detectsUnknownCallerText() {
        assertEquals(
                CallClassifier.Kind.UNKNOWN,
                CallClassifier.classifyNotification("Número desconocido")
        );
    }

    @Test
    public void detectsVisibleCubanPrefixWithoutClaimingOrigin() {
        assertEquals(
                CallClassifier.Kind.CUBA_PREFIX_VISIBLE,
                CallClassifier.classifyNotification("Llamada entrante +53 5 123 4567")
        );
    }

    @Test
    public void doesNotGuessWhenNotificationContainsNoSignal() {
        assertEquals(
                CallClassifier.Kind.NONE,
                CallClassifier.classifyNotification("Llamada entrante")
        );
    }

    @Test
    public void handlesNullAndEmptyText() {
        assertEquals(CallClassifier.Kind.NONE, CallClassifier.classifyNotification(null));
        assertEquals(CallClassifier.Kind.NONE, CallClassifier.classifyNotification("  "));
    }
}
