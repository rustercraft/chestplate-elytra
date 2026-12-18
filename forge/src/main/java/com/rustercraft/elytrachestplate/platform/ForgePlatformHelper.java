package com.rustercraft.elytrachestplate.platform;

import com.rustercraft.elytrachestplate.ElytraChestplate;
import com.rustercraft.elytrachestplate.item.DyeableElytraChestplateItem;
import com.rustercraft.elytrachestplate.item.ElytraChestplateItem;
import com.rustercraft.elytrachestplate.item.ForgeDyeableElytraChestplateItem;
import com.rustercraft.elytrachestplate.item.ForgeElytraChestplateItem;
import com.rustercraft.elytrachestplate.platform.services.IPlatformHelper;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.DeferredRegister;

import java.util.function.Supplier;

/**
 * Forge's answers to what the common code asks for (see IPlatformHelper).
 * Listed in META-INF/services/com.rustercraft.elytrachestplate.platform.services.IPlatformHelper.
 */
public class ForgePlatformHelper implements IPlatformHelper {
    /** Filled by the common code; ElytraChestplateMod hands these to Forge's mod event bus. */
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
        return new ForgeElytraChestplateItem(material, properties, wingsTexture);
    }

    @Override
    public DyeableElytraChestplateItem createDyeableElytraChestplate(Holder<ArmorMaterial> material, Item.Properties properties, ResourceLocation wingsTexture) {
        return new ForgeDyeableElytraChestplateItem(material, properties, wingsTexture);
    }
}
