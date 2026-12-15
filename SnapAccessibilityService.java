package com.snapcleanx.companion;

import android.accessibilityservice.AccessibilityService;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.content.SharedPreferences;
import java.util.*;

public class SnapAccessibilityService extends AccessibilityService {
    private long lastSave = 0;

    @Override public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event == null || event.getPackageName() == null) return;
        if (!"com.snapchat.android".contentEquals(event.getPackageName())) return;
        long now = System.currentTimeMillis();
        if (now - lastSave < 1000) return;
        lastSave = now;

        AccessibilityNodeInfo root = getRootInActiveWindow();
        if (root == null) return;
        LinkedHashSet<String> labels = new LinkedHashSet<>();
        collectText(root, labels, 0);
        root.recycle();

        StringBuilder out = new StringBuilder();
        int n = 0;
        for (String value : labels) {
            if (n++ >= 120) break;
            if (out.length() > 0) out.append("\\n");
            out.append(value);
        }
        getSharedPreferences("snapcleanx", MODE_PRIVATE).edit()
            .putString("visible_text", out.toString())
            .putLong("last_scan", now).apply();
    }

    private void collectText(AccessibilityNodeInfo node, Set<String> out, int depth) {
        if (node == null || depth > 24 || out.size() >= 120) return;
        CharSequence text = node.getText();
        if (text != null) addIfUseful(out, text.toString());
        CharSequence desc = node.getContentDescription();
        if (desc != null) addIfUseful(out, desc.toString());
        for (int i = 0; i < node.getChildCount(); i++) {
            AccessibilityNodeInfo child = node.getChild(i);
            if (child != null) {
                collectText(child, out, depth + 1);
                child.recycle();
            }
        }
    }

    private void addIfUseful(Set<String> out, String value) {
        String s = value == null ? "" : value.trim();
        if (!s.isEmpty() && s.length() <= 100) out.add(s);
    }

    @Override public void onInterrupt() { }
}
