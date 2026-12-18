package com.rustercraft.elytrachestplate.platform.services;

import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;

import java.util.function.Predicate;

/**
 * What the common CLIENT code needs from the loader. Kept apart from IPlatformHelper because it mentions classes that
 * only exist in the game window, never on a dedicated server. Get it with ClientServices.PLATFORM (client only).
 */
public interface IClientPlatformHelper {
    /** Makes one render layer for one renderer. */
    @FunctionalInterface
    interface LayerFactory {
        RenderLayer<?, ?> create(LivingEntityRenderer<?, ?> renderer, EntityModelSet models);
    }

    /**
     * Adds a render layer to the player renderers (one per skin type: wide and slim).
     * Call before the game builds its renderers (while the mod is being loaded).
     */
    void addPlayerRenderLayer(LayerFactory factory);

    /**
     * Adds a render layer to the renderer of every entity type for which which() is true (players not included:
     * see addPlayerRenderLayer). Same timing.
     */
    void addRenderLayer(Predicate<EntityRenderer<?>> which, LayerFactory factory);
}
