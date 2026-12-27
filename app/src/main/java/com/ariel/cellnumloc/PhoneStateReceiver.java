package com.ariel.cellnumloc;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.telephony.TelephonyManager;

/**
 * Observes the public PHONE_STATE broadcast. Android reports call state here,
 * not the hidden caller ID. EXTRA_INCOMING_NUMBER is intentionally ignored.
 */
public class PhoneStateReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null
                || !TelephonyManager.ACTION_PHONE_STATE_CHANGED.equals(intent.getAction())) {
            return;
        }

        String state = intent.getStringExtra(TelephonyManager.EXTRA_STATE);
        if (TelephonyManager.EXTRA_STATE_RINGING.equals(state)) {
            CallEventStore.add(
                    context,
                    "RINGING",
                    "Llamada entrante detectada. El estado PHONE_STATE no revela el número.",
                    "Android Telephony"
            );
        } else if (TelephonyManager.EXTRA_STATE_OFFHOOK.equals(state)) {
            CallEventStore.add(
                    context,
                    "OFFHOOK",
                    "El teléfono pasó a estado de llamada activa; el estado no indica quién llamó.",
                    "Android Telephony"
            );
        } else if (TelephonyManager.EXTRA_STATE_IDLE.equals(state)) {
            CallEventStore.add(
                    context,
                    "IDLE",
                    "El estado de telefonía volvió a reposo.",
                    "Android Telephony"
            );
        }
    }
}
