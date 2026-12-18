package com.rustercraft.elytrachestplate.item;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ArmorMaterial;

/**
 * The leather version. Since Minecraft 1.20.5, dyeing works through the item tag minecraft:dyeable
 * (data/minecraft/tags/item/dyeable.json): being in it is all vanilla needs to allow dyeing it in the crafting table,
 * store the color, wash it in a water cauldron and tint the chest part of the armor on the player.
 * This class only marks the item whose wings and icon take the dye color too.
 */
public class DyeableElytraChestplateItem extends ElytraChestplateItem {
    public DyeableElytraChestplateItem(Holder<ArmorMaterial> material, Properties properties, ResourceLocation wingsTexture) {
        super(material, properties, wingsTexture);
    }
}
