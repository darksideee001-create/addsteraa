package com.reconstruction.rat.network;

import org.json.JSONException;
import org.json.JSONObject;

public final class Protocol {

    public static final String TYPE_AUTH = "auth";
    public static final String TYPE_AUTH_OK = "auth_ok";
    public static final String TYPE_AUTH_FAIL = "auth_fail";
    public static final String TYPE_CMD = "cmd";
    public static final String TYPE_RESULT = "result";
    public static final String TYPE_HB = "hb";
    public static final String TYPE_HB_ACK = "hb_ack";
    public static final String TYPE_BYE = "bye";
    public static final String TYPE_EVENT = "event";

    private Protocol() {
    }

    public static String auth(String deviceId, String teamId) {
        try {
            return new JSONObject()
                    .put("type", TYPE_AUTH)
                    .put("did", deviceId)
                    .put("tid", teamId)
                    .toString();
        } catch (JSONException e) {
            return "{\"type\":\"auth\"}";
        }
    }

    public static String heartbeat() {
        try {
            return new JSONObject()
                    .put("type", TYPE_HB)
                    .put("ts", System.currentTimeMillis() / 1000L)
                    .toString();
        } catch (JSONException e) {
            return "{\"type\":\"hb\"}";
        }
    }

    public static String result(String commandId, boolean ok, Object data) {
        try {
            JSONObject json = new JSONObject()
                    .put("type", TYPE_RESULT)
                    .put("id", commandId == null ? "" : commandId)
                    .put("ok", ok);
            if (data != null) {
                json.put("data", data);
            }
            return json.toString();
        } catch (JSONException e) {
            return "{\"type\":\"result\",\"ok\":false}";
        }
    }

    public static String event(String name, JSONObject payload) {
        try {
            JSONObject json = new JSONObject()
                    .put("type", TYPE_EVENT)
                    .put("event", name);
            if (payload != null) {
                json.put("data", payload);
            }
            return json.toString();
        } catch (JSONException e) {
            return "{\"type\":\"event\"}";
        }
    }
}
