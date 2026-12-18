package com.rustercraft.elytrachestplate.compat;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/**
 * The list of elytra chestplates made for OTHER mods' chestplates (filled while the game starts, by the compat code).
 * Each entry links the other mod's original chestplate to our fused version of it.
 * This class never mentions another mod, so it is safe to use when no other mod is installed (the list is then empty).
 * The five vanilla elytra chestplates are not in here; they work exactly like before.
 */
public final class FusedChestplates {
    public record Entry(Item original, Item fused) {
    }

    private static final List<Entry> ENTRIES = new ArrayList<>();
    private static final Map<Item, Item> FUSED_BY_ORIGINAL = new IdentityHashMap<>();

    private FusedChestplates() {
    }

    public static void add(Item original, Item fused) {
        ENTRIES.add(new Entry(original, fused));
        FUSED_BY_ORIGINAL.put(original, fused);
    }

    /** Our fused version of this original chestplate, or null if there is none. */
    public static Item fusedFor(Item original) {
        return FUSED_BY_ORIGINAL.get(original);
    }

    public static List<Entry> all() {
        return Collections.unmodifiableList(ENTRIES);
    }

    /**
     * The item's model id (its item file, assets/[namespace]/items/[name].json): vanilla's default, the item's own
     * registry name. Used while models load, before any world: since Minecraft 26.1 an item's components (where
     * minecraft:item_model lives) only exist once a world's data has loaded.
     */
    public static Identifier itemModel(Item item) {
        return BuiltInRegistries.ITEM.getKey(item);
    }
}
