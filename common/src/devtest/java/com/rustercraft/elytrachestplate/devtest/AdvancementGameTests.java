package com.rustercraft.elytrachestplate.devtest;

import net.minecraft.gametest.framework.GameTestHelper;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

/**
 * DEVELOPMENT ONLY. The advancement tab, with or without Advanced Netherite, by test name (registered as
 * elytrachestplate:[name] by each loader: NeoForge's DevTestSetup, Fabric's FabricDevTestSetup). The checks themselves
 * are loader-neutral, in AdvancementChecks.
 */
final class AdvancementGameTests {
    static final Map<String, Consumer<GameTestHelper>> TESTS = new LinkedHashMap<>();

    static {
        TESTS.put("advancements_load", AdvancementChecks::advancementsLoad);
        TESTS.put("fusing_grants_advancement", AdvancementChecks::fusingGrantsAdvancement);
        TESTS.put("netherite_upgrade_grants_advancement", AdvancementChecks::netheriteUpgradeGrantsAdvancement);
        TESTS.put("trimming_does_not_grant_advancement", AdvancementChecks::trimmingDoesNotGrantAdvancement);
        TESTS.put("ingredients_granted_by_inventory", AdvancementChecks::ingredientsGrantedByInventory);
        TESTS.put("advanced_netherite_fusion_grants_advancement", AdvancementChecks::advancedNetheriteFusionGrantsAdvancement);
        TESTS.put("master_grants_reward", AdvancementChecks::masterGrantsReward);
    }

    private AdvancementGameTests() {
    }
}
