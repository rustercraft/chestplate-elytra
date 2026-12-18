package com.rustercraft.elytrachestplate.client;

import com.rustercraft.elytrachestplate.ElytraChestplate;
import com.rustercraft.elytrachestplate.platform.FabricClientPlatformHelper;
import com.rustercraft.elytrachestplate.registry.ModItems;
import com.rustercraft.elytrachestplate.compat.FusedChestplates;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ResourceManager;

/**
 * Entry point of the game window on Fabric (and Quilt), listed in fabric.mod.json as "client".
 * Never runs on a server.
 */
public class ElytraChestplateFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        // The wings layers (the common code says which entities get them, FabricClientPlatformHelper remembers them).
        ElytraChestplateClient.init();
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((entityType, renderer, helper, context) ->
                FabricClientPlatformHelper.addRegisteredLayers(entityType, renderer, helper, context.getModelSet()));

        // Leather icon: the dye color tints the whole icon (layer 0); the trim overlay (layer 1) keeps its own colors.
        ColorProviderRegistry.ITEM.register(ElytraChestplateClient::leatherItemColor, ModItems.LEATHER_ELYTRA_CHESTPLATE.get());

        ResourceManagerHelper.get(PackType.CLIENT_RESOURCES).registerReloadListener(new SimpleSynchronousResourceReloadListener() {
            @Override
            public ResourceLocation getFabricId() {
                return ResourceLocation.fromNamespaceAndPath(ElytraChestplate.MODID, "wing_textures");
            }

            @Override
            public void onResourceManagerReload(ResourceManager resourceManager) {
                ElytraChestplateClient.onResourcesReloaded();
            }
        });
        // Elytra chestplates made for other mods' chestplates: one with no icon model file yet (for example a new tier from
        // a later version of that mod) uses the original chestplate's icon, instead of the purple-black "missing" picture.
        // (The same as ClientModEvents.onModifyBakingResult on NeoForge.)
        ModelLoadingPlugin.register(plugin -> plugin.modifyModelAfterBake().register((model, context) -> {
            ModelResourceLocation id = context.topLevelId();
            if (id == null || !ModelResourceLocation.INVENTORY_VARIANT.equals(id.variant()) || !isMissing(model)) {
                return model;
            }
            for (FusedChestplates.Entry entry : FusedChestplates.all()) {
                if (BuiltInRegistries.ITEM.getKey(entry.fused()).equals(id.id())) {
                    ResourceLocation originalId = BuiltInRegistries.ITEM.getKey(entry.original());
                    BakedModel original = context.baker().bake(originalId.withPrefix("item/"), context.settings());
                    return original != null ? original : model;
                }
            }
            return model;
        }));

        // The cape: hidden while an elytra chestplate is worn, by CapeLayerMixin (common, elytrachestplate.mixins.json).
        // The trim on the wings only (Advanced Netherite ones): HumanoidArmorLayerMixin (elytrachestplate.fabric.mixins.json).
    }

    /** No model, or the purple-black "missing" model (the one the game uses when an icon file doesn't exist). */
    private static boolean isMissing(BakedModel model) {
        return model == null || model.getParticleIcon().contents().name().equals(MissingTextureAtlasSprite.getLocation());
    }
}
