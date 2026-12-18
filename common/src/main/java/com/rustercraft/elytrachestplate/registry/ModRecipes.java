package com.rustercraft.elytrachestplate.registry;

import com.rustercraft.elytrachestplate.platform.Services;
import com.rustercraft.elytrachestplate.recipe.ChestplateFusionRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;

import java.util.function.Supplier;

/**
 * Recipe types the mod adds. "elytrachestplate:chestplate_fusion" is the one smithing recipe for other mods' chestplates.
 */
public final class ModRecipes {
    public static final Supplier<RecipeSerializer<ChestplateFusionRecipe>> CHESTPLATE_FUSION =
            Services.PLATFORM.registerRecipeSerializer("chestplate_fusion", ChestplateFusionRecipe.Serializer::new);

    private ModRecipes() {
    }

    /** Does nothing itself: calling it makes Java run the lines above, which register the recipe types. */
    public static void init() {
    }
}
