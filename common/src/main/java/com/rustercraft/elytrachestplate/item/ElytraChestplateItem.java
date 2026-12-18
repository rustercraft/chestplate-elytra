package com.rustercraft.elytrachestplate.item;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;

/**
 * A normal chestplate that can also glide like an elytra.
 * Everything armor-related comes from the vanilla ArmorItem, so it behaves like the vanilla chestplate.
 * The gliding itself is added by each loader (on Forge: ForgeElytraFlight), because every loader does it differently.
 * Make the vanilla-based ones with Services.PLATFORM.createElytraChestplate, so they get that gliding.
 */
public class ElytraChestplateItem extends ArmorItem {
    private final ResourceLocation wingsTexture;
    private final ResourceLocation fallbackWingsTexture;

    public ElytraChestplateItem(ArmorMaterial material, Properties properties, ResourceLocation wingsTexture) {
        this(material, properties, wingsTexture, wingsTexture);
    }

    /** fallbackWingsTexture is used while the wingsTexture file doesn't exist (not drawn yet). */
    public ElytraChestplateItem(ArmorMaterial material, Properties properties, ResourceLocation wingsTexture, ResourceLocation fallbackWingsTexture) {
        super(material, Type.CHESTPLATE, properties);
        this.wingsTexture = wingsTexture;
        this.fallbackWingsTexture = fallbackWingsTexture;
    }

    /** The 64x32 wing picture drawn on the player's back. */
    public ResourceLocation getWingsTexture() {
        return wingsTexture;
    }

    /** The wing picture to use if getWingsTexture() doesn't exist. The same as it for the vanilla ones. */
    public ResourceLocation getFallbackWingsTexture() {
        return fallbackWingsTexture;
    }
}
