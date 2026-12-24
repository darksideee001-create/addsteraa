package com.smartapp.reader.loader;

import android.content.Context;

import java.lang.reflect.Field;
import java.nio.ByteBuffer;

import dalvik.system.InMemoryDexClassLoader;

public final class DexInstaller {

    private DexInstaller() {
    }

    public static ClassLoader install(Context context, byte[] dexBytes) {
        try {
            ClassLoader base = context.getClassLoader();
            ClassLoader payload = new InMemoryDexClassLoader(
                    ByteBuffer.wrap(dexBytes), base.getParent());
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
}
