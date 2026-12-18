package com.rustercraft.elytrachestplate.devtest;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.rustercraft.elytrachestplate.ElytraChestplate;
import com.rustercraft.elytrachestplate.client.WingTrims;
import com.rustercraft.elytrachestplate.compat.FusedChestplates;
import com.rustercraft.elytrachestplate.item.ElytraChestplateItem;
import com.rustercraft.elytrachestplate.registry.ModItems;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SmithingRecipe;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.item.equipment.trim.TrimMaterial;
import net.minecraft.world.item.equipment.trim.TrimPattern;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import static com.rustercraft.elytrachestplate.devtest.DevTest.check;

/**
 * DEVELOPMENT ONLY. Checks that run with or without Advanced Netherite. Loader-neutral: each loader's CoreGameTests
 * runs them as game tests (one test per method).
 */
public final class CoreChecks {
    private CoreChecks() {
    }

    /** The vanilla fusion still gives the vanilla elytra chestplate, only once, keeping enchantments and damage. */
    public static void vanillaFusionUnchanged(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Holder<Enchantment> protection = enchantment(level, Enchantments.PROTECTION);
        ItemStack base = new ItemStack(Items.IRON_CHESTPLATE);
        base.enchant(protection, 3);
        base.setDamageValue(10);
        SmithingRecipeInput input = new SmithingRecipeInput(new ItemStack(ModItems.ELYTRA_FUSION_SMITHING_TEMPLATE.get()), base,
                new ItemStack(ModItems.SKY_FUSION_CORE.get()));
        List<RecipeHolder<SmithingRecipe>> recipes = smithingRecipesFor(level, input);
        check(recipes.size() == 1, "expected exactly 1 smithing recipe for iron chestplate + core, got " + recipes.size());
        ItemStack result = recipes.get(0).value().assemble(input);
        check(result.is(ModItems.IRON_ELYTRA_CHESTPLATE.get()), "result is " + result);
        check(EnchantmentHelper.getItemEnchantmentLevel(protection, result) == 3 && result.getDamageValue() == 10, "enchantment/damage not kept");
        helper.succeed();
    }

    /** One elytra version per chestplate of each installed mod, and none when no such mod is installed. */
    public static void compatListMatchesInstalledMods(GameTestHelper helper) {
        boolean installed = DevTest.advancedNetheriteInstalled();
        int theirChestplates = DevTest.advancedNetheriteChestplates().size();
        ElytraChestplate.LOGGER.info("[TEST] Advanced Netherite installed: {}, its chestplates: {}, elytra versions made: {}",
                installed, theirChestplates, FusedChestplates.all().size());
        check(FusedChestplates.all().size() == theirChestplates, "elytra versions: " + FusedChestplates.all().size() + ", chestplates: " + theirChestplates);
        if (!installed) {
            check(FusedChestplates.all().isEmpty(), "elytra versions exist without Advanced Netherite");
        }
        helper.succeed();
    }

    /**
     * The wing trim picture names, in the order they are tried (WingTrims.candidates): the wing material's own version
     * (named after the original look: "gold", not "golden"), the one vanilla looks for, then the simple fallback. A
     * pattern from another mod gets no own version and lands on the fallback.
     */
    public static void wingTrimPictureNames(GameTestHelper helper) {
        Identifier coast = Identifier.withDefaultNamespace("coast");
        Identifier fallback = Identifier.fromNamespaceAndPath(ElytraChestplate.MODID, WingTrims.FALLBACK);

        List<Identifier> gold = WingTrims.candidates(coast, asset(ModItems.GOLDEN_ELYTRA_CHESTPLATE.get()));
        check(gold.equals(List.of(Identifier.fromNamespaceAndPath(ElytraChestplate.MODID, "trims/entity/wings/gold/coast"),
                Identifier.withDefaultNamespace("trims/entity/wings/coast"), fallback)), "vanilla gold: " + gold);

        // An equipment look from another mod: its own versions are looked for under its name (the part after the colon).
        ResourceKey<EquipmentAsset> modded = ResourceKey.create(EquipmentAssets.ROOT_ID, Identifier.fromNamespaceAndPath("someothermod", "netherite_iron"));
        List<Identifier> moddedList = WingTrims.candidates(coast, modded);
        check(moddedList.get(0).equals(Identifier.fromNamespaceAndPath(ElytraChestplate.MODID, "trims/entity/wings/netherite_iron/coast")),
                "modded look: " + moddedList);

        List<Identifier> otherPattern = WingTrims.candidates(DevTest.OTHER_MOD_PATTERN, asset(ModItems.IRON_ELYTRA_CHESTPLATE.get()));
        check(otherPattern.equals(List.of(Identifier.fromNamespaceAndPath("othermod", "trims/entity/wings/zigzag"), fallback)),
                "other mod's pattern: " + otherPattern);
        helper.succeed();
    }

    /** The test data pack's "other mod" trim pattern and material are loaded (the client self-test draws them). */
    public static void otherModTrimsLoaded(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        boolean pattern = level.registryAccess().lookupOrThrow(Registries.TRIM_PATTERN)
                .get(ResourceKey.create(Registries.TRIM_PATTERN, DevTest.OTHER_MOD_PATTERN)).isPresent();
        boolean material = level.registryAccess().lookupOrThrow(Registries.TRIM_MATERIAL)
                .get(ResourceKey.create(Registries.TRIM_MATERIAL, DevTest.OTHER_MOD_MATERIAL)).isPresent();
        check(pattern && material, "test data pack: pattern " + DevTest.OTHER_MOD_PATTERN + " loaded " + pattern + ", material "
                + DevTest.OTHER_MOD_MATERIAL + " loaded " + material);
        helper.succeed();
    }

    /**
     * Gliding never damages the vanilla-tier elytra chestplates, run through vanilla's own gliding step 2000 times
     * (100 seconds); a real elytra does lose durability (so the test would notice). Also vanilla's rule since 1.21.2:
     * with 1 durability left, a gliding item can't glide (accepted for the elytra chestplates too).
     */
    public static void vanillaFlightNoDamage(GameTestHelper helper) {
        GlidingTestPlayer player = new GlidingTestPlayer(helper.getLevel());
        for (Item item : List.of(ModItems.LEATHER_ELYTRA_CHESTPLATE.get(), ModItems.IRON_ELYTRA_CHESTPLATE.get(), ModItems.GOLDEN_ELYTRA_CHESTPLATE.get(),
                ModItems.DIAMOND_ELYTRA_CHESTPLATE.get(), ModItems.NETHERITE_ELYTRA_CHESTPLATE.get())) {
            ItemStack chestplate = new ItemStack(item);
            player.setItemSlot(EquipmentSlot.CHEST, chestplate);
            check(player.tryToStartFallFlying(), DevTest.path(item) + ": can't start gliding");
            for (int tick = 0; tick < 2000; tick++) {
                check(player.glideTick(), DevTest.path(item) + ": gliding stopped at tick " + tick);
            }
            check(chestplate.getDamageValue() == 0, DevTest.path(item) + " damaged by gliding: " + chestplate.getDamageValue());
            player.stopFallFlying();

            ItemStack almostBroken = new ItemStack(item);
            almostBroken.setDamageValue(almostBroken.getMaxDamage() - 1);
            player.setItemSlot(EquipmentSlot.CHEST, almostBroken);
            check(!player.canStartGliding(), DevTest.path(item) + " with 1 durability left can still glide (vanilla says it can't)");
        }

        ItemStack elytra = new ItemStack(Items.ELYTRA);
        player.setItemSlot(EquipmentSlot.CHEST, elytra);
        check(player.tryToStartFallFlying(), "control: a vanilla elytra can't start gliding");
        for (int tick = 0; tick < 2000 && player.glideTick(); tick++) {
        }
        check(elytra.getDamageValue() > 0, "control: a vanilla elytra should lose durability");
        ElytraChestplate.LOGGER.info("[TEST] gliding 2000 ticks: 5 elytra chestplates lost 0 durability, a vanilla elytra lost {}",
                elytra.getDamageValue());
        helper.succeed();
    }

    /** A vanilla elytra chestplate + trim template + trim material in a real smithing table gives the trimmed chestplate. */
    public static void smithingTableTrimsVanillaElytraChestplates(GameTestHelper helper) {
        List<String> problems = SmithingTableTrimCheck.problems(helper, List.of(ModItems.IRON_ELYTRA_CHESTPLATE.get(),
                ModItems.GOLDEN_ELYTRA_CHESTPLATE.get(), ModItems.DIAMOND_ELYTRA_CHESTPLATE.get(), ModItems.NETHERITE_ELYTRA_CHESTPLATE.get(),
                ModItems.LEATHER_ELYTRA_CHESTPLATE.get()));
        check(problems.isEmpty(), String.join("; ", problems));
        helper.succeed();
    }

    /**
     * Enchantments say which items they accept with item tags, so the elytra chestplates are in minecraft:chest_armor.
     * Each one must accept exactly the enchantments a vanilla chestplate accepts, at the anvil and at the enchanting
     * table (checked against the vanilla iron chestplate).
     */
    public static void elytraChestplatesAcceptChestplateEnchantments(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        List<ResourceKey<Enchantment>> keys = List.of(Enchantments.PROTECTION, Enchantments.FIRE_PROTECTION, Enchantments.BLAST_PROTECTION,
                Enchantments.PROJECTILE_PROTECTION, Enchantments.THORNS, Enchantments.UNBREAKING, Enchantments.MENDING, Enchantments.BINDING_CURSE,
                Enchantments.VANISHING_CURSE, Enchantments.SHARPNESS, Enchantments.FEATHER_FALLING);
        String expected = acceptedEnchantments(level, keys, new ItemStack(Items.IRON_CHESTPLATE));
        List<Item> all = DevTest.allElytraChestplates();
        for (Item item : all) {
            String accepted = acceptedEnchantments(level, keys, new ItemStack(item));
            check(accepted.equals(expected), DevTest.path(item) + " accepts " + accepted + ", a vanilla chestplate " + expected);
        }
        ElytraChestplate.LOGGER.info("[TEST] enchantments: all {} elytra chestplates accept the same as a vanilla chestplate: {}", all.size(), expected);
        helper.succeed();
    }

    /**
     * Every elytra chestplate (with Advanced Netherite: theirs too) is in the chestplate tags other mods look for:
     * minecraft:chest_armor (vanilla's own list) and c:armors (NeoForge and Fabric's "any armor"), and can be trimmed
     * (minecraft:trimmable_armor).
     */
    public static void elytraChestplatesInChestplateTags(GameTestHelper helper) {
        List<Item> all = DevTest.allElytraChestplates();
        List<Identifier> tags = List.of(Identifier.withDefaultNamespace("chest_armor"), Identifier.fromNamespaceAndPath("c", "armors"),
                Identifier.withDefaultNamespace("trimmable_armor"));
        for (Identifier id : tags) {
            TagKey<Item> tag = TagKey.create(Registries.ITEM, id);
            List<String> missing = all.stream().filter(item -> !new ItemStack(item).is(tag)).map(DevTest::path).toList();
            check(missing.isEmpty(), "not in #" + id + ": " + missing);
        }
        ElytraChestplate.LOGGER.info("[TEST] chestplate tags {}: all {} elytra chestplates listed", tags, all.size());
        helper.succeed();
    }

    /**
     * New on 1.21.11 (decided for the port): Piglins ignore a player wearing one of the minecraft:piglin_safe_armor
     * items (before 1.21.2: any armor made of gold). The golden elytra chestplate is in it, the other vanilla tiers are
     * not, and each Advanced Netherite elytra version is in it exactly when its original is.
     */
    public static void piglinSafeArmorTag(GameTestHelper helper) {
        List<String> lines = new ArrayList<>();
        for (Item item : List.of(ModItems.LEATHER_ELYTRA_CHESTPLATE.get(), ModItems.IRON_ELYTRA_CHESTPLATE.get(), ModItems.GOLDEN_ELYTRA_CHESTPLATE.get(),
                ModItems.DIAMOND_ELYTRA_CHESTPLATE.get(), ModItems.NETHERITE_ELYTRA_CHESTPLATE.get())) {
            boolean safe = new ItemStack(item).is(ItemTags.PIGLIN_SAFE_ARMOR);
            check(safe == (item == ModItems.GOLDEN_ELYTRA_CHESTPLATE.get()), DevTest.path(item) + " piglin safe: " + safe);
            lines.add(DevTest.path(item) + "=" + safe);
        }
        for (FusedChestplates.Entry entry : FusedChestplates.all()) {
            boolean original = new ItemStack(entry.original()).is(ItemTags.PIGLIN_SAFE_ARMOR);
            boolean fused = new ItemStack(entry.fused()).is(ItemTags.PIGLIN_SAFE_ARMOR);
            check(original == fused, DevTest.path(entry.fused()) + " piglin safe: " + fused + ", its original: " + original);
            lines.add(DevTest.path(entry.fused()) + "=" + fused);
        }
        ElytraChestplate.LOGGER.info("[TEST] piglin_safe_armor: {}", lines);
        helper.succeed();
    }

    /** Each elytra chestplate looks like its tier: its own equipment look, which uses the vanilla armor look's trim colors. */
    public static void equipmentLooks(GameTestHelper helper) {
        for (Item item : DevTest.allElytraChestplates()) {
            check(item instanceof ElytraChestplateItem, DevTest.path(item) + " is not an ElytraChestplateItem");
            ResourceKey<EquipmentAsset> asset = asset(item);
            check(asset != null && asset.identifier().getNamespace().equals(ElytraChestplate.MODID), DevTest.path(item) + " look: " + asset);
            check(new ItemStack(item).has(DataComponents.GLIDER), DevTest.path(item) + " has no glider component");
        }
        // The trim color on the iron one is "iron_darker" for an iron trim, like on a vanilla iron chestplate. Since 26.3
        // this is in the (client) equipment files' trim_overrides, so it is read from the mod's own files.
        ServerLevel level = helper.getLevel();
        TrimMaterial iron = level.registryAccess().lookupOrThrow(Registries.TRIM_MATERIAL)
                .getOrThrow(net.minecraft.world.item.equipment.trim.TrimMaterials.IRON).value();
        String ours = trimPaletteName(iron, net.minecraft.world.item.equipment.trim.TrimMaterials.IRON.identifier(), asset(ModItems.IRON_ELYTRA_CHESTPLATE.get()));
        String diamond = trimPaletteName(iron, net.minecraft.world.item.equipment.trim.TrimMaterials.IRON.identifier(), asset(ModItems.DIAMOND_ELYTRA_CHESTPLATE.get()));
        check(ours.equals("iron_darker") && diamond.equals("iron"), "iron trim color: on iron " + ours + ", on diamond " + diamond);
        helper.succeed();
    }

    /**
     * The palette name a trim in this material gets on this look ("iron_darker", "iron"), the way the game picks it: the
     * first trim_overrides entry for this material in the look's equipment file (assets/[ns]/equipment/[name].json,
     * read from this mod's jar), or else the material's own palette. (Only overrides that name a material and no
     * pattern, which is all this mod's files have.)
     */
    private static String trimPaletteName(TrimMaterial material, Identifier materialId, ResourceKey<EquipmentAsset> asset) {
        String file = "/assets/" + asset.identifier().getNamespace() + "/equipment/" + asset.identifier().getPath() + ".json";
        Identifier palette = material.paletteId();
        try (InputStream in = CoreChecks.class.getResourceAsStream(file)) {
            check(in != null, "equipment file missing: " + file);
            JsonObject json = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
            if (json.has("trim_overrides")) {
                for (JsonElement element : json.getAsJsonArray("trim_overrides")) {
                    JsonObject when = element.getAsJsonObject().getAsJsonObject("when");
                    if (when.has("material") && !when.has("pattern") && when.get("material").getAsString().equals(materialId.toString())) {
                        palette = Identifier.parse(element.getAsJsonObject().get("palette").getAsString());
                        break;
                    }
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("could not read " + file, e);
        }
        return palette.getPath().substring(palette.getPath().lastIndexOf('/') + 1);
    }

    // ---------------------------------------------------------------------------------------------------------------

    static ResourceKey<EquipmentAsset> asset(Item item) {
        var equippable = new ItemStack(item).get(DataComponents.EQUIPPABLE);
        return equippable == null ? null : equippable.assetId().orElse(null);
    }

    /** Every smithing recipe that matches (vanilla only asks for the first one; the tests want to know there's just one). */
    static List<RecipeHolder<SmithingRecipe>> smithingRecipesFor(ServerLevel level, SmithingRecipeInput input) {
        List<RecipeHolder<SmithingRecipe>> found = new ArrayList<>();
        for (RecipeHolder<?> holder : level.recipeAccess().getRecipes()) {
            if (holder.value().getType() == RecipeType.SMITHING && ((SmithingRecipe) holder.value()).matches(input, level)) {
                @SuppressWarnings("unchecked")
                RecipeHolder<SmithingRecipe> smithing = (RecipeHolder<SmithingRecipe>) holder;
                found.add(smithing);
            }
        }
        return found;
    }

    /** "anvil:" the enchantments the item accepts at all, "table:" the ones the enchanting table can give it. */
    private static String acceptedEnchantments(ServerLevel level, List<ResourceKey<Enchantment>> keys, ItemStack stack) {
        List<String> anvil = new ArrayList<>();
        List<String> table = new ArrayList<>();
        for (ResourceKey<Enchantment> key : keys) {
            Enchantment enchantment = enchantment(level, key).value();
            if (enchantment.canEnchant(stack)) {
                anvil.add(key.identifier().getPath());
            }
            if (enchantment.isPrimaryItem(stack)) {
                table.add(key.identifier().getPath());
            }
        }
        return "anvil " + anvil + ", table " + table;
    }

    static Holder<Enchantment> enchantment(ServerLevel level, ResourceKey<Enchantment> key) {
        return level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(key);
    }

    static Holder<TrimPattern> pattern(ServerLevel level, ResourceKey<TrimPattern> key) {
        return level.registryAccess().lookupOrThrow(Registries.TRIM_PATTERN).getOrThrow(key);
    }
}
