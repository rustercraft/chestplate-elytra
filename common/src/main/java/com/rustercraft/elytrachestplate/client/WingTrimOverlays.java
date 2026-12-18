package com.rustercraft.elytrachestplate.client;

import net.minecraft.core.Holder;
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
    public static List<String> candidates(Holder<ArmorMaterial> armorMaterial, ResourceLocation pattern) {
        return candidates(materialName(armorMaterial), pattern);
    }

    /** The same, from the armor material's registry name (for example "minecraft:gold"). */
    public static List<String> candidates(String materialName, ResourceLocation pattern) {
        List<String> overlays = new ArrayList<>();
        if (pattern.getNamespace().equals("minecraft")) {
            String folder = materialFolder(materialName);
            if (folder != null) {
                overlays.add(OVERLAYS + folder + "/" + pattern.getPath());
            }
            overlays.add(OVERLAYS + pattern.getPath());
        }
        overlays.add(FALLBACK_OVERLAY);
        return overlays;
    }

    /**
     * The material's name as a folder name. Since Minecraft 1.20.5 armor materials are registry entries named like
     * "minecraft:gold" or "advancednetherite:netherite_iron", and a colon isn't allowed in a file name, so only the part
     * after the colon is used ("gold", "netherite_iron": the same names as before). Null if the name still has characters
     * a file name can't have.
     */
    public static String materialFolder(Holder<ArmorMaterial> armorMaterial) {
        return materialFolder(materialName(armorMaterial));
    }

    /** The same, from the registry name. */
    public static String materialFolder(String materialName) {
        String path = materialName.substring(materialName.indexOf(':') + 1);
        return !path.isEmpty() && ResourceLocation.isValidPath(path) ? path : null;
    }

    /** "minecraft:gold", or "" for a material that isn't registered (then only the shared overlays are used). */
    private static String materialName(Holder<ArmorMaterial> armorMaterial) {
        return armorMaterial.unwrapKey().map(key -> key.location().toString()).orElse("");
    }
}
