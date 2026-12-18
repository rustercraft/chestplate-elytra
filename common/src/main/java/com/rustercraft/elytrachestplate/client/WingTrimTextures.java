package com.rustercraft.elytrachestplate.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.palette.PalettedTextureManager;
import net.minecraft.resources.Identifier;

/**
 * The texture EquipmentLayerRendererMixin draws for a WingTrims.Choice. Kept apart from WingTrims, whose candidates(...)
 * the game tests also use on a dedicated server, where the client's texture classes can't be loaded.
 */
public final class WingTrimTextures {
    private WingTrimTextures() {
    }

    /** The texture to draw for a choice (the same kind vanilla draws with), colored now if it wasn't yet. */
    public static PalettedTextureManager.Handle handle(WingTrims.Choice choice) {
        if (choice.palette() != null) {
            return Minecraft.getInstance().getPalettedTextureManager().getOrPrepare(choice.texture(), choice.palette());
        }
        // Drawn as it is (vanilla does the same for a trim_overrides entry with no palette).
        Identifier location = choice.texture().withPath(path -> "textures/" + path + ".png");
        return new PalettedTextureManager.Handle() {
            @Override
            public Identifier textureLocation() {
                return location;
            }

            @Override
            public float getU(float offset) {
                return offset;
            }

            @Override
            public float getV(float offset) {
                return offset;
            }
        };
    }
}
