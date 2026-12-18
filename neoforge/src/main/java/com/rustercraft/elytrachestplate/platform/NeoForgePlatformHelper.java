package com.rustercraft.elytrachestplate.platform;

import com.rustercraft.elytrachestplate.ElytraChestplate;
import com.rustercraft.elytrachestplate.platform.services.IPlatformHelper;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Function;
import java.util.function.Supplier;

/**
 * NeoForge's answers to what the common code asks for (see IPlatformHelper).
 * Listed in META-INF/services/com.rustercraft.elytrachestplate.platform.services.IPlatformHelper.
 */
public class NeoForgePlatformHelper implements IPlatformHelper {
    /** Filled by the common code; ElytraChestplateMod hands these to NeoForge's mod event bus. */
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ElytraChestplate.MODID);
    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, ElytraChestplate.MODID);

    /** NeoForge makes the Item.Properties with the item's ID already set. */
    @Override
    public Supplier<Item> registerItem(String id, Function<Item.Properties, ? extends Item> item) {
        return ITEMS.registerItem(id, item);
    }

    @Override
    public <T extends RecipeSerializer<?>> Supplier<T> registerRecipeSerializer(String id, Supplier<T> serializer) {
        return RECIPE_SERIALIZERS.register(id, serializer);
    }

    @Override
    public boolean isModLoaded(String modId) {
        return ModList.get().isLoaded(modId);
    }
}
