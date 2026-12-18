package com.rustercraft.elytrachestplate.devtest;

import com.rustercraft.elytrachestplate.ElytraChestplate;
import com.rustercraft.elytrachestplate.client.WingTrimOverlays;
import com.rustercraft.elytrachestplate.compat.FusedChestplates;
import com.rustercraft.elytrachestplate.registry.ModItems;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterials;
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
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

import static com.rustercraft.elytrachestplate.devtest.DevTest.check;
import static com.rustercraft.elytrachestplate.devtest.DevTest.hooks;

/**
 * DEVELOPMENT ONLY. Checks that run with or without Advanced Netherite. Loader-neutral: each loader's CoreGameTests
 * runs them as game tests (one test per method, same name).
 */
public final class CoreChecks {
    private CoreChecks() {
    }

    /** The vanilla fusion still gives the vanilla elytra chestplate, only once, keeping enchantments and damage. */
    public static void vanillaFusionUnchanged(GameTestHelper helper) {
        Level level = helper.getLevel();
        Holder<Enchantment> protection = enchantment(level, Enchantments.PROTECTION);
        ItemStack base = new ItemStack(Items.IRON_CHESTPLATE);
        base.enchant(protection, 3);
        base.setDamageValue(10);
        SmithingRecipeInput input = new SmithingRecipeInput(new ItemStack(ModItems.ELYTRA_FUSION_SMITHING_TEMPLATE.get()), base,
                new ItemStack(ModItems.SKY_FUSION_CORE.get()));
        List<RecipeHolder<SmithingRecipe>> recipes = level.getRecipeManager().getRecipesFor(RecipeType.SMITHING, input, level);
        check(recipes.size() == 1, "expected exactly 1 smithing recipe for iron chestplate + core, got " + recipes.size());
        ItemStack result = recipes.get(0).value().assemble(input, level.registryAccess());
        check(result.is(ModItems.IRON_ELYTRA_CHESTPLATE.get()), "result is " + result);
        check(EnchantmentHelper.getItemEnchantmentLevel(protection, result) == 3 && result.getDamageValue() == 10, "enchantment/damage not kept");
        helper.succeed();
    }

    /** One elytra version per chestplate of each installed mod, and none when no such mod is installed. */
    public static void compatListMatchesInstalledMods(GameTestHelper helper) {
        boolean installed = DevTest.advancedNetheriteInstalled();
        long theirChestplates = BuiltInRegistries.ITEM.entrySet().stream()
                .filter(e -> e.getKey().location().getNamespace().equals("advancednetherite"))
                .filter(e -> e.getValue() instanceof ArmorItem armor && armor.getType() == ArmorItem.Type.CHESTPLATE)
                .count();
        ElytraChestplate.LOGGER.info("[TEST] Advanced Netherite installed: {}, its chestplates: {}, elytra versions made: {}",
                installed, theirChestplates, FusedChestplates.all().size());
        check(FusedChestplates.all().size() == theirChestplates, "elytra versions: " + FusedChestplates.all().size() + ", chestplates: " + theirChestplates);
        if (!installed) {
            check(FusedChestplates.all().isEmpty(), "elytra versions exist without Advanced Netherite");
        }
        helper.succeed();
    }

    /**
     * The wing trim file names are valid for vanilla names AND names with a colon (this used to crash). Since 1.20.5 every
     * armor material is named with a colon ("minecraft:gold"); the folder is still the part after it ("gold").
     */
    public static void wingTrimOverlayNames(GameTestHelper helper) {
        ResourceLocation coast = ResourceLocation.withDefaultNamespace("coast");

        List<String> gold = WingTrimOverlays.candidates(ArmorMaterials.GOLD, coast);
        check(gold.equals(List.of("trims/overlays/gold/coast", "trims/overlays/coast", "trims/elytra_trim_overlay")), "vanilla gold: " + gold);

        List<String> modded = WingTrimOverlays.candidates("advancednetherite:netherite_iron", coast);
        check(modded.get(0).equals("trims/overlays/netherite_iron/coast"), "modded: " + modded);

        List<String> weird = WingTrimOverlays.candidates("Some Mod:Bad Name", coast);
        check(weird.equals(List.of("trims/overlays/coast", "trims/elytra_trim_overlay")), "invalid name: " + weird);

        // These are the texture names renderTrim builds; any invalid character would throw here.
        for (List<String> list : List.of(gold, modded, weird)) {
            for (String overlay : list) {
                ResourceLocation.fromNamespaceAndPath(ElytraChestplate.MODID, overlay + "_gold_darker");
            }
        }
        helper.succeed();
    }

    /** Gliding never damages the vanilla elytra chestplates (and a real elytra does, so the test would notice). */
    public static void vanillaFlightNoDamage(GameTestHelper helper) {
        Player player = hooks().glidingTestPlayer(helper);
        ItemStack chestplate = new ItemStack(ModItems.NETHERITE_ELYTRA_CHESTPLATE.get());
        player.setItemSlot(EquipmentSlot.CHEST, chestplate);
        check(hooks().canGlide(player, chestplate), "can't fly");
        for (int tick = 0; tick < 2000; tick++) {
            check(hooks().glideTick(player, chestplate, tick), "flight stopped at tick " + tick);
        }
        check(chestplate.getDamageValue() == 0, "elytra chestplate damaged by flying: " + chestplate.getDamageValue());

        ItemStack elytra = new ItemStack(Items.ELYTRA);
        player.setItemSlot(EquipmentSlot.CHEST, elytra);
        for (int tick = 0; tick < 2000; tick++) {
            hooks().vanillaElytraTick(player, elytra, tick);
        }
        check(elytra.getDamageValue() > 0, "control: a vanilla elytra should lose durability");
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
     * Since Minecraft 1.21, enchantments say which items they accept with item tags, so the elytra chestplates are in
     * minecraft:chest_armor (data/minecraft/tags/item/chest_armor.json). Each one must accept exactly the enchantments a
     * vanilla chestplate accepts, at the anvil and at the enchanting table (checked against the vanilla iron chestplate).
     */
    public static void elytraChestplatesAcceptChestplateEnchantments(GameTestHelper helper) {
        Level level = helper.getLevel();
        List<ResourceKey<Enchantment>> keys = List.of(Enchantments.PROTECTION, Enchantments.FIRE_PROTECTION, Enchantments.BLAST_PROTECTION,
                Enchantments.PROJECTILE_PROTECTION, Enchantments.THORNS, Enchantments.UNBREAKING, Enchantments.MENDING, Enchantments.BINDING_CURSE,
                Enchantments.VANISHING_CURSE, Enchantments.SHARPNESS, Enchantments.FEATHER_FALLING);
        String expected = acceptedEnchantments(level, keys, new ItemStack(Items.IRON_CHESTPLATE));
        for (Item item : allElytraChestplates()) {
            String accepted = acceptedEnchantments(level, keys, new ItemStack(item));
            check(accepted.equals(expected), DevTest.path(item) + " accepts " + accepted + ", a vanilla chestplate " + expected);
        }
        ElytraChestplate.LOGGER.info("[TEST] enchantments: all {} elytra chestplates accept the same as a vanilla chestplate: {}",
                allElytraChestplates().size(), expected);
        helper.succeed();
    }

    /**
     * Every elytra chestplate (with Advanced Netherite: theirs too) is in the chestplate tags other mods look for:
     * minecraft:chest_armor (vanilla's own list since 1.21) and c:armors (NeoForge and Fabric's "any armor").
     */
    public static void elytraChestplatesInChestplateTags(GameTestHelper helper) {
        List<Item> all = allElytraChestplates();
        List<ResourceLocation> tags = List.of(ResourceLocation.withDefaultNamespace("chest_armor"), ResourceLocation.fromNamespaceAndPath("c", "armors"));
        for (ResourceLocation id : tags) {
            TagKey<Item> tag = TagKey.create(Registries.ITEM, id);
            List<String> missing = all.stream().filter(item -> !new ItemStack(item).is(tag)).map(DevTest::path).toList();
            check(missing.isEmpty(), "not in #" + id + ": " + missing);
        }
        ElytraChestplate.LOGGER.info("[TEST] chestplate tags {}: all {} elytra chestplates listed", tags, all.size());
        helper.succeed();
    }

    /** "anvil:" the enchantments the item accepts at all, "table:" the ones the enchanting table can give it. */
    private static String acceptedEnchantments(Level level, List<ResourceKey<Enchantment>> keys, ItemStack stack) {
        List<String> anvil = new ArrayList<>();
        List<String> table = new ArrayList<>();
        for (ResourceKey<Enchantment> key : keys) {
            Enchantment enchantment = enchantment(level, key).value();
            if (enchantment.canEnchant(stack)) {
                anvil.add(key.location().getPath());
            }
            if (enchantment.isPrimaryItem(stack)) {
                table.add(key.location().getPath());
            }
        }
        return "anvil " + anvil + ", table " + table;
    }

    private static Holder<Enchantment> enchantment(Level level, ResourceKey<Enchantment> key) {
        return level.registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(key);
    }

    private static List<Item> allElytraChestplates() {
        List<Item> all = new ArrayList<>(List.of(ModItems.LEATHER_ELYTRA_CHESTPLATE.get(), ModItems.IRON_ELYTRA_CHESTPLATE.get(),
                ModItems.GOLDEN_ELYTRA_CHESTPLATE.get(), ModItems.DIAMOND_ELYTRA_CHESTPLATE.get(), ModItems.NETHERITE_ELYTRA_CHESTPLATE.get()));
        FusedChestplates.all().forEach(entry -> all.add(entry.fused()));
        return all;
    }
}
