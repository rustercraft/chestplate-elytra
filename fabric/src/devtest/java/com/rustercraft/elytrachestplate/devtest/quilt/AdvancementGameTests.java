package com.rustercraft.elytrachestplate.devtest.quilt;

import com.rustercraft.elytrachestplate.devtest.AdvancementChecks;
import com.rustercraft.elytrachestplate.devtest.DevTest;
import com.rustercraft.elytrachestplate.devtest.FabricDevTestSetup;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import org.quiltmc.qsl.testing.api.game.QuiltGameTest;

/**
 * DEVELOPMENT ONLY. The same tests as ..devtest.AdvancementGameTests, for Quilt's own test runner (Quilted Fabric API has no Fabric
 * game test module). The advancement tab, with or without Advanced Netherite. Listed as a "quilt:game_test" entrypoint in the devtest mod's fabric.mod.json; Fabric ignores
 * that entrypoint, so this class is only ever loaded on Quilt.
 */
public final class AdvancementGameTests implements QuiltGameTest {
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
