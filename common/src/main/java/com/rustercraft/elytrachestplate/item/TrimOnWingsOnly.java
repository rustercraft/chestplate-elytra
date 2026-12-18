package com.rustercraft.elytrachestplate.item;

/**
 * Marks an elytra chestplate whose armor trim is drawn only on the wings, not on the chestplate body on the player
 * (the Advanced Netherite ones: their chestplate pictures already have a lot of detail).
 * The trim is still saved on the item, so it shows in the tooltip and can be changed at the smithing table.
 * Each loader skips the body trim in its own way (Forge: TrimOnWingsOnlyExtensions, Fabric: HumanoidArmorLayerMixin).
 */
public interface TrimOnWingsOnly {
}
