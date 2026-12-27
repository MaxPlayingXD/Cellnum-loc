package com.ariel.cellnumloc;

import org.junit.Test;
import static org.junit.Assert.*;

public class VisibleNumberExtractorTest {
    @Test public void extractsCubanNumberFromNotification() {
        assertEquals("+53 51234567",
                VisibleNumberExtractor.fromNotificationText("Llamada de +53 51234567"));
    }

    @Test public void extractsVisibleInternationalNumber() {
        assertEquals("+1 (202) 555-0148",
                VisibleNumberExtractor.fromNotificationText("Incoming call +1 (202) 555-0148"));
    }

    @Test public void ignoresShortNumbersAndDates() {
        assertNull(VisibleNumberExtractor.fromNotificationText("Llamada 12:45 27/12/2026"));
    }

    @Test public void ignoresNullAndEmptyText() {
        assertNull(VisibleNumberExtractor.fromNotificationText(null));
        assertNull(VisibleNumberExtractor.fromNotificationText(""));
    }
}
