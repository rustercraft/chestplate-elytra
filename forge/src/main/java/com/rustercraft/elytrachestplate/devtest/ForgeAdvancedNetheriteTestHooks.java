package com.rustercraft.elytrachestplate.devtest;

import com.autovw.advancednetherite.api.impl.IAdvancedHooks;
import com.autovw.advancednetherite.config.Config;
import com.rustercraft.elytrachestplate.compat.advancednetherite.AdvancedNetheriteElytraChestplateItem;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.EnderManAngerEvent;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;

import java.util.List;

/**
 * DEVELOPMENT ONLY. The Forge test answers that use Advanced Netherite's own classes. Only loaded when a test with
 * Advanced Netherite installed asks for them.
 */
final class ForgeAdvancedNetheriteTestHooks {
    private ForgeAdvancedNetheriteTestHooks() {
    }

    static boolean usesAdvancedHooks(Item fused) {
        return fused instanceof AdvancedNetheriteElytraChestplateItem && fused instanceof IAdvancedHooks;
    }

    /** Asks the same Forge events Advanced Netherite listens to (the player wears only the chestplate being tested). */
    static String perks(Player player, EnderMan enderman, Phantom phantom, Piglin piglin) {
        boolean endermen = MinecraftForge.EVENT_BUS.post(new EnderManAngerEvent(enderman, player));
        LivingChangeTargetEvent phantomEvent = new LivingChangeTargetEvent(phantom, player, LivingChangeTargetEvent.LivingTargetType.MOB_TARGET);
        MinecraftForge.EVENT_BUS.post(phantomEvent);
        boolean phantoms = phantomEvent.isCanceled() || phantomEvent.getNewTarget() == null;
        boolean piglins = MinecraftForge.EVENT_BUS.post(new LivingChangeTargetEvent(piglin, player, LivingChangeTargetEvent.LivingTargetType.MOB_TARGET));
        return (endermen ? "E" : "-") + (phantoms ? "P" : "-") + (piglins ? "G" : "-");
    }

    /** The Advanced Netherite config switches for this tier: Endermen, Phantoms, Piglins. */
    static List<DevTestHooks.ConfigSwitch> armorSwitches(Item original) {
        String tier = ((ArmorItem) original).getMaterial().getName();
        List<ForgeConfigSpec.BooleanValue> values = switch (tier) {
            case "advancednetherite:netherite_iron" -> List.of(Config.ArmorConfig.ironEndermanPassiveArmor,
                    Config.ArmorConfig.ironPhantomPassiveArmor, Config.ArmorConfig.ironPiglinPassiveArmor);
            case "advancednetherite:netherite_gold" -> List.of(Config.ArmorConfig.goldEndermanPassiveArmor,
                    Config.ArmorConfig.goldPhantomPassiveArmor, Config.ArmorConfig.goldPiglinPassiveArmor);
            case "advancednetherite:netherite_emerald" -> List.of(Config.ArmorConfig.emeraldEndermanPassiveArmor,
                    Config.ArmorConfig.emeraldPhantomPassiveArmor, Config.ArmorConfig.emeraldPiglinPassiveArmor);
            case "advancednetherite:netherite_diamond" -> List.of(Config.ArmorConfig.diamondEndermanPassiveArmor,
                    Config.ArmorConfig.diamondPhantomPassiveArmor, Config.ArmorConfig.diamondPiglinPassiveArmor);
            default -> throw new IllegalStateException("unknown tier " + tier);
        };
        return values.stream().<DevTestHooks.ConfigSwitch>map(value -> new DevTestHooks.ConfigSwitch() {
            @Override
            public boolean get() {
                return value.get();
            }

            @Override
            public boolean canSet() {
                return true;
            }

            @Override
            public void set(boolean on) {
                value.set(on);
            }
        }).toList();
    }
}
