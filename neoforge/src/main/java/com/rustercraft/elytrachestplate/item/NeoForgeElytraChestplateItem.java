package com.rustercraft.elytrachestplate.item;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ArmorMaterial;

/**
 * The NeoForge version of the iron, golden, diamond and netherite elytra chestplates: the common item plus NeoForge gliding.
 */
public class NeoForgeElytraChestplateItem extends ElytraChestplateItem implements NeoForgeElytraFlight {
    public NeoForgeElytraChestplateItem(Holder<ArmorMaterial> material, Properties properties, ResourceLocation wingsTexture) {
        super(material, properties, wingsTexture);
    }
}
