package com.rustercraft.elytrachestplate.devtest;

import com.mojang.authlib.GameProfile;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.player.Player;

import java.util.EnumMap;
import java.util.Map;
import java.util.UUID;

/**
 * DEVELOPMENT ONLY. A pretend survival player (like vanilla's GameTestHelper.makeMockPlayer) that can run one tick of
 * vanilla's own gliding step, LivingEntity.updateFallFlying: the step that checks the player can still glide, and takes
 * durability every second. Since 1.21.2 this is the same code on every loader, so the gliding checks need no hooks.
 * Like a real player's tick, it first runs the game's own "equipment changed" step (collectEquipmentChanges), right
 * after a slot is set and before every gliding tick: that step gives the player the worn items' attributes. Since
 * NeoForge 26.2 whether something can glide is such an attribute (neoforge:gliding_flight); on Forge and Fabric the
 * step changes nothing for gliding.
 */
public final class GlidingTestPlayer extends Player {
    /** What the "equipment changed" step saw last (a real player keeps the same list). */
    private final Map<EquipmentSlot, ItemStack> lastSeen = new EnumMap<>(EquipmentSlot.class);

    public GlidingTestPlayer(Level level) {
        super(level, new GameProfile(UUID.randomUUID(), "gliding-test"));
    }

    @Override
    public void setItemSlot(EquipmentSlot slot, ItemStack stack) {
        super.setItemSlot(slot, stack);
        if (lastSeen != null) { // null while the game's own constructor runs
            applyEquipmentChanges();
        }
    }

    /** The game's own "equipment changed" step, as a real player runs it at the start of each tick. */
    private void applyEquipmentChanges() {
        for (EquipmentSlot slot : EquipmentSlot.VALUES) {
            lastSeen.putIfAbsent(slot, ItemStack.EMPTY);
        }
        Map<EquipmentSlot, ItemStack> changed = collectEquipmentChanges(lastSeen);
        if (changed != null) {
            changed.forEach((slot, stack) -> lastSeen.put(slot, stack.copy()));
        }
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
        applyEquipmentChanges();
        updateFallFlying();
        fallFlyTicks++;
        return isFallFlying();
    }
}
