package com.rustercraft.elytrachestplate.platform.services;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.RecipeSerializer;

import java.util.function.Function;
import java.util.function.Supplier;

/**
 * What the common code needs from the loader (NeoForge, Fabric...). Each loader module has one class that
 * implements this, listed in its META-INF/services file. Get it with Services.PLATFORM.
 * Only for things that work on both the game and a dedicated server.
 */
public interface IPlatformHelper {
    /**
     * Registers an item under elytrachestplate:[id]. The item is made later, when the loader registers items, from
     * Item.Properties that already have its ID set (needed since Minecraft 1.21.2), so only call get() on the result after that.
     */
    Supplier<Item> registerItem(String id, Function<Item.Properties, ? extends Item> item);

    /** Registers a recipe type's serializer under elytrachestplate:[id]. Same timing as registerItem. */
    <T extends RecipeSerializer<?>> Supplier<T> registerRecipeSerializer(String id, Supplier<T> serializer);

    /** Whether the mod with this id is installed. */
    boolean isModLoaded(String modId);
}
