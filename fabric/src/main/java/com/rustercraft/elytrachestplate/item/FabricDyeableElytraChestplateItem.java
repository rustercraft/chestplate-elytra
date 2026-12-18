package com.rustercraft.elytrachestplate.item;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ArmorMaterial;

/**
 * The Fabric version of the leather elytra chestplate: the common dyeable item plus Fabric gliding.
 */
public class FabricDyeableElytraChestplateItem extends DyeableElytraChestplateItem implements FabricElytraFlight {
    public FabricDyeableElytraChestplateItem(Holder<ArmorMaterial> material, Properties properties, ResourceLocation wingsTexture) {
        super(material, properties, wingsTexture);
    }
}
