package com.rustercraft.elytrachestplate.item;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ArmorMaterial;

/**
 * The Fabric version of the iron, golden, diamond and netherite elytra chestplates: the common item plus Fabric gliding.
 */
public class FabricElytraChestplateItem extends ElytraChestplateItem implements FabricElytraFlight {
    public FabricElytraChestplateItem(Holder<ArmorMaterial> material, Properties properties, ResourceLocation wingsTexture) {
        super(material, properties, wingsTexture);
    }
}
