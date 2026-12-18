package com.rustercraft.elytrachestplate.client;

import com.rustercraft.elytrachestplate.ElytraChestplateMod;
import com.rustercraft.elytrachestplate.compat.FusedChestplates;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ModelEvent;

import java.util.Map;

/**
 * NeoForge client-only setup (never runs on a dedicated server). Everything else on the client (wings, dye, cape,
 * trims) is now done by vanilla from the mod's equipment assets and item files.
 */
@EventBusSubscriber(modid = ElytraChestplateMod.MODID, value = Dist.CLIENT)
public final class ClientModEvents {
    private ClientModEvents() {
    }

    /**
     * Elytra chestplates made for other mods' chestplates: one with no item file yet (for example a new tier from a
     * later version of that mod) uses the original chestplate's icon, instead of the purple-black "missing" picture.
     */
    @SubscribeEvent
    public static void onModifyBakingResult(ModelEvent.ModifyBakingResult event) {
        Map<Identifier, ItemModel> models = event.getBakingResult().itemStackModels();
        for (FusedChestplates.Entry entry : FusedChestplates.all()) {
            Identifier fused = entry.fused().components().get(DataComponents.ITEM_MODEL);
            Identifier original = entry.original().components().get(DataComponents.ITEM_MODEL);
            if (fused != null && original != null && !models.containsKey(fused) && models.containsKey(original)) {
                try {
                    models.put(fused, models.get(original));
                } catch (UnsupportedOperationException e) {
                    ElytraChestplateMod.LOGGER.warn("Could not give {} the icon of {}", fused, original);
                }
            }
        }
    }
}
