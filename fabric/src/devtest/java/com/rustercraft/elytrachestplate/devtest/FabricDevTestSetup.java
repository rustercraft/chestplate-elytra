package com.rustercraft.elytrachestplate.devtest;

import com.rustercraft.elytrachestplate.ElytraChestplate;
import net.fabricmc.fabric.api.entity.event.v1.EntityElytraEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.MappingResolver;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

/**
 * DEVELOPMENT ONLY (the devtest mod, never in the released jar). Gives the shared checks (common/src/devtest) the
 * Fabric answers. Runs the REAL game code where it can: gliding goes through vanilla's own gliding method
 * (LivingEntity.updateFallFlying), which is where Fabric API asks our item (FabricElytraFlight).
 *
 * A few vanilla names are private; they are found through Fabric's name list ("intermediary" names), so this also works
 * outside the development setup (for example the same tests on Quilt).
 */
public final class FabricDevTestSetup {
    private static final Field FALL_FLY_TICKS;
    private static final Method UPDATE_FALL_FLYING;

    static {
        MappingResolver names = FabricLoader.getInstance().getMappingResolver();
        String livingEntity = names.mapClassName("intermediary", "net.minecraft.class_1309");
        try {
            Class<?> living = Class.forName(livingEntity);
            FALL_FLY_TICKS = living.getDeclaredField(names.mapFieldName("intermediary", "net.minecraft.class_1309", "field_6239", "I"));
            FALL_FLY_TICKS.setAccessible(true);
            UPDATE_FALL_FLYING = living.getDeclaredMethod(names.mapMethodName("intermediary", "net.minecraft.class_1309", "method_6053", "()V"));
            UPDATE_FALL_FLYING.setAccessible(true);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Could not find LivingEntity.fallFlyTicks / updateFallFlying", e);
        }
    }

    private FabricDevTestSetup() {
    }

    /** Called by every test class first (Fabric creates them before running any test). */
    public static synchronized void init() {
        if (DevTest.hooks == null) {
            DevTest.hooks = new FabricHooks();
        }
    }

    /** Without Advanced Netherite its tests pass at once (Fabric registers every listed test class). */
    public static boolean skipWithoutAdvancedNetherite(GameTestHelper helper) {
        if (DevTest.advancedNetheriteInstalled()) {
            return false;
        }
        ElytraChestplate.LOGGER.info("[TEST] skipped: Advanced Netherite is not installed");
        helper.succeed();
        return true;
    }

    /** One real gliding tick of vanilla's code, with the gliding time set like NeoForge's test sets it. */
    private static void realGlideTick(Player player, int tick) {
        if (!player.isFallFlying()) {
            player.startFallFlying();
        }
        try {
            FALL_FLY_TICKS.setInt(player, tick);
            UPDATE_FALL_FLYING.invoke(player);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    private static final class FabricHooks implements DevTestHooks {
        @Override
        public Player glidingTestPlayer(GameTestHelper helper) {
            return helper.makeMockPlayer(GameType.SURVIVAL);
        }

        /** The real "start gliding" (Player.tryToStartFallFlying), which Fabric API extends for custom elytras. */
        @Override
        public boolean canGlide(Player player, ItemStack chest) {
            if (player.isFallFlying()) {
                player.stopFallFlying();
            }
            return player.tryToStartFallFlying() && EntityElytraEvents.ALLOW.invoker().allowElytraFlight(player);
        }

        /** Vanilla's gliding tick: it stops gliding (clears the flag) when the worn item can't glide. */
        @Override
        public boolean glideTick(Player player, ItemStack chest, int tick) {
            realGlideTick(player, tick);
            return player.isFallFlying();
        }

        @Override
        public void vanillaElytraTick(Player player, ItemStack elytra, int tick) {
            realGlideTick(player, tick);
        }

        @Override
        public boolean usesAdvancedHooks(Item fused) {
            return FabricAdvancedNetheriteTestHooks.usesAdvancedHooks(fused);
        }

        @Override
        public String advancedNetheritePerks(Player player, EnderMan enderman, Phantom phantom, Piglin piglin) {
            return FabricAdvancedNetheriteTestHooks.perks(player, enderman, phantom, piglin);
        }

        @Override
        public List<ConfigSwitch> advancedNetheriteArmorSwitches(Item original) {
            return FabricAdvancedNetheriteTestHooks.armorSwitches(original);
        }
    }
}
