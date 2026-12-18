package com.rustercraft.elytrachestplate.devtest;

import com.rustercraft.elytrachestplate.item.TrimOnWingsOnly;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.SpriteCoordinateExpander;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

/**
 * DEVELOPMENT ONLY (the devtest mod). Runs the shared client self-test (ClientSelfTest) at the end of every client tick
 * on Fabric, and gives it the Fabric answers. Listed in the devtest mod's fabric.mod.json as "client".
 */
public final class FabricClientDevTestSetup implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientSelfTest.hooks = new FabricClientHooks();
        ClientTickEvents.END_CLIENT_TICK.register(client -> ClientSelfTest.onClientTick());
    }

    private static final class FabricClientHooks implements ClientDevTestHooks {
        @Override
        public boolean trimOnWingsOnly(Item item) {
            return item instanceof TrimOnWingsOnly;
        }

        /**
         * Fabric has no "model per item" for armor. The worn armor layer (HumanoidArmorLayer) skips the trim of
         * TrimOnWingsOnly items (HumanoidArmorLayerMixin); this model does what the layer then draws, with the same rule.
         */
        @Override
        public Model bodyArmorModel(Item item, HumanoidModel<LivingEntity> original) {
            boolean skipTrim = item instanceof TrimOnWingsOnly;
            return new Model(RenderType::armorCutoutNoCull) {
                @Override
                public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int light, int overlay, float r, float g, float b, float a) {
                    if (skipTrim && buffer instanceof SpriteCoordinateExpander) {
                        return;
                    }
                    original.renderToBuffer(poseStack, buffer, light, overlay, r, g, b, a);
                }
            };
        }

        @Override
        public void advancedNetheriteClientChecks() {
            FabricAdvancedNetheriteClientChecks.run();
        }
    }
}
