package com.rustercraft.elytrachestplate.client;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ArmorMaterial;

import java.util.ArrayList;
import java.util.List;

/**
 * Picks which wing trim overlay files to try, in order. No drawing code in here, so it can also be checked by the tests.
 */
public final class WingTrimOverlays {
    /**
     * The gray wing trim overlays, made by tools/build_trim_overlays.py. assets/minecraft/atlases/armor_trims.json adds them
     * to the vanilla armor trim atlas, which makes one recolored copy per trim material, named like overlays/coast_redstone.
     * One overlay per vanilla trim pattern, shared by all wing materials, unless a material has its own version.
     */
    static final String OVERLAYS = "trims/overlays/";
    /** Used for trim patterns from other mods or datapacks, which have no wing overlay of their own. */
    static final String FALLBACK_OVERLAY = "trims/elytra_trim_overlay";

    private WingTrimOverlays() {
    }

    /**
     * The overlays to try, best first (without the color palette ending): this wing material's own version of the pattern
     * ("gold" for the golden one, like vanilla's material names), the shared version, then the fallback for patterns from
     * other mods.
     */
    public static List<String> candidates(ArmorMaterial armorMaterial, ResourceLocation pattern) {
        List<String> overlays = new ArrayList<>();
        if (pattern.getNamespace().equals("minecraft")) {
            String folder = materialFolder(armorMaterial);
            if (folder != null) {
                overlays.add(OVERLAYS + folder + "/" + pattern.getPath());
            }
            overlays.add(OVERLAYS + pattern.getPath());
        }
        overlays.add(FALLBACK_OVERLAY);
        return overlays;
    }

    /**
     * The material's name as a folder name. Materials from other mods are often named like "advancednetherite:netherite_iron",
     * and a colon isn't allowed in a file name, so only the part after the colon is used ("netherite_iron").
     * Vanilla names ("iron", "gold"...) stay the same. Null if the name still has characters a file name can't have.
     */
    public static String materialFolder(ArmorMaterial armorMaterial) {
        String name = armorMaterial.getName();
        String path = name.substring(name.indexOf(':') + 1);
        return !path.isEmpty() && isValidPath(path) ? path : null;
    }

    /**
     * The same check as ResourceLocation.isValidPath (every character allowed in a path), which only Forge makes public.
     */
    private static boolean isValidPath(String path) {
        return path.chars().allMatch(c -> ResourceLocation.validPathChar((char) c));
    }
}
