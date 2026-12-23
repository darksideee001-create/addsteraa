package com.smartapp.reader.util;

public final class XorStrings {

    private XorStrings() {
    }

    public static String decode(byte[] data, String key) {
        if (data == null || key == null || key.isEmpty()) {
            return "";
        }
        byte[] out = new byte[data.length];
        for (int i = 0; i < data.length; i++) {
            out[i] = (byte) (data[i] ^ key.charAt(i % key.length()));
        }
        return new String(out, java.nio.charset.StandardCharsets.UTF_8);
    }
}
