package com.rustercraft.elytrachestplate.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.rustercraft.elytrachestplate.item.ElytraChestplateItem;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.CapeLayer;
import net.minecraft.world.entity.EquipmentSlot;

/**
 * The vanilla cape layer, except it also hides the cape while an elytra chestplate is worn
 * (vanilla only hides it for the real elytra), so the cape never covers the wings.
 */
public class ElytraChestplateCapeLayer extends CapeLayer {
    public ElytraChestplateCapeLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, AbstractClientPlayer player, float limbSwing, float limbSwingAmount,
                       float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        if (player.getItemBySlot(EquipmentSlot.CHEST).getItem() instanceof ElytraChestplateItem) {
            return;
        }
        super.render(poseStack, buffer, packedLight, player, limbSwing, limbSwingAmount, partialTick, ageInTicks, netHeadYaw, headPitch);
    }
}
