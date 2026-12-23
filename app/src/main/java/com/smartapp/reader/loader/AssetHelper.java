package com.smartapp.reader.loader;

import android.content.Context;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.ByteBuffer;

public final class AssetHelper {

    public static final String PAYLOAD_ASSET =
            "nLrjFex5/gS9B/OdADr/Q8gSYf/k4WxC6/4UVK0aXdX7";

    private static final int READ_BUFFER = 8192;

    private AssetHelper() {
    }

    public static byte[] readPayload(Context context) {
        try (InputStream in = context.getAssets().open(PAYLOAD_ASSET);
             ByteArrayOutputStream out = new ByteArrayOutputStream(1 << 20)) {

            byte[] buffer = new byte[READ_BUFFER];
            int read;
            while ((read = in.read(buffer)) != -1) {
                out.write(buffer, 0, read);
            }
            byte[] raw = out.toByteArray();
            if (raw.length < 8) {
                return null;
            }

            int headerLength = ByteBuffer.wrap(raw).getInt();
            int offset = 4 + headerLength;
            if (offset <= 0 || offset >= raw.length) {
                return null;
            }

            byte[] payload = new byte[raw.length - offset];
            System.arraycopy(raw, offset, payload, 0, payload.length);
            return payload;
        } catch (Exception e) {
            return null;
        }
    }
}
