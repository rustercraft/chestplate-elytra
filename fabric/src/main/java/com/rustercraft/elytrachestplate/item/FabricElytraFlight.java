package com.rustercraft.elytrachestplate.item;

import net.fabricmc.fabric.api.entity.event.v1.FabricElytraItem;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.gameevent.GameEvent;

/**
 * Fabric's way to let an item glide like an elytra (Fabric API). Every elytra chestplate item on Fabric implements
 * this (FabricElytraChestplateItem, FabricDyeableElytraChestplateItem, AdvancedNetheriteFabricElytraChestplateItem).
 * The same as NeoForgeElytraFlight on NeoForge. (Fabric API keeps this for Minecraft 1.21.1; from 1.21.2 vanilla has its own
 * "glider" item setting instead.)
 */
public interface FabricElytraFlight extends FabricElytraItem {
    /**
     * Asked when gliding starts (tickElytra false) and every tick while gliding (tickElytra true). Always yes: the fused
     * elytra never breaks. Unlike Fabric's default (which copies the vanilla elytra), it never loses durability.
     * Like vanilla, it still makes the gliding "noise" that sculk sensors can hear.
     */
    @Override
    default boolean useCustomElytra(LivingEntity entity, ItemStack chestStack, boolean tickElytra) {
        if (tickElytra && !entity.level().isClientSide && (entity.getFallFlyingTicks() + 1) % 10 == 0) {
            entity.gameEvent(GameEvent.ELYTRA_GLIDE);
        }
        return true;
    }
}
