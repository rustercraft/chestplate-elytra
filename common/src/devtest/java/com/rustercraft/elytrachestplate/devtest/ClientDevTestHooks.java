package com.rustercraft.elytrachestplate.devtest;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.Model;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;

/**
 * DEVELOPMENT ONLY. The few things the shared client self-test needs that work differently on each loader.
 */
public interface ClientDevTestHooks {
    /** True for chestplates whose trim the loader draws only on the wings (the Advanced Netherite elytra chestplates). */
    boolean trimOnWingsOnly(Item item);

    /**
     * The model the loader draws this worn chestplate's body with (given the normal armor model), so the test can count
     * what the armor pass and the trim pass draw.
     */
    Model bodyArmorModel(Item item, HumanoidModel<LivingEntity> original);

    /** The checks that need Advanced Netherite's client config (only called when it is installed). */
    void advancedNetheriteClientChecks();
}
