package com.rustercraft.elytrachestplate.devtest;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;

/**
 * DEVELOPMENT ONLY. The advancement tab, with or without Advanced Netherite. The checks themselves are loader-neutral, in AdvancementChecks (common/src/devtest).
 * Listed as a "fabric-gametest" entrypoint in the devtest mod's fabric.mod.json.
 */
public final class AdvancementGameTests implements FabricGameTest {
    static {
        FabricDevTestSetup.init();
    }

    @GameTest(template = DevTest.EMPTY_WITH_NAMESPACE)
    public void advancementsLoad(GameTestHelper helper) {
        AdvancementChecks.advancementsLoad(helper);
    }

    @GameTest(template = DevTest.EMPTY_WITH_NAMESPACE)
    public void fusingGrantsAdvancement(GameTestHelper helper) {
        AdvancementChecks.fusingGrantsAdvancement(helper);
    }

    @GameTest(template = DevTest.EMPTY_WITH_NAMESPACE)
    public void netheriteUpgradeGrantsAdvancement(GameTestHelper helper) {
        AdvancementChecks.netheriteUpgradeGrantsAdvancement(helper);
    }

    @GameTest(template = DevTest.EMPTY_WITH_NAMESPACE)
    public void trimmingDoesNotGrantAdvancement(GameTestHelper helper) {
        AdvancementChecks.trimmingDoesNotGrantAdvancement(helper);
    }

    @GameTest(template = DevTest.EMPTY_WITH_NAMESPACE)
    public void ingredientsGrantedByInventory(GameTestHelper helper) {
        AdvancementChecks.ingredientsGrantedByInventory(helper);
    }

    @GameTest(template = DevTest.EMPTY_WITH_NAMESPACE)
    public void advancedNetheriteFusionGrantsAdvancement(GameTestHelper helper) {
        AdvancementChecks.advancedNetheriteFusionGrantsAdvancement(helper);
    }

    @GameTest(template = DevTest.EMPTY_WITH_NAMESPACE)
    public void masterGrantsReward(GameTestHelper helper) {
        AdvancementChecks.masterGrantsReward(helper);
    }
}
