package com.rustercraft.elytrachestplate.recipe;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.rustercraft.elytrachestplate.ElytraChestplate;
import com.rustercraft.elytrachestplate.compat.FusedChestplates;
import com.rustercraft.elytrachestplate.registry.ModRecipes;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SmithingRecipe;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.item.crafting.display.SmithingRecipeDisplay;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.Optional;

/**
 * One smithing table recipe for the elytra chestplates made for other mods' chestplates (see FusedChestplates):
 * template + any of those original chestplates + addition = its elytra version.
 * Like the vanilla smithing recipes, everything on the chestplate (enchantments, damage, trim, name) is kept: it uses
 * the same copy as vanilla's own smithing recipe (transmuteCopy).
 * The template and addition come from the recipe file (data/elytrachestplate/recipe/modded_chestplate_fusion.json).
 * The vanilla chestplates still use their own recipe files.
 * With no other mod installed the list is empty: the game then ignores this recipe (it logs one line saying it
 * "can't be placed due to empty ingredients"), and it would never match anything anyway.
 */
public class ChestplateFusionRecipe implements SmithingRecipe {
    /** Never filled: only stands for "no chestplate" when no other mod's chestplate exists (a recipe ingredient can't be an empty list). */
    private static final TagKey<Item> NONE = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(ElytraChestplate.MODID, "no_fusable_chestplates"));

    private final Ingredient template;
    private final Ingredient addition;
    private Ingredient base;
    private PlacementInfo placementInfo;

    public ChestplateFusionRecipe(Ingredient template, Ingredient addition) {
        this.template = template;
        this.addition = addition;
    }

    @Override
    public boolean matches(SmithingRecipeInput input, Level level) {
        return template.test(input.template()) && isBase(input.base()) && addition.test(input.addition());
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

    private static boolean isBase(ItemStack stack) {
        return !stack.isEmpty() && FusedChestplates.fusedFor(stack.getItem()) != null;
    }

    @Override
    public Optional<Ingredient> templateIngredient() {
        return Optional.of(template);
    }

    /**
     * Every original chestplate (made the first time it is asked: the list is complete once items are registered).
     * The smithing table uses it to decide which items may be put in its middle slot.
     */
    @Override
    public Ingredient baseIngredient() {
        if (base == null) {
            List<Item> originals = FusedChestplates.all().stream().map(FusedChestplates.Entry::original).toList();
            base = originals.isEmpty() ? Ingredient.of(HolderSet.emptyNamed(BuiltInRegistries.ITEM, NONE)) : Ingredient.of(originals.stream());
        }
        return base;
    }

    @Override
    public Optional<Ingredient> additionIngredient() {
        return Optional.of(addition);
    }

    /** "Can't be placed" (so the game ignores this recipe) when there is no other mod's chestplate. */
    @Override
    public PlacementInfo placementInfo() {
        if (placementInfo == null) {
            placementInfo = FusedChestplates.all().isEmpty() ? PlacementInfo.NOT_PLACEABLE
                    : PlacementInfo.createFromOptionals(List.of(templateIngredient(), Optional.of(baseIngredient()), additionIngredient()));
        }
        return placementInfo;
    }

    /** For the recipe book and recipe viewers: any of the original chestplates -> its elytra version. */
    @Override
    public List<RecipeDisplay> display() {
        if (FusedChestplates.all().isEmpty()) {
            return List.of();
        }
        return List.of(new SmithingRecipeDisplay(template.display(), baseIngredient().display(), addition.display(),
                new SlotDisplay.Composite(FusedChestplates.all().stream()
                        .<SlotDisplay>map(entry -> new SlotDisplay.ItemSlotDisplay(entry.fused())).toList()),
                new SlotDisplay.ItemSlotDisplay(Items.SMITHING_TABLE)));
    }

    @Override
    public RecipeSerializer<ChestplateFusionRecipe> getSerializer() {
        return ModRecipes.CHESTPLATE_FUSION.get();
    }

    /** Reads the recipe file (codec), and sends the recipe over the network (stream codec). */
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
