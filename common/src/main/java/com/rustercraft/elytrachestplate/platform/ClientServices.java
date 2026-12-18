package com.rustercraft.elytrachestplate.platform;

import com.rustercraft.elytrachestplate.platform.services.IClientPlatformHelper;

/**
 * Client-only services. Only touch this class in the game window, never on a dedicated server.
 */
public final class ClientServices {
    public static final IClientPlatformHelper PLATFORM = Services.load(IClientPlatformHelper.class);

    private ClientServices() {
    }
}
