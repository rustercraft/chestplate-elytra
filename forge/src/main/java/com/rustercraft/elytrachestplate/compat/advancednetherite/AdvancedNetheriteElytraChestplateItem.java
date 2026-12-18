package com.rustercraft.elytrachestplate.compat.advancednetherite;

import com.autovw.advancednetherite.api.impl.IAdvancedHooks;
import com.autovw.advancednetherite.common.item.AdvancedArmorItem;
import com.rustercraft.elytrachestplate.client.TrimOnWingsOnlyExtensions;
import com.rustercraft.elytrachestplate.item.FusedElytraChestplateItem;
import com.rustercraft.elytrachestplate.item.ForgeElytraFlight;
import com.rustercraft.elytrachestplate.item.TrimOnWingsOnly;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

import java.util.function.Consumer;

/**
 * The elytra version of an Advanced Netherite chestplate.
 * Advanced Netherite gives its perks (Endermen/Piglins/Phantoms leave you alone) to its own armor, and to any item
 * that uses its official add-on hook IAdvancedHooks. This item uses that hook, and every time it is asked,
 * it asks the ORIGINAL chestplate the same question (with a copy of the stack turned into the original, see asOriginal).
 * So the answer always follows Advanced Netherite: in its 1.21.1 versions, its item tags
 * (advancednetherite:pacify_endermen_armor, pacify_phantoms_armor, pacify_piglins_armor).
 *
 * Gliding without wearing out comes from ForgeElytraFlight, like the vanilla ones.
 * The trim is drawn on the wings only (TrimOnWingsOnly; on Forge the item sets it up itself, in initializeClient).
 *
 * Only made when Advanced Netherite is installed (see AdvancedNetheriteCompat).
 */
public class AdvancedNetheriteElytraChestplateItem extends FusedElytraChestplateItem implements IAdvancedHooks, ForgeElytraFlight, TrimOnWingsOnly {
    public AdvancedNetheriteElytraChestplateItem(ArmorItem original, Properties properties, ResourceLocation wingsTexture, ResourceLocation fallbackWingsTexture) {
        super(original, properties, wingsTexture, fallbackWingsTexture);
    }

    /** Forge asks each item for its client extras once, in the game window only: the trim goes on the wings only. */
    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(TrimOnWingsOnlyExtensions.INSTANCE);
    }

    @Override
    public boolean pacifyEndermen(ItemStack stack) {
        ItemStack original = asOriginal(stack);
        if (getOriginal() instanceof IAdvancedHooks hooks) {
            return hooks.pacifyEndermen(original);
        }
        return getOriginal() instanceof AdvancedArmorItem armor && armor.pacifiesEndermen(original);
    }

    @Override
    public boolean pacifyPiglins(ItemStack stack) {
        ItemStack original = asOriginal(stack);
        if (getOriginal() instanceof IAdvancedHooks hooks) {
            return hooks.pacifyPiglins(original);
        }
        return getOriginal() instanceof AdvancedArmorItem armor && armor.pacifiesPiglins(original);
    }

    @Override
    public boolean pacifyPhantoms(ItemStack stack) {
        ItemStack original = asOriginal(stack);
        if (getOriginal() instanceof IAdvancedHooks hooks) {
            return hooks.pacifyPhantoms(original);
        }
        return getOriginal() instanceof AdvancedArmorItem armor && armor.pacifiesPhantoms(original);
    }
}
