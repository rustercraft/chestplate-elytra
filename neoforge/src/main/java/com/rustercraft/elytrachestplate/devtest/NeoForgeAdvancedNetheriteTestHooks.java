package com.rustercraft.elytrachestplate.devtest;

import com.autovw.advancednetherite.api.impl.IAdvancedHooks;
import com.autovw.advancednetherite.core.util.ModTags;
import com.rustercraft.elytrachestplate.compat.advancednetherite.AdvancedNetheriteElytraChestplateItem;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.monster.Enderman;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.EndermanAngerEvent;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;

import java.util.List;

/**
 * DEVELOPMENT ONLY. The NeoForge test answers that use Advanced Netherite's own classes. Only loaded when a test with
 * Advanced Netherite installed asks for them.
 */
final class NeoForgeAdvancedNetheriteTestHooks {
    private NeoForgeAdvancedNetheriteTestHooks() {
    }

    static boolean usesAdvancedHooks(Item fused) {
        return fused instanceof AdvancedNetheriteElytraChestplateItem && fused instanceof IAdvancedHooks;
    }

    /**
     * Asks the same NeoForge events Advanced Netherite listens to for Endermen and Phantoms, and vanilla's own question
     * for Piglins (since 2.4.0 Advanced Netherite calms Piglins with vanilla's minecraft:piglin_safe_armor tag). The
     * player wears only the chestplate being tested.
     */
    static String perks(Player player, Enderman enderman, Phantom phantom, Piglin piglin) {
        boolean endermen = NeoForge.EVENT_BUS.post(new EndermanAngerEvent(enderman, player)).isCanceled();
        LivingChangeTargetEvent phantomEvent = NeoForge.EVENT_BUS.post(
                new LivingChangeTargetEvent(phantom, player, LivingChangeTargetEvent.LivingTargetType.MOB_TARGET));
        boolean phantoms = phantomEvent.isCanceled() || phantomEvent.getNewAboutToBeSetTarget() == null;
        boolean piglins = PiglinAi.isWearingSafeArmor(player);
        return (endermen ? "E" : "-") + (phantoms ? "P" : "-") + (piglins ? "G" : "-");
    }

    /**
     * What Advanced Netherite says for this tier: Endermen, Phantoms, Piglins. Since its 1.21.1 versions this comes from its
     * item tags (a data pack can change them), not from a config file, so the test can read but not flip them.
     */
    static List<DevTestHooks.ConfigSwitch> armorSwitches(Item original) {
        return List.of(ModTags.PACIFY_ENDERMEN_ARMOR, ModTags.PACIFY_PHANTOMS_ARMOR, ModTags.PACIFY_PIGLINS_ARMOR).stream()
                .<DevTestHooks.ConfigSwitch>map(tag -> new TagSwitch(tag, original)).toList();
    }

    private record TagSwitch(TagKey<Item> tag, Item original) implements DevTestHooks.ConfigSwitch {
        @Override
        public boolean get() {
            return new ItemStack(original).is(tag);
        }

        @Override
        public boolean canSet() {
            return false;
        }

        @Override
        public void set(boolean value) {
            throw new UnsupportedOperationException("Advanced Netherite's perk tags can't be changed while the game runs");
        }
    }
}
