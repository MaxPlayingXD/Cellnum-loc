package com.ariel.cellnumloc;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.app.role.RoleManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.DateFormat;
import java.util.Date;

public class MainActivity extends Activity {
    private static final int REQUEST_PHONE_STATE = 301;
    private static final int REQUEST_CALL_SCREENING_ROLE = 302;
    private static final int BG = Color.rgb(9, 9, 11);
    private static final int SURFACE = Color.rgb(24, 24, 29);
    private static final int MUTED = Color.rgb(163, 163, 175);
    private static final int WHITE = Color.rgb(245, 245, 247);
    private static final int RED = Color.rgb(224, 65, 79);
    private static final int GREEN = Color.rgb(70, 190, 130);
    private static final int AMBER = Color.rgb(238, 174, 75);

    private TextView phonePermissionText;
    private TextView notificationPermissionText;
    private TextView callerIdRoleText;
    private TextView summaryText;
    private LinearLayout historyContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        buildInterface();
        refreshInterface();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (historyContainer != null) {
            refreshInterface();
        }
    }

    private void buildInterface() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(BG);

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(20), dp(24), dp(20), dp(30));
        scroll.addView(page);

        TextView brand = text("CELLNUM LOC", 26, WHITE, true);
        page.addView(brand);

        TextView subtitle = text("Identificador local de llamadas · v0.3.0", 14, MUTED, false);
        addSpace(page, 5);
        page.addView(subtitle);

        addSpace(page, 22);
        LinearLayout statusCard = card();
        statusCard.addView(text("ESTADO DEL MONITOREO", 12, MUTED, true));
        addSpace(statusCard, 10);

        phonePermissionText = text("", 14, WHITE, false);
        statusCard.addView(phonePermissionText);
        addSpace(statusCard, 8);

        notificationPermissionText = text("", 14, WHITE, false);
        statusCard.addView(notificationPermissionText);
        addSpace(statusCard, 8);

        callerIdRoleText = text("", 14, WHITE, false);
        statusCard.addView(callerIdRoleText);
        addSpace(statusCard, 12);

        summaryText = text("", 13, MUTED, false);
        statusCard.addView(summaryText);
        page.addView(statusCard);

        addSpace(page, 14);
        Button phoneButton = makeButton("Conceder permiso de estado telefónico", RED);
        phoneButton.setOnClickListener(v -> requestPhonePermission());
        page.addView(phoneButton);

        addSpace(page, 9);
        Button notificationButton = makeButton("Activar acceso a notificaciones", Color.rgb(65, 65, 78));
        notificationButton.setOnClickListener(v -> openNotificationSettings());
        page.addView(notificationButton);

        addSpace(page, 9);
        Button callerIdButton = makeButton("Activar identificador de llamadas normales", Color.rgb(65, 65, 78));
        callerIdButton.setOnClickListener(v -> requestCallScreeningRole());
        page.addView(callerIdButton);

        addSpace(page, 9);
        Button refreshButton = makeButton("Actualizar estado", Color.rgb(65, 65, 78));
        refreshButton.setOnClickListener(v -> refreshInterface());
        page.addView(refreshButton);

        addSpace(page, 22);
        page.addView(text("QUÉ PUEDE DETECTAR", 12, MUTED, true));
        addSpace(page, 8);
        LinearLayout infoCard = card();
        infoCard.addView(text("• Llamada entrante detectada por Android", 14, WHITE, false));
        addSpace(infoCard, 7);
        infoCard.addView(text("• Detección explícita de «Número privado» en las notificaciones visibles de Teléfono", 14, WHITE, false));
        addSpace(infoCard, 7);
        infoCard.addView(text("• Identificador desconocido/no disponible", 14, WHITE, false));
        addSpace(infoCard, 7);
        infoCard.addView(text("• Números visibles de llamadas normales, cuando Android los entrega", 14, WHITE, false));
        addSpace(infoCard, 7);
        infoCard.addView(text("• Prefijo +53 visible, sin verificar su autenticidad", 14, WHITE, false));
        addSpace(infoCard, 7);
        infoCard.addView(text("• Clasificación prioritaria de privado y eliminación de eventos duplicados", 14, WHITE, false));
        page.addView(infoCard);

        addSpace(page, 12);
        TextView limitation = text(
                "IMPORTANTE: Cellnum Loc muestra los números que Android entrega en llamadas normales. Si el operador restringe el identificador mediante CLIR, Android no proporciona los dígitos y la app no puede recuperarlos.",
                13,
                AMBER,
                false
        );
        LinearLayout warningCard = card();
        warningCard.addView(limitation);
        page.addView(warningCard);

        addSpace(page, 24);
        TextView historyTitle = text("HISTORIAL LOCAL", 12, MUTED, true);
        page.addView(historyTitle);
        addSpace(page, 8);

        historyContainer = new LinearLayout(this);
        historyContainer.setOrientation(LinearLayout.VERTICAL);
        page.addView(historyContainer);

        addSpace(page, 12);
        Button clearButton = makeButton("Borrar historial de este teléfono", Color.rgb(75, 45, 50));
        clearButton.setOnClickListener(v -> {
            CallEventStore.clear(this);
            refreshInterface();
            Toast.makeText(this, "Historial borrado", Toast.LENGTH_SHORT).show();
        });
        page.addView(clearButton);

        setContentView(scroll);
    }

    private void refreshInterface() {
        boolean phoneGranted = Build.VERSION.SDK_INT < 23
                || checkSelfPermission(Manifest.permission.READ_PHONE_STATE) == PackageManager.PERMISSION_GRANTED;
        boolean notificationGranted = isNotificationAccessEnabled();
        boolean callerIdGranted = isCallScreeningRoleHeld();

        phonePermissionText.setText((phoneGranted ? "● " : "○ ")
                + "Estado de llamadas: " + (phoneGranted ? "PERMITIDO" : "PENDIENTE"));
        phonePermissionText.setTextColor(phoneGranted ? GREEN : AMBER);

        notificationPermissionText.setText((notificationGranted ? "● " : "○ ")
                + "Lectura de notificaciones: " + (notificationGranted ? "PERMITIDA" : "PENDIENTE"));
        notificationPermissionText.setTextColor(notificationGranted ? GREEN : AMBER);

        callerIdRoleText.setText((callerIdGranted ? "● " : "○ ")
                + "Identificador de llamadas normales: " + (callerIdGranted ? "ACTIVADO" : "PENDIENTE"));
        callerIdRoleText.setTextColor(callerIdGranted ? GREEN : AMBER);

        JSONArray events = CallEventStore.read(this);
        int privateCount = 0;
        int incomingCount = 0;
        int visibleNumberCount = 0;
        for (int i = 0; i < events.length(); i++) {
            JSONObject event = events.optJSONObject(i);
            if (event == null) {
                continue;
            }
            String kind = event.optString("kind");
            if ("PRIVATE".equals(kind)) {
                privateCount++;
            }
            if ("RINGING".equals(kind)) {
                incomingCount++;
            }
            if ("VISIBLE_NUMBER".equals(kind)) {
                visibleNumberCount++;
            }
        }

        summaryText.setText("Llamadas entrantes registradas: " + incomingCount
                + "\nNúmeros visibles registrados: " + visibleNumberCount
                + "\nIndicaciones privadas explícitas: " + privateCount
                + "\nLos datos se guardan solo en este dispositivo.");
        renderHistory(events);
    }

    private void renderHistory(JSONArray events) {
        historyContainer.removeAllViews();
        if (events.length() == 0) {
            TextView empty = text("Todavía no hay eventos. Realiza una llamada de prueba entre tus teléfonos.", 14, MUTED, false);
            historyContainer.addView(empty);
            return;
        }

        DateFormat dateFormat = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.MEDIUM);
        int count = Math.min(events.length(), 25);
        for (int i = 0; i < count; i++) {
            JSONObject event = events.optJSONObject(i);
            if (event == null) {
                continue;
            }

            String kind = event.optString("kind", "EVENT");
            String detail = event.optString("detail", "");
            String source = event.optString("source", "");
            long time = event.optLong("time", System.currentTimeMillis());

            LinearLayout row = card();
            TextView heading = text(labelFor(kind), 14, colorFor(kind), true);
            row.addView(heading);
            addSpace(row, 5);
            row.addView(text(detail, 13, WHITE, false));
            addSpace(row, 5);
            row.addView(text(dateFormat.format(new Date(time)) + " · " + source, 11, MUTED, false));
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            params.bottomMargin = dp(8);
            historyContainer.addView(row, params);
        }
    }

    private String labelFor(String kind) {
        switch (kind) {
            case "PRIVATE": return "NÚMERO PRIVADO DETECTADO";
            case "UNKNOWN": return "IDENTIFICADOR DESCONOCIDO";
            case "CUBA_PREFIX_VISIBLE": return "PREFIJO +53 VISIBLE";
            case "RINGING": return "LLAMADA ENTRANTE";
            case "OFFHOOK": return "LLAMADA ACTIVA";
            case "IDLE": return "TELÉFONO EN REPOSO";
            case "CALL_NOTIFICATION": return "NOTIFICACIÓN DE LLAMADA";
            case "VISIBLE_NUMBER": return "NÚMERO VISIBLE";
            default: return kind;
        }
    }

    private int colorFor(String kind) {
        if ("PRIVATE".equals(kind)) return RED;
        if ("UNKNOWN".equals(kind) || "CUBA_PREFIX_VISIBLE".equals(kind)) return AMBER;
        return WHITE;
    }

    private void requestPhonePermission() {
        if (Build.VERSION.SDK_INT >= 23
                && checkSelfPermission(Manifest.permission.READ_PHONE_STATE) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.READ_PHONE_STATE}, REQUEST_PHONE_STATE);
        } else {
            Toast.makeText(this, "El permiso telefónico ya está concedido", Toast.LENGTH_SHORT).show();
        }
    }

    private boolean isCallScreeningRoleHeld() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return false;
        RoleManager roleManager = getSystemService(RoleManager.class);
        return roleManager != null
                && roleManager.isRoleAvailable(RoleManager.ROLE_CALL_SCREENING)
                && roleManager.isRoleHeld(RoleManager.ROLE_CALL_SCREENING);
    }

    private void requestCallScreeningRole() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            Toast.makeText(this, "El identificador avanzado requiere Android 10 o superior.", Toast.LENGTH_LONG).show();
            return;
        }
        RoleManager roleManager = getSystemService(RoleManager.class);
        if (roleManager == null || !roleManager.isRoleAvailable(RoleManager.ROLE_CALL_SCREENING)) {
            Toast.makeText(this, "Este dispositivo no ofrece el rol de identificador de llamadas.", Toast.LENGTH_LONG).show();
            return;
        }
        if (roleManager.isRoleHeld(RoleManager.ROLE_CALL_SCREENING)) {
            Toast.makeText(this, "El identificador ya está activado.", Toast.LENGTH_SHORT).show();
            return;
        }
        startActivityForResult(
                roleManager.createRequestRoleIntent(RoleManager.ROLE_CALL_SCREENING),
                REQUEST_CALL_SCREENING_ROLE
        );
    }

    private void openNotificationSettings() {
        try {
            startActivity(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS));
        } catch (Exception exception) {
            Toast.makeText(this, "No se pudieron abrir los ajustes de notificaciones", Toast.LENGTH_LONG).show();
        }
    }

    private boolean isNotificationAccessEnabled() {
        String enabled = Settings.Secure.getString(
                getContentResolver(),
                "enabled_notification_listeners"
        );
        return enabled != null && enabled.contains(getPackageName());
    }

    private LinearLayout card() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(dp(15), dp(14), dp(15), dp(14));
        GradientDrawable background = new GradientDrawable();
        background.setColor(SURFACE);
        background.setCornerRadius(dp(15));
        layout.setBackground(background);
        return layout;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        if (bold) {
            view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        }
        view.setLineSpacing(dp(2), 1.0f);
        return view;
    }

    private Button makeButton(String title, int color) {
        Button button = new Button(this);
        button.setText(title);
        button.setTextSize(13);
        button.setAllCaps(false);
        button.setTextColor(Color.WHITE);
        button.setBackgroundTintList(android.content.res.ColorStateList.valueOf(color));
        return button;
    }

    private void addSpace(LinearLayout parent, int heightDp) {
        android.view.View spacer = new android.view.View(this);
        parent.addView(spacer, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(heightDp)
        ));
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_PHONE_STATE || requestCode == REQUEST_CALL_SCREENING_ROLE) {
            refreshInterface();
            String message = grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED
                    ? "Detección de estado telefónico activada"
                    : "Permiso no concedido";
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
        }
    }
}
