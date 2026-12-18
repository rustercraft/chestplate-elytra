package com.rustercraft.elytrachestplate.devtest;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

/**
 * DEVELOPMENT ONLY (the devtest mod, listed in its fabric.mod.json as "client"). Runs the shared client self-test
 * (ClientSelfTest) at the end of every client tick on Fabric, and gives it the Fabric Advanced Netherite checks.
 */
public final class FabricClientDevTestSetup implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientSelfTest.hooks = () -> FabricAdvancedNetheriteClientChecks.run();
        ClientTickEvents.END_CLIENT_TICK.register(client -> ClientSelfTest.onClientTick());
    }
}
