package com.rustercraft.elytrachestplate.devtest;

import com.rustercraft.elytrachestplate.ElytraChestplateMod;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** DEVELOPMENT ONLY. Runs the shared client self-test (ClientSelfTest) at the end of every client tick on Forge. */
@Mod.EventBusSubscriber(modid = ElytraChestplateMod.MODID, value = Dist.CLIENT)
public final class ForgeClientSelfTestTicker {
    private ForgeClientSelfTestTicker() {
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            ClientSelfTest.onClientTick();
        }
    }
}
