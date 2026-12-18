package com.rustercraft.elytrachestplate.platform;

import com.rustercraft.elytrachestplate.ElytraChestplate;
import com.rustercraft.elytrachestplate.platform.services.IPlatformHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.RecipeSerializer;

import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Fabric's answers to what the common code asks for (see IPlatformHelper).
 * Listed in META-INF/services/com.rustercraft.elytrachestplate.platform.services.IPlatformHelper.
 * Fabric has no "register later" step: things are registered at once, while the mod starts.
 */
public class FabricPlatformHelper implements IPlatformHelper {
    /** Makes the Item.Properties with the item's ID already set (needed since Minecraft 1.21.2), like NeoForge does. */
    @Override
    public Supplier<Item> registerItem(String id, Function<Item.Properties, ? extends Item> item) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(ElytraChestplate.MODID, id));
        Item registered = Registry.register(BuiltInRegistries.ITEM, key, item.apply(new Item.Properties().setId(key)));
        return () -> registered;
    }

    @Override
    public <T extends RecipeSerializer<?>> Supplier<T> registerRecipeSerializer(String id, Supplier<T> serializer) {
        T registered = Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, Identifier.fromNamespaceAndPath(ElytraChestplate.MODID, id), serializer.get());
        return () -> registered;
    }

    @Override
    public boolean isModLoaded(String modId) {
        return FabricLoader.getInstance().isModLoaded(modId);
    }
}
