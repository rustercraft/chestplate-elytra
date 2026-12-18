package com.rustercraft.elytrachestplate.devtest;

import com.autovw.advancednetherite.api.impl.IAdvancedHooks;
import com.autovw.advancednetherite.core.util.ModTags;
import com.rustercraft.elytrachestplate.compat.advancednetherite.AdvancedNetheriteFabricElytraChestplateItem;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.MappingResolver;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import net.minecraft.world.entity.player.Player;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import java.lang.reflect.Method;
import java.util.List;

/**
 * DEVELOPMENT ONLY. The Fabric test answers that use Advanced Netherite's own classes. Only loaded when a test with
 * Advanced Netherite installed asks for them.
 *
 * On Fabric, Advanced Netherite calms mobs by changing three vanilla methods (its mixins). So the perks are asked from
 * those same vanilla methods: Enderman "is the player looking at me", Phantom's tick (it drops its target), and
 * "is the player wearing gold" for Piglins.
 */
final class FabricAdvancedNetheriteTestHooks {
    private static final Method IS_LOOKING_AT_ME;

    static {
        MappingResolver names = FabricLoader.getInstance().getMappingResolver();
        try {
            IS_LOOKING_AT_ME = EnderMan.class.getDeclaredMethod(
                    names.mapMethodName("intermediary", "net.minecraft.class_1560", "method_7026", "(Lnet/minecraft/class_1657;)Z"), Player.class);
            IS_LOOKING_AT_ME.setAccessible(true);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Could not find EnderMan.isLookingAtMe", e);
        }
    }

    private FabricAdvancedNetheriteTestHooks() {
    }

    static boolean usesAdvancedHooks(Item fused) {
        return fused instanceof AdvancedNetheriteFabricElytraChestplateItem && fused instanceof IAdvancedHooks;
    }

    static String perks(Player player, EnderMan enderman, Phantom phantom, Piglin piglin) {
        // Endermen: stand 1 block in front of it, eyes level with its eyes, looking straight at it.
        Vec3 eyes = enderman.getEyePosition();
        player.setPos(eyes.x, eyes.y - player.getEyeHeight(), eyes.z - 1.0);
        player.setYRot(0); // facing +Z, towards the Enderman
        player.setXRot(0);
        boolean endermen;
        try {
            endermen = !(boolean) IS_LOOKING_AT_ME.invoke(enderman, player);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }

        // Phantoms: aim it at the player, let it think for one tick, see if it gave up.
        phantom.setLastHurtByMob(null);
        phantom.setTarget(player);
        phantom.tick();
        boolean phantoms = phantom.getTarget() == null;

        // Piglins: armor that "counts as gold" keeps them calm.
        boolean piglins = PiglinAi.isWearingGold(player);
        return (endermen ? "E" : "-") + (phantoms ? "P" : "-") + (piglins ? "G" : "-");
    }

    /**
     * What Advanced Netherite says for this tier: Endermen, Phantoms, Piglins. In its 1.21.1 versions this comes from its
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
