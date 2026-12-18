package com.rustercraft.elytrachestplate.compat.advancednetherite;

import com.rustercraft.elytrachestplate.ElytraChestplate;
import com.rustercraft.elytrachestplate.compat.FusedChestplates;
import net.fabricmc.fabric.api.event.registry.RegistryEntryAddedCallback;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Optional support for Advanced Netherite on Fabric (and Quilt). ElytraChestplateFabric only calls this when Advanced
 * Netherite is installed, so without it this class (and everything that mentions Advanced Netherite) is never loaded.
 *
 * Fabric has no fixed load order, so Advanced Netherite's chestplates may be registered before or after this mod
 * starts. Both cases are covered: the chestplates that already exist are picked up now, and later ones the moment they
 * are registered (RegistryEntryAddedCallback). Each gets an elytra version, for example
 * advancednetherite:netherite_iron_chestplate -> elytrachestplate:netherite_iron_elytra_chestplate.
 */
public final class AdvancedNetheriteFabricCompat {
    private static final Set<ResourceLocation> DONE = new HashSet<>();

    private AdvancedNetheriteFabricCompat() {
    }

    public static void init() {
        // Copy the list first (we add new items to the registry we are looking at), in the order they were registered,
        // so the elytra versions keep Advanced Netherite's order (creative tab, like on Forge).
        List<Map.Entry<ResourceLocation, Item>> existing = new ArrayList<>();
        for (Item item : BuiltInRegistries.ITEM) {
            ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
            if (AdvancedNetherite.isChestplate(id, item)) {
                existing.add(Map.entry(id, item));
            }
        }
        RegistryEntryAddedCallback.event(BuiltInRegistries.ITEM).register((rawId, id, item) -> {
            if (AdvancedNetherite.isChestplate(id, item)) {
                addElytraVersion(id, (ArmorItem) item);
            }
        });
        existing.forEach(entry -> addElytraVersion(entry.getKey(), (ArmorItem) entry.getValue()));
        ElytraChestplate.LOGGER.info("Advanced Netherite found: made {} elytra chestplate(s) for chestplates already registered"
                + " (more are added if it registers more later)", existing.size());
    }

    private static void addElytraVersion(ResourceLocation id, ArmorItem original) {
        if (!DONE.add(id)) {
            return;
        }
        Item fused = new AdvancedNetheriteFabricElytraChestplateItem(original, new Item.Properties(), AdvancedNetherite.tierWings(original),
                AdvancedNetherite.PLAIN_NETHERITE_WINGS);
        Registry.register(BuiltInRegistries.ITEM, ResourceLocation.fromNamespaceAndPath(ElytraChestplate.MODID, AdvancedNetherite.fusedName(id.getPath())), fused);
        FusedChestplates.add(original, fused);
        ElytraChestplate.LOGGER.debug("Made {} from {}", AdvancedNetherite.fusedName(id.getPath()), id);
    }
}
