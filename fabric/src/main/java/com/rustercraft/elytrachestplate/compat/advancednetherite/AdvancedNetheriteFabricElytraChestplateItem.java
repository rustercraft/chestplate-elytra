package com.rustercraft.elytrachestplate.compat.advancednetherite;

import com.autovw.advancednetherite.api.impl.IAdvancedHooks;
import com.autovw.advancednetherite.common.item.AdvancedArmorItem;
import com.rustercraft.elytrachestplate.item.FabricElytraFlight;
import com.rustercraft.elytrachestplate.item.FusedElytraChestplateItem;
import com.rustercraft.elytrachestplate.item.TrimOnWingsOnly;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;

/**
 * The elytra version of an Advanced Netherite chestplate, on Fabric (the same as AdvancedNetheriteElytraChestplateItem
 * on Forge). Advanced Netherite gives its perks (Endermen/Piglins/Phantoms leave you alone) to its own armor, and to any
 * item that uses its official add-on hook IAdvancedHooks. This item uses that hook, and every time it is asked, it asks
 * the ORIGINAL chestplate the same question.
 *
 * Gliding without wearing out comes from FabricElytraFlight; the trim is drawn on the wings only (TrimOnWingsOnly).
 * Only made when Advanced Netherite is installed (see AdvancedNetheriteFabricCompat).
 */
public class AdvancedNetheriteFabricElytraChestplateItem extends FusedElytraChestplateItem implements IAdvancedHooks, FabricElytraFlight, TrimOnWingsOnly {
    public AdvancedNetheriteFabricElytraChestplateItem(ArmorItem original, Properties properties, ResourceLocation wingsTexture,
                                                       ResourceLocation fallbackWingsTexture) {
        super(original, properties, wingsTexture, fallbackWingsTexture);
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
