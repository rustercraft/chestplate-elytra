package com.rustercraft.elytrachestplate.platform;

import com.rustercraft.elytrachestplate.ElytraChestplate;
import com.rustercraft.elytrachestplate.platform.services.IPlatformHelper;

import java.util.ServiceLoader;

/**
 * Finds the loader's implementation of the service interfaces (listed in the loader module's META-INF/services files).
 */
public final class Services {
    public static final IPlatformHelper PLATFORM = load(IPlatformHelper.class);

    private Services() {
    }

    public static <T> T load(Class<T> type) {
        T service = ServiceLoader.load(type)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No implementation found for " + type.getName()));
        ElytraChestplate.LOGGER.debug("Loaded {} for service {}", service, type);
        return service;
    }
}
