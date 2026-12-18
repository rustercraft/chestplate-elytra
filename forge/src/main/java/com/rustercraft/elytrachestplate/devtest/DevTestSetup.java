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
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.event.RegisterGameTestsEvent;

import java.util.List;

/**
 * DEVELOPMENT ONLY (this whole devtest folder is left out of the mod jar, see build.gradle).
 * Registers the automatic tests and gives the shared checks (common/src/devtest) the Forge answers.
 * The Advanced Netherite tests are only added when it is installed, so without it their classes are never loaded.
 * Run: gradlew :forge:runGameTestServer   or   gradlew :forge:runGameTestServer -PwithAdvancedNetherite
 */
@Mod.EventBusSubscriber(modid = ElytraChestplateMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class DevTestSetup {
    static {
        DevTest.hooks = new ForgeHooks();
        if (FMLEnvironment.dist.isClient()) {
            ClientSelfTest.hooks = new ForgeClientHooks();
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

    /** Forge: gliding through Forge's own item methods, exactly what Forge calls while a player glides. */
    private static final class ForgeHooks implements DevTestHooks {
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
            return ForgeAdvancedNetheriteTestHooks.usesAdvancedHooks(fused);
        }

        @Override
        public String advancedNetheritePerks(Player player, EnderMan enderman, Phantom phantom, Piglin piglin) {
            return ForgeAdvancedNetheriteTestHooks.perks(player, enderman, phantom, piglin);
        }

        @Override
        public List<ConfigSwitch> advancedNetheriteArmorSwitches(Item original) {
            return ForgeAdvancedNetheriteTestHooks.armorSwitches(original);
        }
    }

    private static final class ForgeClientHooks implements ClientDevTestHooks {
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
