package com.rustercraft.elytrachestplate.compat.advancednetherite;

import com.rustercraft.elytrachestplate.ElytraChestplate;
import com.rustercraft.elytrachestplate.client.WingTrimOverlays;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;

/**
 * The loader-neutral parts of the optional Advanced Netherite support: which items get an elytra version, what it is
 * called, and its wing picture. Never mentions Advanced Netherite's own classes, so it is safe without it.
 * Each loader finds the chestplates and registers the elytra versions in its own way
 * (Forge: AdvancedNetheriteCompat, Fabric: AdvancedNetheriteFabricCompat).
 */
public final class AdvancedNetherite {
    public static final String MOD_ID = "advancednetherite";
    /** The built-in data pack with the Advanced Netherite advancements and the 9-fusion Master of the Skies. */
    public static final String PACK_WITH = "advancednetherite";
    /** The built-in data pack with the normal 5-fusion Master of the Skies. */
    public static final String PACK_WITHOUT = "without_advancednetherite";
    /** Your plain netherite wings: the fallback when a tier has no wing picture of its own. */
    public static final ResourceLocation PLAIN_NETHERITE_WINGS = new ResourceLocation(ElytraChestplate.MODID, "textures/entity/elytra_chestplate/netherite.png");

    private AdvancedNetherite() {
    }

    /**
     * Which built-in data pack (in the jar at resourcepacks/<name>) each loader switches on: exactly one of the two.
     * Both have their own Master of the Skies, so neither has to win over the other (data pack order doesn't matter).
     */
    public static String advancementPack(boolean installed) {
        return installed ? PACK_WITH : PACK_WITHOUT;
    }

    /** Whether this registered item is an Advanced Netherite chestplate (no fixed list, so new tiers count too). */
    public static boolean isChestplate(ResourceLocation id, Item item) {
        return id.getNamespace().equals(MOD_ID) && item instanceof ArmorItem armor && armor.getType() == ArmorItem.Type.CHESTPLATE;
    }

    /** netherite_iron_chestplate -> netherite_iron_elytra_chestplate */
    public static String fusedName(String path) {
        return stripChestplate(path) + "_elytra_chestplate";
    }

    /**
     * The default wing picture for this tier, named after the material without any part before a colon:
     * material "advancednetherite:netherite_iron" (or "netherite_iron") -> textures/entity/elytra_chestplate/netherite_iron.png.
     * If that file doesn't exist (for example a new tier in a later Advanced Netherite version), the wings layer uses
     * PLAIN_NETHERITE_WINGS instead. A name that can't be a file name goes straight to the plain netherite wings.
     */
    public static ResourceLocation tierWings(ArmorItem original) {
        String tier = WingTrimOverlays.materialFolder(original.getMaterial());
        return tier == null ? PLAIN_NETHERITE_WINGS : new ResourceLocation(ElytraChestplate.MODID, "textures/entity/elytra_chestplate/" + tier + ".png");
    }

    private static String stripChestplate(String path) {
        return path.endsWith("_chestplate") ? path.substring(0, path.length() - "_chestplate".length()) : path;
    }
}
