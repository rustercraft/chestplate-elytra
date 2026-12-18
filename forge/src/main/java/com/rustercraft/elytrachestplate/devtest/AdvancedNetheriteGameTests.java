package com.rustercraft.elytrachestplate.devtest;

import com.rustercraft.elytrachestplate.ElytraChestplateMod;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraftforge.gametest.GameTestPrefix;

/**
 * DEVELOPMENT ONLY. Checks with Advanced Netherite installed. The checks themselves are loader-neutral, in AdvancedNetheriteChecks (common/src/devtest).
 * Only registered (and loaded) when Advanced Netherite is installed, see DevTestSetup.
 * No @GameTestHolder on purpose: DevTestSetup adds this class only when Advanced Netherite is installed.
 *
 * Forge (unlike NeoForge) runs only the tests whose batch starts with an enabled namespace (forge.enabledGameTestNamespaces
 * = elytrachestplate, see build.gradle), and adds a prefix to template names without a ':'. So the batch is set with
 * @GameTestPrefix, and the template already has its namespace (DevTest.EMPTY_WITH_NAMESPACE).
 */
@GameTestPrefix(ElytraChestplateMod.MODID + ".advancednetheritegametests")
public final class AdvancedNetheriteGameTests {
    private AdvancedNetheriteGameTests() {
    }

    @GameTest(template = DevTest.EMPTY_WITH_NAMESPACE)
    public static void everyChestplateHasElytraVersion(GameTestHelper helper) {
        AdvancedNetheriteChecks.everyChestplateHasElytraVersion(helper);
    }

    @GameTest(template = DevTest.EMPTY_WITH_NAMESPACE)
    public static void statsMatchOriginal(GameTestHelper helper) {
        AdvancedNetheriteChecks.statsMatchOriginal(helper);
    }

    @GameTest(template = DevTest.EMPTY_WITH_NAMESPACE)
    public static void perksFollowOriginalAndConfig(GameTestHelper helper) {
        AdvancedNetheriteChecks.perksFollowOriginalAndConfig(helper);
    }

    @GameTest(template = DevTest.EMPTY_WITH_NAMESPACE)
    public static void fusionRecipeEachTier(GameTestHelper helper) {
        AdvancedNetheriteChecks.fusionRecipeEachTier(helper);
    }

    @GameTest(template = DevTest.EMPTY_WITH_NAMESPACE)
    public static void trimsOnElytraVersion(GameTestHelper helper) {
        AdvancedNetheriteChecks.trimsOnElytraVersion(helper);
    }

    @GameTest(template = DevTest.EMPTY_WITH_NAMESPACE)
    public static void smithingTableTrimsAdvancedNetheriteElytraChestplates(GameTestHelper helper) {
        AdvancedNetheriteChecks.smithingTableTrimsAdvancedNetheriteElytraChestplates(helper);
    }

    @GameTest(template = DevTest.EMPTY_WITH_NAMESPACE)
    public static void flightNoDamage(GameTestHelper helper) {
        AdvancedNetheriteChecks.flightNoDamage(helper);
    }
}
