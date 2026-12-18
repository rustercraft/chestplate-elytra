package com.rustercraft.elytrachestplate.devtest;

import com.rustercraft.elytrachestplate.ElytraChestplateMod;
import com.rustercraft.elytrachestplate.client.TrimOnWingsOnlyExtensions;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.Model;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

import java.util.List;

/**
 * DEVELOPMENT ONLY (this whole devtest folder is left out of the mod jar, see build.gradle).
 * Registers the automatic tests and gives the shared checks (common/src/devtest) the NeoForge answers.
 * The Advanced Netherite tests are only added when it is installed, so without it their classes are never loaded.
 * Run: gradlew :neoforge:runGameTestServer   or   gradlew :neoforge:runGameTestServer -PwithAdvancedNetherite
 */
@EventBusSubscriber(modid = ElytraChestplateMod.MODID)
public final class DevTestSetup {
    static {
        DevTest.hooks = new NeoForgeHooks();
        if (FMLEnvironment.dist.isClient()) {
            ClientSelfTest.hooks = new NeoForgeClientHooks();
        }
    }

    private DevTestSetup() {
    }

    @SubscribeEvent
    public static void onRegisterGameTests(RegisterGameTestsEvent event) {
        // CoreGameTests and AdvancementGameTests are found by themselves (they have @GameTestHolder).
        // This one has no @GameTestHolder on purpose.
        if (ModList.get().isLoaded("advancednetherite")) {
            event.register(AdvancedNetheriteGameTests.class);
        }
    }

    /** NeoForge: gliding through NeoForge's own item methods, exactly what NeoForge calls while a player glides. */
    private static final class NeoForgeHooks implements DevTestHooks {
        @Override
        public Player glidingTestPlayer(GameTestHelper helper) {
            return helper.makeMockPlayer(GameType.SURVIVAL);
        }

        @Override
        public boolean canGlide(Player player, ItemStack chest) {
            return chest.canElytraFly(player);
        }

        @Override
        public boolean glideTick(Player player, ItemStack chest, int tick) {
            return chest.elytraFlightTick(player, tick);
        }

        @Override
        public void vanillaElytraTick(Player player, ItemStack elytra, int tick) {
            elytra.elytraFlightTick(player, tick);
        }

        @Override
        public boolean usesAdvancedHooks(Item fused) {
            return NeoForgeAdvancedNetheriteTestHooks.usesAdvancedHooks(fused);
        }

        @Override
        public String advancedNetheritePerks(Player player, EnderMan enderman, Phantom phantom, Piglin piglin) {
            return NeoForgeAdvancedNetheriteTestHooks.perks(player, enderman, phantom, piglin);
        }

        @Override
        public List<ConfigSwitch> advancedNetheriteArmorSwitches(Item original) {
            return NeoForgeAdvancedNetheriteTestHooks.armorSwitches(original);
        }
    }

    private static final class NeoForgeClientHooks implements ClientDevTestHooks {
        @Override
        public boolean trimOnWingsOnly(Item item) {
            return IClientItemExtensions.of(item) == TrimOnWingsOnlyExtensions.INSTANCE;
        }

        @Override
        public Model bodyArmorModel(Item item, HumanoidModel<LivingEntity> original) {
            return IClientItemExtensions.of(item).getGenericArmorModel(Minecraft.getInstance().player, new ItemStack(item), EquipmentSlot.CHEST, original);
        }

        @Override
        public void advancedNetheriteClientChecks() {
            AdvancedNetheriteClientChecks.run();
        }
    }
}
