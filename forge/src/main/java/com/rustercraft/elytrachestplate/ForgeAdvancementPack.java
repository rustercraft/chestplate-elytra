package com.rustercraft.elytrachestplate;

import com.rustercraft.elytrachestplate.compat.advancednetherite.AdvancedNetherite;
import com.rustercraft.elytrachestplate.platform.Services;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraftforge.event.AddPackFindersEvent;
import net.minecraftforge.fml.ModList;

import java.nio.file.Path;

/**
 * Switches on ONE of the mod's two built-in data packs (in the jar at resourcepacks/), always on like the mod's own data:
 * with Advanced Netherite installed, its 4 advancements and the 9-fusion Master of the Skies; without it, the normal
 * 5-fusion Master of the Skies. The choice is shared with the other loaders (AdvancedNetherite.advancementPack).
 */
final class ForgeAdvancementPack {
    private ForgeAdvancementPack() {
    }

    static void onAddPackFinders(AddPackFindersEvent event) {
        if (event.getPackType() != PackType.SERVER_DATA) {
            return;
        }
        String name = AdvancedNetherite.advancementPack(Services.PLATFORM.isModLoaded(AdvancedNetherite.MOD_ID));
        Path path = ModList.get().getModFileById(ElytraChestplate.MODID).getFile().findResource("resourcepacks", name);
        Pack pack = Pack.readMetaAndCreate(ElytraChestplate.MODID + ":" + name, Component.literal("Elytra Chestplate: " + name), true,
                id -> new PathPackResources(id, path, true), PackType.SERVER_DATA, Pack.Position.TOP, PackSource.BUILT_IN);
        if (pack != null) {
            event.addRepositorySource(consumer -> consumer.accept(pack));
        } else {
            ElytraChestplate.LOGGER.error("Could not load the built-in data pack {} (advancements)", path);
        }
    }
}
