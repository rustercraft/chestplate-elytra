package com.rustercraft.elytrachestplate.recipe;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.rustercraft.elytrachestplate.compat.FusedChestplates;
import com.rustercraft.elytrachestplate.registry.ModRecipes;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SmithingRecipe;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.level.Level;

/**
 * One smithing table recipe for the elytra chestplates made for other mods' chestplates (see FusedChestplates):
 * template + any of those original chestplates + addition = its elytra version.
 * Like the vanilla smithing recipes, everything on the chestplate (enchantments, damage, trim, name) is kept: it uses
 * the same copy as vanilla's own smithing recipe (transmuteCopy).
 * The template and addition come from the recipe file (data/elytrachestplate/recipe/modded_chestplate_fusion.json).
 * The vanilla chestplates still use their own recipe files, unchanged.
 * With no other mod installed the list is empty, so this recipe never matches anything.
 */
public class ChestplateFusionRecipe implements SmithingRecipe {
    private final Ingredient template;
    private final Ingredient addition;

    public ChestplateFusionRecipe(Ingredient template, Ingredient addition) {
        this.template = template;
        this.addition = addition;
    }

    @Override
    public boolean matches(SmithingRecipeInput input, Level level) {
        return template.test(input.template()) && isBaseIngredient(input.base()) && addition.test(input.addition());
    }

    @Override
    public ItemStack assemble(SmithingRecipeInput input, HolderLookup.Provider registries) {
        ItemStack base = input.base();
        Item fused = FusedChestplates.fusedFor(base.getItem());
        if (fused == null) {
            return ItemStack.EMPTY;
        }
        return base.transmuteCopy(fused, 1);
    }

    /** Depends on the chestplate put in, so there is no single result to show. */
    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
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
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.CHESTPLATE_FUSION.get();
    }

    /** Reads the recipe file (codec), and sends the recipe to players' games (stream codec: they need it to show the result). */
    public static class Serializer implements RecipeSerializer<ChestplateFusionRecipe> {
        private static final MapCodec<ChestplateFusionRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Ingredient.CODEC.fieldOf("template").forGetter(recipe -> recipe.template),
                Ingredient.CODEC.fieldOf("addition").forGetter(recipe -> recipe.addition)
        ).apply(instance, ChestplateFusionRecipe::new));

        private static final StreamCodec<RegistryFriendlyByteBuf, ChestplateFusionRecipe> STREAM_CODEC = StreamCodec.composite(
                Ingredient.CONTENTS_STREAM_CODEC, recipe -> recipe.template,
                Ingredient.CONTENTS_STREAM_CODEC, recipe -> recipe.addition,
                ChestplateFusionRecipe::new);

        @Override
        public MapCodec<ChestplateFusionRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, ChestplateFusionRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
