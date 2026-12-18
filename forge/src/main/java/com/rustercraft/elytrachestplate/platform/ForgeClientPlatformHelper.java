package com.rustercraft.elytrachestplate.platform;

import com.rustercraft.elytrachestplate.platform.services.IClientPlatformHelper;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.client.event.EntityRenderersEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * Forge's answers to what the common client code asks for (see IClientPlatformHelper).
 * Listed in META-INF/services/com.rustercraft.elytrachestplate.platform.services.IClientPlatformHelper.
 * On Forge, layers can only be added during EntityRenderersEvent.AddLayers, so they are remembered until then
 * (ClientModEvents.onAddLayers calls addRegisteredLayers).
 */
public class ForgeClientPlatformHelper implements IClientPlatformHelper {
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

    /** Adds every remembered layer to the renderers in the event: first the players' (wide and slim), then the other entities'. */
    public static void addRegisteredLayers(EntityRenderersEvent.AddLayers event) {
        EntityModelSet models = event.getEntityModels();

        for (PlayerSkin.Model skin : event.getSkins()) {
            EntityRenderer<?> renderer = event.getPlayerSkin(skin);
            if (renderer instanceof LivingEntityRenderer<?, ?> living) {
                PLAYER_LAYERS.forEach(factory -> addLayer(living, factory, models));
            }
        }

        for (EntityType<?> type : BuiltInRegistries.ENTITY_TYPE) {
            EntityRenderer<?> renderer = rendererOf(event, type);
            if (renderer instanceof LivingEntityRenderer<?, ?> living) {
                for (EntityLayer layer : ENTITY_LAYERS) {
                    if (layer.which().test(renderer)) {
                        addLayer(living, layer.factory(), models);
                    }
                }
            }
        }
    }

    /** Forge's getEntityRenderer only accepts a living entity type in its signature; here every type is asked. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static EntityRenderer<?> rendererOf(EntityRenderersEvent.AddLayers event, EntityType<?> type) {
        return event.getEntityRenderer((EntityType) type);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void addLayer(LivingEntityRenderer<?, ?> renderer, LayerFactory factory, EntityModelSet models) {
        LivingEntityRenderer raw = renderer;
        raw.addLayer(factory.create(renderer, models));
    }
}
