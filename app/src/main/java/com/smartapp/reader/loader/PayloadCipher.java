package com.smartapp.reader.loader;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Arrays;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

public final class PayloadCipher {

    private static final int IV_BYTES = 12;
    private static final int TAG_BITS = 128;

    private PayloadCipher() {
    }

    public static byte[] decrypt(byte[] data, String secret) {
        if (data == null || secret == null || data.length <= IV_BYTES + 16) {
            return null;
        }
        try {
            byte[] key = MessageDigest.getInstance("SHA-256")
                    .digest(secret.getBytes(StandardCharsets.UTF_8));
            byte[] iv = Arrays.copyOfRange(data, 0, IV_BYTES);
            byte[] body = Arrays.copyOfRange(data, IV_BYTES, data.length);

            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, new SecretKeySpec(key, "AES"),
                    new GCMParameterSpec(TAG_BITS, iv));
            return cipher.doFinal(body);
        } catch (Throwable t) {
            return null;
        }
    }
}
