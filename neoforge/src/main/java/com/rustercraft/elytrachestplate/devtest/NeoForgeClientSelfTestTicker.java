package com.rustercraft.elytrachestplate.devtest;

import com.rustercraft.elytrachestplate.ElytraChestplateMod;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/** DEVELOPMENT ONLY. Runs the shared client self-test (ClientSelfTest) at the end of every client tick on NeoForge. */
@EventBusSubscriber(modid = ElytraChestplateMod.MODID, value = Dist.CLIENT)
public final class NeoForgeClientSelfTestTicker {
    private NeoForgeClientSelfTestTicker() {
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        ClientSelfTest.onClientTick();
    }
}
