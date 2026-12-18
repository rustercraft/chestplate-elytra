package com.rustercraft.elytrachestplate.client;

import com.rustercraft.elytrachestplate.ElytraChestplateMod;
import com.rustercraft.elytrachestplate.compat.FusedChestplates;
import com.rustercraft.elytrachestplate.item.TrimOnWingsOnly;
import com.rustercraft.elytrachestplate.platform.NeoForgeClientPlatformHelper;
import com.rustercraft.elytrachestplate.registry.ModItems;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

import java.util.Map;

/**
 * NeoForge client-only setup (never runs on a dedicated server): wings on the back, the leather icon color, the icon
 * fallback, and the trim on the wings only for the Advanced Netherite ones. The shared parts are in ElytraChestplateClient
 * (common). The cape is hidden by the shared CapeLayerMixin (common), switched on in neoforge.mods.toml.
 */
@EventBusSubscriber(modid = ElytraChestplateMod.MODID, value = Dist.CLIENT)
public final class ClientModEvents {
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
     * The Advanced Netherite ones: their armor trim is drawn on the wings only, not on the chestplate body
     * (see TrimOnWingsOnlyExtensions). Since NeoForge 21, this is set here instead of in the item itself.
     */
    @SubscribeEvent
    public static void onRegisterClientExtensions(RegisterClientExtensionsEvent event) {
        for (FusedChestplates.Entry entry : FusedChestplates.all()) {
            if (entry.fused() instanceof TrimOnWingsOnly) {
                event.registerItem(TrimOnWingsOnlyExtensions.INSTANCE, entry.fused());
            }
        }
    }

    /**
     * Elytra chestplates made for other mods' chestplates: one with no icon model file yet (for example a new tier from
     * a later version of that mod) uses the original chestplate's icon, instead of the purple-black "missing" picture.
     */
    @SubscribeEvent
    public static void onModifyBakingResult(ModelEvent.ModifyBakingResult event) {
        Map<ModelResourceLocation, BakedModel> models = event.getModels();
        for (FusedChestplates.Entry entry : FusedChestplates.all()) {
            ModelResourceLocation fused = ModelResourceLocation.inventory(BuiltInRegistries.ITEM.getKey(entry.fused()));
            ModelResourceLocation original = ModelResourceLocation.inventory(BuiltInRegistries.ITEM.getKey(entry.original()));
            if (isMissing(models.get(fused)) && models.containsKey(original)) {
                models.put(fused, models.get(original));
            }
        }
    }

    /** No model, or the purple-black "missing" model (the one the game uses when an icon file doesn't exist). */
    private static boolean isMissing(BakedModel model) {
        return model == null || model.getParticleIcon().contents().name().equals(MissingTextureAtlasSprite.getLocation());
    }

    /** The wings layers (added by the common code through ClientServices, see ElytraChestplateClient.init). */
    @SubscribeEvent
    public static void onAddLayers(EntityRenderersEvent.AddLayers event) {
        NeoForgeClientPlatformHelper.addRegisteredLayers(event);
    }
}
