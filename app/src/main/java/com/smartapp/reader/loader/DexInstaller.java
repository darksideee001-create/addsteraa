package com.smartapp.reader.loader;

import android.content.Context;

import java.io.File;
import java.io.FileOutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

import dalvik.system.DexClassLoader;

public final class DexInstaller {

    private static final String DIR_NAME = "n";
    private static final String EXTENSION = ".dex";

    private DexInstaller() {
    }

    public static ClassLoader install(Context context, byte[] dexBytes) {
        try {
            File dir = context.getDir(DIR_NAME, Context.MODE_PRIVATE);
            File dexFile = new File(dir, hashName(dexBytes) + EXTENSION);
            if (!dexFile.exists() || dexFile.length() != dexBytes.length) {
                try (FileOutputStream out = new FileOutputStream(dexFile)) {
                    out.write(dexBytes);
                    out.getFD().sync();
                }
                dexFile.setReadOnly();
            }

            ClassLoader base = context.getClassLoader();
            ClassLoader payload = new DexClassLoader(
                    dexFile.getAbsolutePath(), null, null, base.getParent());

            mergeIntoBase(base, payload);
            return payload;
        } catch (Throwable t) {
            return null;
        }
    }

    private static void mergeIntoBase(ClassLoader base, ClassLoader payload) {
        try {
            Object basePathList = findField(base.getClass(), "pathList", base);
            Object payloadPathList = findField(payload.getClass(), "pathList", payload);
            if (basePathList == null || payloadPathList == null) {
                return;
            }
            copyField(basePathList, payloadPathList, "dexElements");
            copyField(basePathList, payloadPathList, "nativeLibraryDirectories");
        } catch (Throwable ignored) {
        }
    }

    private static Object findField(Class<?> type, String name, Object target) {
        while (type != null) {
            try {
                Field field = type.getDeclaredField(name);
                field.setAccessible(true);
                return field.get(target);
            } catch (NoSuchFieldException e) {
                type = type.getSuperclass();
            } catch (Throwable t) {
                return null;
            }
        }
        return null;
    }

    private static void copyField(Object target, Object source, String name) {
        try {
            Field field = target.getClass().getDeclaredField(name);
            field.setAccessible(true);
            field.set(target, field.get(source));
        } catch (Throwable ignored) {
        }
    }

    private static String hashName(byte[] data) {
        int hash = 0;
        for (int i = 0; i < data.length; i += 61) {
            hash = (hash ^ (data[i] & 0xFF)) * 31;
        }
        return Integer.toHexString(hash);
    }
}
