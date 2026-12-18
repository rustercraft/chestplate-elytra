package com.rustercraft.elytrachestplate.devtest;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;

/**
 * DEVELOPMENT ONLY. Checks with Advanced Netherite installed. The checks themselves are loader-neutral, in AdvancedNetheriteChecks (common/src/devtest).
 * Listed as a "fabric-gametest" entrypoint in the devtest mod's fabric.mod.json.
 * Fabric registers every test class listed in fabric.mod.json, so these are always registered: without Advanced
 * Netherite each one passes at once (and logs that it was skipped).
 */
public final class AdvancedNetheriteGameTests implements FabricGameTest {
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
