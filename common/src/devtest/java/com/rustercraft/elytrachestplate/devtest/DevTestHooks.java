package com.rustercraft.elytrachestplate.devtest;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * DEVELOPMENT ONLY. The few things the shared test checks need that work differently on each loader.
 */
public interface DevTestHooks {
    /** A pretend survival player for the gliding checks. */
    Player glidingTestPlayer(GameTestHelper helper);

    /** Whether the loader lets this player glide with the chestplate it is wearing (chest is that chestplate). */
    boolean canGlide(Player player, ItemStack chest);

    /**
     * One gliding tick, run the way the loader runs it for a worn elytra chestplate (chest is worn by player).
     * Returns false if gliding would stop.
     */
    boolean glideTick(Player player, ItemStack chest, int tick);

    /** One gliding tick of a worn vanilla elytra, the way the loader runs it (the control: it must lose durability). */
    void vanillaElytraTick(Player player, ItemStack elytra, int tick);

    /** Whether this elytra version of an Advanced Netherite chestplate uses Advanced Netherite's IAdvancedHooks. */
    boolean usesAdvancedHooks(Item fused);

    /**
     * Which mobs stay calm with the player's current armor: "E" Endermen, "P" Phantoms, "G" Piglins, or "-" for each,
     * asked the same way Advanced Netherite itself asks on this loader.
     */
    String advancedNetheritePerks(Player player, EnderMan enderman, Phantom phantom, Piglin piglin);

    /** Advanced Netherite's config switches for this chestplate's tier: Endermen, Phantoms, Piglins (in that order). */
    List<ConfigSwitch> advancedNetheriteArmorSwitches(Item original);

    /** One true/false config value. Some loaders' Advanced Netherite has fixed values that can't be changed. */
    interface ConfigSwitch {
        boolean get();

        boolean canSet();

        void set(boolean value);
    }
}
