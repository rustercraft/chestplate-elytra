package com.rustercraft.elytrachestplate.registry;

import com.rustercraft.elytrachestplate.item.DyeableElytraChestplateItem;
import com.rustercraft.elytrachestplate.item.ElytraChestplateItem;
import com.rustercraft.elytrachestplate.item.ElytraFusionTemplateItem;
import com.rustercraft.elytrachestplate.item.SkyFusionCoreItem;
import com.rustercraft.elytrachestplate.platform.Services;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorMaterials;

import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Every item the mod adds. The text in register("...") is the item's ID, e.g. elytrachestplate:iron_elytra_chestplate.
 * The loader registers them (Services.PLATFORM), in this order. Since Minecraft 1.21.2 an item's ID must be known
 * before it is made, so the loader hands each one its Item.Properties with the ID already set.
 */
public final class ModItems {
    public static final Supplier<Item> SKY_FUSION_CORE = register("sky_fusion_core", SkyFusionCoreItem::new);

    public static final Supplier<Item> ELYTRA_FUSION_SMITHING_TEMPLATE = register("elytra_fusion_smithing_template", ElytraFusionTemplateItem::new);

    // Vanilla armor materials, so armor, toughness, knockback resistance, durability, enchantability, repair item and
    // equip sound are exactly the same as the vanilla chestplate. The last name is the equipment asset (what is drawn
    // on the player: assets/elytrachestplate/equipment/[name].json).
    public static final Supplier<Item> LEATHER_ELYTRA_CHESTPLATE = register("leather_elytra_chestplate",
            properties -> new DyeableElytraChestplateItem(ElytraChestplateItem.properties(properties, ArmorMaterials.LEATHER, "leather")));
    public static final Supplier<Item> IRON_ELYTRA_CHESTPLATE = chestplate("iron_elytra_chestplate", ArmorMaterials.IRON, "iron", false);
    public static final Supplier<Item> GOLDEN_ELYTRA_CHESTPLATE = chestplate("golden_elytra_chestplate", ArmorMaterials.GOLD, "golden", false);
    public static final Supplier<Item> DIAMOND_ELYTRA_CHESTPLATE = chestplate("diamond_elytra_chestplate", ArmorMaterials.DIAMOND, "diamond", false);
    // Like vanilla netherite: the item doesn't burn in lava or fire.
    public static final Supplier<Item> NETHERITE_ELYTRA_CHESTPLATE = chestplate("netherite_elytra_chestplate", ArmorMaterials.NETHERITE, "netherite", true);

    private ModItems() {
    }

    /** Does nothing itself: calling it makes Java run the lines above, which register the items. */
    public static void init() {
    }

    private static Supplier<Item> register(String id, Function<Item.Properties, ? extends Item> item) {
        return Services.PLATFORM.registerItem(id, item);
    }

    private static Supplier<Item> chestplate(String id, ArmorMaterial material, String asset, boolean fireResistant) {
        return register(id, properties -> new ElytraChestplateItem(
                ElytraChestplateItem.properties(fireResistant ? properties.fireResistant() : properties, material, asset)));
    }
}
