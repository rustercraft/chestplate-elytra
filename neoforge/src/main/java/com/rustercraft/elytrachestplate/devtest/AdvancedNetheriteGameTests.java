package com.rustercraft.elytrachestplate.devtest;

import com.rustercraft.elytrachestplate.ElytraChestplateMod;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * DEVELOPMENT ONLY. Checks with Advanced Netherite installed. The checks themselves are loader-neutral, in AdvancedNetheriteChecks (common/src/devtest).
 * Only registered (and loaded) when Advanced Netherite is installed, see DevTestSetup.
 * No @GameTestHolder on purpose, so the namespace is given in each test instead.
 */
@PrefixGameTestTemplate(false)
public final class AdvancedNetheriteGameTests {
    private static final String NS = ElytraChestplateMod.MODID;

    private AdvancedNetheriteGameTests() {
    }

    @GameTest(template = DevTest.EMPTY, templateNamespace = NS)
    public static void everyChestplateHasElytraVersion(GameTestHelper helper) {
        AdvancedNetheriteChecks.everyChestplateHasElytraVersion(helper);
    }

    @GameTest(template = DevTest.EMPTY, templateNamespace = NS)
    public static void statsMatchOriginal(GameTestHelper helper) {
        AdvancedNetheriteChecks.statsMatchOriginal(helper);
    }

    @GameTest(template = DevTest.EMPTY, templateNamespace = NS)
    public static void perksFollowOriginalAndConfig(GameTestHelper helper) {
        AdvancedNetheriteChecks.perksFollowOriginalAndConfig(helper);
    }

    @GameTest(template = DevTest.EMPTY, templateNamespace = NS)
    public static void fusionRecipeEachTier(GameTestHelper helper) {
        AdvancedNetheriteChecks.fusionRecipeEachTier(helper);
    }

    @GameTest(template = DevTest.EMPTY, templateNamespace = NS)
    public static void trimsOnElytraVersion(GameTestHelper helper) {
        AdvancedNetheriteChecks.trimsOnElytraVersion(helper);
    }

    @GameTest(template = DevTest.EMPTY, templateNamespace = NS)
    public static void smithingTableTrimsAdvancedNetheriteElytraChestplates(GameTestHelper helper) {
        AdvancedNetheriteChecks.smithingTableTrimsAdvancedNetheriteElytraChestplates(helper);
    }

    @GameTest(template = DevTest.EMPTY, templateNamespace = NS)
    public static void flightNoDamage(GameTestHelper helper) {
        AdvancedNetheriteChecks.flightNoDamage(helper);
    }
}
