package com.rustercraft.elytrachestplate.item;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.gameevent.GameEvent;
import net.neoforged.neoforge.common.extensions.IItemExtension;

/**
 * NeoForge's way to let an item glide like an elytra (the same two item methods as Forge 1.20.1). Every elytra
 * chestplate item on NeoForge implements this (NeoForgeElytraChestplateItem, NeoForgeDyeableElytraChestplateItem,
 * AdvancedNetheriteElytraChestplateItem). These replace NeoForge's own versions of the two methods (IItemExtension),
 * which say "can't glide".
 */
public interface NeoForgeElytraFlight extends IItemExtension {
    /** Gliding is always allowed: the fused elytra never breaks. */
    @Override
    default boolean canElytraFly(ItemStack stack, LivingEntity entity) {
        return true;
    }

    /**
     * Called every tick while gliding. The vanilla elytra loses durability here; this one doesn't.
     * Like vanilla, it still makes the gliding "noise" that sculk sensors can hear.
     */
    @Override
    default boolean elytraFlightTick(ItemStack stack, LivingEntity entity, int flightTicks) {
        if (!entity.level().isClientSide && (flightTicks + 1) % 10 == 0) {
            entity.gameEvent(GameEvent.ELYTRA_GLIDE);
        }
        return true;
    }
}
