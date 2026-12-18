package com.rustercraft.elytrachestplate.mixin.client;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.rustercraft.elytrachestplate.client.WingTrimTextures;
import com.rustercraft.elytrachestplate.client.WingTrims;
import com.rustercraft.elytrachestplate.item.ElytraChestplateItem;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.EquipmentLayerRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.UvMapping;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.EquipmentAsset;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.function.Function;

/**
 * The armor trim on the elytra chestplates (vanilla draws the item's trim on every layer of its equipment asset,
 * after the layer's own pictures). The choice is made by WingTrims.choose (so the self-test can check the same code).
 * Only changes anything for the elytra chestplates:
 * - on the wings: the picture is chosen by WingTrims (own version per wing material, fallback for other mods' patterns,
 *   nothing when the material's palette can't be found) instead of vanilla's single lookup;
 * - on the body: nothing for the Advanced Netherite ones (TrimOnWingsOnly), whose chestplate pictures already have a
 *   lot of detail. The trim is still on the item (tooltip, smithing table).
 * Since Minecraft 26.3 vanilla first looks the trim's texture up (its second Function.apply in renderLayers, the trim
 * texture lookup), then draws the model with it (its second submitModel): the first is replaced for our choice, the
 * second is skipped when our choice is "nothing".
 * Listed in elytrachestplate.mixins.json (client only).
 */
@Mixin(EquipmentLayerRenderer.class)
public abstract class EquipmentLayerRendererMixin {
    // Since 26.4 renderLayers returns an int (it was void until 26.3).
    private static final String RENDER_LAYERS = "renderLayers(Lnet/minecraft/client/resources/model/EquipmentClientInfo$LayerType;Lnet/minecraft/resources/ResourceKey;"
            + "Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lnet/minecraft/world/item/ItemStack;Lcom/mojang/blaze3d/vertex/PoseStack;"
            + "Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/resources/Identifier;II)I";

    // The trim's texture (the first apply is each layer's own picture).
    @WrapOperation(method = RENDER_LAYERS,
            at = @At(value = "INVOKE", ordinal = 1, target = "Ljava/util/function/Function;apply(Ljava/lang/Object;)Ljava/lang/Object;"))
    private Object elytrachestplate$trimTexture(Function<Object, Object> lookup, Object key, Operation<Object> original,
                                                @Local(argsOnly = true) EquipmentClientInfo.LayerType layerType,
                                                @Local(argsOnly = true) ResourceKey<EquipmentAsset> asset,
                                                @Local(argsOnly = true) ItemStack stack,
                                                @Local EquipmentClientInfo info) {
        if (stack.getItem() instanceof ElytraChestplateItem) {
            WingTrims.Choice choice = WingTrims.choose(layerType, stack, asset, info);
            if (choice != null) {
                return WingTrimTextures.handle(choice);
            }
        }
        return original.call(lookup, key);
    }

    // Drawing the trim (the first submitModel is each layer's own picture, the third the glint over the trim).
    @WrapWithCondition(method = RENDER_LAYERS,
            at = @At(value = "INVOKE", ordinal = 1,
                    target = "Lnet/minecraft/client/renderer/OrderedSubmitNodeCollector;submitModel(Lnet/minecraft/client/model/Model;Ljava/lang/Object;"
                            + "Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/rendertype/RenderType;IIILnet/minecraft/client/renderer/texture/UvMapping;I)V"))
    private boolean elytrachestplate$drawTrim(OrderedSubmitNodeCollector collector, Model<?> model, Object state, PoseStack poseStack, RenderType renderType,
                                              int light, int overlay, int color, UvMapping uv, int outlineColor,
                                              @Local(argsOnly = true) EquipmentClientInfo.LayerType layerType,
                                              @Local(argsOnly = true) ResourceKey<EquipmentAsset> asset,
                                              @Local(argsOnly = true) ItemStack stack,
                                              @Local EquipmentClientInfo info) {
        return !(stack.getItem() instanceof ElytraChestplateItem) || WingTrims.choose(layerType, stack, asset, info) != null;
    }
}
