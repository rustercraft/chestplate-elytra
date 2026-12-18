package com.rustercraft.elytrachestplate.devtest;

import com.rustercraft.elytrachestplate.ElytraChestplateMod;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * DEVELOPMENT ONLY. The advancement tab, with or without Advanced Netherite. The checks themselves are loader-neutral, in AdvancementChecks (common/src/devtest).
 */
@GameTestHolder(ElytraChestplateMod.MODID)
@PrefixGameTestTemplate(false)
public final class AdvancementGameTests {

    private AdvancementGameTests() {
    }

    @GameTest(template = DevTest.EMPTY)
    public static void advancementsLoad(GameTestHelper helper) {
        AdvancementChecks.advancementsLoad(helper);
    }

    @GameTest(template = DevTest.EMPTY)
    public static void fusingGrantsAdvancement(GameTestHelper helper) {
        AdvancementChecks.fusingGrantsAdvancement(helper);
    }

    @GameTest(template = DevTest.EMPTY)
    public static void netheriteUpgradeGrantsAdvancement(GameTestHelper helper) {
        AdvancementChecks.netheriteUpgradeGrantsAdvancement(helper);
    }

    @GameTest(template = DevTest.EMPTY)
    public static void trimmingDoesNotGrantAdvancement(GameTestHelper helper) {
        AdvancementChecks.trimmingDoesNotGrantAdvancement(helper);
    }

    @GameTest(template = DevTest.EMPTY)
    public static void ingredientsGrantedByInventory(GameTestHelper helper) {
        AdvancementChecks.ingredientsGrantedByInventory(helper);
    }

    @GameTest(template = DevTest.EMPTY)
    public static void advancedNetheriteFusionGrantsAdvancement(GameTestHelper helper) {
        AdvancementChecks.advancedNetheriteFusionGrantsAdvancement(helper);
    }

    @GameTest(template = DevTest.EMPTY)
    public static void masterGrantsReward(GameTestHelper helper) {
        AdvancementChecks.masterGrantsReward(helper);
    }
}
