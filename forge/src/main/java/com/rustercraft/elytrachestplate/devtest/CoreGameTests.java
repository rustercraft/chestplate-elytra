package com.rustercraft.elytrachestplate.devtest;

import com.rustercraft.elytrachestplate.ElytraChestplateMod;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.GameTestPrefix;

/**
 * DEVELOPMENT ONLY. Checks that run with or without Advanced Netherite. The checks themselves are loader-neutral, in CoreChecks (common/src/devtest).
 *
 * Forge (unlike NeoForge) runs only the tests whose batch starts with an enabled namespace (forge.enabledGameTestNamespaces
 * = elytrachestplate, see build.gradle), and adds a prefix to template names without a ':'. So the batch is set with
 * @GameTestPrefix, and the template already has its namespace (DevTest.EMPTY_WITH_NAMESPACE).
 */
@GameTestHolder(ElytraChestplateMod.MODID)
@GameTestPrefix(ElytraChestplateMod.MODID + ".coregametests")
public final class CoreGameTests {

    private CoreGameTests() {
    }

    @GameTest(template = DevTest.EMPTY_WITH_NAMESPACE)
    public static void vanillaFusionUnchanged(GameTestHelper helper) {
        CoreChecks.vanillaFusionUnchanged(helper);
    }

    @GameTest(template = DevTest.EMPTY_WITH_NAMESPACE)
    public static void compatListMatchesInstalledMods(GameTestHelper helper) {
        CoreChecks.compatListMatchesInstalledMods(helper);
    }

    @GameTest(template = DevTest.EMPTY_WITH_NAMESPACE)
    public static void wingTrimOverlayNames(GameTestHelper helper) {
        CoreChecks.wingTrimOverlayNames(helper);
    }

    @GameTest(template = DevTest.EMPTY_WITH_NAMESPACE)
    public static void vanillaFlightNoDamage(GameTestHelper helper) {
        CoreChecks.vanillaFlightNoDamage(helper);
    }

    @GameTest(template = DevTest.EMPTY_WITH_NAMESPACE)
    public static void smithingTableTrimsVanillaElytraChestplates(GameTestHelper helper) {
        CoreChecks.smithingTableTrimsVanillaElytraChestplates(helper);
    }

    @GameTest(template = DevTest.EMPTY_WITH_NAMESPACE)
    public static void elytraChestplatesAcceptChestplateEnchantments(GameTestHelper helper) {
        CoreChecks.elytraChestplatesAcceptChestplateEnchantments(helper);
    }

    @GameTest(template = DevTest.EMPTY_WITH_NAMESPACE)
    public static void elytraChestplatesInChestplateTags(GameTestHelper helper) {
        CoreChecks.elytraChestplatesInChestplateTags(helper);
    }
}
