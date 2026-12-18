package com.rustercraft.elytrachestplate.platform;

import com.rustercraft.elytrachestplate.ElytraChestplate;
import com.rustercraft.elytrachestplate.item.DyeableElytraChestplateItem;
import com.rustercraft.elytrachestplate.item.ElytraChestplateItem;
import com.rustercraft.elytrachestplate.item.FabricDyeableElytraChestplateItem;
import com.rustercraft.elytrachestplate.item.FabricElytraChestplateItem;
import com.rustercraft.elytrachestplate.platform.services.IPlatformHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.RecipeSerializer;

import java.util.function.Supplier;

/**
 * Fabric's answers to what the common code asks for (see IPlatformHelper).
 * Listed in META-INF/services/com.rustercraft.elytrachestplate.platform.services.IPlatformHelper.
 * Fabric has no "register later" step: things are registered at once, while the mod starts.
 */
public class FabricPlatformHelper implements IPlatformHelper {
    @Override
    public Supplier<Item> registerItem(String id, Supplier<? extends Item> item) {
        Item registered = Registry.register(BuiltInRegistries.ITEM, new ResourceLocation(ElytraChestplate.MODID, id), item.get());
        return () -> registered;
    }

    @Override
    public <T extends RecipeSerializer<?>> Supplier<T> registerRecipeSerializer(String id, Supplier<T> serializer) {
        T registered = Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, new ResourceLocation(ElytraChestplate.MODID, id), serializer.get());
        return () -> registered;
    }

    @Override
    public boolean isModLoaded(String modId) {
        return FabricLoader.getInstance().isModLoaded(modId);
    }

    @Override
    public ElytraChestplateItem createElytraChestplate(ArmorMaterial material, Item.Properties properties, ResourceLocation wingsTexture) {
        return new FabricElytraChestplateItem(material, properties, wingsTexture);
    }

    @Override
    public DyeableElytraChestplateItem createDyeableElytraChestplate(ArmorMaterial material, Item.Properties properties, ResourceLocation wingsTexture) {
        return new FabricDyeableElytraChestplateItem(material, properties, wingsTexture);
    }
}
