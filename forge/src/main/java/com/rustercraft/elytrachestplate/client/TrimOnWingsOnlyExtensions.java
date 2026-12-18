package com.rustercraft.elytrachestplate.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.SpriteCoordinateExpander;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

/**
 * For chestplates whose armor picture already has a lot of detail (the Advanced Netherite elytra chestplates):
 * the armor trim is NOT drawn on the chestplate body on the player, only on the wings (ElytraChestplateWingsLayer).
 * The trim is still saved on the item, so it shows in the tooltip and can be changed at the smithing table.
 *
 * How: the game draws worn armor with one model, three times: the armor picture, then the trim, then the enchantment
 * glint. Forge lets an item give its own model (getGenericArmorModel). This one draws exactly like the normal model,
 * except it skips the trim pass, which is the only one drawn from the armor trim picture sheet (a "sprite" buffer).
 */
public final class TrimOnWingsOnlyExtensions implements IClientItemExtensions {
    public static final TrimOnWingsOnlyExtensions INSTANCE = new TrimOnWingsOnlyExtensions();

    private TrimOnWingsOnlyExtensions() {
    }

    @Override
    public Model getGenericArmorModel(LivingEntity entity, ItemStack stack, EquipmentSlot slot, HumanoidModel<?> original) {
        return new NoTrimModel(original);
    }

    /** The normal armor model, minus the trim pass. */
    private static final class NoTrimModel extends Model {
        private final Model original;

        private NoTrimModel(Model original) {
            super(RenderType::armorCutoutNoCull);
            this.original = original;
        }

        @Override
        public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, float red, float green, float blue,
                                   float alpha) {
            if (buffer instanceof SpriteCoordinateExpander) {
                return; // the armor trim pass: the trim goes on the wings instead
            }
            original.renderToBuffer(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        }
    }
}
