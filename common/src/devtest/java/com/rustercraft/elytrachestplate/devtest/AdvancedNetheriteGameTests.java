package com.rustercraft.elytrachestplate.devtest;

import net.minecraft.gametest.framework.GameTestHelper;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

/**
 * DEVELOPMENT ONLY. Checks with Advanced Netherite installed, by test name (registered as elytrachestplate:[name]).
 * NeoForge's DevTestSetup only registers them when Advanced Netherite is installed. Fabric's FabricDevTestSetup always
 * registers them (its test list is fixed data files), and without Advanced Netherite they pass at once, saying "skipped".
 * The checks themselves are loader-neutral, in AdvancedNetheriteChecks.
 */
final class AdvancedNetheriteGameTests {
    static final Map<String, Consumer<GameTestHelper>> TESTS = new LinkedHashMap<>();

    static {
        TESTS.put("every_chestplate_has_elytra_version", AdvancedNetheriteChecks::everyChestplateHasElytraVersion);
        TESTS.put("stats_match_original", AdvancedNetheriteChecks::statsMatchOriginal);
        TESTS.put("perks_follow_original_and_config", AdvancedNetheriteChecks::perksFollowOriginalAndConfig);
        TESTS.put("fusion_recipe_each_tier", AdvancedNetheriteChecks::fusionRecipeEachTier);
        TESTS.put("trims_on_elytra_version", AdvancedNetheriteChecks::trimsOnElytraVersion);
        TESTS.put("smithing_table_trims_advanced_netherite_elytra_chestplates", AdvancedNetheriteChecks::smithingTableTrimsAdvancedNetheriteElytraChestplates);
        TESTS.put("flight_no_damage", AdvancedNetheriteChecks::flightNoDamage);
    }

    private AdvancedNetheriteGameTests() {
    }
}
