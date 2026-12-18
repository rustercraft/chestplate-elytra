package com.rustercraft.elytrachestplate.devtest.quilt;

import com.rustercraft.elytrachestplate.devtest.AdvancedNetheriteChecks;
import com.rustercraft.elytrachestplate.devtest.DevTest;
import com.rustercraft.elytrachestplate.devtest.FabricDevTestSetup;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import org.quiltmc.qsl.testing.api.game.QuiltGameTest;

/**
 * DEVELOPMENT ONLY. The same tests as ..devtest.AdvancedNetheriteGameTests, for Quilt's own test runner (Quilted Fabric API has no Fabric
 * game test module). Checks with Advanced Netherite installed. Listed as a "quilt:game_test" entrypoint in the devtest mod's fabric.mod.json; Fabric ignores
 * that entrypoint, so this class is only ever loaded on Quilt.
 */
public final class AdvancedNetheriteGameTests implements QuiltGameTest {
    static {
        FabricDevTestSetup.init();
    }

    @GameTest(template = DevTest.EMPTY_WITH_NAMESPACE)
    public void everyChestplateHasElytraVersion(GameTestHelper helper) {
        if (FabricDevTestSetup.skipWithoutAdvancedNetherite(helper)) {
            return;
        }
        AdvancedNetheriteChecks.everyChestplateHasElytraVersion(helper);
    }

    @GameTest(template = DevTest.EMPTY_WITH_NAMESPACE)
    public void statsMatchOriginal(GameTestHelper helper) {
        if (FabricDevTestSetup.skipWithoutAdvancedNetherite(helper)) {
            return;
        }
        AdvancedNetheriteChecks.statsMatchOriginal(helper);
    }

    @GameTest(template = DevTest.EMPTY_WITH_NAMESPACE)
    public void perksFollowOriginalAndConfig(GameTestHelper helper) {
        if (FabricDevTestSetup.skipWithoutAdvancedNetherite(helper)) {
            return;
        }
        AdvancedNetheriteChecks.perksFollowOriginalAndConfig(helper);
    }

    @GameTest(template = DevTest.EMPTY_WITH_NAMESPACE)
    public void fusionRecipeEachTier(GameTestHelper helper) {
        if (FabricDevTestSetup.skipWithoutAdvancedNetherite(helper)) {
            return;
        }
        AdvancedNetheriteChecks.fusionRecipeEachTier(helper);
    }

    @GameTest(template = DevTest.EMPTY_WITH_NAMESPACE)
    public void trimsOnElytraVersion(GameTestHelper helper) {
        if (FabricDevTestSetup.skipWithoutAdvancedNetherite(helper)) {
            return;
        }
        AdvancedNetheriteChecks.trimsOnElytraVersion(helper);
    }

    @GameTest(template = DevTest.EMPTY_WITH_NAMESPACE)
    public void smithingTableTrimsAdvancedNetheriteElytraChestplates(GameTestHelper helper) {
        if (FabricDevTestSetup.skipWithoutAdvancedNetherite(helper)) {
            return;
        }
        AdvancedNetheriteChecks.smithingTableTrimsAdvancedNetheriteElytraChestplates(helper);
    }

    @GameTest(template = DevTest.EMPTY_WITH_NAMESPACE)
    public void flightNoDamage(GameTestHelper helper) {
        if (FabricDevTestSetup.skipWithoutAdvancedNetherite(helper)) {
            return;
        }
        AdvancedNetheriteChecks.flightNoDamage(helper);
    }
}
