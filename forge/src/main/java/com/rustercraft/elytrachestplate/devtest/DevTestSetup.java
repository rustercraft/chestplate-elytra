package com.rustercraft.elytrachestplate.devtest;

import com.rustercraft.elytrachestplate.ElytraChestplateMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraftforge.event.AddPackFindersEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.registries.RegisterEvent;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * DEVELOPMENT ONLY (this whole devtest folder, and the test instance files, are left out of the mod jar, see build.gradle).
 * Registers the automatic tests and gives the shared checks (common/src/devtest) the Forge answers.
 *
 * Forge 61 has a @GameTest annotation (net.minecraftforge.gametest), but nothing in Forge 61.2.4 reads it, and it has no
 * event to add tests. So the tests are registered the vanilla way, like on Fabric: each check is a test function
 * elytrachestplate:[name] (registered here, from the same lists NeoForge uses: CoreGameTests, AdvancementGameTests), and
 * each has a test instance file data/elytrachestplate/test_instance/[name].json (the empty structure
 * elytrachestplate:devtest/empty, at most 100 ticks, in the empty environment elytrachestplate:default: the same as
 * NeoForge's DevTestSetup). Advanced Netherite has no Forge version for 1.21.11, so its tests are not registered.
 * Also switches on the test data pack (devtest resources, devtest_datapacks/othermod_trims) in every dev world.
 * Run: gradlew :forge:runGameTestServer [-PwithToolTrims]
 */
@Mod.EventBusSubscriber(modid = ElytraChestplateMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class DevTestSetup {
    private static final String TEST_INSTANCES = "data/" + ElytraChestplateMod.MODID + "/test_instance";

    static {
        DevTest.hooks = new ForgeHooks();
        if (FMLEnvironment.dist.isClient()) {
            // Only used with Advanced Netherite installed, which can't happen on Forge 1.21.11.
            ClientSelfTest.hooks = () -> {
            };
        }
    }

    private DevTestSetup() {
    }

    /** All tests, by name (without the namespace). */
    private static Map<String, Consumer<GameTestHelper>> tests() {
        Map<String, Consumer<GameTestHelper>> tests = new LinkedHashMap<>();
        tests.putAll(CoreGameTests.TESTS);
        tests.putAll(AdvancementGameTests.TESTS);
        return tests;
    }

    private static Identifier id(String name) {
        return Identifier.fromNamespaceAndPath(ElytraChestplateMod.MODID, name);
    }

    @SubscribeEvent
    public static void onRegister(RegisterEvent event) {
        if (event.getRegistryKey().equals(Registries.TEST_FUNCTION)) {
            Map<String, Consumer<GameTestHelper>> tests = tests();
            checkTestInstanceFiles(tests.keySet());
            event.register(Registries.TEST_FUNCTION, helper -> tests.forEach((name, test) -> helper.register(id(name), test)));
        }
    }

    /** Every test needs its test instance file, and every file its test: stop at once if one is missing. */
    private static void checkTestInstanceFiles(Set<String> tests) {
        Path folder = modFile(TEST_INSTANCES);
        Set<String> files;
        try (Stream<Path> list = Files.list(folder)) {
            files = list.map(path -> path.getFileName().toString())
                    .filter(name -> name.endsWith(".json"))
                    .map(name -> name.substring(0, name.length() - ".json".length()))
                    .collect(Collectors.toCollection(TreeSet::new));
        } catch (IOException e) {
            throw new IllegalStateException("[TEST] could not list " + TEST_INSTANCES, e);
        }
        if (!files.equals(new TreeSet<>(tests))) {
            Set<String> noFile = new TreeSet<>(tests);
            noFile.removeAll(files);
            Set<String> noTest = new TreeSet<>(files);
            noTest.removeAll(tests);
            throw new IllegalStateException("[TEST] test instance files don't match the tests: tests without a file " + noFile
                    + ", files without a test " + noTest);
        }
    }

    private static Path modFile(String path) {
        return ModList.get().getModFileById(ElytraChestplateMod.MODID).getFile().findResource(path.split("/"));
    }

    /** The test data pack: always on (can't be switched off) in every world of a development run. (Forge's main bus.) */
    @Mod.EventBusSubscriber(modid = ElytraChestplateMod.MODID)
    public static final class Packs {
        private Packs() {
        }

        @SubscribeEvent
        public static void onAddPackFinders(AddPackFindersEvent event) {
            if (event.getPackType() != PackType.SERVER_DATA) {
                return;
            }
            Path path = modFile(DevTest.OTHER_MOD_PACK);
            PackLocationInfo info = new PackLocationInfo(ElytraChestplateMod.MODID + ":devtest_othermod_trims",
                    Component.literal("Elytra Chestplate tests: other mod's trims"), PackSource.BUILT_IN, Optional.empty());
            Pack pack = Pack.readMetaAndCreate(info, new PathPackResources.PathResourcesSupplier(path), PackType.SERVER_DATA,
                    new PackSelectionConfig(true, Pack.Position.TOP, true));
            if (pack != null) {
                event.addRepositorySource(consumer -> consumer.accept(pack));
            } else {
                ElytraChestplateMod.LOGGER.error("[TEST] could not load the test data pack {}", path);
            }
        }
    }

    /** Forge 1.21.11: no Advanced Netherite, so these are never asked (gliding is vanilla's own, see GlidingTestPlayer). */
    private static final class ForgeHooks implements DevTestHooks {
        @Override
        public boolean usesAdvancedHooks(Item fused) {
            throw new UnsupportedOperationException("Advanced Netherite has no Forge version for 1.21.11");
        }

        @Override
        public String advancedNetheritePerks(Player player, EnderMan enderman, Phantom phantom, Piglin piglin) {
            throw new UnsupportedOperationException("Advanced Netherite has no Forge version for 1.21.11");
        }

        @Override
        public List<ConfigSwitch> advancedNetheriteArmorSwitches(Item original) {
            throw new UnsupportedOperationException("Advanced Netherite has no Forge version for 1.21.11");
        }
    }
}
