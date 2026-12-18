package com.rustercraft.elytrachestplate;

import com.rustercraft.elytrachestplate.compat.advancednetherite.AdvancedNetherite;
import com.rustercraft.elytrachestplate.compat.advancednetherite.AdvancedNetheriteFabricCompat;
import com.rustercraft.elytrachestplate.platform.Services;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.ResourcePackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTabs;

/**
 * Entry point of the mod on Fabric (and Quilt), listed in fabric.mod.json as "main".
 * The shared start-up steps are in ElytraChestplate (common); this class calls them at Fabric's moments.
 */
public class ElytraChestplateFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        // Registers the items and the recipe type right away (FabricPlatformHelper).
        ElytraChestplate.init();
        ElytraChestplate.registerCauldronInteractions();

        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.COMBAT).register(entries -> ElytraChestplate.combatTabItems().forEach(entries::accept));
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.INGREDIENTS).register(entries -> ElytraChestplate.ingredientsTabItems().forEach(entries::accept));

        // Optional mods: their code is only touched when they are installed, so this mod also runs without them.
        boolean advancedNetherite = Services.PLATFORM.isModLoaded(AdvancedNetherite.MOD_ID);
        if (advancedNetherite) {
            AdvancedNetheriteFabricCompat.init();
        }

        // ONE of the two built-in data packs (resourcepacks/ in the jar), always on like the mod's own data: with Advanced
        // Netherite, its 4 advancements and the 9-fusion Master of the Skies; without it, the normal 5-fusion one.
        String pack = AdvancedNetherite.advancementPack(advancedNetherite);
        boolean added = ResourceManagerHelper.registerBuiltinResourcePack(ResourceLocation.fromNamespaceAndPath(ElytraChestplate.MODID, pack),
                FabricLoader.getInstance().getModContainer(ElytraChestplate.MODID).orElseThrow(),
                Component.literal("Elytra Chestplate: " + pack), ResourcePackActivationType.ALWAYS_ENABLED);
        if (!added) {
            ElytraChestplate.LOGGER.error("Could not add the built-in data pack resourcepacks/{} (advancements)", pack);
        }
    }
}
