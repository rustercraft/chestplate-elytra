package com.rustercraft.elytrachestplate.item;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ArmorMaterial;

/**
 * The Forge version of the leather elytra chestplate: the common dyeable item plus Forge gliding.
 */
public class ForgeDyeableElytraChestplateItem extends DyeableElytraChestplateItem implements ForgeElytraFlight {
    public ForgeDyeableElytraChestplateItem(Holder<ArmorMaterial> material, Properties properties, ResourceLocation wingsTexture) {
        super(material, properties, wingsTexture);
    }
}
