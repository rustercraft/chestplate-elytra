package com.rustercraft.elytrachestplate.visualcheck;

import com.rustercraft.elytrachestplate.ElytraChestplate;
import com.rustercraft.elytrachestplate.compat.FusedChestplates;
import com.rustercraft.elytrachestplate.registry.ModItems;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.AccessibilityOnboardingScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.core.ClientAsset;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;

/**
 * DEVELOPMENT ONLY (left out of the jar). A quick look at what is drawn on players and armor stands, before the full
 * client self-test is ported (stage 4). Only does something with: gradlew :neoforge:runClient -PvisualCheck [-PwithAdvancedNetherite]
 * Makes a flat world, puts every elytra chestplate on the player and on an armor stand, takes screenshots
 * (run/screenshots/visual_*.png) and closes the game. The test player gets a red cape (a fake one: the offline
 * test player has none), to check that the wings hide it.
 */
@EventBusSubscriber(modid = ElytraChestplate.MODID, value = Dist.CLIENT)
public final class VisualCheck {
    private static final boolean ENABLED = "true".equals(System.getProperty("elytrachestplate.visualcheck"));
    private static final ClientAsset.Texture CAPE = new ClientAsset.ResourceTexture(Identifier.withDefaultNamespace("block/red_wool"),
            Identifier.withDefaultNamespace("textures/block/red_wool.png"));
    private static final String DYED = "[dyed_color=3847130]";
    private static final String GLINT = "[enchantments={\"minecraft:protection\":1}]";
    private static final String IRON_TRIM = "[trim={pattern:\"minecraft:coast\",material:\"minecraft:iron\"}]";
    private static final String GOLD_COAST = "[trim={pattern:\"minecraft:coast\",material:\"minecraft:gold\"}]";
    private static final String GOLD_BOLT = "[trim={pattern:\"minecraft:bolt\",material:\"minecraft:gold\"}]";
    private static final String GOLD_FLOW = "[trim={pattern:\"minecraft:flow\",material:\"minecraft:gold\"}]";

    private static final List<BooleanSupplier> STEPS = new ArrayList<>();
    private static boolean started;
    private static int wait;

    private VisualCheck() {
    }

    /** The fake cape, so the test can see whether it is hidden. */
    @SubscribeEvent
    public static void onRenderPlayer(RenderPlayerEvent.Pre<?> event) {
        if (ENABLED) {
            PlayerSkin skin = event.getRenderState().skin;
            event.getRenderState().skin = new PlayerSkin(skin.body(), CAPE, null, skin.model(), false);
            event.getRenderState().showCape = true;
        }
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        if (!ENABLED) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (!started) {
            if (mc.gui.screen() instanceof AccessibilityOnboardingScreen && mc.gui.overlay() == null) {
                mc.options.onboardAccessibility = false;
                mc.options.save();
                mc.gui.setScreen(new TitleScreen(true));
                return;
            }
            if (mc.gui.screen() instanceof TitleScreen && mc.gui.overlay() == null) {
                started = true;
                plan();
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
                ElytraChestplate.LOGGER.error("[VISUAL] step crashed", e);
                STEPS.remove(0);
            }
        }
    }

    private static void plan() {
        Minecraft mc = Minecraft.getInstance();
        List<Item> all = new ArrayList<>(List.of(ModItems.LEATHER_ELYTRA_CHESTPLATE.get(), ModItems.IRON_ELYTRA_CHESTPLATE.get(),
                ModItems.GOLDEN_ELYTRA_CHESTPLATE.get(), ModItems.DIAMOND_ELYTRA_CHESTPLATE.get(), ModItems.NETHERITE_ELYTRA_CHESTPLATE.get()));
        FusedChestplates.all().forEach(entry -> all.add(entry.fused()));

        step(() -> {
            LevelSettings settings = new LevelSettings("visualcheck", GameType.CREATIVE, new LevelSettings.DifficultySettings(Difficulty.PEACEFUL, false, false), true,
                    WorldDataConfiguration.DEFAULT);
            mc.createWorldOpenFlows().createFreshLevel("visualcheck-" + System.currentTimeMillis(), settings, new WorldOptions(1L, false, false),
                    registries -> registries.lookupOrThrow(Registries.WORLD_PRESET).getOrThrow(WorldPresets.FLAT).value().createWorldDimensions(),
                    mc.gui.screen());
            return true;
        });
        step(() -> mc.level != null && mc.player != null && mc.gui.screen() == null);
        pause(80);
        step(() -> {
            command("gamerule advance_time false");
            command("gamerule advance_weather false");
            command("time set noon");
            command("clear @p");
            setHudHidden(true);
            // Zoom in: the third-person camera is 4 blocks away.
            mc.options.fov().set(40);
            return true;
        });

        // The player, from the back and the front.
        List<String[]> playerShots = new ArrayList<>();
        for (Item item : all) {
            playerShots.add(new String[]{path(item), id(item)});
        }
        playerShots.add(new String[]{"leather_dyed", id(ModItems.LEATHER_ELYTRA_CHESTPLATE.get()) + DYED});
        playerShots.add(new String[]{"iron_glint", id(ModItems.IRON_ELYTRA_CHESTPLATE.get()) + GLINT});
        playerShots.add(new String[]{"iron_iron_trim", id(ModItems.IRON_ELYTRA_CHESTPLATE.get()) + IRON_TRIM});
        playerShots.add(new String[]{"diamond_iron_trim", id(ModItems.DIAMOND_ELYTRA_CHESTPLATE.get()) + IRON_TRIM});
        playerShots.add(new String[]{"vanilla_iron_chestplate_iron_trim", "minecraft:iron_chestplate" + IRON_TRIM});
        playerShots.add(new String[]{"vanilla_iron_chestplate", "minecraft:iron_chestplate"});
        playerShots.add(new String[]{"vanilla_elytra", "minecraft:elytra"});
        for (String[] shot : playerShots) {
            for (CameraType camera : new CameraType[]{CameraType.THIRD_PERSON_BACK, CameraType.THIRD_PERSON_FRONT}) {
                step(() -> {
                    mc.options.setCameraType(camera);
                    command("tp @p 0.5 -60 0.5 180 0");
                    command("item replace entity @p armor.chest with " + shot[1]);
                    return true;
                });
                pause(25);
                step(() -> {
                    // Standing still, the body can stay turned up to 50 degrees away from the head: face it the same way.
                    mc.player.setYBodyRot(180);
                    mc.player.yBodyRotO = 180;
                    return true;
                });
                pause(2);
                step(() -> screenshot("player_" + shot[0] + (camera == CameraType.THIRD_PERSON_BACK ? "_back" : "_front")));
            }
        }

        // Trims (stage 3): a gold coast trim on every one (back), a few fronts, the darker iron, and flow (no wing
        // drawing of its own: the simple fallback pattern), and bolt (the same).
        List<String[]> trimShots = new ArrayList<>();
        for (Item item : all) {
            trimShots.add(new String[]{"trim_" + path(item) + "_gold_coast", id(item) + GOLD_COAST});
        }
        trimShots.add(new String[]{"trim_iron_iron_coast", id(ModItems.IRON_ELYTRA_CHESTPLATE.get()) + IRON_TRIM});
        trimShots.add(new String[]{"trim_diamond_iron_coast", id(ModItems.DIAMOND_ELYTRA_CHESTPLATE.get()) + IRON_TRIM});
        trimShots.add(new String[]{"trim_iron_gold_flow", id(ModItems.IRON_ELYTRA_CHESTPLATE.get()) + GOLD_FLOW});
        trimShots.add(new String[]{"trim_iron_gold_bolt", id(ModItems.IRON_ELYTRA_CHESTPLATE.get()) + GOLD_BOLT});
        trimShots.add(new String[]{"trim_leather_dyed_gold_coast", id(ModItems.LEATHER_ELYTRA_CHESTPLATE.get()) + "[dyed_color=3847130," + GOLD_COAST.substring(1)});
        for (String[] shot : trimShots) {
            for (CameraType camera : new CameraType[]{CameraType.THIRD_PERSON_BACK, CameraType.THIRD_PERSON_FRONT}) {
                step(() -> {
                    mc.options.setCameraType(camera);
                    command("tp @p 0.5 -60 0.5 180 0");
                    command("item replace entity @p armor.chest with " + shot[1]);
                    return true;
                });
                pause(25);
                step(() -> {
                    mc.player.setYBodyRot(180);
                    mc.player.yBodyRotO = 180;
                    return true;
                });
                pause(2);
                step(() -> screenshot("player_" + shot[0] + (camera == CameraType.THIRD_PERSON_BACK ? "_back" : "_front")));
            }
        }

        // Gliding (stage 3): glide 100 ticks (5 seconds) and see how much durability was lost.
        List<Item> gliders = new ArrayList<>(List.of(ModItems.NETHERITE_ELYTRA_CHESTPLATE.get(), ModItems.LEATHER_ELYTRA_CHESTPLATE.get()));
        FusedChestplates.all().stream().findFirst().ifPresent(entry -> gliders.add(entry.fused()));
        gliders.add(net.minecraft.world.item.Items.ELYTRA);
        for (Item item : gliders) {
            int[] ticks = {0, 0};
            step(() -> {
                mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
                command("gamemode survival @p");
                command("effect give @p minecraft:resistance infinite 255 true");
                command("item replace entity @p armor.chest with " + id(item));
                command("tp @p 0.5 100 0.5 180 10");
                return true;
            });
            pause(5);
            step(() -> {
                if (mc.player.tryToStartFallFlying()) {
                    mc.player.connection.send(new net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket(mc.player,
                            net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket.Action.START_FALL_FLYING));
                }
                return true;
            });
            step(() -> {
                var server = mc.getSingleplayerServer().getPlayerList().getPlayer(mc.player.getUUID());
                if (server != null && server.isFallFlying()) {
                    ticks[1]++;
                }
                if (++ticks[0] < 100) {
                    return false;
                }
                ElytraChestplate.LOGGER.info("[VISUAL] glide {}: glided {}/100 ticks, durability lost {}", id(item), ticks[1],
                        server == null ? -1 : server.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST).getDamageValue());
                command("gamemode creative @p");
                command("tp @p 0.5 -60 0.5 180 0");
                return true;
            });
            pause(20);
        }

        // An armor stand in front of the player (first person), facing the player, then turned around.
        step(() -> {
            command("item replace entity @p armor.chest with minecraft:air");
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            mc.options.fov().set(70);
            command("tp @p 0.5 -60 0.5 180 10");
            command("summon minecraft:armor_stand 0.5 -60 -2.0 {NoGravity:1b,Rotation:[0f,0f]}");
            return true;
        });
        pause(20);
        List<String[]> standShots = new ArrayList<>();
        for (Item item : all) {
            standShots.add(new String[]{path(item), id(item)});
        }
        standShots.add(new String[]{"leather_dyed", id(ModItems.LEATHER_ELYTRA_CHESTPLATE.get()) + DYED});
        standShots.add(new String[]{"iron_glint", id(ModItems.IRON_ELYTRA_CHESTPLATE.get()) + GLINT});
        for (String[] shot : standShots) {
            for (int yaw : new int[]{0, 180}) {
                step(() -> {
                    command("tp @e[type=minecraft:armor_stand] 0.5 -60 -2.0 " + yaw + " 0");
                    command("item replace entity @e[type=minecraft:armor_stand] armor.chest with " + shot[1]);
                    return true;
                });
                pause(25);
                step(() -> screenshot("stand_" + shot[0] + (yaw == 0 ? "_front" : "_back")));
                if (shot[0].endsWith("glint")) {
                    // The glint moves over time and can be faint at one moment: a few more shots, a moment apart.
                    for (int i = 1; i <= 4; i++) {
                        int n = i;
                        pause(7);
                        step(() -> screenshot("stand_" + shot[0] + (yaw == 0 ? "_front" : "_back") + "_" + n));
                    }
                }
            }
        }
        step(() -> {
            ElytraChestplate.LOGGER.info("[VISUAL] done");
            mc.stop();
            return true;
        });
    }

    private static String id(Item item) {
        return BuiltInRegistries.ITEM.getKey(item).toString();
    }

    private static String path(Item item) {
        return BuiltInRegistries.ITEM.getKey(item).getPath().replace("_elytra_chestplate", "");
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
        server.execute(() -> server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), command));
    }

    private static boolean screenshot(String name) {
        Minecraft mc = Minecraft.getInstance();
        Screenshot.grab(mc.gameDirectory, "visual_" + name + ".png", mc.gameRenderer.mainRenderTarget(), 1, message -> {
        });
        return true;
    }

    /** F1: hides or shows the HUD (since 26.2 it lives on mc.gui.hud and can only be toggled). */
    private static void setHudHidden(boolean hidden) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.gui.hud.isHidden() != hidden) {
            mc.gui.hud.toggle();
        }
    }
}
