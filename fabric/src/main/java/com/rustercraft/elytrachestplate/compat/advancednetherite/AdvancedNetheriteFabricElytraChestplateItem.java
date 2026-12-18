package com.rustercraft.elytrachestplate.compat.advancednetherite;

import com.autovw.advancednetherite.api.impl.IAdvancedHooks;
import com.autovw.advancednetherite.common.item.AdvancedArmorItem;
import com.rustercraft.elytrachestplate.item.FusedElytraChestplateItem;
import com.rustercraft.elytrachestplate.item.TrimOnWingsOnly;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.EquipmentAsset;

/**
 * The elytra version of an Advanced Netherite chestplate, on Fabric (the same as AdvancedNetheriteElytraChestplateItem
 * on NeoForge). Advanced Netherite gives its perks to its own armor, and to any item that uses its official add-on hook
 * IAdvancedHooks. Since Advanced Netherite 2.4.0 that hook only has the Endermen and Phantoms perks: this item uses it,
 * and every time it is asked, it asks the ORIGINAL chestplate the same question (with a copy of the stack turned into
 * the original, see asOriginal), so the answer always follows Advanced Netherite (its item tags
 * advancednetherite:pacify_endermen_armor and pacify_phantoms_armor).
 * The Piglins perk now comes from vanilla's item tag minecraft:piglin_safe_armor
 * (data/minecraft/tags/item/piglin_safe_armor.json lists the elytra versions).
 *
 * The trim is drawn on the wings only (TrimOnWingsOnly).
 * Only made when Advanced Netherite is installed (see AdvancedNetheriteFabricCompat).
 */
public class AdvancedNetheriteFabricElytraChestplateItem extends FusedElytraChestplateItem implements IAdvancedHooks, TrimOnWingsOnly {
    public AdvancedNetheriteFabricElytraChestplateItem(Item original, Properties properties, ResourceKey<EquipmentAsset> asset,
            ResourceKey<EquipmentAsset> originalAsset) {
        super(original, properties, asset, originalAsset);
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
    public boolean pacifyPhantoms(ItemStack stack) {
        ItemStack original = asOriginal(stack);
        if (getOriginal() instanceof IAdvancedHooks hooks) {
            return hooks.pacifyPhantoms(original);
        }
        return getOriginal() instanceof AdvancedArmorItem armor && armor.pacifiesPhantoms(original);
    }
}
