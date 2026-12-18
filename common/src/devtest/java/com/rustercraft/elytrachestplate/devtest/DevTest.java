package com.rustercraft.elytrachestplate.devtest;

import com.rustercraft.elytrachestplate.ElytraChestplate;
import com.rustercraft.elytrachestplate.compat.advancednetherite.AdvancedNetherite;
import com.rustercraft.elytrachestplate.platform.Services;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.world.item.Item;

/**
 * DEVELOPMENT ONLY (never in a released jar). Shared helpers for the loader-neutral test checks in this package.
 * Each loader registers the tests its own way (NeoForge: @GameTestHolder classes, Fabric: the devtest mod's entrypoints)
 * and sets HOOKS to its own DevTestHooks first.
 */
public final class DevTest {
    /** The empty 3x3x3 test area: data/elytrachestplate/structure/devtest/empty.nbt (NeoForge adds the namespace itself). */
    public static final String EMPTY = "devtest/empty";
    /** The same, with its namespace (for Fabric and Forge). */
    public static final String EMPTY_WITH_NAMESPACE = ElytraChestplate.MODID + ":" + EMPTY;

    /** The loader's answers to the loader-specific questions (set by the loader's test setup before any test runs). */
    public static DevTestHooks hooks;

    private DevTest() {
    }

    public static DevTestHooks hooks() {
        if (hooks == null) {
            throw new IllegalStateException("DevTest.hooks was not set by the loader's test setup");
        }
        return hooks;
    }

    public static void check(boolean ok, String message) {
        if (!ok) {
            throw new GameTestAssertException(message);
        }
    }

    public static boolean advancedNetheriteInstalled() {
        return Services.PLATFORM.isModLoaded(AdvancedNetherite.MOD_ID);
    }

    /** The item's id path, e.g. iron_elytra_chestplate. */
    public static String path(Item item) {
        return BuiltInRegistries.ITEM.getKey(item).getPath();
    }

    /** The item's full id, e.g. elytrachestplate:iron_elytra_chestplate. */
    public static String id(Item item) {
        return BuiltInRegistries.ITEM.getKey(item).toString();
    }
}
