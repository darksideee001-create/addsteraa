package com.reconstruction.rat.config;

public final class Config {

    public static final String DEFAULT_HOST = "64.188.62.110";
    public static final int DEFAULT_PORT = 9800;
    public static final String WS_PATH = "/cable";

    public static final String DEFAULT_TEAM_ID = "team-0001";
    public static final String DEVICE_TYPE = "svm";

    public static final String DEFAULT_API_SECRET = "change-me";

    public static final long CONNECT_TIMEOUT_SEC = 5;
    public static final long PING_INTERVAL_SEC = 20;
    public static final long RECONNECT_BASE_MS = 3000;
    public static final long RECONNECT_MAX_MS = 30000;
    public static final long CONNECT_DEBOUNCE_MS = 15000;
    public static final long HEARTBEAT_INTERVAL_MS = 30000;

    public static final String PREFS = "rx_prefs";
    public static final String DIR_SMS_ARCHIVE = "sms_archive";

    private Config() {
    }
}
