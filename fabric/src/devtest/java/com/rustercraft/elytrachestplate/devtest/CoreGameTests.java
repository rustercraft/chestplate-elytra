package com.rustercraft.elytrachestplate.devtest;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;

/**
 * DEVELOPMENT ONLY. Checks that run with or without Advanced Netherite. The checks themselves are loader-neutral, in CoreChecks (common/src/devtest).
 * Listed as a "fabric-gametest" entrypoint in the devtest mod's fabric.mod.json.
 */
public final class CoreGameTests implements FabricGameTest {
    static {
        FabricDevTestSetup.init();
    }

    @GameTest(template = DevTest.EMPTY_WITH_NAMESPACE)
    public void vanillaFusionUnchanged(GameTestHelper helper) {
        CoreChecks.vanillaFusionUnchanged(helper);
    }

    @GameTest(template = DevTest.EMPTY_WITH_NAMESPACE)
    public void compatListMatchesInstalledMods(GameTestHelper helper) {
        CoreChecks.compatListMatchesInstalledMods(helper);
    }

    @GameTest(template = DevTest.EMPTY_WITH_NAMESPACE)
    public void wingTrimOverlayNames(GameTestHelper helper) {
        CoreChecks.wingTrimOverlayNames(helper);
    }

    @GameTest(template = DevTest.EMPTY_WITH_NAMESPACE)
    public void vanillaFlightNoDamage(GameTestHelper helper) {
        CoreChecks.vanillaFlightNoDamage(helper);
    }

    @GameTest(template = DevTest.EMPTY_WITH_NAMESPACE)
    public void smithingTableTrimsVanillaElytraChestplates(GameTestHelper helper) {
        CoreChecks.smithingTableTrimsVanillaElytraChestplates(helper);
    }

    @GameTest(template = DevTest.EMPTY_WITH_NAMESPACE)
    public void elytraChestplatesAcceptChestplateEnchantments(GameTestHelper helper) {
        CoreChecks.elytraChestplatesAcceptChestplateEnchantments(helper);
    }

    @GameTest(template = DevTest.EMPTY_WITH_NAMESPACE)
    public void elytraChestplatesInChestplateTags(GameTestHelper helper) {
        CoreChecks.elytraChestplatesInChestplateTags(helper);
    }
}
