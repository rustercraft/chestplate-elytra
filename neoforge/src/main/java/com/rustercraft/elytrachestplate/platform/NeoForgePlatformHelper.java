package com.rustercraft.elytrachestplate.platform;

import com.rustercraft.elytrachestplate.ElytraChestplate;
import com.rustercraft.elytrachestplate.item.DyeableElytraChestplateItem;
import com.rustercraft.elytrachestplate.item.ElytraChestplateItem;
import com.rustercraft.elytrachestplate.item.NeoForgeDyeableElytraChestplateItem;
import com.rustercraft.elytrachestplate.item.NeoForgeElytraChestplateItem;
import com.rustercraft.elytrachestplate.platform.services.IPlatformHelper;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

/**
 * NeoForge's answers to what the common code asks for (see IPlatformHelper).
 * Listed in META-INF/services/com.rustercraft.elytrachestplate.platform.services.IPlatformHelper.
 */
public class NeoForgePlatformHelper implements IPlatformHelper {
    /** Filled by the common code; ElytraChestplateMod hands these to NeoForge's mod event bus. */
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, ElytraChestplate.MODID);
    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, ElytraChestplate.MODID);

    @Override
    public Supplier<Item> registerItem(String id, Supplier<? extends Item> item) {
        return ITEMS.register(id, item);
    }

    @Override
    public <T extends RecipeSerializer<?>> Supplier<T> registerRecipeSerializer(String id, Supplier<T> serializer) {
        return RECIPE_SERIALIZERS.register(id, serializer);
    }

    @Override
    public boolean isModLoaded(String modId) {
        return ModList.get().isLoaded(modId);
    }

    @Override
    public ElytraChestplateItem createElytraChestplate(Holder<ArmorMaterial> material, Item.Properties properties, ResourceLocation wingsTexture) {
        return new NeoForgeElytraChestplateItem(material, properties, wingsTexture);
    }

    @Override
    public DyeableElytraChestplateItem createDyeableElytraChestplate(Holder<ArmorMaterial> material, Item.Properties properties, ResourceLocation wingsTexture) {
        return new NeoForgeDyeableElytraChestplateItem(material, properties, wingsTexture);
    }
}
