package com.rustercraft.elytrachestplate.item;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.DyeableLeatherItem;

/**
 * The leather version. Implementing DyeableLeatherItem is all vanilla needs to allow dyeing it in the
 * crafting table, store the color, and tint the chest part of the armor on the player.
 */
public class DyeableElytraChestplateItem extends ElytraChestplateItem implements DyeableLeatherItem {
    public DyeableElytraChestplateItem(ArmorMaterial material, Properties properties, ResourceLocation wingsTexture) {
        super(material, properties, wingsTexture);
    }
}
