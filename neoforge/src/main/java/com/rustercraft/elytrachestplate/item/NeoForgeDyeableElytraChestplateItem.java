package com.rustercraft.elytrachestplate.item;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ArmorMaterial;

/**
 * The NeoForge version of the leather elytra chestplate: the common dyeable item plus NeoForge gliding.
 */
public class NeoForgeDyeableElytraChestplateItem extends DyeableElytraChestplateItem implements NeoForgeElytraFlight {
    public NeoForgeDyeableElytraChestplateItem(Holder<ArmorMaterial> material, Properties properties, ResourceLocation wingsTexture) {
        super(material, properties, wingsTexture);
    }
}
