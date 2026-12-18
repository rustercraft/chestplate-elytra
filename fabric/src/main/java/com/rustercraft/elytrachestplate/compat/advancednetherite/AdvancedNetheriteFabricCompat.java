package com.rustercraft.elytrachestplate.compat.advancednetherite;

import com.rustercraft.elytrachestplate.ElytraChestplate;
import com.rustercraft.elytrachestplate.compat.FusedChestplates;
import com.autovw.advancednetherite.api.impl.IArmorMaterial;
import com.rustercraft.elytrachestplate.item.FusedElytraChestplateItem;
import net.fabricmc.fabric.api.event.registry.RegistryEntryAddedCallback;
import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorMaterial;
import org.jspecify.annotations.Nullable;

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
 * (The same items as AdvancedNetheriteCompat makes on NeoForge.)
 * Their stats are copied from the originals each time the world's data loads (DefaultItemComponentEvents.MODIFY runs
 * right after Minecraft has filled in every item's components; see FusedElytraChestplateItem).
 */
public final class AdvancedNetheriteFabricCompat {
    private static final Set<Identifier> DONE = new HashSet<>();

    private AdvancedNetheriteFabricCompat() {
    }

    public static void init() {
        // Copy the list first (we add new items to the registry we are looking at), in the order they were registered,
        // so the elytra versions keep Advanced Netherite's order (creative tab, like on NeoForge).
        List<Map.Entry<Identifier, Item>> existing = new ArrayList<>();
        for (Item item : BuiltInRegistries.ITEM) {
            Identifier id = BuiltInRegistries.ITEM.getKey(item);
            if (AdvancedNetherite.isChestplate(id, material(item))) {
                existing.add(Map.entry(id, item));
            }
        }
        RegistryEntryAddedCallback.event(BuiltInRegistries.ITEM).register((rawId, id, item) -> {
            if (AdvancedNetherite.isChestplate(id, material(item))) {
                addElytraVersion(id, item);
            }
        });
        DefaultItemComponentEvents.MODIFY.register(context -> context.modify(
                item -> item instanceof FusedElytraChestplateItem, (components, lookup, item) -> ((FusedElytraChestplateItem) item).copyFromOriginal(components)));
        existing.forEach(entry -> addElytraVersion(entry.getKey(), entry.getValue()));
        ElytraChestplate.LOGGER.info("Advanced Netherite found: made {} elytra chestplate(s) for chestplates already registered"
                + " (more are added if it registers more later)", existing.size());
    }

    private static void addElytraVersion(Identifier id, Item original) {
        if (!DONE.add(id)) {
            return;
        }
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM,
                Identifier.fromNamespaceAndPath(ElytraChestplate.MODID, AdvancedNetherite.fusedName(id.getPath())));
        ArmorMaterial material = material(original);
        Item fused = new AdvancedNetheriteFabricElytraChestplateItem(original, new Item.Properties().setId(key), AdvancedNetherite.fusedAsset(material),
                material.assetId());
        Registry.register(BuiltInRegistries.ITEM, key, fused);
        FusedChestplates.add(original, fused);
        ElytraChestplate.LOGGER.debug("Made {} from {}", key.identifier(), id);
    }

    /** An Advanced Netherite armor item's material (its official API), or null for any other item. */
    private static @Nullable ArmorMaterial material(Item item) {
        return item instanceof IArmorMaterial armor ? armor.getMaterial() : null;
    }
}
