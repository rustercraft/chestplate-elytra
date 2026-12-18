package com.rustercraft.elytrachestplate.registry;

import com.rustercraft.elytrachestplate.ElytraChestplate;
import com.rustercraft.elytrachestplate.item.SkyFusionCoreItem;
import com.rustercraft.elytrachestplate.platform.Services;
import com.rustercraft.elytrachestplate.item.ElytraChestplateItem;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SmithingTemplateItem;

import java.util.List;
import java.util.function.Supplier;

/**
 * Every item the mod adds. The text in register("...") is the item's ID, e.g. elytrachestplate:iron_elytra_chestplate.
 * The loader registers them (Services.PLATFORM), in this order.
 */
public final class ModItems {
    public static final Supplier<Item> SKY_FUSION_CORE = register("sky_fusion_core", SkyFusionCoreItem::new);

    public static final Supplier<Item> ELYTRA_FUSION_SMITHING_TEMPLATE = register("elytra_fusion_smithing_template", ModItems::createTemplate);

    // Vanilla armor materials, so armor, toughness, knockback resistance, enchantability, repair item and equip sound
    // are exactly the same as the vanilla chestplate. The durability is copied from the vanilla chestplate item.
    public static final Supplier<Item> LEATHER_ELYTRA_CHESTPLATE = register("leather_elytra_chestplate",
            () -> Services.PLATFORM.createDyeableElytraChestplate(ArmorMaterials.LEATHER,
                    ElytraChestplateItem.sameDurabilityAs(Items.LEATHER_CHESTPLATE, new Item.Properties()), wings("leather")));
    public static final Supplier<Item> IRON_ELYTRA_CHESTPLATE = chestplate("iron_elytra_chestplate", ArmorMaterials.IRON, Items.IRON_CHESTPLATE, "iron", new Item.Properties());
    public static final Supplier<Item> GOLDEN_ELYTRA_CHESTPLATE = chestplate("golden_elytra_chestplate", ArmorMaterials.GOLD, Items.GOLDEN_CHESTPLATE, "golden", new Item.Properties());
    public static final Supplier<Item> DIAMOND_ELYTRA_CHESTPLATE = chestplate("diamond_elytra_chestplate", ArmorMaterials.DIAMOND, Items.DIAMOND_CHESTPLATE, "diamond", new Item.Properties());
    // Like vanilla netherite: the item doesn't burn in lava or fire.
    public static final Supplier<Item> NETHERITE_ELYTRA_CHESTPLATE = chestplate("netherite_elytra_chestplate", ArmorMaterials.NETHERITE, Items.NETHERITE_CHESTPLATE, "netherite",
            new Item.Properties().fireResistant());

    private ModItems() {
    }

    /** Does nothing itself: calling it makes Java run the lines above, which register the items. */
    public static void init() {
    }

    private static Supplier<Item> register(String id, Supplier<? extends Item> item) {
        return Services.PLATFORM.registerItem(id, item);
    }

    private static Supplier<Item> chestplate(String id, Holder<ArmorMaterial> material, Item vanillaChestplate, String wingsName, Item.Properties properties) {
        return register(id, () -> Services.PLATFORM.createElytraChestplate(material, ElytraChestplateItem.sameDurabilityAs(vanillaChestplate, properties),
                wings(wingsName)));
    }

    private static ResourceLocation wings(String name) {
        return ResourceLocation.fromNamespaceAndPath(ElytraChestplate.MODID, "textures/entity/elytra_chestplate/" + name + ".png");
    }

    private static SmithingTemplateItem createTemplate() {
        String key = "item." + ElytraChestplate.MODID + ".smithing_template.elytra_fusion.";
        return new SmithingTemplateItem(
                Component.translatable(key + "applies_to").withStyle(ChatFormatting.BLUE),
                Component.translatable(key + "ingredients").withStyle(ChatFormatting.BLUE),
                Component.translatable(key + "title").withStyle(ChatFormatting.GRAY),
                Component.translatable(key + "base_slot_description"),
                Component.translatable(key + "additions_slot_description"),
                // Faded pictures shown in the empty smithing table slots.
                List.of(ResourceLocation.withDefaultNamespace("item/empty_armor_slot_chestplate")),
                List.of(ResourceLocation.fromNamespaceAndPath(ElytraChestplate.MODID, "item/empty_slot_sky_fusion_core")));
    }
}
