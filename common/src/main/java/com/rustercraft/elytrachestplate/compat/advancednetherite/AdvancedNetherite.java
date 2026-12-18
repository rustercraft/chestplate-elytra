package com.rustercraft.elytrachestplate.compat.advancednetherite;

import com.rustercraft.elytrachestplate.item.ElytraChestplateItem;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.Equippable;

import java.util.Set;

/**
 * The loader-neutral parts of the optional Advanced Netherite support: which items get an elytra version, what it is
 * called, and what is drawn on the player. Never mentions Advanced Netherite's own classes, so it is safe without it.
 * Each loader finds the chestplates and registers the elytra versions in its own way
 * (NeoForge: AdvancedNetheriteCompat).
 */
public final class AdvancedNetherite {
    public static final String MOD_ID = "advancednetherite";
    /** The built-in data pack with the Advanced Netherite advancements and the 9-fusion Master of the Skies. */
    public static final String PACK_WITH = "advancednetherite";
    /** The built-in data pack with the normal 5-fusion Master of the Skies. */
    public static final String PACK_WITHOUT = "without_advancednetherite";
    /**
     * The tiers this mod has an equipment asset for (assets/elytrachestplate/equipment/[tier].json: Advanced Netherite's
     * chestplate on the body and this tier's wings), named like Advanced Netherite's own equipment assets.
     */
    public static final Set<String> KNOWN_TIERS = Set.of("netherite_iron", "netherite_gold", "netherite_emerald", "netherite_diamond");
    /** For a tier this mod doesn't know (for example a new one in a later Advanced Netherite): the plain netherite look. */
    public static final String FALLBACK_TIER = "netherite";

    private AdvancedNetherite() {
    }

    /**
     * Which built-in data pack (in the jar at resourcepacks/<name>) each loader switches on: exactly one of the two.
     * Both have their own Master of the Skies, so neither has to win over the other (data pack order doesn't matter).
     */
    public static String advancementPack(boolean installed) {
        return installed ? PACK_WITH : PACK_WITHOUT;
    }

    /**
     * Whether this registered item is an Advanced Netherite chestplate (no fixed list, so new tiers count too).
     * Since 1.21.5 armor is a plain item: a chestplate is one that is worn in the chest slot and drawn on the player.
     */
    public static boolean isChestplate(Identifier id, Item item) {
        Equippable equippable = item.components().get(DataComponents.EQUIPPABLE);
        return id.getNamespace().equals(MOD_ID) && equippable != null && equippable.slot() == EquipmentSlot.CHEST
                && equippable.assetId().isPresent() && !item.components().has(DataComponents.GLIDER);
    }

    /** netherite_iron_chestplate -> netherite_iron_elytra_chestplate */
    public static String fusedName(String path) {
        return stripChestplate(path) + "_elytra_chestplate";
    }

    /**
     * Our equipment asset for this chestplate, named after its own (advancednetherite:netherite_iron ->
     * elytrachestplate:netherite_iron). A tier this mod has no asset for gets the plain netherite one (FALLBACK_TIER).
     */
    public static ResourceKey<EquipmentAsset> fusedAsset(Item original) {
        Equippable equippable = original.components().get(DataComponents.EQUIPPABLE);
        String tier = equippable == null ? null : equippable.assetId().map(key -> key.identifier().getPath()).orElse(null);
        return ElytraChestplateItem.asset(tier != null && KNOWN_TIERS.contains(tier) ? tier : FALLBACK_TIER);
    }

    private static String stripChestplate(String path) {
        return path.endsWith("_chestplate") ? path.substring(0, path.length() - "_chestplate".length()) : path;
    }
}
