package com.rustercraft.elytrachestplate.client;

import com.rustercraft.elytrachestplate.platform.ClientServices;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.entity.ArmorStandRenderer;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;

/**
 * The client (game window) parts that are the same on every loader. Never used on a dedicated server.
 * Each loader calls these at the right moment (on NeoForge: ElytraChestplateMod and ClientModEvents).
 */
public final class ElytraChestplateClient {
    private ElytraChestplateClient() {
    }

    /** Call once while the mod is being loaded, before the game builds its renderers. */
    public static void init() {
        // Players (both the wide "default" and the thin "slim" skin).
        ClientServices.PLATFORM.addPlayerRenderLayer(ElytraChestplateClient::wingsLayer);
        // Everything that can show a vanilla elytra too: armor stands, zombies, skeletons, piglins (and modded humanoid mobs).
        ClientServices.PLATFORM.addRenderLayer(renderer -> renderer instanceof HumanoidMobRenderer<?, ?> || renderer instanceof ArmorStandRenderer,
                ElytraChestplateClient::wingsLayer);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static RenderLayer<?, ?> wingsLayer(LivingEntityRenderer<?, ?> renderer, EntityModelSet models) {
        LivingEntityRenderer raw = renderer;
        return new ElytraChestplateWingsLayer(raw, models);
    }

    /**
     * Leather icon: the dye color tints the whole icon (layer 0); the trim overlay (layer 1) keeps its own colors.
     * Undyed, it has vanilla's leather brown (like vanilla leather armor).
     */
    public static int leatherItemColor(ItemStack stack, int tintIndex) {
        return tintIndex > 0 ? -1 : DyedItemColor.getOrDefault(stack, DyedItemColor.LEATHER_COLOR);
    }

    /** Call when resource packs are reloaded (F3+T), since a pack can add a wing picture. */
    public static void onResourcesReloaded() {
        ElytraChestplateWingsLayer.clearTextureCache();
    }
}
