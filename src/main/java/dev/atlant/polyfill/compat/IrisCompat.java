package dev.atlant.polyfill.compat;

import dev.atlant.polyfill.PolyfillMod;
import net.fabricmc.loader.api.FabricLoader;

import java.lang.reflect.Method;

public final class IrisCompat {

    private static final String API_CLASS = "net.irisshaders.iris.api.v0.IrisApi";

    private static boolean resolved;
    private static Object api;
    private static Method shaderPackInUse;

    private IrisCompat() {
    }

    public static boolean present() {
        return FabricLoader.getInstance().isModLoaded("iris");
    }

    public static boolean shaderPackInUse() {
        if (!resolve()) return false;
        try {
            return (boolean) shaderPackInUse.invoke(api);
        } catch (Throwable error) {
            PolyfillMod.logger().warn("Iris API отвалилось, считаем что шейдерпак выключен", error);
            shaderPackInUse = null;
            return false;
        }
    }

    private static synchronized boolean resolve() {
        if (resolved) return shaderPackInUse != null;
        resolved = true;
        if (!present()) return false;
        try {
            final Class<?> apiClass = Class.forName(API_CLASS);
            api = apiClass.getMethod("getInstance").invoke(null);
            shaderPackInUse = apiClass.getMethod("isShaderPackInUse");
            PolyfillMod.logger().info("Iris найден, API v0 подключено.");
            return true;
        } catch (Throwable error) {
            PolyfillMod.logger().warn("Iris есть, но API v0 недоступно — режим совместимости выключен", error);
            return false;
        }
    }
}
