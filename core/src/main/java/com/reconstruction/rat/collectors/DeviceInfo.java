package com.reconstruction.rat.collectors;

import android.content.Context;
import android.os.Build;
import android.provider.Settings;
import android.telephony.TelephonyManager;

import org.json.JSONObject;

public final class DeviceInfo {

    private DeviceInfo() {
    }

    public static String summary(Context context) {
        return Build.BRAND + " " + Build.MODEL + " sdk=" + Build.VERSION.SDK_INT;
    }

    public static JSONObject collect(Context context) {
        JSONObject json = new JSONObject();
        try {
            json.put("brand", Build.BRAND);
            json.put("manufacturer", Build.MANUFACTURER);
            json.put("model", Build.MODEL);
            json.put("device", Build.DEVICE);
            json.put("product", Build.PRODUCT);
            json.put("hardware", Build.HARDWARE);
            json.put("fingerprint", Build.FINGERPRINT);
            json.put("sdk", Build.VERSION.SDK_INT);
            json.put("release", Build.VERSION.RELEASE);
            json.put("android_id", androidId(context));
            json.put("imei", imei(context));
            json.put("phone", phoneNumber(context));
            json.put("operator", operator(context));
            json.put("sim_slot", simSlot(context));
            json.put("screen", screen(context));
            json.put("locale", java.util.Locale.getDefault().toString());
        } catch (Exception ignored) {
        }
        return json;
    }

    public static String androidId(Context context) {
        return Settings.Secure.getString(context.getContentResolver(), Settings.Secure.ANDROID_ID);
    }

    @SuppressWarnings("HardwareIds")
    public static String imei(Context context) {
        try {
            TelephonyManager tm = (TelephonyManager) context.getSystemService(Context.TELEPHONY_SERVICE);
            if (tm == null) {
                return "";
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                return "";
            }
            return tm.getImei();
        } catch (Exception e) {
            return "";
        }
    }

    @SuppressWarnings("HardwareIds")
    public static String phoneNumber(Context context) {
        try {
            TelephonyManager tm = (TelephonyManager) context.getSystemService(Context.TELEPHONY_SERVICE);
            return tm == null ? "" : safe(tm.getLine1Number());
        } catch (Exception e) {
            return "";
        }
    }

    public static String operator(Context context) {
        try {
            TelephonyManager tm = (TelephonyManager) context.getSystemService(Context.TELEPHONY_SERVICE);
            return tm == null ? "" : safe(tm.getNetworkOperatorName());
        } catch (Exception e) {
            return "";
        }
    }

    public static int simSlot(Context context) {
        try {
            TelephonyManager tm = (TelephonyManager) context.getSystemService(Context.TELEPHONY_SERVICE);
            return tm == null ? 0 : tm.getSimState();
        } catch (Exception e) {
            return 0;
        }
    }

    public static String screen(Context context) {
        android.util.DisplayMetrics metrics = context.getResources().getDisplayMetrics();
        return metrics.widthPixels + "x" + metrics.heightPixels + "@" + metrics.densityDpi;
    }

    private static String safe(String value) {
        return value == null ? "" : value;
    }
}
