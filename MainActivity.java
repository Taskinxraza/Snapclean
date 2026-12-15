package com.snapcleanx.companion;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.content.SharedPreferences;
import android.provider.Settings;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.View;
import android.widget.*;
import java.text.DateFormat;
import java.util.*;

public class MainActivity extends Activity {
    private SharedPreferences prefs;
    private LinearLayout root, scanList, logList;
    private TextView status, count, total;
    private int removedCount = 0;
    private boolean sessionActive = false;

    private int bg = Color.rgb(18,17,27), panel = 0xFF242131, white = Color.WHITE;
    private int muted = 0xFFB8B3C5, purple = 0xFFB7A7F5;

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = getSharedPreferences("snapcleanx", MODE_PRIVATE);
        removedCount = prefs.getInt("removed_count", 0);
        sessionActive = prefs.getBoolean("session_active", false);
        buildUi();
        refreshAll();
    }

    private TextView label(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(null, Typeface.BOLD);
        return t;
    }

    private Button btn(String s, Runnable r) {
        Button b = new Button(this); b.setText(s);
        b.setOnClickListener(v -> r.run());
        return b;
    }

    private void section(String title, String subtitle) {
        TextView h = label(title, 17, white, true);
        h.setPadding(0, 20, 0, 3); root.addView(h);
        root.addView(label(subtitle, 11, muted, false));
    }

    private void buildUi() {
        ScrollView scroll = new ScrollView(this);
        root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(22, 28, 22, 28); root.setBackgroundColor(bg);
        root.setFitsSystemWindows(true);
        scroll.setFitsSystemWindows(true);
        scroll.setBackgroundColor(bg);
        scroll.addView(root);

        root.addView(label("SNAPCLEAN X", 27, white, true));
        root.addView(label("SNAPCHAT COMPANION • FRIEND MANAGER", 10, purple, true));
        status = label("\\nStatus: Ready", 13, muted, false); root.addView(status);

        LinearLayout stats = new LinearLayout(this);
        stats.setOrientation(LinearLayout.HORIZONTAL);
        count = label("0", 27, white, true);
        total = label("0", 27, white, true);
        LinearLayout a = new LinearLayout(this); a.setOrientation(LinearLayout.VERTICAL);
        a.addView(count); a.addView(label("CONFIRMED REMOVALS", 9, muted, true));
        LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL);
        c.addView(total); c.addView(label("VISIBLE TEXT ITEMS", 9, muted, true));
        stats.addView(a, new LinearLayout.LayoutParams(0, -2, 1));
        stats.addView(c, new LinearLayout.LayoutParams(0, -2, 1));
        stats.setPadding(0, 20, 0, 12); root.addView(stats);

        section("Setup", "One-time Android permission");
        root.addView(btn("Enable Accessibility Service", () ->
            startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))));
        root.addView(btn("Open Snapchat", this::openSnapchat));

        section("Friend scan", "Reads text currently visible on Snapchat's screen");
        root.addView(btn("Refresh visible screen scan", this::refreshScan));
        scanList = new LinearLayout(this); scanList.setOrientation(LinearLayout.VERTICAL);
        scanList.setPadding(12, 12, 12, 12); scanList.setBackgroundColor(panel);
        root.addView(scanList);

        section("Removal tracker", "You perform and verify each removal in Snapchat");
        root.addView(btn("Start / Resume session", () -> setSession(true)));
        root.addView(btn("Pause session", () -> setSession(false)));
        root.addView(btn("I removed the selected friend", this::confirmOne));
        root.addView(btn("Reset removal counter", this::resetCounter));

        section("Activity log", "Stored locally on this device");
        logList = new LinearLayout(this); logList.setOrientation(LinearLayout.VERTICAL);
        logList.setPadding(12, 12, 12, 12); logList.setBackgroundColor(panel);
        root.addView(logList);
        root.addView(label("\\nPrivacy: no Snapchat password, cookies, or session tokens are requested. No data is uploaded.", 10, muted, false));
        setContentView(scroll);
    }

    private void openSnapchat() {
        Intent i = getPackageManager().getLaunchIntentForPackage("com.snapchat.android");
        if (i != null) startActivity(i);
        else Toast.makeText(this, "Snapchat app not found.", Toast.LENGTH_LONG).show();
    }

    private void setSession(boolean active) {
        sessionActive = active;
        prefs.edit().putBoolean("session_active", active).apply();
        status.setText("Status: " + (active ? "Guided session active" : "Session paused"));
        addLog(active ? "Session started/resumed" : "Session paused");
    }

    private void confirmOne() {
        if (!sessionActive) {
            Toast.makeText(this, "Start the session first.", Toast.LENGTH_SHORT).show();
            return;
        }
        removedCount++;
        prefs.edit().putInt("removed_count", removedCount).apply();
        addLog("User confirmed one removal", "Count: " + removedCount);
        refreshAll();
    }

    private void resetCounter() {
        removedCount = 0;
        prefs.edit().putInt("removed_count", 0).apply();
        addLog("Removal counter reset");
        refreshAll();
    }

    private void refreshScan() {
        String raw = prefs.getString("visible_text", "");
        scanList.removeAllViews();
        LinkedHashSet<String> unique = new LinkedHashSet<>();
        for (String line : raw.split("\\n")) {
            String s = line.trim();
            if (!s.isEmpty()) unique.add(s);
        }
        if (unique.isEmpty()) {
            scanList.addView(label("No scan data. Enable the service, open Snapchat's friends screen, then return here.", 12, muted, false));
        } else {
            for (String s : unique) scanList.addView(label("•  " + s, 12, white, false));
        }
        total.setText(String.valueOf(unique.size()));
    }

    private void addLog(String message) { addLog(message, ""); }
    private void addLog(String message, String detail) {
        String old = prefs.getString("logs", "");
        String line = System.currentTimeMillis() + "|" + message + "|" + detail;
        String next = line + "\\n" + old;
        String[] lines = next.split("\\n");
        StringBuilder capped = new StringBuilder();
        for (int i = 0; i < Math.min(lines.length, 40); i++) capped.append(lines[i]).append("\\n");
        prefs.edit().putString("logs", capped.toString()).apply();
        refreshLogs();
    }

    private void refreshLogs() {
        if (logList == null) return;
        logList.removeAllViews();
        String raw = prefs.getString("logs", "");
        if (raw.trim().isEmpty()) {
            logList.addView(label("No activity recorded yet.", 11, muted, false));
            return;
        }
        for (String line : raw.split("\\n")) {
            String[] p = line.split("\\\\|", 3);
            if (p.length < 2) continue;
            String when;
            try { when = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(new Date(Long.parseLong(p[0]))); }
            catch (Exception e) { when = ""; }
            logList.addView(label(p[1] + (p.length > 2 && !p[2].isEmpty() ? " • " + p[2] : "") + "\\n" + when, 10, muted, false));
        }
    }

    private void refreshAll() {
        count.setText(String.valueOf(removedCount));
        status.setText("Status: " + (sessionActive ? "Guided session active" : "Ready / paused"));
        refreshScan(); refreshLogs();
    }

    @Override protected void onResume() {
        super.onResume();
        if (prefs != null && count != null) refreshAll();
    }
}
