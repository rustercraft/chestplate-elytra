package com.rustercraft.elytrachestplate.item;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.equipment.EquipmentAsset;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Which chestplate look each of our equipment assets stands for: elytrachestplate:iron -> minecraft:iron, and for an
 * Advanced Netherite one its own asset (advancednetherite:netherite_iron).
 * Used to name the wing material's own trim pictures (WingTrims.candidates: trims/entity/wings/[look]/[pattern]).
 * (Until 26.2 it also picked the darker trim colors; since 26.3 those are in each equipment file's trim_overrides,
 * copied from the equipment file of the look it stands for.)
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
