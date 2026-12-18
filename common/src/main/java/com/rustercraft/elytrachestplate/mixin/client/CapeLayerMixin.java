package com.rustercraft.elytrachestplate.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.rustercraft.elytrachestplate.item.ElytraChestplateItem;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.CapeLayer;
import net.minecraft.world.entity.EquipmentSlot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Vanilla only hides the cape for the real elytra. This also hides it while an elytra chestplate is worn,
 * so the cape never covers the wings. (Listed in elytrachestplate.mixins.json. Used on Fabric; Forge still swaps the
 * cape layer in ClientModEvents for now.)
 */
@Mixin(CapeLayer.class)
public abstract class CapeLayerMixin {
    @Inject(method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/client/player/AbstractClientPlayer;FFFFFF)V",
            at = @At("HEAD"), cancellable = true)
    private void elytrachestplate$hideCapeUnderWings(PoseStack poseStack, MultiBufferSource buffer, int packedLight, AbstractClientPlayer player,
                                                     float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks,
                                                     float netHeadYaw, float headPitch, CallbackInfo ci) {
        if (player.getItemBySlot(EquipmentSlot.CHEST).getItem() instanceof ElytraChestplateItem) {
            ci.cancel();
        }
    }
}
