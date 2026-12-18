package com.rustercraft.elytrachestplate.recipe;

import com.google.gson.JsonObject;
import com.rustercraft.elytrachestplate.compat.FusedChestplates;
import com.rustercraft.elytrachestplate.registry.ModRecipes;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SmithingRecipe;
import net.minecraft.world.level.Level;

/**
 * One smithing table recipe for the elytra chestplates made for other mods' chestplates (see FusedChestplates):
 * template + any of those original chestplates + addition = its elytra version.
 * Like the vanilla smithing recipes, everything on the chestplate (enchantments, damage, trim, name) is kept.
 * The template and addition come from the recipe file (data/elytrachestplate/recipes/modded_chestplate_fusion.json).
 * The vanilla chestplates still use their own recipe files, unchanged.
 * With no other mod installed the list is empty, so this recipe never matches anything.
 */
public class ChestplateFusionRecipe implements SmithingRecipe {
    private final ResourceLocation id;
    private final Ingredient template;
    private final Ingredient addition;

    public ChestplateFusionRecipe(ResourceLocation id, Ingredient template, Ingredient addition) {
        this.id = id;
        this.template = template;
        this.addition = addition;
    }

    @Override
    public boolean matches(Container container, Level level) {
        return template.test(container.getItem(0)) && isBaseIngredient(container.getItem(1)) && addition.test(container.getItem(2));
    }

    @Override
    public ItemStack assemble(Container container, RegistryAccess registryAccess) {
        ItemStack base = container.getItem(1);
        Item fused = FusedChestplates.fusedFor(base.getItem());
        if (fused == null) {
            return ItemStack.EMPTY;
        }
        ItemStack result = new ItemStack(fused);
        CompoundTag tag = base.getTag();
        if (tag != null) {
            result.setTag(tag.copy());
        }
        return result;
    }

    /** Depends on the chestplate put in, so there is no single result to show. */
    @Override
    public ItemStack getResultItem(RegistryAccess registryAccess) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean isTemplateIngredient(ItemStack stack) {
        return template.test(stack);
    }

    @Override
    public boolean isBaseIngredient(ItemStack stack) {
        return !stack.isEmpty() && FusedChestplates.fusedFor(stack.getItem()) != null;
    }

    @Override
    public boolean isAdditionIngredient(ItemStack stack) {
        return addition.test(stack);
    }

    @Override
    public boolean isIncomplete() {
        return FusedChestplates.all().isEmpty() || template.isEmpty() || addition.isEmpty();
    }

    @Override
    public ResourceLocation getId() {
        return id;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.CHESTPLATE_FUSION.get();
    }

    /** Reads the recipe file, and sends the recipe to players' games (they need it to show the result). */
    public static class Serializer implements RecipeSerializer<ChestplateFusionRecipe> {
        @Override
        public ChestplateFusionRecipe fromJson(ResourceLocation id, JsonObject json) {
            Ingredient template = Ingredient.fromJson(GsonHelper.getNonNull(json, "template"));
            Ingredient addition = Ingredient.fromJson(GsonHelper.getNonNull(json, "addition"));
            return new ChestplateFusionRecipe(id, template, addition);
        }

        @Override
        public ChestplateFusionRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buffer) {
            Ingredient template = Ingredient.fromNetwork(buffer);
            Ingredient addition = Ingredient.fromNetwork(buffer);
            return new ChestplateFusionRecipe(id, template, addition);
        }

        @Override
        public void toNetwork(FriendlyByteBuf buffer, ChestplateFusionRecipe recipe) {
            recipe.template.toNetwork(buffer);
            recipe.addition.toNetwork(buffer);
        }
    }
}
