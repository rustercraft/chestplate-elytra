package com.rustercraft.elytrachestplate.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.rustercraft.elytrachestplate.item.TrimOnWingsOnly;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.DyeableArmorItem;
import net.minecraft.world.item.DyeableLeatherItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.armortrim.ArmorTrim;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;

/**
 * Fabric changes to how vanilla draws the chestplate body on the player. Listed in elytrachestplate.fabric.mixins.json.
 * <ul>
 * <li>For chestplates marked TrimOnWingsOnly (the Advanced Netherite elytra chestplates), the armor trim is not drawn
 * on the body, only on the wings (ElytraChestplateWingsLayer). The trim is still saved on the item. (Forge does the
 * same with TrimOnWingsOnlyExtensions.)</li>
 * <li>The leather elytra chestplate's body gets its dye color. Vanilla 1.20.1 only colors armor that is a
 * DyeableArmorItem (the vanilla class), and ours can't be one, since it is an ElytraChestplateItem; it is a
 * DyeableLeatherItem. Forge already colors every DyeableLeatherItem, so this is Fabric only.</li>
 * </ul>
 */
@Mixin(HumanoidArmorLayer.class)
public abstract class HumanoidArmorLayerMixin {
    @WrapOperation(method = "renderArmorPiece",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/armortrim/ArmorTrim;getTrim(Lnet/minecraft/core/RegistryAccess;Lnet/minecraft/world/item/ItemStack;)Ljava/util/Optional;"))
    private Optional<ArmorTrim> elytrachestplate$trimOnWingsOnly(RegistryAccess registries, ItemStack stack, Operation<Optional<ArmorTrim>> original) {
        if (stack.getItem() instanceof TrimOnWingsOnly) {
            return Optional.empty();
        }
        return original.call(registries, stack);
    }

    /**
     * Vanilla draws armor that isn't a DyeableArmorItem once, uncolored (white, no suffix). For any other
     * DyeableLeatherItem (our leather elytra chestplate), draw it the way vanilla draws leather armor instead: the body
     * with the dye color (vanilla's leather brown when not dyed), then the "overlay" texture uncolored on top. The trim
     * and the enchantment glint are drawn afterwards by vanilla, as usual.
     */
    @WrapOperation(method = "renderArmorPiece",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/layers/HumanoidArmorLayer;renderModel(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/world/item/ArmorItem;Lnet/minecraft/client/model/HumanoidModel;ZFFFLjava/lang/String;)V"))
    private void elytrachestplate$dyeColor(HumanoidArmorLayer<?, ?, ?> layer, PoseStack poseStack, MultiBufferSource buffer, int light,
                                           ArmorItem item, HumanoidModel<?> model, boolean innerModel, float red, float green, float blue,
                                           String suffix, Operation<Void> original, @Local ItemStack stack) {
        // Only the plain (uncolored, no suffix) draw of a dyeable item that vanilla doesn't color itself.
        if (suffix != null || item instanceof DyeableArmorItem || !(item instanceof DyeableLeatherItem dyeable)
                || red != 1.0F || green != 1.0F || blue != 1.0F) {
            original.call(layer, poseStack, buffer, light, item, model, innerModel, red, green, blue, suffix);
            return;
        }
        int color = dyeable.getColor(stack);
        original.call(layer, poseStack, buffer, light, item, model, innerModel,
                (color >> 16 & 255) / 255.0F, (color >> 8 & 255) / 255.0F, (color & 255) / 255.0F, null);
        original.call(layer, poseStack, buffer, light, item, model, innerModel, 1.0F, 1.0F, 1.0F, "overlay");
    }
}
