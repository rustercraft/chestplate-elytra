package com.rustercraft.elytrachestplate.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.rustercraft.elytrachestplate.item.ElytraChestplateItem;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * "Never wears out": since Minecraft 1.21.2 gliding is vanilla's minecraft:glider component, and vanilla takes 1
 * durability from the gliding item every second (LivingEntity.updateFallFlying). This skips exactly that step for the
 * elytra chestplates; everything else (the gliding itself, the sculk sensor "glide" sound event every half second,
 * other gliding items) stays vanilla. Forge and Fabric (and Quilt) only, listed in elytrachestplate.glide.mixins.json:
 * NeoForge 26.2 calls its own hook there instead (ElytraChestplateItem.onGlideDamage), so this mixin would find nothing.
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @WrapWithCondition(method = "updateFallFlying", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/ItemStack;hurtAndBreak(ILnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/EquipmentSlot;)V"))
    private boolean elytrachestplate$noGlidingWear(ItemStack stack, int amount, LivingEntity entity, EquipmentSlot slot) {
        return !(stack.getItem() instanceof ElytraChestplateItem);
    }
}
