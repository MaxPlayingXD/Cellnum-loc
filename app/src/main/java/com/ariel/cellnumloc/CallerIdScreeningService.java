package com.ariel.cellnumloc;

import android.net.Uri;
import android.os.Build;
import android.telecom.Call;
import android.telecom.CallScreeningService;
import android.telecom.CallScreeningService.CallResponse;
import android.telecom.TelecomManager;

/**
 * Receives caller-ID data that Android makes available for ordinary calls.
 * Restricted/unknown presentation calls are not supplied by Android to this API.
 */
public class CallerIdScreeningService extends CallScreeningService {
    @Override
    public void onScreenCall(Call.Details details) {
        if (details == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return;

        int direction = details.getCallDirection();
        Uri handle = details.getHandle();
        String number = details.getHandlePresentation() == TelecomManager.PRESENTATION_ALLOWED
                ? VisibleNumberExtractor.fromTelUri(handle)
                : null;

        if (number != null) {
            String label;
            if (direction == Call.Details.DIRECTION_INCOMING) {
                label = "Número entrante visible: ";
            } else if (direction == Call.Details.DIRECTION_OUTGOING) {
                label = "Número marcado: ";
            } else {
                label = "Número visible: ";
            }

            CallEventStore.add(
                    this,
                    "VISIBLE_NUMBER",
                    label + number,
                    "Android CallScreeningService"
            );
        } else if (details.getHandlePresentation() == TelecomManager.PRESENTATION_RESTRICTED) {
            CallEventStore.add(
                    this,
                    "PRIVATE",
                    "Android indicó presentación restringida; no entregó los dígitos.",
                    "Android CallScreeningService"
            );
        }

        // Android requires a timely response for incoming calls. Do not block,
        // silence, or otherwise alter the call.
        if (direction == Call.Details.DIRECTION_INCOMING) {
            respondToCall(details, new CallResponse.Builder()
                    .setDisallowCall(false)
                    .build());
        }
    }
}
