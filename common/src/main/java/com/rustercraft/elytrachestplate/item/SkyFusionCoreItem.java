package com.rustercraft.elytrachestplate.item;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * The crafting ingredient that "contains" the elytra. It always has the enchantment shimmer.
 */
public class SkyFusionCoreItem extends Item {
    public SkyFusionCoreItem() {
        super(new Item.Properties());
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }
}
