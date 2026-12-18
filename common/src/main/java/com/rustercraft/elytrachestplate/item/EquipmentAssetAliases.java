package com.rustercraft.elytrachestplate.item;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.equipment.EquipmentAsset;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Which chestplate look each of our equipment assets stands for: elytrachestplate:iron -> minecraft:iron, and for an
 * Advanced Netherite one its own asset (advancednetherite:netherite_iron).
 * Used for the trim colors: a trim material can have a darker color for one armor look (an iron trim on iron armor
 * uses "iron_darker", so it still stands out). Since 1.21.4 vanilla picks it by equipment asset, so it would not
 * know our assets; MaterialAssetGroupMixin looks the color up with the look the asset stands for instead, so the trim
 * looks exactly like on the original chestplate (as it did on 1.21.1), on the body and on the wings.
 */
public final class EquipmentAssetAliases {
    private static final Map<ResourceKey<EquipmentAsset>, ResourceKey<EquipmentAsset>> ORIGINALS = new ConcurrentHashMap<>();

    private EquipmentAssetAliases() {
    }

    /** Remembers the look our asset stands for. The first one wins (several items may share one fallback asset). */
    public static void add(ResourceKey<EquipmentAsset> ours, ResourceKey<EquipmentAsset> original) {
        ORIGINALS.putIfAbsent(ours, original);
    }

    /** The look this asset stands for, or the asset itself if it isn't one of ours. */
    public static ResourceKey<EquipmentAsset> original(ResourceKey<EquipmentAsset> asset) {
        return ORIGINALS.getOrDefault(asset, asset);
    }
}
