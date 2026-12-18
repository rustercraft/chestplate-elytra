package com.rustercraft.elytrachestplate.client;

import com.rustercraft.elytrachestplate.ElytraChestplateMod;
import com.rustercraft.elytrachestplate.compat.FusedChestplates;
import com.rustercraft.elytrachestplate.platform.ForgeClientPlatformHelper;
import com.rustercraft.elytrachestplate.registry.ModItems;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;

import java.util.Map;

/**
 * Forge client-only setup (never runs on a dedicated server): wings on the back, the leather icon color, the icon
 * fallback. (The trim on the wings only for the Advanced Netherite ones is set in the item itself, see
 * AdvancedNetheriteElytraChestplateItem.initializeClient.) The shared parts are in ElytraChestplateClient
 * (common). The cape is hidden by the shared CapeLayerMixin (common), switched on by the MixinConfigs line in the jar manifest (see build.gradle).
 */
@Mod.EventBusSubscriber(modid = ElytraChestplateMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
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
        ForgeClientPlatformHelper.addRegisteredLayers(event);
    }
}
