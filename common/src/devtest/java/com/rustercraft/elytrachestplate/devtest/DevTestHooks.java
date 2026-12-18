package com.rustercraft.elytrachestplate.devtest;

import net.minecraft.world.entity.monster.Enderman;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;

import java.util.List;

/**
 * DEVELOPMENT ONLY. The few things the shared test checks need that work differently on each loader.
 * (Since 1.21.2 gliding is vanilla's own on every loader, so GlidingTestPlayer replaced the old gliding hooks.)
 */
public interface DevTestHooks {
    /** Whether this elytra version of an Advanced Netherite chestplate uses Advanced Netherite's IAdvancedHooks. */
    boolean usesAdvancedHooks(Item fused);

    /**
     * Which mobs stay calm with the player's current armor: "E" Endermen, "P" Phantoms, "G" Piglins, or "-" for each,
     * asked the same way Advanced Netherite itself (or, for Piglins since 2.4.0, vanilla) asks on this loader.
     */
    String advancedNetheritePerks(Player player, Enderman enderman, Phantom phantom, Piglin piglin);

    /** Advanced Netherite's settings for this chestplate's tier: Endermen, Phantoms, Piglins (in that order). */
    List<ConfigSwitch> advancedNetheriteArmorSwitches(Item original);

    /** One true/false setting. Some loaders' Advanced Netherite has fixed values that can't be changed. */
    interface ConfigSwitch {
        boolean get();

        boolean canSet();

        void set(boolean value);
    }
}
