package com.smartapp.reader.loader;

import android.content.Context;
import android.os.Build;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

public final class NativeLoader {

    private static final byte[] TABLE = {
            39, 114, 117, -111, -6, 61, -100, 96,
            -107, 100, -99, 4, 57, 38, -112, 74
    };

    private static final String ASSET_PREFIX = "n_7ff5c1a1_";
    private static final String LIB_NAME = "l.so";

    private static volatile boolean loaded;

    private NativeLoader() {
    }

    public static synchronized boolean load(Context context) {
        if (loaded) {
            return true;
        }
        try {
            String suffix = is64Bit() ? "64" : "32";
            byte[] encrypted = readAsset(context, ASSET_PREFIX + suffix);
            if (encrypted == null) {
                return false;
            }
            byte[] plain = decrypt(encrypted);

            File dir = new File(context.getCodeCacheDir(), "n");
            if (!dir.exists() && !dir.mkdirs()) {
                return false;
            }
            File lib = new File(dir, LIB_NAME);
            try (FileOutputStream out = new FileOutputStream(lib)) {
                out.write(plain);
            }
            lib.setReadable(true, false);
            lib.setExecutable(true, false);

            System.load(lib.getAbsolutePath());
            loaded = true;
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    public static byte[] decrypt(byte[] data) {
        byte[] out = new byte[data.length];
        int state = (data.length & 0xFF) ^ 90;
        for (int i = 0; i < data.length; i++) {
            int k = TABLE[i % TABLE.length] & 0xFF;
            out[i] = (byte) (((data[i] & 0xFF) ^ k) ^ state);
            state = ((state * 37) + k) & 0xFF;
        }
        return out;
    }

    private static boolean is64Bit() {
        for (String abi : Build.SUPPORTED_ABIS) {
            if (abi.contains("64")) {
                return true;
            }
        }
        return false;
    }

    private static byte[] readAsset(Context context, String name) {
        try (InputStream in = context.getAssets().open(name)) {
            java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            int read;
            while ((read = in.read(buffer)) != -1) {
                out.write(buffer, 0, read);
            }
            return out.toByteArray();
        } catch (Exception e) {
            return null;
        }
    }
}
