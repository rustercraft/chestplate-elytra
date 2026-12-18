package com.rustercraft.elytrachestplate.devtest;

import com.rustercraft.elytrachestplate.ElytraChestplateMod;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.GameTestPrefix;

/**
 * DEVELOPMENT ONLY. The advancement tab, with or without Advanced Netherite. The checks themselves are loader-neutral, in AdvancementChecks (common/src/devtest).
 *
 * Forge (unlike NeoForge) runs only the tests whose batch starts with an enabled namespace (forge.enabledGameTestNamespaces
 * = elytrachestplate, see build.gradle), and adds a prefix to template names without a ':'. So the batch is set with
 * @GameTestPrefix, and the template already has its namespace (DevTest.EMPTY_WITH_NAMESPACE).
 */
@GameTestHolder(ElytraChestplateMod.MODID)
@GameTestPrefix(ElytraChestplateMod.MODID + ".advancementgametests")
public final class AdvancementGameTests {

    private AdvancementGameTests() {
    }

    @GameTest(template = DevTest.EMPTY_WITH_NAMESPACE)
    public static void advancementsLoad(GameTestHelper helper) {
        AdvancementChecks.advancementsLoad(helper);
    }

    @GameTest(template = DevTest.EMPTY_WITH_NAMESPACE)
    public static void fusingGrantsAdvancement(GameTestHelper helper) {
        AdvancementChecks.fusingGrantsAdvancement(helper);
    }

    @GameTest(template = DevTest.EMPTY_WITH_NAMESPACE)
    public static void netheriteUpgradeGrantsAdvancement(GameTestHelper helper) {
        AdvancementChecks.netheriteUpgradeGrantsAdvancement(helper);
    }

    @GameTest(template = DevTest.EMPTY_WITH_NAMESPACE)
    public static void trimmingDoesNotGrantAdvancement(GameTestHelper helper) {
        AdvancementChecks.trimmingDoesNotGrantAdvancement(helper);
    }

    @GameTest(template = DevTest.EMPTY_WITH_NAMESPACE)
    public static void ingredientsGrantedByInventory(GameTestHelper helper) {
        AdvancementChecks.ingredientsGrantedByInventory(helper);
    }

    @GameTest(template = DevTest.EMPTY_WITH_NAMESPACE)
    public static void advancedNetheriteFusionGrantsAdvancement(GameTestHelper helper) {
        AdvancementChecks.advancedNetheriteFusionGrantsAdvancement(helper);
    }

    @GameTest(template = DevTest.EMPTY_WITH_NAMESPACE)
    public static void masterGrantsReward(GameTestHelper helper) {
        AdvancementChecks.masterGrantsReward(helper);
    }
}
