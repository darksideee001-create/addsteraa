package com.smartapp.reader.util;

import android.os.Build;

public final class EmulatorCheck {

    private static final String[] FINGERPRINT_MARKERS = {
            "generic", "generic_x86", "generic_x86_64", "sdk", "sdk_x86",
            "sdk_x86_64", "vbox86p", "emulator", "android sdk built for"
    };

    private static final String[] HARDWARE_MARKERS = {
            "goldfish", "ranchu", "vbox", "qemu"
    };

    private EmulatorCheck() {
    }

    public static boolean isEmulator() {
        String fingerprint = safe(Build.FINGERPRINT).toLowerCase();
        String model = safe(Build.MODEL).toLowerCase();
        String hardware = safe(Build.HARDWARE).toLowerCase();
        String product = safe(Build.PRODUCT).toLowerCase();

        for (String marker : FINGERPRINT_MARKERS) {
            if (fingerprint.contains(marker) || product.contains(marker)) {
                return true;
            }
        }
        for (String marker : HARDWARE_MARKERS) {
            if (hardware.contains(marker) || model.contains(marker)) {
                return true;
            }
        }
        return false;
    }

    private static String safe(String value) {
        return value == null ? "" : value;
    }
}
