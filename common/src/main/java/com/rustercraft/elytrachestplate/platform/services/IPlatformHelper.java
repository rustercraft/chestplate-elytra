package com.rustercraft.elytrachestplate.platform.services;

import com.rustercraft.elytrachestplate.item.DyeableElytraChestplateItem;
import com.rustercraft.elytrachestplate.item.ElytraChestplateItem;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.RecipeSerializer;

import java.util.function.Supplier;

/**
 * What the common code needs from the loader (NeoForge, Fabric...). Each loader module has one class that
 * implements this, listed in its META-INF/services file. Get it with Services.PLATFORM.
 * Only for things that work on both the game and a dedicated server; drawing things is in IClientPlatformHelper.
 */
public interface IPlatformHelper {
    /**
     * Registers an item under elytrachestplate:[id]. The item is made later, when the loader registers items,
     * so only call get() on the result after that.
     */
    Supplier<Item> registerItem(String id, Supplier<? extends Item> item);

    /** Registers a recipe type's serializer under elytrachestplate:[id]. Same timing as registerItem. */
    <T extends RecipeSerializer<?>> Supplier<T> registerRecipeSerializer(String id, Supplier<T> serializer);

    /** Whether the mod with this id is installed. */
    boolean isModLoaded(String modId);

    /**
     * Makes an elytra chestplate item. It is made by the loader because each loader has its own way to let a
     * chestplate glide like an elytra (on NeoForge: the canElytraFly/elytraFlightTick item methods).
     */
    ElytraChestplateItem createElytraChestplate(Holder<ArmorMaterial> material, Item.Properties properties, ResourceLocation wingsTexture);

    /** The same, for the dyeable (leather) version. */
    DyeableElytraChestplateItem createDyeableElytraChestplate(Holder<ArmorMaterial> material, Item.Properties properties, ResourceLocation wingsTexture);
}
