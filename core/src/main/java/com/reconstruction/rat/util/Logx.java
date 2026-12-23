package com.reconstruction.rat.util;

import android.util.Log;

public final class Logx {

    public static final String TAG = "Rat";
    private static boolean enabled = true;

    private Logx() {
    }

    public static void setEnabled(boolean value) {
        enabled = value;
    }

    public static void d(String message) {
        if (enabled) Log.d(TAG, message);
    }

    public static void e(String message) {
        if (enabled) Log.e(TAG, message);
    }

    public static void e(String message, Throwable t) {
        if (enabled) Log.e(TAG, message, t);
    }
}
