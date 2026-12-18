package com.rustercraft.elytrachestplate.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.rustercraft.elytrachestplate.client.WingTrims;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.EquipmentLayerRenderer;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.EquipmentAsset;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * The armor trim on the elytra chestplates (vanilla draws the item's trim on every layer of its equipment asset,
 * after the layer's own pictures). The choice is made by WingTrims.trimSprite (so the self-test can check the same
 * code). Only changes anything for the elytra chestplates:
 * - on the wings: the picture is chosen by WingTrims (own version per wing material, fallback for other mods' patterns,
 *   nothing for other mods' materials) instead of vanilla's single lookup;
 * - on the body: nothing for the Advanced Netherite ones (TrimOnWingsOnly), whose chestplate pictures already have a
 *   lot of detail. The trim is still on the item (tooltip, smithing table).
 * Listed in elytrachestplate.mixins.json (client only).
 */
@Mixin(EquipmentLayerRenderer.class)
public abstract class EquipmentLayerRendererMixin {
    // The third model drawn in renderLayers is the trim (the first two are each layer's picture and its glint).
    @WrapOperation(
            method = "renderLayers(Lnet/minecraft/client/resources/model/EquipmentClientInfo$LayerType;Lnet/minecraft/resources/ResourceKey;"
                    + "Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lnet/minecraft/world/item/ItemStack;Lcom/mojang/blaze3d/vertex/PoseStack;"
                    + "Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/resources/Identifier;II)V",
            at = @At(value = "INVOKE", ordinal = 2,
                    target = "Lnet/minecraft/client/renderer/OrderedSubmitNodeCollector;submitModel(Lnet/minecraft/client/model/Model;Ljava/lang/Object;"
                            + "Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/rendertype/RenderType;IIILnet/minecraft/client/renderer/texture/TextureAtlasSprite;"
                            + "ILnet/minecraft/client/renderer/feature/ModelFeatureRenderer$CrumblingOverlay;)V"))
    private void elytrachestplate$trim(OrderedSubmitNodeCollector collector, Model<?> model, Object state, PoseStack poseStack, RenderType renderType,
                                       int light, int overlay, int color, TextureAtlasSprite sprite, int outlineColor,
                                       ModelFeatureRenderer.CrumblingOverlay crumbling, Operation<Void> original,
                                       @Local(argsOnly = true) EquipmentClientInfo.LayerType layerType,
                                       @Local(argsOnly = true) ResourceKey<EquipmentAsset> asset,
                                       @Local(argsOnly = true) ItemStack stack) {
        sprite = WingTrims.trimSprite(layerType, stack, asset, sprite);
        if (sprite == null) {
            return;
        }
        original.call(collector, model, state, poseStack, renderType, light, overlay, color, sprite, outlineColor, crumbling);
    }
}
