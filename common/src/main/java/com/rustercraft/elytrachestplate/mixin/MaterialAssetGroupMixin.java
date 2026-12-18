package com.rustercraft.elytrachestplate.mixin;

import com.rustercraft.elytrachestplate.item.EquipmentAssetAliases;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.trim.MaterialAssetGroup;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * The trim color for one of our equipment assets is the one of the chestplate look it stands for (see
 * EquipmentAssetAliases): an iron trim on the iron elytra chestplate is "iron_darker", like on the vanilla iron
 * chestplate. Only changes the answer for our own assets. Listed in elytrachestplate.mixins.json.
 */
@Mixin(MaterialAssetGroup.class)
public abstract class MaterialAssetGroupMixin {
    @ModifyVariable(method = "assetId", at = @At("HEAD"), argsOnly = true)
    private ResourceKey<EquipmentAsset> elytrachestplate$useOriginalLook(ResourceKey<EquipmentAsset> asset) {
        return EquipmentAssetAliases.original(asset);
    }
}
