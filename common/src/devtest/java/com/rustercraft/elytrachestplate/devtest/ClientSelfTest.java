package com.rustercraft.elytrachestplate.devtest;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.rustercraft.elytrachestplate.ElytraChestplate;
import com.rustercraft.elytrachestplate.client.WingTrimOverlays;
import com.rustercraft.elytrachestplate.compat.FusedChestplates;
import com.rustercraft.elytrachestplate.item.ElytraChestplateItem;
import com.rustercraft.elytrachestplate.item.FusedElytraChestplateItem;
import com.rustercraft.elytrachestplate.registry.ModItems;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.AccessibilityOnboardingScreen;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.SpriteCoordinateExpander;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;

/**
 * DEVELOPMENT ONLY (never in a released jar). Only does something with:
 * gradlew :neoforge:runClient -PselfTest [-PwithAdvancedNetherite] (NeoForge). Loader-neutral: each loader calls onClientTick() at the end of
 * every client tick and sets HOOKS first.
 * Plays the game by itself: checks icons and wing pictures on the title screen, makes a flat test world, checks tooltips,
 * puts each elytra chestplate on (with a gold coast trim) and takes screenshots of the wings, glides with each one
 * for real and checks it lost no durability, then writes run/selftest_results.txt and closes the game.
 */
public final class ClientSelfTest {
    /** The loader's answers to the loader-specific questions (set by the loader before the game starts ticking). */
    public static ClientDevTestHooks hooks;

    public static final boolean ENABLED = "true".equals(System.getProperty("elytrachestplate.selftest"));
    private static final String[] TRIM_MATERIALS = {"quartz", "iron", "netherite", "redstone", "copper", "gold", "emerald", "diamond", "lapis", "amethyst"};
    /** The 16 patterns with their own wing drawing, and flow and bolt (new in 1.21: the simple wing pattern until drawn). */
    private static final String[] TRIM_PATTERNS = {"coast", "dune", "eye", "host", "raiser", "rib", "sentry", "shaper", "silence", "snout", "spire",
            "tide", "vex", "ward", "wayfinder", "wild", "flow", "bolt"};
    /** A gold coast trim, in the item command format of Minecraft 1.20.5 and newer (item components). */
    private static final String TRIM_NBT = "[minecraft:trim={pattern:\"minecraft:coast\",material:\"minecraft:gold\"}]";

    private static final List<String> RESULTS = new ArrayList<>();
    private static final List<BooleanSupplier> STEPS = new ArrayList<>();
    private static boolean started;
    private static int wait;
    private static int failures;

    private ClientSelfTest() {
    }

    /** Call at the end of every client tick. */
    public static void onClientTick() {
        if (!ENABLED) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (!started) {
            // A brand-new run folder (no options.txt) first shows Minecraft's accessibility screen instead of the title
            // screen: say "done" to it the way its own button does, so the test doesn't wait forever.
            if (mc.screen instanceof AccessibilityOnboardingScreen && mc.getOverlay() == null) {
                mc.options.onboardAccessibility = false;
                mc.options.save();
                mc.setScreen(new TitleScreen(true));
                return;
            }
            // Also wait for the loading screen to finish: the title screen can already be there behind it, while the
            // textures and models are still loading.
            if (mc.screen instanceof TitleScreen && mc.getOverlay() == null) {
                started = true;
                planSteps();
            }
            return;
        }
        if (wait > 0) {
            wait--;
            return;
        }
        if (!STEPS.isEmpty()) {
            try {
                if (STEPS.get(0).getAsBoolean()) {
                    STEPS.remove(0);
                }
            } catch (RuntimeException e) {
                fail("step crashed: " + e);
                ElytraChestplate.LOGGER.error("[SELFTEST] step crashed", e);
                STEPS.remove(0);
            }
        }
    }

    // ---------------------------------------------------------------------------------------------------------------

    private static void planSteps() {
        Minecraft mc = Minecraft.getInstance();
        List<Item> all = allElytraChestplates();
        List<Item> fused = FusedChestplates.all().stream().map(FusedChestplates.Entry::fused).toList();
        result(true, "Advanced Netherite installed: " + DevTest.advancedNetheriteInstalled() + ", elytra versions: " + fused.size());

        step(() -> {
            titleScreenChecks(all);
            return true;
        });
        step(() -> {
            LevelSettings settings = new LevelSettings("selftest", GameType.SURVIVAL, false, Difficulty.PEACEFUL, true, new GameRules(),
                    WorldDataConfiguration.DEFAULT);
            mc.createWorldOpenFlows().createFreshLevel("selftest-" + System.currentTimeMillis(), settings, new WorldOptions(1L, false, false),
                    registries -> registries.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(WorldPresets.FLAT).value().createWorldDimensions(),
                    mc.screen);
            return true;
        });
        step(() -> mc.level != null && mc.player != null && mc.screen == null);
        pause(60);
        step(() -> {
            command("gamerule doDaylightCycle false");
            command("gamerule doWeatherCycle false");
            command("time set noon");
            command("effect give @p minecraft:resistance infinite 255 true");
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            return true;
        });
        // Tooltips need a loaded world: since 1.21, Advanced Netherite decides its perks (and so its tooltip) with item
        // tags, and item tags only exist once a world is loaded.
        step(() -> {
            tooltipChecks(all);
            if (DevTest.advancedNetheriteInstalled()) {
                hooks.advancedNetheriteClientChecks();
            }
            return true;
        });

        // Icons in the hotbar: every elytra chestplate, plain, then the Advanced Netherite ones with a gold trim.
        step(() -> {
            mc.options.hideGui = false;
            command("clear @p");
            command("tp @p 0.5 -60 0.5 180 20");
            for (int i = 0; i < all.size() && i < 9; i++) {
                command("item replace entity @p hotbar." + i + " with " + id(all.get(i)));
            }
            return true;
        });
        pause(30);
        step(() -> screenshot("icons_plain.png"));
        step(() -> {
            for (int i = 0; i < 9; i++) {
                command("item replace entity @p hotbar." + i + " with minecraft:air");
            }
            for (int i = 0; i < fused.size() && i < 9; i++) {
                command("item replace entity @p hotbar." + i + " with " + id(fused.get(i)) + TRIM_NBT);
            }
            return true;
        });
        pause(30);
        step(() -> screenshot("icons_trimmed.png"));
        step(() -> {
            for (int i = 0; i < fused.size() && i < 9; i++) {
                ItemStack trimmed = mc.player.getInventory().getItem(i);
                ItemStack plain = new ItemStack(fused.get(i));
                BakedModel trimmedModel = mc.getItemRenderer().getModel(trimmed, mc.level, mc.player, 0);
                BakedModel plainModel = mc.getItemRenderer().getModel(plain, mc.level, mc.player, 0);
                boolean ownIconFile = mc.getResourceManager().getResource(ResourceLocation.fromNamespaceAndPath(ElytraChestplate.MODID,
                        "models/item/" + DevTest.path(fused.get(i)) + ".json")).isPresent();
                if (!ownIconFile) {
                    // A tier with no icon of its own borrows the original's icon, with the original's trim icons.
                    result(true, "trimmed " + id(fused.get(i)) + " has no icon file: shows the original's icon (with its trim icons)");
                } else if (trimOnWingsOnly(fused.get(i))) {
                    result(trimmedModel == plainModel, "trimmed " + id(fused.get(i)) + " shows the plain icon (no trim on the icon)");
                } else {
                    result(trimmedModel != plainModel && trimmedModel != mc.getModelManager().getMissingModel(),
                            "trim icon model used for " + id(fused.get(i)));
                }
            }
            return true;
        });

        // Wings on the back, with a trim, for every elytra chestplate.
        for (Item item : all) {
            step(() -> {
                mc.options.hideGui = true;
                command("tp @p 0.5 -60 0.5 180 20");
                command("item replace entity @p armor.chest with " + id(item) + TRIM_NBT);
                return true;
            });
            pause(30);
            step(() -> {
                ItemStack worn = mc.player.getItemBySlot(EquipmentSlot.CHEST);
                result(worn.is(item), "wearing " + id(item) + " (wings + trim drawn without crashing)");
                return screenshot("wings_" + BuiltInRegistries.ITEM.getKey(item).getPath() + ".png");
            });
        }

        // Close-up look: one vanilla tier and one Advanced Netherite tier, without and with a trim, from the back and front.
        List<Item> lookItems = new ArrayList<>(List.of(ModItems.IRON_ELYTRA_CHESTPLATE.get()));
        fused.stream().findFirst().ifPresent(lookItems::add);
        for (Item item : lookItems) {
            for (boolean trimmed : new boolean[]{false, true}) {
                for (CameraType camera : new CameraType[]{CameraType.THIRD_PERSON_BACK, CameraType.THIRD_PERSON_FRONT}) {
                    step(() -> {
                        mc.options.hideGui = true;
                        mc.options.setCameraType(camera);
                        command("tp @p 0.5 -60 0.5 180 0");
                        command("item replace entity @p armor.chest with " + id(item) + (trimmed ? TRIM_NBT : ""));
                        return true;
                    });
                    pause(30);
                    step(() -> screenshot("look_" + BuiltInRegistries.ITEM.getKey(item).getPath() + (trimmed ? "_trimmed" : "_plain")
                            + (camera == CameraType.THIRD_PERSON_BACK ? "_back" : "_front") + ".png"));
                }
            }
        }
        step(() -> {
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            return true;
        });

        // Real gliding: jump off at height 100, start gliding like pressing jump in the air, glide 100 ticks (5 seconds).
        List<Item> gliders = new ArrayList<>(List.of(ModItems.NETHERITE_ELYTRA_CHESTPLATE.get()));
        gliders.addAll(fused);
        gliders.add(net.minecraft.world.item.Items.ELYTRA); // control: a real elytra loses durability
        for (Item item : gliders) {
            int[] flyingTicks = {0};
            int[] ticks = {0};
            step(() -> {
                command("item replace entity @p armor.chest with " + id(item));
                command("tp @p 0.5 100 0.5 180 10");
                return true;
            });
            pause(5);
            step(() -> {
                if (mc.player.tryToStartFallFlying()) {
                    mc.player.connection.send(new ServerboundPlayerCommandPacket(mc.player, ServerboundPlayerCommandPacket.Action.START_FALL_FLYING));
                }
                return true;
            });
            step(() -> {
                ServerPlayer server = serverPlayer();
                if (server != null && server.isFallFlying()) {
                    flyingTicks[0]++;
                }
                ticks[0]++;
                if (ticks[0] == 40 && item == fused.stream().findFirst().orElse(null)) {
                    screenshot("gliding_" + BuiltInRegistries.ITEM.getKey(item).getPath() + ".png");
                }
                if (ticks[0] < 100) {
                    return false;
                }
                int damage = server == null ? -1 : server.getItemBySlot(EquipmentSlot.CHEST).getDamageValue();
                if (item == net.minecraft.world.item.Items.ELYTRA) {
                    result(flyingTicks[0] >= 80 && damage > 0, "control: real elytra glided " + flyingTicks[0] + "/100 ticks and lost " + damage + " durability");
                } else {
                    result(flyingTicks[0] >= 80 && damage == 0, id(item) + " glided " + flyingTicks[0] + "/100 ticks, durability lost: " + damage);
                }
                return true;
            });
        }

        // Creative menu, Combat tab.
        step(() -> {
            CreativeModeTabs.tryRebuildTabContents(mc.player.connection.enabledFeatures(), true, mc.level.registryAccess());
            var combat = BuiltInRegistries.CREATIVE_MODE_TAB.getOrThrow(CreativeModeTabs.COMBAT).getDisplayItems();
            for (Item item : all) {
                result(combat.stream().anyMatch(stack -> stack.is(item)), id(item) + " is in the Combat creative tab");
            }
            return true;
        });
        step(() -> {
            finish();
            return true;
        });
    }

    /** Icons, trim icon models, wing pictures, wing trim overlays and names. No world needed. */
    private static void titleScreenChecks(List<Item> all) {
        Minecraft mc = Minecraft.getInstance();
        TextureAtlas trims = mc.getModelManager().getAtlas(Sheets.ARMOR_TRIMS_SHEET);
        for (Item item : all) {
            String path = BuiltInRegistries.ITEM.getKey(item).getPath();
            BakedModel model = mc.getItemRenderer().getModel(new ItemStack(item), null, null, 0);
            String icon = model.getParticleIcon().contents().name().toString();
            boolean ownIconFile = mc.getResourceManager().getResource(ResourceLocation.fromNamespaceAndPath(ElytraChestplate.MODID, "models/item/" + path + ".json")).isPresent();
            FusedChestplates.Entry fusedEntry = FusedChestplates.all().stream().filter(e -> e.fused() == item).findFirst().orElse(null);
            if (ownIconFile || fusedEntry == null) {
                result(model != mc.getModelManager().getMissingModel() && icon.equals(ElytraChestplate.MODID + ":item/" + path), path + " icon: " + icon);
            } else {
                // No icon of its own (for example a new Advanced Netherite tier): it borrows the original chestplate's icon.
                BakedModel original = mc.getItemRenderer().getModel(new ItemStack(fusedEntry.original()), null, null, 0);
                String originalIcon = original.getParticleIcon().contents().name().toString();
                result(model != mc.getModelManager().getMissingModel() && icon.equals(originalIcon),
                        path + " icon: no icon file, uses the original's icon " + icon);
            }

            int trimModels = 0;
            for (String material : TRIM_MATERIALS) {
                if (mc.getResourceManager().getResource(ResourceLocation.fromNamespaceAndPath(ElytraChestplate.MODID, "models/item/" + path + "_" + material + "_trim.json")).isPresent()) {
                    trimModels++;
                }
            }
            if (trimOnWingsOnly(item)) {
                result(trimModels == 0, path + " trim icon models: " + trimModels + " (none on purpose: the icon never shows a trim)");
            } else {
                result(trimModels == TRIM_MATERIALS.length, path + " trim icon models: " + trimModels + "/10");
            }
            bodyTrimCheck(item, path);

            ElytraChestplateItem chestplate = (ElytraChestplateItem) item;
            boolean ownWings = mc.getResourceManager().getResource(chestplate.getWingsTexture()).isPresent();
            boolean fallbackWings = mc.getResourceManager().getResource(chestplate.getFallbackWingsTexture()).isPresent();
            result(ownWings || fallbackWings, path + " wings: " + (ownWings ? chestplate.getWingsTexture() : "not drawn yet, using " + chestplate.getFallbackWingsTexture()));

            // Same search as ElytraChestplateWingsLayer.renderTrim: every vanilla pattern x material finds a wing overlay.
            int found = 0;
            for (String pattern : TRIM_PATTERNS) {
                for (String material : TRIM_MATERIALS) {
                    for (String overlay : WingTrimOverlays.candidates(chestplate.getMaterial(), ResourceLocation.withDefaultNamespace(pattern))) {
                        ResourceLocation sprite = ResourceLocation.fromNamespaceAndPath(ElytraChestplate.MODID, overlay + "_" + material);
                        if (!trims.getSprite(sprite).contents().name().equals(MissingTextureAtlasSprite.getLocation())) {
                            found++;
                            break;
                        }
                    }
                }
            }
            result(found == TRIM_PATTERNS.length * TRIM_MATERIALS.length, path + " wing trim overlays found: " + found + "/" + TRIM_PATTERNS.length * TRIM_MATERIALS.length);

            if (item instanceof FusedElytraChestplateItem fused) {
                String name = item.getName(new ItemStack(item)).getString();
                result(!name.startsWith("item."), path + " name: " + name);
            }
        }
    }

    /** The elytra versions show the same tooltip as their original chestplate (in a loaded world, see planSteps). */
    private static void tooltipChecks(List<Item> all) {
        for (Item item : all) {
            if (item instanceof FusedElytraChestplateItem fused) {
                String path = DevTest.path(item);
                List<String> fusedTooltip = tooltip(item);
                List<String> originalTooltip = tooltip(fused.getOriginal());
                result(fusedTooltip.equals(originalTooltip) && !fusedTooltip.isEmpty(), path + " tooltip " + fusedTooltip + " = original " + originalTooltip);
            }
        }
    }

    // ---------------------------------------------------------------------------------------------------------------

    /** True for chestplates whose trim is drawn only on the wings (the Advanced Netherite elytra chestplates). */
    private static boolean trimOnWingsOnly(Item item) {
        return hooks.trimOnWingsOnly(item);
    }

    /**
     * Draws the worn chestplate model the way the armor layer does, once like the armor pass and once like the trim pass,
     * and counts the points drawn. The trim pass must draw nothing for the Advanced Netherite ones, and draw for the others.
     */
    private static void bodyTrimCheck(Item item, String path) {
        Minecraft mc = Minecraft.getInstance();
        HumanoidModel<LivingEntity> armorModel = new HumanoidModel<>(mc.getEntityModels().bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR));
        armorModel.setAllVisible(false);
        armorModel.body.visible = true;
        armorModel.leftArm.visible = true;
        armorModel.rightArm.visible = true;
        Model model = hooks.bodyArmorModel(item, armorModel);
        TextureAtlasSprite anySprite = mc.getModelManager().getAtlas(Sheets.ARMOR_TRIMS_SHEET).getSprite(MissingTextureAtlasSprite.getLocation());

        CountingConsumer armorPass = new CountingConsumer();
        model.renderToBuffer(new PoseStack(), armorPass, 0, 0);
        CountingConsumer trimPass = new CountingConsumer();
        model.renderToBuffer(new PoseStack(), new SpriteCoordinateExpander(trimPass, anySprite), 0, 0);

        boolean wingsOnly = trimOnWingsOnly(item);
        result(armorPass.vertices > 0 && (wingsOnly ? trimPass.vertices == 0 : trimPass.vertices > 0),
                path + " body on the player: armor drawn (" + armorPass.vertices + " points), trim drawn (" + trimPass.vertices + " points)"
                        + (wingsOnly ? " - trim expected on the wings only" : " - trim expected on the body too"));
    }

    /** Counts the points a model draws, without drawing anything. */
    private static final class CountingConsumer implements VertexConsumer {
        int vertices;

        public VertexConsumer addVertex(float x, float y, float z) { vertices++; return this; }
        public VertexConsumer setColor(int r, int g, int b, int a) { return this; }
        public VertexConsumer setUv(float u, float v) { return this; }
        public VertexConsumer setUv1(int u, int v) { return this; }
        public VertexConsumer setUv2(int u, int v) { return this; }
        public VertexConsumer setNormal(float x, float y, float z) { return this; }
    }

    public static List<String> tooltip(Item item) {
        List<Component> lines = new ArrayList<>();
        item.appendHoverText(new ItemStack(item), Item.TooltipContext.EMPTY, lines, TooltipFlag.NORMAL);
        return lines.stream().map(Component::getString).toList();
    }

    public static void result(boolean ok, String message) {
        if (!ok) {
            failures++;
        }
        String line = (ok ? "PASS  " : "FAIL  ") + message;
        RESULTS.add(line);
        ElytraChestplate.LOGGER.info("[SELFTEST] {}", line);
    }

    private static void fail(String message) {
        result(false, message);
    }

    private static List<Item> allElytraChestplates() {
        List<Item> all = new ArrayList<>(List.of(ModItems.LEATHER_ELYTRA_CHESTPLATE.get(), ModItems.IRON_ELYTRA_CHESTPLATE.get(),
                ModItems.GOLDEN_ELYTRA_CHESTPLATE.get(), ModItems.DIAMOND_ELYTRA_CHESTPLATE.get(), ModItems.NETHERITE_ELYTRA_CHESTPLATE.get()));
        FusedChestplates.all().forEach(entry -> all.add(entry.fused()));
        return all;
    }

    private static String id(Item item) {
        return BuiltInRegistries.ITEM.getKey(item).toString();
    }

    private static void step(BooleanSupplier step) {
        STEPS.add(step);
    }

    private static void pause(int ticks) {
        STEPS.add(() -> {
            wait = ticks;
            return true;
        });
    }

    private static void command(String command) {
        IntegratedServer server = Minecraft.getInstance().getSingleplayerServer();
        server.execute(() -> server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(), command));
    }

    private static ServerPlayer serverPlayer() {
        Minecraft mc = Minecraft.getInstance();
        IntegratedServer server = mc.getSingleplayerServer();
        return server == null ? null : server.getPlayerList().getPlayer(mc.player.getUUID());
    }

    private static boolean screenshot(String name) {
        Minecraft mc = Minecraft.getInstance();
        Screenshot.grab(mc.gameDirectory, "selftest_" + name, mc.getMainRenderTarget(), message -> {
        });
        RESULTS.add("SHOT  screenshots/selftest_" + name);
        return true;
    }

    private static void finish() {
        Minecraft mc = Minecraft.getInstance();
        RESULTS.add(0, failures == 0 ? "ALL CHECKS PASSED" : failures + " CHECK(S) FAILED");
        try {
            Files.write(Path.of(mc.gameDirectory.getPath(), "selftest_results.txt"), RESULTS);
        } catch (IOException e) {
            ElytraChestplate.LOGGER.error("[SELFTEST] could not write results", e);
        }
        ElytraChestplate.LOGGER.info("[SELFTEST] done: {}", RESULTS.get(0));
        mc.stop();
    }
}
