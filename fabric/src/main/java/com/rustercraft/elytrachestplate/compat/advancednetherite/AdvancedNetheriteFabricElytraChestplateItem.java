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
 * on NeoForge). Advanced Netherite gives its perks (Endermen/Piglins/Phantoms leave you alone) to its own armor, and to
 * any item that uses its official add-on hook IAdvancedHooks. This item uses that hook, and every time it is asked, it
 * asks the ORIGINAL chestplate the same question (with a copy of the stack turned into the original, see asOriginal).
 * So the answer always follows Advanced Netherite: in its 1.21.1 versions, its item tags.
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
