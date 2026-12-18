package com.rustercraft.elytrachestplate.devtest;

import com.rustercraft.elytrachestplate.ElytraChestplateMod;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.BuiltInPackSource;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import net.neoforged.neoforge.resource.JarContentsPackResources;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * DEVELOPMENT ONLY (this whole devtest folder is left out of the mod jar, see build.gradle).
 * Registers the automatic tests the Minecraft 1.21.5+ way, and gives the shared checks (common/src/devtest) the
 * NeoForge answers. Each test is two registrations with the same name, e.g. elytrachestplate:vanilla_fusion_unchanged:
 * - a "test function" (the code: a check from CoreGameTests, AdvancementGameTests or AdvancedNetheriteGameTests),
 * - a "test instance" (which function, in which test area, how long it may take), in RegisterGameTestsEvent.
 * The Advanced Netherite tests are only added when it is installed, so without it their classes are never loaded.
 * Also switches on the test data pack (devtest resources, devtest_datapacks/othermod_trims) in every dev world.
 * Run: gradlew :neoforge:runGameTestServer [-PwithAdvancedNetherite] [-PwithToolTrims]
 */
@EventBusSubscriber(modid = ElytraChestplateMod.MODID)
public final class DevTestSetup {
    /** At most 5 seconds per test (they all finish in their first tick). */
    private static final int MAX_TICKS = 100;

    static {
        DevTest.hooks = new NeoForgeHooks();
        if (FMLEnvironment.getDist().isClient()) {
            ClientSelfTest.hooks = () -> AdvancedNetheriteClientChecks.run();
        }
    }

    private DevTestSetup() {
    }

    /** All tests, by name (without the namespace). */
    private static Map<String, Consumer<GameTestHelper>> tests() {
        Map<String, Consumer<GameTestHelper>> tests = new LinkedHashMap<>();
        tests.putAll(CoreGameTests.TESTS);
        tests.putAll(AdvancementGameTests.TESTS);
        if (ModList.get().isLoaded("advancednetherite")) {
            tests.putAll(AdvancedNetheriteGameTests.TESTS);
        }
        return tests;
    }

    private static Identifier id(String name) {
        return Identifier.fromNamespaceAndPath(ElytraChestplateMod.MODID, name);
    }

    @SubscribeEvent
    public static void onRegister(RegisterEvent event) {
        event.register(Registries.TEST_FUNCTION, helper -> tests().forEach((name, test) -> helper.register(id(name), test)));
    }

    @SubscribeEvent
    public static void onRegisterGameTests(RegisterGameTestsEvent event) {
        // No special setup (weather, time, game rules) needed: an empty environment.
        Holder<TestEnvironmentDefinition> environment = event.registerEnvironment(id("default"));
        for (String name : tests().keySet()) {
            event.registerTest(id(name), new FunctionGameTestInstance(ResourceKey.create(Registries.TEST_FUNCTION, id(name)),
                    new TestData<>(environment, DevTest.EMPTY, MAX_TICKS, 0, true)));
        }
    }

    /** The test data pack: always on (can't be switched off) in every world of a development run. */
    @SubscribeEvent
    public static void onAddPackFinders(AddPackFindersEvent event) {
        if (event.getPackType() != PackType.SERVER_DATA) {
            return;
        }
        PackLocationInfo info = new PackLocationInfo(ElytraChestplateMod.MODID + ":devtest_othermod_trims",
                Component.literal("Elytra Chestplate tests: other mod's trims"), PackSource.BUILT_IN, Optional.empty());
        Pack pack = Pack.readMetaAndCreate(info, BuiltInPackSource.fromName(location -> new JarContentsPackResources(location,
                        ModList.get().getModFileById(ElytraChestplateMod.MODID).getFile().getContents(), DevTest.OTHER_MOD_PACK)),
                PackType.SERVER_DATA, new PackSelectionConfig(true, Pack.Position.TOP, true));
        if (pack != null) {
            event.addRepositorySource(consumer -> consumer.accept(pack));
        } else {
            com.rustercraft.elytrachestplate.ElytraChestplate.LOGGER.error("[TEST] could not load the test data pack {}", DevTest.OTHER_MOD_PACK);
        }
    }

    /** NeoForge: Advanced Netherite's own events and tags (gliding is vanilla's own since 1.21.2, see GlidingTestPlayer). */
    private static final class NeoForgeHooks implements DevTestHooks {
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
}
