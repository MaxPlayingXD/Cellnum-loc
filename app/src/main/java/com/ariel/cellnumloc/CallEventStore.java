package com.ariel.cellnumloc;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

final class CallEventStore {
    private static final String PREFS = "cellnum_loc_events";
    private static final String KEY_EVENTS = "events";
    private static final int MAX_EVENTS = 150;
    private static final long DEDUPE_WINDOW_MS = 4000L;

    private CallEventStore() {
    }

    static synchronized void add(Context context, String kind, String detail, String source) {
        long now = System.currentTimeMillis();
        JSONArray oldEvents = read(context);

        // NotificationListenerService may receive multiple updates for one
        // notification. Search recent events, not only index zero, because a
        // PHONE_STATE event can be interleaved between notification updates.
        int recentLimit = Math.min(oldEvents.length(), 12);
        for (int i = 0; i < recentLimit; i++) {
            JSONObject recent = oldEvents.optJSONObject(i);
            if (recent == null) {
                continue;
            }
            long age = now - recent.optLong("time");
            if (age >= 0L && age < DEDUPE_WINDOW_MS
                    && kind.equals(recent.optString("kind"))
                    && source.equals(recent.optString("source"))) {
                return;
            }
        }

        JSONArray updated = new JSONArray();
        JSONObject event = new JSONObject();
        try {
            event.put("time", now);
            event.put("kind", kind);
            event.put("detail", detail);
            event.put("source", source);
            updated.put(event);

            for (int i = 0; i < oldEvents.length() && updated.length() < MAX_EVENTS; i++) {
                JSONObject old = oldEvents.optJSONObject(i);
                if (old != null) {
                    updated.put(old);
                }
            }
        } catch (JSONException ignored) {
            return;
        }

        preferences(context).edit().putString(KEY_EVENTS, updated.toString()).apply();
    }

    static synchronized JSONArray read(Context context) {
        String stored = preferences(context).getString(KEY_EVENTS, "[]");
        try {
            return new JSONArray(stored);
        } catch (JSONException ignored) {
            return new JSONArray();
        }
    }

    static synchronized void clear(Context context) {
        preferences(context).edit().remove(KEY_EVENTS).apply();
    }

    private static SharedPreferences preferences(Context context) {
        return context.getApplicationContext()
                .getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
}
