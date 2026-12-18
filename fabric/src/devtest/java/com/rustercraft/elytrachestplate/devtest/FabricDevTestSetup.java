package com.rustercraft.elytrachestplate.devtest;

import com.rustercraft.elytrachestplate.ElytraChestplate;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.fabricmc.fabric.api.resource.v1.pack.PackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * DEVELOPMENT ONLY (the devtest mod, listed in its fabric.mod.json as "main"). Registers the game tests, gives the
 * shared checks the Fabric answers (DevTest.hooks) and switches on the test data pack.
 *
 * The tests are registered the vanilla way, which works the same in a development run and in a real Fabric or Quilt
 * game: each check is a test function elytrachestplate:[name] (registered here, from the same lists NeoForge uses:
 * CoreGameTests, AdvancementGameTests, AdvancedNetheriteGameTests), and each has a test instance file
 * data/elytrachestplate/test_instance/[name].json in this mod (the empty structure elytrachestplate:devtest/empty,
 * at most 100 ticks, in the empty environment elytrachestplate:default: the same as NeoForge's DevTestSetup).
 * Fabric API's own @GameTest annotation is not used: its released jar can't be read outside a development run (its
 * "rotation" default is stored under Fabric's runtime name, which Java can't find), so it would fail on a real server.
 * Fabric API's game test module (fabric-gametest-api-v1) still runs the tests: -Dfabric-api.gametest.
 */
public final class FabricDevTestSetup implements ModInitializer {
    private static final String DEVTEST_MOD = ElytraChestplate.MODID + "-devtest";
    private static final String TEST_INSTANCES = "data/" + ElytraChestplate.MODID + "/test_instance";
    /**
     * The test data pack (a fake trim pattern and trim material from "another mod"). Fabric only loads built-in packs
     * from resourcepacks/[name] in a mod's jar, so the devtest build copies DevTest.OTHER_MOD_PACK there (fabric/build.gradle).
     * The pack's id is the same as on NeoForge: elytrachestplate:devtest_othermod_trims.
     */
    private static final String OTHER_MOD_PACK_NAME = "devtest_othermod_trims";

    @Override
    public void onInitialize() {
        DevTest.hooks = new FabricHooks();
        ModContainer devtest = FabricLoader.getInstance().getModContainer(DEVTEST_MOD).orElseThrow();

        Map<String, Consumer<GameTestHelper>> tests = new LinkedHashMap<>();
        tests.putAll(CoreGameTests.TESTS);
        tests.putAll(AdvancementGameTests.TESTS);
        // Always registered (the test instance files are fixed): without Advanced Netherite they pass at once.
        AdvancedNetheriteGameTests.TESTS.forEach((name, test) -> tests.put(name, helper -> {
            if (!skipWithoutAdvancedNetherite(helper)) {
                test.accept(helper);
            }
        }));
        checkTestInstanceFiles(devtest, tests.keySet());
        tests.forEach((name, test) -> Registry.register(BuiltInRegistries.TEST_FUNCTION,
                Identifier.fromNamespaceAndPath(ElytraChestplate.MODID, name), test));

        // Always on (can't be switched off) in every world of a development run, like on NeoForge.
        boolean added = ResourceLoader.registerBuiltinPack(Identifier.fromNamespaceAndPath(ElytraChestplate.MODID, OTHER_MOD_PACK_NAME),
                devtest, Component.literal("Elytra Chestplate tests: other mod's trims"), PackActivationType.ALWAYS_ENABLED);
        if (!added) {
            ElytraChestplate.LOGGER.error("[TEST] could not load the test data pack {}", DevTest.OTHER_MOD_PACK);
        }
    }

    /** Every test needs its test instance file, and every file its test: stop at once if one is missing. */
    private static void checkTestInstanceFiles(ModContainer devtest, Set<String> tests) {
        Path folder = devtest.findPath(TEST_INSTANCES).orElseThrow(() -> new IllegalStateException("[TEST] no " + TEST_INSTANCES + " folder"));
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

    /** Without Advanced Netherite its tests pass at once (Fabric's test list is fixed). */
    private static boolean skipWithoutAdvancedNetherite(GameTestHelper helper) {
        if (DevTest.advancedNetheriteInstalled()) {
            return false;
        }
        ElytraChestplate.LOGGER.info("[TEST] skipped: Advanced Netherite is not installed");
        helper.succeed();
        return true;
    }

    /** Fabric: Advanced Netherite's own mixins and tags (gliding is vanilla's own since 1.21.2, see GlidingTestPlayer). */
    private static final class FabricHooks implements DevTestHooks {
        @Override
        public boolean usesAdvancedHooks(Item fused) {
            return FabricAdvancedNetheriteTestHooks.usesAdvancedHooks(fused);
        }

        @Override
        public String advancedNetheritePerks(Player player, EnderMan enderman, Phantom phantom, Piglin piglin) {
            return FabricAdvancedNetheriteTestHooks.perks(player, enderman, phantom, piglin);
        }

        @Override
        public List<ConfigSwitch> advancedNetheriteArmorSwitches(Item original) {
            return FabricAdvancedNetheriteTestHooks.armorSwitches(original);
        }
    }
}
