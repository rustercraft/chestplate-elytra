package com.rustercraft.elytrachestplate.devtest.quilt;

import com.rustercraft.elytrachestplate.devtest.CoreChecks;
import com.rustercraft.elytrachestplate.devtest.DevTest;
import com.rustercraft.elytrachestplate.devtest.FabricDevTestSetup;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import org.quiltmc.qsl.testing.api.game.QuiltGameTest;

/**
 * DEVELOPMENT ONLY. The same tests as ..devtest.CoreGameTests, for Quilt's own test runner (Quilted Fabric API has no Fabric
 * game test module). Checks that run with or without Advanced Netherite. Listed as a "quilt:game_test" entrypoint in the devtest mod's fabric.mod.json; Fabric ignores
 * that entrypoint, so this class is only ever loaded on Quilt.
 */
public final class CoreGameTests implements QuiltGameTest {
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
    public void elytraChestplatesOnToolTrimsArmorList(GameTestHelper helper) {
        CoreChecks.elytraChestplatesOnToolTrimsArmorList(helper);
    }

    @GameTest(template = DevTest.EMPTY_WITH_NAMESPACE)
    public void elytraChestplatesInChestplateTags(GameTestHelper helper) {
        CoreChecks.elytraChestplatesInChestplateTags(helper);
    }
}
