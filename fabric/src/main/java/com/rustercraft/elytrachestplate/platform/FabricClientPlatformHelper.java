package com.rustercraft.elytrachestplate.platform;

import com.rustercraft.elytrachestplate.platform.services.IClientPlatformHelper;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * Fabric's answers to what the common client code asks for (see IClientPlatformHelper).
 * Listed in META-INF/services/com.rustercraft.elytrachestplate.platform.services.IClientPlatformHelper.
 * Fabric asks for extra layers once per renderer (LivingEntityFeatureRendererRegistrationCallback), so the layers are
 * remembered until then (ElytraChestplateFabricClient calls addRegisteredLayers).
 */
public class FabricClientPlatformHelper implements IClientPlatformHelper {
    private record EntityLayer(Predicate<EntityRenderer<?>> which, LayerFactory factory) {
    }

    private static final List<LayerFactory> PLAYER_LAYERS = new ArrayList<>();
    private static final List<EntityLayer> ENTITY_LAYERS = new ArrayList<>();

    @Override
    public void addPlayerRenderLayer(LayerFactory factory) {
        PLAYER_LAYERS.add(factory);
    }

    @Override
    public void addRenderLayer(Predicate<EntityRenderer<?>> which, LayerFactory factory) {
        ENTITY_LAYERS.add(new EntityLayer(which, factory));
    }

    /** Adds the remembered layers that belong on this renderer: the players' to each player skin, the others by test. */
    public static void addRegisteredLayers(EntityType<? extends LivingEntity> type, LivingEntityRenderer<?, ?> renderer,
                                           LivingEntityFeatureRendererRegistrationCallback.RegistrationHelper helper, EntityModelSet models) {
        if (type == EntityType.PLAYER) {
            PLAYER_LAYERS.forEach(factory -> addLayer(helper, factory.create(renderer, models)));
            return;
        }
        for (EntityLayer layer : ENTITY_LAYERS) {
            if (layer.which().test(renderer)) {
                addLayer(helper, layer.factory().create(renderer, models));
            }
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void addLayer(LivingEntityFeatureRendererRegistrationCallback.RegistrationHelper helper, RenderLayer<?, ?> layer) {
        helper.register((RenderLayer) layer);
    }
}
