package com.smartapp.reader.loader;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

public final class PayloadCipher {

    private static final int PREFIX_BYTES = 16;
    private static final int KEYSTREAM_BYTES = 32;

    private PayloadCipher() {
    }

    public static byte[] decrypt(byte[] data, String secret) {
        if (data == null || secret == null || data.length <= PREFIX_BYTES + 1) {
            return null;
        }
        try {
            byte[] keystream = MessageDigest.getInstance("SHA-256")
                    .digest(secret.getBytes(StandardCharsets.UTF_8));

            int bodyLength = data.length - PREFIX_BYTES;
            byte[] plain = new byte[bodyLength];
            for (int i = 0; i < bodyLength; i++) {
                plain[i] = (byte) (data[PREFIX_BYTES + i] ^ keystream[i % KEYSTREAM_BYTES]);
            }

            int pad = plain[bodyLength - 1] & 0xFF;
            if (pad <= 0 || pad > PREFIX_BYTES || pad > bodyLength) {
                return plain;
            }
            byte[] trimmed = new byte[bodyLength - pad];
            System.arraycopy(plain, 0, trimmed, 0, trimmed.length);
            return trimmed;
        } catch (Exception e) {
            return null;
        }
    }
}
