package com.rustercraft.elytrachestplate.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.rustercraft.elytrachestplate.item.TrimOnWingsOnly;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Fabric: for chestplates marked TrimOnWingsOnly (the Advanced Netherite elytra chestplates), the armor trim is not drawn
 * on the chestplate body on the player, only on the wings (ElytraChestplateWingsLayer). The trim is still saved on the
 * item. (NeoForge does the same with TrimOnWingsOnlyExtensions.) Listed in elytrachestplate.fabric.mixins.json.
 * Since Minecraft 1.20.5 the armor layer reads the trim with stack.get(DataComponents.TRIM); for these items it is told
 * "no trim" there.
 */
@Mixin(HumanoidArmorLayer.class)
public abstract class HumanoidArmorLayerMixin {
    @WrapOperation(method = "renderArmorPiece",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;get(Lnet/minecraft/core/component/DataComponentType;)Ljava/lang/Object;"))
    private Object elytrachestplate$trimOnWingsOnly(ItemStack stack, DataComponentType<?> type, Operation<Object> original) {
        if (type == DataComponents.TRIM && stack.getItem() instanceof TrimOnWingsOnly) {
            return null;
        }
        return original.call(stack, type);
    }
}
