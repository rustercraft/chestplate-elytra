package com.rustercraft.elytrachestplate;

import com.mojang.logging.LogUtils;
import com.rustercraft.elytrachestplate.compat.FusedChestplates;
import com.rustercraft.elytrachestplate.registry.ModItems;
import com.rustercraft.elytrachestplate.registry.ModRecipes;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.List;

/**
 * The parts of the mod's start-up that are the same on every loader. Each loader's entry point calls these
 * at the right moment (on NeoForge: ElytraChestplateMod).
 */
public final class ElytraChestplate {
    public static final String MODID = "elytrachestplate";
    public static final Logger LOGGER = LogUtils.getLogger();

    private ElytraChestplate() {
    }

    /** Registers every item and recipe type (through Services.PLATFORM). Call once, while the mod is being loaded. */
    public static void init() {
        ModItems.init();
        ModRecipes.init();
    }

    /**
     * Like vanilla leather armor: using the dyed leather chestplate on a water cauldron washes the dye off (the same
     * action vanilla uses for its leather chestplate). Call after registration.
     */
    public static void registerCauldronInteractions() {
        CauldronInteraction.WATER.map().put(ModItems.LEATHER_ELYTRA_CHESTPLATE.get(), CauldronInteraction.WATER.map().get(Items.LEATHER_CHESTPLATE));
    }

    /** What goes in the Combat creative tab, in order. */
    public static List<ItemLike> combatTabItems() {
        List<ItemLike> items = new ArrayList<>();
        items.add(ModItems.LEATHER_ELYTRA_CHESTPLATE.get());
        items.add(ModItems.IRON_ELYTRA_CHESTPLATE.get());
        items.add(ModItems.GOLDEN_ELYTRA_CHESTPLATE.get());
        items.add(ModItems.DIAMOND_ELYTRA_CHESTPLATE.get());
        items.add(ModItems.NETHERITE_ELYTRA_CHESTPLATE.get());
        // The ones made for other mods' chestplates (none if no such mod is installed).
        FusedChestplates.all().forEach(entry -> items.add(entry.fused()));
        items.add(ModItems.ELYTRA_FUSION_SMITHING_TEMPLATE.get());
        return items;
    }

    /** What goes in the Ingredients creative tab, in order. */
    public static List<ItemLike> ingredientsTabItems() {
        return List.of(ModItems.SKY_FUSION_CORE.get());
    }
}
