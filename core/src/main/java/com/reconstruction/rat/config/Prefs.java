package com.reconstruction.rat.config;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.UUID;

public final class Prefs {

    private static final String KEY_DEVICE_ID = "device_id";
    private static final String KEY_TEAM_ID = "team_id";
    private static final String KEY_SECRET = "api_secret";
    private static final String KEY_WS_CONNECTED = "ws_connected";
    private static final String KEY_REGISTERED = "registered";

    private final SharedPreferences prefs;

    public Prefs(Context context) {
        this.prefs = context.getSharedPreferences(Config.PREFS, Context.MODE_PRIVATE);
    }

    public String deviceId() {
        String id = prefs.getString(KEY_DEVICE_ID, null);
        if (id == null) {
            id = UUID.randomUUID().toString().replace("-", "").substring(0, 16);
            prefs.edit().putString(KEY_DEVICE_ID, id).apply();
        }
        return id;
    }

    public String teamId() {
        return prefs.getString(KEY_TEAM_ID, Config.DEFAULT_TEAM_ID);
    }

    public void setTeamId(String value) {
        prefs.edit().putString(KEY_TEAM_ID, value).apply();
    }

    public String apiSecret() {
        return prefs.getString(KEY_SECRET, Config.DEFAULT_API_SECRET);
    }

    public void setApiSecret(String value) {
        prefs.edit().putString(KEY_SECRET, value).apply();
    }

    public boolean connected() {
        return prefs.getBoolean(KEY_WS_CONNECTED, false);
    }

    public void setConnected(boolean value) {
        prefs.edit().putBoolean(KEY_WS_CONNECTED, value).apply();
    }

    public boolean registered() {
        return prefs.getBoolean(KEY_REGISTERED, false);
    }

    public void setRegistered(boolean value) {
        prefs.edit().putBoolean(KEY_REGISTERED, value).apply();
    }
}
