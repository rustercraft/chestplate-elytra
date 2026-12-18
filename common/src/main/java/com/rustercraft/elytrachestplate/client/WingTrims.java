package com.rustercraft.elytrachestplate.client;

import com.rustercraft.elytrachestplate.ElytraChestplate;
import com.rustercraft.elytrachestplate.item.EquipmentAssetAliases;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.core.component.DataComponents;
import net.minecraft.data.AtlasIds;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.trim.ArmorTrim;

import com.rustercraft.elytrachestplate.item.ElytraChestplateItem;
import com.rustercraft.elytrachestplate.item.TrimOnWingsOnly;

import java.util.ArrayList;
import java.util.List;

/**
 * Which trim picture is drawn on the wings. Vanilla draws the trim on the wings too, with the picture
 * [pattern namespace]:trims/entity/wings/[pattern]_[color] from the armor trim atlas (the pictures in
 * assets/minecraft/textures/trims/entity/wings/, colored for every trim material by assets/minecraft/atlases/armor_trims.json,
 * both made by tools/build_trim_overlays.py). EquipmentLayerRendererMixin asks this class instead, so that, like on 1.21.1:
 * - a wing material with its own version of a vanilla pattern uses it (elytrachestplate:trims/entity/wings/[material]/[pattern]),
 * - a trim pattern from another mod or data pack with no wing picture gets the simple two-line pattern (FALLBACK),
 * - a trim material from another mod (no colored copy of our pictures) draws nothing, instead of the purple-black
 *   "missing" picture.
 */
public final class WingTrims {
    /** Used for trim patterns from other mods or data packs, which have no wing picture of their own. */
    public static final String FALLBACK = "trims/elytra_trim_overlay";
    /** The wing material's own version of a vanilla pattern: trims/entity/wings/[material]/[pattern]. */
    public static final String MATERIAL_FOLDER = "trims/entity/wings/";

    private WingTrims() {
    }

    /**
     * The trim picture for one layer of a worn elytra chestplate (EquipmentLayerRendererMixin draws what this returns),
     * given the picture vanilla would use. Null means: draw no trim on this layer.
     * - wings: chosen by sprite(...) below;
     * - body: vanilla's picture, except none for the Advanced Netherite ones (TrimOnWingsOnly).
     * Other items are not changed (vanilla's picture).
     */
    public static TextureAtlasSprite trimSprite(EquipmentClientInfo.LayerType layer, ItemStack stack, ResourceKey<EquipmentAsset> asset,
                                                TextureAtlasSprite vanilla) {
        if (!(stack.getItem() instanceof ElytraChestplateItem)) {
            return vanilla;
        }
        if (layer == EquipmentClientInfo.LayerType.WINGS) {
            ArmorTrim trim = stack.get(DataComponents.TRIM);
            return trim == null ? null : sprite(trim, asset);
        }
        return stack.getItem() instanceof TrimOnWingsOnly ? null : vanilla;
    }

    /**
     * The pictures to try, best first (without the color ending): the wing material's own version of a vanilla pattern,
     * the one vanilla looks for, then the fallback. The material folder is named after the original chestplate's look
     * ("gold", "netherite_iron"), the same names as on 1.21.1.
     */
    public static List<Identifier> candidates(Identifier pattern, ResourceKey<EquipmentAsset> asset) {
        List<Identifier> candidates = new ArrayList<>();
        if (pattern.getNamespace().equals(Identifier.DEFAULT_NAMESPACE)) {
            String material = EquipmentAssetAliases.original(asset).identifier().getPath();
            if (Identifier.isValidPath(material)) {
                candidates.add(Identifier.fromNamespaceAndPath(ElytraChestplate.MODID, MATERIAL_FOLDER + material + "/" + pattern.getPath()));
            }
        }
        candidates.add(pattern.withPrefix("trims/entity/wings/"));
        candidates.add(Identifier.fromNamespaceAndPath(ElytraChestplate.MODID, FALLBACK));
        return candidates;
    }

    /** The wing trim picture for this trim on this equipment asset, or null to draw no trim on the wings. */
    public static TextureAtlasSprite sprite(ArmorTrim trim, ResourceKey<EquipmentAsset> asset) {
        // The same color vanilla uses (for example "iron_darker" for an iron trim on the iron one, see MaterialAssetGroupMixin).
        String color = trim.material().value().assets().assetId(asset).suffix();
        TextureAtlas atlas = Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(AtlasIds.ARMOR_TRIMS);
        for (Identifier candidate : candidates(trim.pattern().value().assetId(), asset)) {
            TextureAtlasSprite sprite = atlas.getSprite(candidate.withSuffix("_" + color));
            if (!isMissing(sprite)) {
                return sprite;
            }
        }
        return null;
    }

    public static boolean isMissing(TextureAtlasSprite sprite) {
        return sprite == null || sprite.contents().name().equals(MissingTextureAtlasSprite.getLocation());
    }
}
