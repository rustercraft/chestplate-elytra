package com.rustercraft.elytrachestplate.devtest;

import net.minecraft.client.resources.model.sprite.Material;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import com.rustercraft.elytrachestplate.ElytraChestplate;
import com.rustercraft.elytrachestplate.client.WingTrims;
import com.rustercraft.elytrachestplate.compat.FusedChestplates;
import com.rustercraft.elytrachestplate.item.FusedElytraChestplateItem;
import com.rustercraft.elytrachestplate.item.TrimOnWingsOnly;
import com.rustercraft.elytrachestplate.registry.ModItems;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.AccessibilityOnboardingScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.renderer.item.TrackingItemStackRenderState;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.trim.ArmorTrim;
import net.minecraft.world.item.equipment.trim.TrimMaterial;
import net.minecraft.world.item.equipment.trim.TrimMaterials;
import net.minecraft.world.item.equipment.trim.TrimPattern;
import net.minecraft.world.item.equipment.trim.TrimPatterns;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.BooleanSupplier;

/**
 * DEVELOPMENT ONLY (never in a released jar). Only does something with:
 * gradlew :neoforge:runClient -PselfTest [-PwithAdvancedNetherite] (NeoForge). Loader-neutral: each loader calls onClientTick() at the end of
 * every client tick and sets hooks first.
 * Plays the game by itself: makes a flat test world, checks icons and the equipment looks (body and wings pictures)
 * as soon as it has loaded, then tooltips and which trim picture is drawn on the wings and the body (with the same code the game
 * draws with, WingTrims), puts each elytra chestplate on (with a gold coast trim) and takes screenshots, glides with
 * each one for real and checks it lost no durability, then writes run/selftest_results.txt and closes the game.
 */
public final class ClientSelfTest {
    /** The loader's answers to the loader-specific questions (set by the loader before the game starts ticking). */
    public static ClientDevTestHooks hooks;

    public static final boolean ENABLED = "true".equals(System.getProperty("elytrachestplate.selftest"));
    /** Vanilla's 11 trim materials (resin is new in 1.21.4). */
    private static final String[] TRIM_MATERIALS = {"quartz", "iron", "netherite", "redstone", "copper", "gold", "emerald", "diamond", "lapis",
            "amethyst", "resin"};
    /** The 16 patterns with their own wing drawing. */
    private static final String[] DRAWN_PATTERNS = {"coast", "dune", "eye", "host", "raiser", "rib", "sentry", "shaper", "silence", "snout", "spire",
            "tide", "vex", "ward", "wayfinder", "wild"};
    /** Vanilla patterns with no wing drawing of their own (new in 1.21): the simple two-line wing pattern. */
    private static final String[] UNDRAWN_PATTERNS = {"flow", "bolt"};
    /** A gold coast trim, in the item command format (item components). */
    private static final String TRIM = "[trim={pattern:\"minecraft:coast\",material:\"minecraft:gold\"}]";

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
            if (mc.gui.screen() instanceof AccessibilityOnboardingScreen && mc.gui.overlay() == null) {
                mc.options.onboardAccessibility = false;
                mc.options.save();
                mc.gui.setScreen(new TitleScreen(true));
                return;
            }
            // Also wait for the loading screen to finish: the title screen can already be there behind it, while the
            // textures and models are still loading.
            if (mc.gui.screen() instanceof TitleScreen && mc.gui.overlay() == null) {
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
        List<Item> all = DevTest.allElytraChestplates();
        List<Item> fused = FusedChestplates.all().stream().map(FusedChestplates.Entry::fused).toList();
        result(true, "Advanced Netherite installed: " + DevTest.advancedNetheriteInstalled() + ", elytra versions: " + fused.size());

        step(() -> {
            LevelSettings settings = new LevelSettings("selftest", GameType.SURVIVAL, new LevelSettings.DifficultySettings(Difficulty.PEACEFUL, false, false), true,
                    WorldDataConfiguration.DEFAULT);
            mc.createWorldOpenFlows().createFreshLevel("selftest-" + System.currentTimeMillis(), settings, new WorldOptions(1L, false, false),
                    registries -> registries.lookupOrThrow(Registries.WORLD_PRESET).getOrThrow(WorldPresets.FLAT).value().createWorldDimensions(),
                    mc.gui.screen());
            return true;
        });
        step(() -> mc.level != null && mc.player != null && mc.gui.screen() == null);
        // Until Minecraft 26.1 these ran on the title screen. Since 26.1 an item stack can only be made once a world's
        // data has loaded (that is when the items get their components), so they run first thing in the world.
        step(() -> {
            iconAndLookChecks(all);
            return true;
        });
        pause(60);
        step(() -> {
            command("gamerule advance_time false");
            command("gamerule advance_weather false");
            command("time set noon");
            command("effect give @p minecraft:resistance infinite 255 true");
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            return true;
        });
        // These need a loaded world: Advanced Netherite decides its perks (and so its tooltip) with item tags, and item
        // tags, trim patterns and trim materials only exist once a world is loaded.
        step(() -> {
            tooltipChecks(all);
            if (DevTest.advancedNetheriteInstalled()) {
                hooks.advancedNetheriteClientChecks();
            }
            wingTrimPictureChecks(all);
            otherModTrimChecks();
            trimLayerChecks(all);
            return true;
        });

        // Icons in the hotbar: every elytra chestplate, plain, then with a gold trim.
        step(() -> {
            setHudHidden(false);
            command("clear @p");
            command("tp @p 0.5 -60 0.5 180 20");
            for (int i = 0; i < all.size() && i < 9; i++) {
                command("item replace entity @p hotbar." + i + " with " + DevTest.id(all.get(i)));
            }
            return true;
        });
        pause(30);
        step(() -> screenshot("icons_plain"));
        step(() -> {
            for (int i = 0; i < all.size() && i < 9; i++) {
                command("item replace entity @p hotbar." + i + " with " + DevTest.id(all.get(i)) + TRIM);
            }
            return true;
        });
        pause(30);
        step(() -> screenshot("icons_trimmed"));
        step(() -> {
            for (int i = 0; i < all.size() && i < 9; i++) {
                Item item = all.get(i);
                ItemStack trimmed = mc.player.getInventory().getItem(i);
                boolean same = iconIdentity(trimmed).equals(iconIdentity(new ItemStack(item)));
                if (item instanceof TrimOnWingsOnly) {
                    result(trimmed.has(DataComponents.TRIM) && same, "trimmed " + DevTest.id(item) + " shows the plain icon (no trim on the icon)");
                } else {
                    result(trimmed.has(DataComponents.TRIM) && !same, "trim icon model used for " + DevTest.id(item));
                }
            }
            return true;
        });

        // Wings on the back, with a trim, for every elytra chestplate. Empty hands first, so nothing covers the wings.
        step(() -> {
            command("clear @p");
            return true;
        });
        for (Item item : all) {
            step(() -> {
                setHudHidden(true);
                command("tp @p 0.5 -60 0.5 180 20");
                command("item replace entity @p armor.chest with " + DevTest.id(item) + TRIM);
                return true;
            });
            pause(28);
            step(ClientSelfTest::faceAway);
            pause(2);
            step(() -> {
                ItemStack worn = mc.player.getItemBySlot(EquipmentSlot.CHEST);
                result(worn.is(item), "wearing " + DevTest.id(item) + " (wings + trim drawn without crashing)");
                return screenshot("wings_" + DevTest.path(item));
            });
        }

        // Close-up look: one vanilla tier and one Advanced Netherite tier, without and with a trim, from the back and the
        // front. Then the test data pack's "other mod" trims on the iron one: its pattern (the fallback on the wings) and
        // its material (nothing on the wings).
        List<String[]> looks = new ArrayList<>();
        List<Item> lookItems = new ArrayList<>(List.of(ModItems.IRON_ELYTRA_CHESTPLATE.get()));
        fused.stream().findFirst().ifPresent(lookItems::add);
        for (Item item : lookItems) {
            looks.add(new String[]{DevTest.path(item) + "_plain", DevTest.id(item)});
            looks.add(new String[]{DevTest.path(item) + "_trimmed", DevTest.id(item) + TRIM});
        }
        String iron = DevTest.id(ModItems.IRON_ELYTRA_CHESTPLATE.get());
        looks.add(new String[]{"othermod_pattern", iron + "[trim={pattern:\"" + DevTest.OTHER_MOD_PATTERN + "\",material:\"minecraft:gold\"}]"});
        looks.add(new String[]{"othermod_material", iron + "[trim={pattern:\"minecraft:coast\",material:\"" + DevTest.OTHER_MOD_MATERIAL + "\"}]"});
        for (String[] look : looks) {
            for (CameraType camera : new CameraType[]{CameraType.THIRD_PERSON_BACK, CameraType.THIRD_PERSON_FRONT}) {
                step(() -> {
                    setHudHidden(true);
                    mc.options.setCameraType(camera);
                    command("tp @p 0.5 -60 0.5 180 0");
                    command("item replace entity @p armor.chest with " + look[1]);
                    return true;
                });
                pause(28);
                step(ClientSelfTest::faceAway);
                pause(2);
                step(() -> {
                    boolean trimmed = mc.player.getItemBySlot(EquipmentSlot.CHEST).has(DataComponents.TRIM);
                    result(trimmed == look[1].contains("trim="), "close-up " + look[0] + ": worn as given (trim " + trimmed + ")");
                    return screenshot("look_" + look[0] + (camera == CameraType.THIRD_PERSON_BACK ? "_back" : "_front"));
                });
            }
        }
        step(() -> {
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            return true;
        });

        // Real gliding: jump off at height 100, start gliding like pressing jump in the air, glide 100 ticks (5 seconds).
        List<Item> gliders = new ArrayList<>(List.of(ModItems.NETHERITE_ELYTRA_CHESTPLATE.get()));
        gliders.addAll(fused);
        gliders.add(Items.ELYTRA); // control: a real elytra loses durability
        for (Item item : gliders) {
            int[] flyingTicks = {0};
            int[] ticks = {0};
            step(() -> {
                command("item replace entity @p armor.chest with " + DevTest.id(item));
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
                    screenshot("gliding_" + DevTest.path(item));
                }
                if (ticks[0] < 100) {
                    return false;
                }
                int damage = server == null ? -1 : server.getItemBySlot(EquipmentSlot.CHEST).getDamageValue();
                if (item == Items.ELYTRA) {
                    result(flyingTicks[0] >= 80 && damage > 0, "control: real elytra glided " + flyingTicks[0] + "/100 ticks and lost " + damage + " durability");
                } else {
                    result(flyingTicks[0] >= 80 && damage == 0, DevTest.id(item) + " glided " + flyingTicks[0] + "/100 ticks, durability lost: " + damage);
                }
                return true;
            });
        }

        // Creative menu, Combat tab.
        step(() -> {
            CreativeModeTabs.tryRebuildTabContents(mc.player.connection.enabledFeatures(), true, mc.level.registryAccess());
            var combat = BuiltInRegistries.CREATIVE_MODE_TAB.getValueOrThrow(CreativeModeTabs.COMBAT).getDisplayItems();
            for (Item item : all) {
                result(combat.stream().anyMatch(stack -> stack.is(item)), DevTest.id(item) + " is in the Combat creative tab");
            }
            return true;
        });
        step(() -> {
            finish();
            return true;
        });
    }

    /** Icons, trim icon models, the equipment looks (body and wings pictures) and names. */
    private static void iconAndLookChecks(List<Item> all) {
        for (Item item : all) {
            String path = DevTest.path(item);
            String icon = iconSprite(new ItemStack(item));
            boolean ownIconFile = resourceExists(Identifier.fromNamespaceAndPath(ElytraChestplate.MODID, "items/" + path + ".json"));
            FusedChestplates.Entry fusedEntry = FusedChestplates.all().stream().filter(e -> e.fused() == item).findFirst().orElse(null);
            if (ownIconFile || fusedEntry == null) {
                result(icon.equals(ElytraChestplate.MODID + ":item/" + path), path + " icon: " + icon);
            } else {
                // No icon of its own (for example a new Advanced Netherite tier): it borrows the original chestplate's icon.
                String originalIcon = iconSprite(new ItemStack(fusedEntry.original()));
                result(icon.equals(originalIcon), path + " icon: no icon file, uses the original's icon " + icon);
            }

            int trimModels = 0;
            for (String material : TRIM_MATERIALS) {
                if (resourceExists(Identifier.fromNamespaceAndPath(ElytraChestplate.MODID, "models/item/" + path + "_" + material + "_trim.json"))) {
                    trimModels++;
                }
            }
            if (item instanceof TrimOnWingsOnly) {
                result(trimModels == 0, path + " trim icon models: " + trimModels + " (none on purpose: the icon never shows a trim)");
            } else {
                result(trimModels == TRIM_MATERIALS.length, path + " trim icon models: " + trimModels + "/" + TRIM_MATERIALS.length);
            }

            equipmentLookCheck(item, path);

            if (item instanceof FusedElytraChestplateItem) {
                String name = item.getName(new ItemStack(item)).getString();
                result(!name.startsWith("item."), path + " name: " + name);
            }
        }
    }

    /**
     * The item's equipment look (assets/elytrachestplate/equipment/[look].json): body and wings pictures that exist,
     * wings with their own picture (not the player's cape or elytra), and leather dye on both the body and the wings.
     */
    private static void equipmentLookCheck(Item item, String path) {
        ResourceKey<EquipmentAsset> asset = asset(item);
        Identifier file = equipmentFile(asset);
        Optional<EquipmentClientInfo> info = equipmentInfo(asset);
        if (info.isEmpty()) {
            fail(path + " look: " + file + " missing or unreadable");
            return;
        }
        List<EquipmentClientInfo.Layer> body = info.get().getLayers(EquipmentClientInfo.LayerType.HUMANOID);
        List<EquipmentClientInfo.Layer> wings = info.get().getLayers(EquipmentClientInfo.LayerType.WINGS);
        boolean bodyOk = !body.isEmpty() && body.stream().allMatch(l -> resourceExists(l.getTextureLocation(EquipmentClientInfo.LayerType.HUMANOID)));
        boolean wingsOk = wings.size() == 1 && !wings.get(0).usePlayerTexture()
                && resourceExists(wings.get(0).getTextureLocation(EquipmentClientInfo.LayerType.WINGS));
        boolean leather = item == ModItems.LEATHER_ELYTRA_CHESTPLATE.get();
        boolean dyeOk = !leather || (!body.isEmpty() && body.get(0).dyeable().isPresent() && !wings.isEmpty() && wings.get(0).dyeable().isPresent());
        result(bodyOk && wingsOk && dyeOk, path + " look " + asset.identifier() + ": body " + body.stream().map(EquipmentClientInfo.Layer::textureId).toList()
                + ", wings " + wings.stream().map(EquipmentClientInfo.Layer::textureId).toList() + (leather ? ", dyeable body and wings" : ""));
    }

    /** The elytra versions show the same tooltip as their original chestplate (in a loaded world, see planSteps). */
    private static void tooltipChecks(List<Item> all) {
        for (Item item : all) {
            if (item instanceof FusedElytraChestplateItem fusedItem) {
                String path = DevTest.path(item);
                List<String> fusedTooltip = tooltip(item);
                List<String> originalTooltip = tooltip(fusedItem.getOriginal());
                result(fusedTooltip.equals(originalTooltip) && !fusedTooltip.isEmpty(), path + " tooltip " + fusedTooltip + " = original " + originalTooltip);
            }
        }
    }

    /**
     * Every vanilla trim pattern x material finds a wing trim picture, the same way the game looks for it (WingTrims):
     * the 16 drawn patterns their own, flow and bolt the simple fallback. And an iron trim on the iron one uses the
     * darker iron colors, like on a vanilla iron chestplate.
     */
    private static void wingTrimPictureChecks(List<Item> all) {
        int total = (DRAWN_PATTERNS.length + UNDRAWN_PATTERNS.length) * TRIM_MATERIALS.length;
        for (Item item : all) {
            int found = 0;
            List<String> wrong = new ArrayList<>();
            for (String[] group : new String[][]{DRAWN_PATTERNS, UNDRAWN_PATTERNS}) {
                for (String pattern : group) {
                    for (String material : TRIM_MATERIALS) {
                        String name = choiceName(WingTrims.wings(trim(pattern, material), asset(item), info(item)));
                        String expected = group == DRAWN_PATTERNS ? "minecraft:trims/entity/wings/" + pattern + "_"
                                : ElytraChestplate.MODID + ":" + WingTrims.FALLBACK + "_";
                        if (name.startsWith(expected)) {
                            found++;
                        } else {
                            wrong.add(pattern + "/" + material + "=" + name);
                        }
                    }
                }
            }
            result(found == total, DevTest.path(item) + " wing trim pictures found: " + found + "/" + total + (wrong.isEmpty() ? "" : ", wrong: " + wrong));
        }
        String onIron = choiceName(WingTrims.wings(trim("coast", "iron"), asset(ModItems.IRON_ELYTRA_CHESTPLATE.get()), info(ModItems.IRON_ELYTRA_CHESTPLATE.get())));
        String onDiamond = choiceName(WingTrims.wings(trim("coast", "iron"), asset(ModItems.DIAMOND_ELYTRA_CHESTPLATE.get()), info(ModItems.DIAMOND_ELYTRA_CHESTPLATE.get())));
        result(onIron.equals("minecraft:trims/entity/wings/coast_iron_darker") && onDiamond.equals("minecraft:trims/entity/wings/coast_iron"),
                "iron trim on the wings: on iron " + onIron + ", on diamond " + onDiamond);
    }

    /**
     * The test data pack's "other mod" trims (like a real other mod's, with no pictures of ours): its pattern gets the
     * simple two-line fallback on the wings; its material, which has no colors for our pictures, draws nothing on the
     * wings (instead of the purple-black "missing" picture).
     */
    private static void otherModTrimChecks() {
        RegistryAccess access = Minecraft.getInstance().level.registryAccess();
        Optional<Holder.Reference<TrimPattern>> pattern = access.lookupOrThrow(Registries.TRIM_PATTERN)
                .get(ResourceKey.create(Registries.TRIM_PATTERN, DevTest.OTHER_MOD_PATTERN));
        Optional<Holder.Reference<TrimMaterial>> material = access.lookupOrThrow(Registries.TRIM_MATERIAL)
                .get(ResourceKey.create(Registries.TRIM_MATERIAL, DevTest.OTHER_MOD_MATERIAL));
        result(pattern.isPresent() && material.isPresent(), "test data pack loaded: pattern " + DevTest.OTHER_MOD_PATTERN + " " + pattern.isPresent()
                + ", material " + DevTest.OTHER_MOD_MATERIAL + " " + material.isPresent());
        if (pattern.isEmpty() || material.isEmpty()) {
            return;
        }
        Holder<TrimMaterial> gold = access.lookupOrThrow(Registries.TRIM_MATERIAL).getOrThrow(TrimMaterials.GOLD);
        Holder<TrimPattern> coast = access.lookupOrThrow(Registries.TRIM_PATTERN).getOrThrow(TrimPatterns.COAST);
        for (Item item : List.of(ModItems.IRON_ELYTRA_CHESTPLATE.get(), ModItems.LEATHER_ELYTRA_CHESTPLATE.get())) {
            String otherPattern = choiceName(WingTrims.wings(new ArmorTrim(gold, pattern.get()), asset(item), info(item)));
            result(otherPattern.equals(ElytraChestplate.MODID + ":" + WingTrims.FALLBACK + "_gold"),
                    DevTest.path(item) + " with the other mod's pattern: wings use " + otherPattern);
            String otherMaterial = choiceName(WingTrims.wings(new ArmorTrim(material.get(), coast), asset(item), info(item)));
            result(otherMaterial.equals("none"), DevTest.path(item) + " with the other mod's material: wings use " + otherMaterial);
        }
    }

    /**
     * Which trim picture the game draws on each layer of the worn item (WingTrims.trimSprite, what the trim mixin uses):
     * the body keeps vanilla's picture, except none for the Advanced Netherite ones (trim on the wings only); the wings
     * get a wing picture; without a trim, nothing on the wings.
     */
    private static void trimLayerChecks(List<Item> all) {
        ArmorTrim trim = trim("coast", "gold");
        for (Item item : all) {
            ItemStack trimmed = new ItemStack(item);
            trimmed.set(DataComponents.TRIM, trim);
            WingTrims.Choice vanilla = WingTrims.vanilla(trim, EquipmentClientInfo.LayerType.HUMANOID, info(item));
            WingTrims.Choice body = WingTrims.choose(EquipmentClientInfo.LayerType.HUMANOID, trimmed, asset(item), info(item));
            WingTrims.Choice wings = WingTrims.choose(EquipmentClientInfo.LayerType.WINGS, trimmed, asset(item), info(item));
            WingTrims.Choice plainWings = WingTrims.choose(EquipmentClientInfo.LayerType.WINGS, new ItemStack(item), asset(item), info(item));
            boolean wingsOnly = item instanceof TrimOnWingsOnly;
            boolean ok = (wingsOnly ? body == null : vanilla.equals(body)) && wings != null && WingTrims.textureExists(wings.texture())
                    && plainWings == null;
            result(ok, DevTest.path(item) + " trim drawn: body " + choiceName(body) + ", wings " + choiceName(wings)
                    + (wingsOnly ? " - trim expected on the wings only" : " - trim expected on body and wings"));
        }
        // Other items are left alone (a vanilla chestplate keeps vanilla's picture).
        ItemStack vanillaChestplate = new ItemStack(Items.IRON_CHESTPLATE);
        vanillaChestplate.set(DataComponents.TRIM, trim);
        EquipmentClientInfo ironInfo = equipmentInfo(asset(Items.IRON_CHESTPLATE)).orElseThrow();
        result(WingTrims.vanilla(trim, EquipmentClientInfo.LayerType.HUMANOID, ironInfo)
                        .equals(WingTrims.choose(EquipmentClientInfo.LayerType.HUMANOID, vanillaChestplate, asset(Items.IRON_CHESTPLATE), ironInfo)),
                "a vanilla iron chestplate's trim is left alone");
    }

    // ---------------------------------------------------------------------------------------------------------------

    /** Turns the player's body the same way as its head (facing away from the camera behind it), for straight screenshots. */
    private static boolean faceAway() {
        Minecraft mc = Minecraft.getInstance();
        mc.player.setYBodyRot(mc.player.getYRot());
        mc.player.yBodyRotO = mc.player.getYRot();
        return true;
    }

    private static ResourceKey<EquipmentAsset> asset(Item item) {
        return new ItemStack(item).get(DataComponents.EQUIPPABLE).assetId().orElseThrow();
    }

    private static ArmorTrim trim(String pattern, String material) {
        RegistryAccess access = Minecraft.getInstance().level.registryAccess();
        HolderLookup.RegistryLookup<TrimPattern> patterns = access.lookupOrThrow(Registries.TRIM_PATTERN);
        HolderLookup.RegistryLookup<TrimMaterial> materials = access.lookupOrThrow(Registries.TRIM_MATERIAL);
        return new ArmorTrim(materials.getOrThrow(ResourceKey.create(Registries.TRIM_MATERIAL, Identifier.withDefaultNamespace(material))),
                patterns.getOrThrow(ResourceKey.create(Registries.TRIM_PATTERN, Identifier.withDefaultNamespace(pattern))));
    }

    /** The trim's name as the self-test writes it (WingTrims.Choice.name), or "none" for no trim. */
    private static String choiceName(WingTrims.Choice choice) {
        return choice == null ? "none" : choice.name();
    }

    private static Identifier equipmentFile(ResourceKey<EquipmentAsset> asset) {
        return asset.identifier().withPath(p -> "equipment/" + p + ".json");
    }

    /** The equipment file of this look (assets/[namespace]/equipment/[name].json), read the same way the game reads it. */
    private static Optional<EquipmentClientInfo> equipmentInfo(ResourceKey<EquipmentAsset> asset) {
        try (Reader reader = Minecraft.getInstance().getResourceManager().openAsReader(equipmentFile(asset))) {
            JsonElement json = JsonParser.parseReader(reader);
            return EquipmentClientInfo.CODEC.parse(JsonOps.INSTANCE, json).result();
        } catch (IOException e) {
            return Optional.empty();
        }
    }

    private static EquipmentClientInfo info(Item item) {
        return equipmentInfo(asset(item)).orElseThrow();
    }

    /** The picture the item's icon is made of (its "particle" picture), e.g. elytrachestplate:item/iron_elytra_chestplate. */
    private static String iconSprite(ItemStack stack) {
        TrackingItemStackRenderState state = new TrackingItemStackRenderState();
        Minecraft.getInstance().getItemModelResolver().updateForTopItem(state, stack, ItemDisplayContext.GUI, Minecraft.getInstance().level, null, 0);
        Material.Baked material = state.pickParticleMaterial(RandomSource.create(0));
        TextureAtlasSprite sprite = material == null ? null : material.sprite();
        if (sprite == null) {
            return "none";
        }
        return sprite.contents().name().equals(MissingTextureAtlasSprite.getLocation()) ? "missing" : sprite.contents().name().toString();
    }

    /** What the game uses to tell two icons apart (it redraws an icon only when this changes). */
    private static Object iconIdentity(ItemStack stack) {
        TrackingItemStackRenderState state = new TrackingItemStackRenderState();
        Minecraft.getInstance().getItemModelResolver().updateForTopItem(state, stack, ItemDisplayContext.GUI, Minecraft.getInstance().level, null, 0);
        return state.getModelIdentity();
    }

    private static boolean resourceExists(Identifier id) {
        return Minecraft.getInstance().getResourceManager().getResource(id).isPresent();
    }

    public static List<String> tooltip(Item item) {
        List<Component> lines = new ArrayList<>();
        item.appendHoverText(new ItemStack(item), Item.TooltipContext.of(Minecraft.getInstance().level), TooltipDisplay.DEFAULT, lines::add,
                TooltipFlag.NORMAL);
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
        Screenshot.grab(mc.gameDirectory, "selftest_" + name + ".png", mc.gameRenderer.mainRenderTarget(), 1, message -> {
        });
        RESULTS.add("SHOT  screenshots/selftest_" + name + ".png");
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

    /** F1: hides or shows the HUD (since 26.2 it lives on mc.gui.hud and can only be toggled). */
    private static void setHudHidden(boolean hidden) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.gui.hud.isHidden() != hidden) {
            mc.gui.hud.toggle();
        }
    }
}
