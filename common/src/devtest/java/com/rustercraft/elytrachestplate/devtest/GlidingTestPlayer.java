package com.rustercraft.elytrachestplate.devtest;

import com.mojang.authlib.GameProfile;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.player.Player;

import java.util.UUID;

/**
 * DEVELOPMENT ONLY. A pretend survival player (like vanilla's GameTestHelper.makeMockPlayer) that can run one tick of
 * vanilla's own gliding step, LivingEntity.updateFallFlying: the step that checks the player can still glide, and takes
 * durability every second. Since 1.21.2 this is the same code on every loader, so the gliding checks need no hooks.
 */
public final class GlidingTestPlayer extends Player {
    public GlidingTestPlayer(Level level) {
        super(level, new GameProfile(UUID.randomUUID(), "gliding-test"));
    }

    @Override
    public GameType gameMode() {
        return GameType.SURVIVAL;
    }

    @Override
    public boolean isClientAuthoritative() {
        return false;
    }

    /** Whether this player could start gliding now (what pressing jump in the air asks). */
    public boolean canStartGliding() {
        return canGlide();
    }

    /** One gliding tick, exactly as the game runs it. Returns false if gliding stopped. */
    public boolean glideTick() {
        if (!isFallFlying()) {
            return false;
        }
        updateFallFlying();
        fallFlyTicks++;
        return isFallFlying();
    }
}
