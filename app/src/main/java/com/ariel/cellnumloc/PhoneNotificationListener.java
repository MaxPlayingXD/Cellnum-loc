package com.ariel.cellnumloc;

import android.app.Notification;
import android.os.Bundle;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;

/**
 * Reads only caller-ID hints that the phone app exposes in notifications.
 * Original notification text and telephone numbers are never persisted.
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

        StringBuilder visibleText = new StringBuilder();
        append(visibleText, extras.getCharSequence(Notification.EXTRA_TITLE));
        append(visibleText, extras.getCharSequence(Notification.EXTRA_TITLE_BIG));
        append(visibleText, extras.getCharSequence(Notification.EXTRA_TEXT));
        append(visibleText, extras.getCharSequence(Notification.EXTRA_BIG_TEXT));
        append(visibleText, extras.getCharSequence(Notification.EXTRA_SUB_TEXT));

        CharSequence[] lines = extras.getCharSequenceArray(Notification.EXTRA_TEXT_LINES);
        if (lines != null) {
            for (CharSequence line : lines) {
                append(visibleText, line);
            }
        }

        CallClassifier.Kind kind =
                CallClassifier.classifyNotification(visibleText.toString());
        String source = sbn.getPackageName();

        switch (kind) {
            case PRIVATE:
                CallEventStore.add(
                        this,
                        "PRIVATE",
                        "Teléfono publicó una indicación explícita de número privado/oculto.",
                        source
                );
                break;
            case UNKNOWN:
                CallEventStore.add(
                        this,
                        "UNKNOWN",
                        "Teléfono publicó una indicación explícita de identificador desconocido/no disponible.",
                        source
                );
                break;
            case CUBA_PREFIX_VISIBLE:
                String cubaNumber = VisibleNumberExtractor.fromNotificationText(visibleText.toString());
                CallEventStore.add(
                        this,
                        "VISIBLE_NUMBER",
                        cubaNumber != null
                                ? "Número visible publicado por Teléfono: " + cubaNumber
                                : "Teléfono mostró un prefijo +53, pero no publicó el número completo.",
                        source
                );
                break;
            case NONE:
                if (Notification.CATEGORY_CALL.equals(notification.category)) {
                    String visibleNumber = VisibleNumberExtractor.fromNotificationText(visibleText.toString());
                    if (visibleNumber != null) {
                        CallEventStore.add(
                                this,
                                "VISIBLE_NUMBER",
                                "Número visible publicado por Teléfono: " + visibleNumber,
                                source
                        );
                    } else {
                        CallEventStore.add(
                                this,
                                "CALL_NOTIFICATION",
                                "Notificación de llamada observada; Teléfono no publicó un número legible.",
                                source
                        );
                    }
                }
                break;
        }
    }

    private static void append(StringBuilder target, CharSequence value) {
        if (value != null && value.length() > 0) {
            if (target.length() > 0) {
                target.append(' ');
            }
            target.append(value);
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
}
