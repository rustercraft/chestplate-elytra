package com.rustercraft.elytrachestplate.compat.advancednetherite;

import com.autovw.advancednetherite.api.impl.IAdvancedHooks;
import com.autovw.advancednetherite.common.item.AdvancedArmorItem;
import com.rustercraft.elytrachestplate.client.TrimOnWingsOnlyExtensions;
import com.rustercraft.elytrachestplate.item.ForgeElytraFlight;
import com.rustercraft.elytrachestplate.item.FusedElytraChestplateItem;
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
 * it asks the ORIGINAL chestplate the same question. So the answer always follows Advanced Netherite's config switches.
 *
 * Gliding without wearing out comes from ForgeElytraFlight, like the vanilla ones.
 *
 * Only made when Advanced Netherite is installed (see AdvancedNetheriteCompat).
 */
public class AdvancedNetheriteElytraChestplateItem extends FusedElytraChestplateItem implements IAdvancedHooks, ForgeElytraFlight, TrimOnWingsOnly {
    public AdvancedNetheriteElytraChestplateItem(ArmorItem original, Properties properties, ResourceLocation wingsTexture, ResourceLocation fallbackWingsTexture) {
        super(original, properties, wingsTexture, fallbackWingsTexture);
    }

    /**
     * Their chestplate pictures already have a lot of detail, so an armor trim only changes the wings,
     * not the chestplate body on the player (see TrimOnWingsOnlyExtensions). Only called in the game window, never on a server.
     */
    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(TrimOnWingsOnlyExtensions.INSTANCE);
    }

    @Override
    public boolean pacifyEndermen(ItemStack stack) {
        if (getOriginal() instanceof IAdvancedHooks hooks) {
            return hooks.pacifyEndermen(stack);
        }
        return getOriginal() instanceof AdvancedArmorItem armor && armor.pacifiesEndermen();
    }

    @Override
    public boolean pacifyPiglins(ItemStack stack) {
        if (getOriginal() instanceof IAdvancedHooks hooks) {
            return hooks.pacifyPiglins(stack);
        }
        return getOriginal() instanceof AdvancedArmorItem armor && armor.pacifiesPiglins();
    }

    @Override
    public boolean pacifyPhantoms(ItemStack stack) {
        if (getOriginal() instanceof IAdvancedHooks hooks) {
            return hooks.pacifyPhantoms(stack);
        }
        return getOriginal() instanceof AdvancedArmorItem armor && armor.pacifiesPhantoms();
    }
}
