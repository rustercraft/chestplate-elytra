package com.rustercraft.elytrachestplate.devtest;

import net.minecraft.gametest.framework.GameTestHelper;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

/**
 * DEVELOPMENT ONLY. Checks that run with or without Advanced Netherite, by test name (registered as
 * elytrachestplate:[name] by each loader: NeoForge's DevTestSetup, Fabric's FabricDevTestSetup). The checks themselves
 * are loader-neutral, in CoreChecks.
 */
final class CoreGameTests {
    static final Map<String, Consumer<GameTestHelper>> TESTS = new LinkedHashMap<>();

    static {
        TESTS.put("vanilla_fusion_unchanged", CoreChecks::vanillaFusionUnchanged);
        TESTS.put("compat_list_matches_installed_mods", CoreChecks::compatListMatchesInstalledMods);
        TESTS.put("wing_trim_picture_names", CoreChecks::wingTrimPictureNames);
        TESTS.put("other_mod_trims_loaded", CoreChecks::otherModTrimsLoaded);
        TESTS.put("vanilla_flight_no_damage", CoreChecks::vanillaFlightNoDamage);
        TESTS.put("smithing_table_trims_vanilla_elytra_chestplates", CoreChecks::smithingTableTrimsVanillaElytraChestplates);
        TESTS.put("elytra_chestplates_accept_chestplate_enchantments", CoreChecks::elytraChestplatesAcceptChestplateEnchantments);
        TESTS.put("elytra_chestplates_in_chestplate_tags", CoreChecks::elytraChestplatesInChestplateTags);
        TESTS.put("piglin_safe_armor_tag", CoreChecks::piglinSafeArmorTag);
        TESTS.put("equipment_looks", CoreChecks::equipmentLooks);
    }

    private CoreGameTests() {
    }
}
