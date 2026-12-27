package com.ariel.cellnumloc;

import android.app.Notification;
import android.os.Bundle;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;

/**
 * Optional, user-authorized heuristic. Stores only the classification, never
 * the phone number or the notification's original text.
 */
public class PhoneNotificationListener extends NotificationListenerService {
    @Override
    public void onNotificationPosted(StatusBarNotification sbn) {
        if (sbn == null || !isPhonePackage(sbn.getPackageName())) {
            return;
        }

        Notification notification = sbn.getNotification();
        if (notification == null) {
            return;
        }

        Bundle extras = notification.extras;
        if (extras == null) {
            return;
        }

        String title = asText(extras.getCharSequence(Notification.EXTRA_TITLE));
        String text = asText(extras.getCharSequence(Notification.EXTRA_TEXT));
        String bigText = asText(extras.getCharSequence(Notification.EXTRA_BIG_TEXT));
        String subText = asText(extras.getCharSequence(Notification.EXTRA_SUB_TEXT));
        String combined = title + " " + text + " " + bigText + " " + subText;

        CallClassifier.Kind kind = CallClassifier.classifyNotification(combined);
        String source = sbn.getPackageName();

        switch (kind) {
            case PRIVATE:
                CallEventStore.add(
                        this,
                        "PRIVATE",
                        "La notificación del teléfono indica explícitamente un número privado/oculto.",
                        source
                );
                break;
            case UNKNOWN:
                CallEventStore.add(
                        this,
                        "UNKNOWN",
                        "La notificación del teléfono indica identificador desconocido o no disponible.",
                        source
                );
                break;
            case CUBA_PREFIX_VISIBLE:
                CallEventStore.add(
                        this,
                        "CUBA_PREFIX_VISIBLE",
                        "La notificación muestra un prefijo +53. Esto no autentica la ubicación ni la red de origen.",
                        source
                );
                break;
            case NONE:
                if (Notification.CATEGORY_CALL.equals(notification.category)) {
                    CallEventStore.add(
                            this,
                            "CALL_NOTIFICATION",
                            "Se observó una notificación de llamada sin texto que identifique su privacidad.",
                            source
                    );
                }
                break;
        }
    }

    private static boolean isPhonePackage(String packageName) {
        if (packageName == null) {
            return false;
        }
        String value = packageName.toLowerCase(java.util.Locale.ROOT);
        return value.contains("dialer")
                || value.contains("incall")
                || value.equals("com.android.phone")
                || value.equals("com.android.server.telecom");
    }

    private static String asText(CharSequence value) {
        return value == null ? "" : value.toString();
    }
}
