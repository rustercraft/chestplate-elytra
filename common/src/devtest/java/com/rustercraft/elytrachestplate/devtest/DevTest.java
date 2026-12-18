package com.rustercraft.elytrachestplate.devtest;

import com.rustercraft.elytrachestplate.ElytraChestplate;
import com.rustercraft.elytrachestplate.compat.FusedChestplates;
import com.rustercraft.elytrachestplate.compat.advancednetherite.AdvancedNetherite;
import com.rustercraft.elytrachestplate.platform.Services;
import com.rustercraft.elytrachestplate.registry.ModItems;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.Equippable;

import java.util.ArrayList;
import java.util.List;

/**
 * DEVELOPMENT ONLY (never in a released jar). Shared helpers for the loader-neutral test checks in this package.
 * Each loader registers the tests its own way (NeoForge 1.21.11: test functions + test instances, see its DevTestSetup)
 * and sets hooks to its own DevTestHooks first.
 */
public final class DevTest {
    /** The empty 3x3x3 test area: data/elytrachestplate/structure/devtest/empty.nbt. */
    public static final Identifier EMPTY = Identifier.fromNamespaceAndPath(ElytraChestplate.MODID, "devtest/empty");

    /**
     * The "other mod" of the test data pack (devtest resources, devtest_datapacks/othermod_trims): a trim pattern with
     * no wing picture and a trim material with no colors for our wing pictures (since 26.3: its palette,
     * othermod:trim/moonstone, doesn't exist), like a real other mod's.
     */
    public static final Identifier OTHER_MOD_PATTERN = Identifier.fromNamespaceAndPath("othermod", "zigzag");
    public static final Identifier OTHER_MOD_MATERIAL = Identifier.fromNamespaceAndPath("othermod", "moonstone");
    /** The test data pack's folder in the devtest resources. */
    public static final String OTHER_MOD_PACK = "devtest_datapacks/othermod_trims";

    /** The loader's answers to the loader-specific questions (set by the loader's test setup before any test runs). */
    public static DevTestHooks hooks;

    private DevTest() {
    }

    public static DevTestHooks hooks() {
        if (hooks == null) {
            throw new IllegalStateException("DevTest.hooks was not set by the loader's test setup");
        }
        return hooks;
    }

    public static void check(boolean ok, String message) {
        if (!ok) {
            throw new GameTestAssertException(Component.literal(message), 0);
        }
    }

    public static boolean advancedNetheriteInstalled() {
        return Services.PLATFORM.isModLoaded(AdvancedNetherite.MOD_ID);
    }

    /** The item's id path, e.g. iron_elytra_chestplate. */
    public static String path(Item item) {
        return BuiltInRegistries.ITEM.getKey(item).getPath();
    }

    /** The item's full id, e.g. elytrachestplate:iron_elytra_chestplate. */
    public static String id(Item item) {
        return BuiltInRegistries.ITEM.getKey(item).toString();
    }

    /** True for a chest armor piece (worn in the chest slot, with a look of its own), found by its components. */
    public static boolean isChestArmor(Item item) {
        Equippable equippable = new ItemStack(item).get(DataComponents.EQUIPPABLE);
        return equippable != null && equippable.slot() == EquipmentSlot.CHEST && equippable.assetId().isPresent();
    }

    /** The chestplates Advanced Netherite registered (found without asking this mod's own code). */
    public static List<Item> advancedNetheriteChestplates() {
        return BuiltInRegistries.ITEM.entrySet().stream()
                .filter(e -> e.getKey().identifier().getNamespace().equals(AdvancedNetherite.MOD_ID))
                .map(java.util.Map.Entry::getValue)
                .filter(DevTest::isChestArmor)
                .toList();
    }

    /** The 5 vanilla-tier elytra chestplates, then the elytra versions of other mods' chestplates. */
    public static List<Item> allElytraChestplates() {
        List<Item> all = new ArrayList<>(List.of(ModItems.LEATHER_ELYTRA_CHESTPLATE.get(), ModItems.IRON_ELYTRA_CHESTPLATE.get(),
                ModItems.GOLDEN_ELYTRA_CHESTPLATE.get(), ModItems.DIAMOND_ELYTRA_CHESTPLATE.get(), ModItems.NETHERITE_ELYTRA_CHESTPLATE.get()));
        FusedChestplates.all().forEach(entry -> all.add(entry.fused()));
        return all;
    }
}
