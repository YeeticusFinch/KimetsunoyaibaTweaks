package com.lerdorf.kimetsunoyaibamultiplayer.client;

import java.lang.reflect.Method;

/**
 * Optional Punchy integration.  Punchy is intentionally not a compile-time
 * dependency; when it is absent this class is a no-op.
 */
final class PunchyCompat {
    private static final String[] API_CLASSES = {
        "dev.punchy.api.PunchyApi",
        "com.punchy.api.PunchyApi",
        "net.punchy.api.PunchyApi"
    };

    private PunchyCompat() {
    }

    static void setUseMinecraftHands(boolean enabled) {
        for (String className : API_CLASSES) {
            try {
                Class<?> api = Class.forName(className);
                Method method = api.getMethod("useMinecraftHands", boolean.class);
                method.invoke(null, enabled);
                return;
            } catch (ClassNotFoundException ignored) {
                // Punchy is optional.
            } catch (ReflectiveOperationException | LinkageError exception) {
                System.err.println("[KnY-MP] Punchy compatibility call failed: "
                    + exception);
                return;
            }
        }
    }
}
