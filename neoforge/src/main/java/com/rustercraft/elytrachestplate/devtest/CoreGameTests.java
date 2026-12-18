package com.rustercraft.elytrachestplate.devtest;

import com.rustercraft.elytrachestplate.ElytraChestplateMod;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * DEVELOPMENT ONLY. Checks that run with or without Advanced Netherite. The checks themselves are loader-neutral, in CoreChecks (common/src/devtest).
 */
@GameTestHolder(ElytraChestplateMod.MODID)
@PrefixGameTestTemplate(false)
public final class CoreGameTests {

    private CoreGameTests() {
    }

    @GameTest(template = DevTest.EMPTY)
    public static void vanillaFusionUnchanged(GameTestHelper helper) {
        CoreChecks.vanillaFusionUnchanged(helper);
    }

    @GameTest(template = DevTest.EMPTY)
    public static void compatListMatchesInstalledMods(GameTestHelper helper) {
        CoreChecks.compatListMatchesInstalledMods(helper);
    }

    @GameTest(template = DevTest.EMPTY)
    public static void wingTrimOverlayNames(GameTestHelper helper) {
        CoreChecks.wingTrimOverlayNames(helper);
    }

    @GameTest(template = DevTest.EMPTY)
    public static void vanillaFlightNoDamage(GameTestHelper helper) {
        CoreChecks.vanillaFlightNoDamage(helper);
    }

    @GameTest(template = DevTest.EMPTY)
    public static void smithingTableTrimsVanillaElytraChestplates(GameTestHelper helper) {
        CoreChecks.smithingTableTrimsVanillaElytraChestplates(helper);
    }

    @GameTest(template = DevTest.EMPTY)
    public static void elytraChestplatesAcceptChestplateEnchantments(GameTestHelper helper) {
        CoreChecks.elytraChestplatesAcceptChestplateEnchantments(helper);
    }

    @GameTest(template = DevTest.EMPTY)
    public static void elytraChestplatesInChestplateTags(GameTestHelper helper) {
        CoreChecks.elytraChestplatesInChestplateTags(helper);
    }
}
