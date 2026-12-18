package com.rustercraft.elytrachestplate.client;

import com.rustercraft.elytrachestplate.ElytraChestplate;
import com.rustercraft.elytrachestplate.item.ElytraChestplateItem;
import com.rustercraft.elytrachestplate.item.EquipmentAssetAliases;
import com.rustercraft.elytrachestplate.item.TrimOnWingsOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.client.resources.palette.Palette;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.trim.ArmorTrim;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Which trim picture is drawn on the wings. Vanilla draws the trim on the wings too, with the picture
 * [pattern namespace]:trims/entity/wings/[pattern] colored with the trim material's palette (since Minecraft 26.3 a
 * trim picture is a "paletted texture": the pictures in assets/minecraft/textures/trims/entity/wings/ have a
 * .png.mcmeta saying they use the trim_base palette, both made by tools/build_trim_overlays.py, and the game colors
 * them for any palette when it first needs it). The palette is the material's, unless the equipment file's
 * trim_overrides says otherwise (an iron trim on our iron one uses minecraft:trim/iron_darker, like vanilla iron).
 * EquipmentLayerRendererMixin asks this class instead of vanilla (and draws the choice with WingTrimTextures), so that,
 * like on 1.21.1:
 * - a wing material with its own version of a vanilla pattern uses it (elytrachestplate:trims/entity/wings/[material]/[pattern]),
 * - a trim pattern from another mod or data pack with no wing picture gets the simple two-line pattern (FALLBACK),
 * - a trim material whose palette can't be found draws nothing on the wings, instead of an uncolored picture.
 *   (Until 26.2 this was every trim material from another mod, because there was no colored copy of our pictures for
 *   it. Since 26.3 every material brings its own palette, so other mods' materials are colored on the wings too.)
 */
public final class WingTrims {
    /** Used for trim patterns from other mods or data packs, which have no wing picture of their own. */
    public static final String FALLBACK = "trims/elytra_trim_overlay";
    /** The wing material's own version of a vanilla pattern: trims/entity/wings/[material]/[pattern]. */
    public static final String MATERIAL_FOLDER = "trims/entity/wings/";

    /**
     * A trim picture (texture id without "textures/" and ".png", as in vanilla) and the palette it is colored with
     * (null: drawn as it is, which only an equipment file's trim_overrides can ask for).
     */
    public record Choice(Identifier texture, @Nullable Identifier palette) {
        /**
         * The name used in the self-test: the picture with the palette's name at the end, for example
         * minecraft:trims/entity/wings/coast_iron_darker (the same names as the trim atlas used until 26.2).
         */
        public String name() {
            if (palette == null) {
                return texture.toString();
            }
            String path = palette.getPath();
            return texture + "_" + path.substring(path.lastIndexOf('/') + 1);
        }
    }

    private WingTrims() {
    }

    /**
     * The trim for one layer of a worn elytra chestplate (EquipmentLayerRendererMixin draws what this returns). Null
     * means: draw no trim on this layer.
     * - wings: chosen by wings(...) below;
     * - body: vanilla's, except none for the Advanced Netherite ones (TrimOnWingsOnly).
     * Other items (and items without a trim) get vanilla's choice.
     */
    public static @Nullable Choice choose(EquipmentClientInfo.LayerType layer, ItemStack stack, ResourceKey<EquipmentAsset> asset,
                                          EquipmentClientInfo info) {
        ArmorTrim trim = stack.get(DataComponents.TRIM);
        if (trim == null) {
            return null;
        }
        if (!(stack.getItem() instanceof ElytraChestplateItem)) {
            return vanilla(trim, layer, info);
        }
        if (layer == EquipmentClientInfo.LayerType.WINGS) {
            return wings(trim, asset, info);
        }
        return stack.getItem() instanceof TrimOnWingsOnly ? null : vanilla(trim, layer, info);
    }

    /**
     * What vanilla draws for this trim on this layer (the same steps as vanilla's EquipmentLayerRenderer): the pattern's
     * picture for the layer, with the material's palette, unless the first matching trim_overrides entry of the
     * equipment file replaces the picture and/or the palette.
     */
    public static Choice vanilla(ArmorTrim trim, EquipmentClientInfo.LayerType layer, EquipmentClientInfo info) {
        Identifier texture = trim.pattern().value().assetId();
        Identifier palette = trim.material().value().paletteId();
        for (EquipmentClientInfo.TrimOverride override : info.trimOverrides()) {
            if (override.predicate().matches(trim)) {
                texture = override.textureId().orElse(texture);
                palette = override.paletteId().orElse(null);
                break;
            }
        }
        return new Choice(texture.withPath(path -> layer.trimAssetPrefix() + "/" + path), palette);
    }

    /**
     * The pictures to try, best first: the wing material's own version of a vanilla pattern, the one vanilla looks for,
     * then the fallback. The material folder is named after the original chestplate's look ("gold", "netherite_iron"),
     * the same names as on 1.21.1. pattern is the pattern's picture id (or the one an equipment file's trim_overrides
     * puts in its place).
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

    /** The wing trim for this trim on this equipment asset, or null to draw no trim on the wings. */
    public static @Nullable Choice wings(ArmorTrim trim, ResourceKey<EquipmentAsset> asset, EquipmentClientInfo info) {
        // The palette and pattern picture vanilla would use (for example "iron_darker" for an iron trim on the iron one).
        Choice vanilla = vanilla(trim, EquipmentClientInfo.LayerType.WINGS, info);
        if (vanilla.palette() != null && !paletteExists(vanilla.palette())) {
            return null;
        }
        Identifier pattern = vanilla.texture().withPath(path -> path.substring((EquipmentClientInfo.LayerType.WINGS.trimAssetPrefix() + "/").length()));
        for (Identifier candidate : candidates(pattern, asset)) {
            if (textureExists(candidate)) {
                return new Choice(candidate, vanilla.palette());
            }
        }
        return null;
    }

    public static boolean textureExists(Identifier texture) {
        return Minecraft.getInstance().getResourceManager().getResource(texture.withPath(path -> "textures/" + path + ".png")).isPresent();
    }

    public static boolean paletteExists(Identifier palette) {
        return Minecraft.getInstance().getResourceManager().getResource(Palette.ID_CONVERTER.idToFile(palette)).isPresent();
    }
}
