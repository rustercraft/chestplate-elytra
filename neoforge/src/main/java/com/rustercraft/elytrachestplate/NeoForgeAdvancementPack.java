package com.rustercraft.elytrachestplate;

import com.rustercraft.elytrachestplate.compat.advancednetherite.AdvancedNetherite;
import com.rustercraft.elytrachestplate.platform.Services;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.BuiltInPackSource;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import net.neoforged.neoforge.resource.JarContentsPackResources;

import java.util.Optional;

/**
 * Switches on ONE of the mod's two built-in data packs (in the jar at resourcepacks/), always on like the mod's own data:
 * with Advanced Netherite installed, its 4 advancements and the 9-fusion Master of the Skies; without it, the normal
 * 5-fusion Master of the Skies. The choice is shared with the other loaders (AdvancedNetherite.advancementPack).
 * The pack keeps the same name as on 1.20.1 (for example elytrachestplate:advancednetherite in /datapack list).
 */
final class NeoForgeAdvancementPack {
    private NeoForgeAdvancementPack() {
    }

    static void onAddPackFinders(AddPackFindersEvent event) {
        if (event.getPackType() != PackType.SERVER_DATA) {
            return;
        }
        String name = AdvancedNetherite.advancementPack(Services.PLATFORM.isModLoaded(AdvancedNetherite.MOD_ID));
        String prefix = "resourcepacks/" + name;
        PackLocationInfo info = new PackLocationInfo(ElytraChestplate.MODID + ":" + name, Component.literal("Elytra Chestplate: " + name),
                PackSource.BUILT_IN, Optional.empty());
        // Always on (can't be switched off), placed on top, and fixed in place.
        Pack pack = Pack.readMetaAndCreate(info, BuiltInPackSource.fromName(location -> new JarContentsPackResources(location,
                        ModList.get().getModFileById(ElytraChestplate.MODID).getFile().getContents(), prefix)), PackType.SERVER_DATA,
                new PackSelectionConfig(true, Pack.Position.TOP, true));
        if (pack != null) {
            event.addRepositorySource(consumer -> consumer.accept(pack));
        } else {
            ElytraChestplate.LOGGER.error("Could not load the built-in data pack {} (advancements)", prefix);
        }
    }
}
