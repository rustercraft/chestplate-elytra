package com.rustercraft.elytrachestplate.client;

import com.rustercraft.elytrachestplate.ElytraChestplateMod;
import com.rustercraft.elytrachestplate.compat.FusedChestplates;
import com.rustercraft.elytrachestplate.platform.ForgeClientPlatformHelper;
import com.rustercraft.elytrachestplate.registry.ModItems;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.CapeLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;
import java.util.Map;

/**
 * Forge client-only setup (never runs on a dedicated server): wings on the back, cape hiding, the leather icon color,
 * and the icon fallback. The shared parts are in ElytraChestplateClient (common).
 */
@Mod.EventBusSubscriber(modid = ElytraChestplateMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientModEvents {
    /** Internal name of LivingEntityRenderer.layers, so this also works in the normal (non-dev) game. */
    private static final String LAYERS_FIELD = "f_115291_";

    private ClientModEvents() {
    }

    /** Leather icon: the dye color tints the whole icon (layer 0); the trim overlay (layer 1) keeps its own colors. */
    @SubscribeEvent
    public static void onRegisterItemColors(RegisterColorHandlersEvent.Item event) {
        event.register(ElytraChestplateClient::leatherItemColor, ModItems.LEATHER_ELYTRA_CHESTPLATE.get());
    }

    @SubscribeEvent
    public static void onRegisterReloadListeners(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener((ResourceManagerReloadListener) resourceManager -> ElytraChestplateClient.onResourcesReloaded());
    }

    /**
     * Elytra chestplates made for other mods' chestplates: one with no icon model file yet (for example a new tier from
     * a later version of that mod) uses the original chestplate's icon, instead of the purple-black "missing" picture.
     */
    @SubscribeEvent
    public static void onModifyBakingResult(ModelEvent.ModifyBakingResult event) {
        Map<ResourceLocation, BakedModel> models = event.getModels();
        UnbakedModel missing = event.getModelBakery().getModel(ModelBakery.MISSING_MODEL_LOCATION);
        for (FusedChestplates.Entry entry : FusedChestplates.all()) {
            ModelResourceLocation fused = new ModelResourceLocation(ForgeRegistries.ITEMS.getKey(entry.fused()), "inventory");
            ModelResourceLocation original = new ModelResourceLocation(ForgeRegistries.ITEMS.getKey(entry.original()), "inventory");
            if (event.getModelBakery().getModel(fused) == missing && models.containsKey(original)) {
                models.put(fused, models.get(original));
            }
        }
    }

    /**
     * The wings layers (added by the common code through ClientServices, see ElytraChestplateClient.init),
     * then the cape layer swap on the players.
     */
    @SubscribeEvent
    public static void onAddLayers(EntityRenderersEvent.AddLayers event) {
        ForgeClientPlatformHelper.addRegisteredLayers(event);

        for (String skin : event.getSkins()) {
            PlayerRenderer renderer = event.getSkin(skin);
            if (renderer != null) {
                replaceCapeLayer(renderer);
            }
        }
    }

    private static void replaceCapeLayer(PlayerRenderer renderer) {
        try {
            List<RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>>> layers =
                    ObfuscationReflectionHelper.getPrivateValue(LivingEntityRenderer.class, renderer, LAYERS_FIELD);
            if (layers != null) {
                // Only the exact vanilla cape layer, so a cape layer from another mod is left alone.
                layers.replaceAll(layer -> layer.getClass() == CapeLayer.class ? new ElytraChestplateCapeLayer(renderer) : layer);
            }
        } catch (RuntimeException e) {
            // Only cosmetic: the cape would show over the wings. Everything else still works.
            ElytraChestplateMod.LOGGER.warn("Could not replace the cape layer; capes may show over elytra chestplate wings", e);
        }
    }
}
