package com.rustercraft.elytrachestplate.item;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ArmorMaterial;

/**
 * The Forge version of the iron, golden, diamond and netherite elytra chestplates: the common item plus Forge gliding.
 */
public class ForgeElytraChestplateItem extends ElytraChestplateItem implements ForgeElytraFlight {
    public ForgeElytraChestplateItem(Holder<ArmorMaterial> material, Properties properties, ResourceLocation wingsTexture) {
        super(material, properties, wingsTexture);
    }
}
