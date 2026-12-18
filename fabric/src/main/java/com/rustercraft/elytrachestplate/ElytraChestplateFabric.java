package com.rustercraft.elytrachestplate;

import com.rustercraft.elytrachestplate.compat.advancednetherite.AdvancedNetherite;
import com.rustercraft.elytrachestplate.compat.advancednetherite.AdvancedNetheriteFabricCompat;
import com.rustercraft.elytrachestplate.platform.Services;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.fabricmc.fabric.api.resource.v1.pack.PackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.CreativeModeTabs;

/**
 * Entry point of the mod on Fabric (and Quilt), listed in fabric.mod.json as "main".
 * The shared start-up steps are in ElytraChestplate (common); this class calls them at Fabric's moments.
 * Gliding without wear, the wings, the trims on the wings and the hidden cape are all vanilla's own since 1.21.2 (with
 * the mod's equipment looks and the shared mixins in elytrachestplate.mixins.json), so they need nothing here.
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
        boolean added = ResourceLoader.registerBuiltinPack(Identifier.fromNamespaceAndPath(ElytraChestplate.MODID, pack),
                FabricLoader.getInstance().getModContainer(ElytraChestplate.MODID).orElseThrow(),
                Component.literal("Elytra Chestplate: " + pack), PackActivationType.ALWAYS_ENABLED);
        if (!added) {
            ElytraChestplate.LOGGER.error("Could not add the built-in data pack resourcepacks/{} (advancements)", pack);
        }
    }
}
