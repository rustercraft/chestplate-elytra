package com.rustercraft.elytrachestplate.devtest;

import com.rustercraft.elytrachestplate.ElytraChestplate;
import com.rustercraft.elytrachestplate.client.WingTrimOverlays;
import com.rustercraft.elytrachestplate.compat.FusedChestplates;
import com.rustercraft.elytrachestplate.platform.Services;
import com.rustercraft.elytrachestplate.registry.ModItems;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SmithingRecipe;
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
        ItemStack base = new ItemStack(Items.IRON_CHESTPLATE);
        base.enchant(Enchantments.ALL_DAMAGE_PROTECTION, 3);
        base.setDamageValue(10);
        SimpleContainer input = new SimpleContainer(new ItemStack(ModItems.ELYTRA_FUSION_SMITHING_TEMPLATE.get()), base,
                new ItemStack(ModItems.SKY_FUSION_CORE.get()));
        List<SmithingRecipe> recipes = level.getRecipeManager().getRecipesFor(RecipeType.SMITHING, input, level);
        check(recipes.size() == 1, "expected exactly 1 smithing recipe for iron chestplate + core, got " + recipes.size());
        ItemStack result = recipes.get(0).assemble(input, level.registryAccess());
        check(result.is(ModItems.IRON_ELYTRA_CHESTPLATE.get()), "result is " + result);
        check(EnchantmentHelper.getItemEnchantmentLevel(Enchantments.ALL_DAMAGE_PROTECTION, result) == 3 && result.getDamageValue() == 10, "enchantment/damage not kept");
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

    /** The wing trim file names are valid for vanilla names AND names with a colon (this used to crash). */
    public static void wingTrimOverlayNames(GameTestHelper helper) {
        ResourceLocation coast = new ResourceLocation("minecraft", "coast");

        List<String> gold = WingTrimOverlays.candidates(ArmorMaterials.GOLD, coast);
        check(gold.equals(List.of("trims/overlays/gold/coast", "trims/overlays/coast", "trims/elytra_trim_overlay")), "vanilla gold: " + gold);

        List<String> modded = WingTrimOverlays.candidates(material("advancednetherite:netherite_iron"), coast);
        check(modded.get(0).equals("trims/overlays/netherite_iron/coast"), "modded: " + modded);

        List<String> weird = WingTrimOverlays.candidates(material("Some Mod:Bad Name"), coast);
        check(weird.equals(List.of("trims/overlays/coast", "trims/elytra_trim_overlay")), "invalid name: " + weird);

        // These are the texture names renderTrim builds; any invalid character would throw here.
        for (List<String> list : List.of(gold, modded, weird)) {
            for (String overlay : list) {
                new ResourceLocation(ElytraChestplate.MODID, overlay + "_gold_darker");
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
     * Tool Trims (a data-only mod) replaces the vanilla armor trim recipes with ones that only accept its own list,
     * tooltrims:trimmable_armor_only. Every elytra chestplate must be on that list, or it can't be trimmed with Tool Trims
     * installed. Works with or without Tool Trims (the list is just data). For the real smithing table check with Tool Trims,
     * run the game tests with -PwithToolTrims (-PwithAdvancedNetherite)
     */
    public static void elytraChestplatesOnToolTrimsArmorList(GameTestHelper helper) {
        TagKey<Item> toolTrimsArmor = TagKey.create(Registries.ITEM, new ResourceLocation("tooltrims", "trimmable_armor_only"));
        List<Item> all = new ArrayList<>(List.of(ModItems.LEATHER_ELYTRA_CHESTPLATE.get(), ModItems.IRON_ELYTRA_CHESTPLATE.get(),
                ModItems.GOLDEN_ELYTRA_CHESTPLATE.get(), ModItems.DIAMOND_ELYTRA_CHESTPLATE.get(), ModItems.NETHERITE_ELYTRA_CHESTPLATE.get()));
        FusedChestplates.all().forEach(entry -> all.add(entry.fused()));
        List<String> missing = all.stream().filter(item -> !new ItemStack(item).is(toolTrimsArmor))
                .map(item -> BuiltInRegistries.ITEM.getKey(item).getPath()).toList();
        check(missing.isEmpty(), "not in tooltrims:trimmable_armor_only: " + missing);
        helper.succeed();
    }

    private static ArmorMaterial material(String name) {
        return new ArmorMaterial() {
            public int getDurabilityForType(ArmorItem.Type type) { return 1; }
            public int getDefenseForType(ArmorItem.Type type) { return 1; }
            public int getEnchantmentValue() { return 1; }
            public SoundEvent getEquipSound() { return SoundEvents.ARMOR_EQUIP_GENERIC; }
            public Ingredient getRepairIngredient() { return Ingredient.EMPTY; }
            public String getName() { return name; }
            public float getToughness() { return 0; }
            public float getKnockbackResistance() { return 0; }
        };
    }

    /**
     * Every elytra chestplate (with Advanced Netherite: theirs too) is in the shared chestplate tags, so other mods that
     * look for "any chestplate" find them: c:chestplates (Fabric style), c:armors/chestplates, and on Forge also
     * forge:armors/chestplates.
     */
    public static void elytraChestplatesInChestplateTags(GameTestHelper helper) {
        List<Item> all = new ArrayList<>(List.of(ModItems.LEATHER_ELYTRA_CHESTPLATE.get(), ModItems.IRON_ELYTRA_CHESTPLATE.get(),
                ModItems.GOLDEN_ELYTRA_CHESTPLATE.get(), ModItems.DIAMOND_ELYTRA_CHESTPLATE.get(), ModItems.NETHERITE_ELYTRA_CHESTPLATE.get()));
        FusedChestplates.all().forEach(entry -> all.add(entry.fused()));
        List<ResourceLocation> tags = new ArrayList<>(List.of(new ResourceLocation("c", "chestplates"), new ResourceLocation("c", "armors/chestplates")));
        if (Services.PLATFORM.isModLoaded("forge")) {
            tags.add(new ResourceLocation("forge", "armors/chestplates"));
        }
        for (ResourceLocation id : tags) {
            TagKey<Item> tag = TagKey.create(Registries.ITEM, id);
            List<String> missing = all.stream().filter(item -> !new ItemStack(item).is(tag)).map(DevTest::path).toList();
            check(missing.isEmpty(), "not in #" + id + ": " + missing);
        }
        ElytraChestplate.LOGGER.info("[TEST] chestplate tags {}: all {} elytra chestplates listed", tags, all.size());
        helper.succeed();
    }
}
