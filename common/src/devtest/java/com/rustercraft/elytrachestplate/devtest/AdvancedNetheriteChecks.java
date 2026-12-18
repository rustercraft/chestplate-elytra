package com.rustercraft.elytrachestplate.devtest;

import com.rustercraft.elytrachestplate.ElytraChestplate;
import com.rustercraft.elytrachestplate.client.WingTrimOverlays;
import com.rustercraft.elytrachestplate.compat.FusedChestplates;
import com.rustercraft.elytrachestplate.registry.ModItems;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.armortrim.ArmorTrim;
import net.minecraft.world.item.armortrim.TrimMaterial;
import net.minecraft.world.item.armortrim.TrimMaterials;
import net.minecraft.world.item.armortrim.TrimPattern;
import net.minecraft.world.item.armortrim.TrimPatterns;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SmithingRecipe;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.core.registries.BuiltInRegistries;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import static com.rustercraft.elytrachestplate.devtest.DevTest.check;
import static com.rustercraft.elytrachestplate.devtest.DevTest.hooks;

/**
 * DEVELOPMENT ONLY. Checks with Advanced Netherite installed. Loader-neutral: each loader's AdvancedNetheriteGameTests
 * runs them only when Advanced Netherite is installed. Never touches Advanced Netherite's own classes: the few
 * loader-specific questions (its hook interface, how it calms mobs, its settings) go through DevTest.hooks().
 */
public final class AdvancedNetheriteChecks {
    private static final String NS = ElytraChestplate.MODID;

    private AdvancedNetheriteChecks() {
    }

    /** Every Advanced Netherite chestplate has an elytra version with the expected name. */
    public static void everyChestplateHasElytraVersion(GameTestHelper helper) {
        List<Item> theirs = BuiltInRegistries.ITEM.entrySet().stream()
                .filter(e -> e.getKey().location().getNamespace().equals("advancednetherite"))
                .filter(e -> e.getValue() instanceof ArmorItem armor && armor.getType() == ArmorItem.Type.CHESTPLATE)
                .map(Map.Entry::getValue).toList();
        check(theirs.size() == 4, "expected 4 Advanced Netherite chestplates, found " + theirs.size());
        for (Item original : theirs) {
            Item fused = FusedChestplates.fusedFor(original);
            String originalId = BuiltInRegistries.ITEM.getKey(original).getPath();
            check(fused != null, "no elytra version of " + originalId);
            String fusedId = BuiltInRegistries.ITEM.getKey(fused).toString();
            String expected = NS + ":" + originalId.replace("_chestplate", "_elytra_chestplate");
            check(fusedId.equals(expected), "name " + fusedId + ", expected " + expected);
            check(hooks().usesAdvancedHooks(fused), fusedId + " doesn't use IAdvancedHooks");
            ElytraChestplate.LOGGER.info("[TEST] {} -> {}", originalId, fusedId);
        }
        helper.succeed();
    }

    /** Armor, toughness, knockback, durability, enchantability, repair item, sound, rarity and fire resistance match. */
    public static void statsMatchOriginal(GameTestHelper helper) {
        for (FusedChestplates.Entry entry : entries()) {
            ArmorItem original = (ArmorItem) entry.original();
            ArmorItem fused = (ArmorItem) entry.fused();
            String name = name(entry);
            check(fused.getMaterial() == original.getMaterial(), name + ": different material");
            check(fused.getDefense() == original.getDefense(), name + ": armor");
            check(fused.getToughness() == original.getToughness(), name + ": toughness");
            check(attributes(fused).equals(attributes(original)), name + ": attributes " + attributes(fused) + " vs " + attributes(original));
            check(new ItemStack(fused).getMaxDamage() == new ItemStack(original).getMaxDamage(), name + ": durability");
            check(fused.getEnchantmentValue() == original.getEnchantmentValue(), name + ": enchantability");
            check(fused.getEquipSound() == original.getEquipSound(), name + ": equip sound");
            check(new ItemStack(fused).getRarity() == new ItemStack(original).getRarity(), name + ": rarity");
            ItemStack repair = original.getMaterial().value().repairIngredient().get().getItems()[0];
            check(fused.isValidRepairItem(new ItemStack(fused), repair), name + ": can't be repaired with " + repair);
            boolean fireResistant = new ItemStack(fused).has(DataComponents.FIRE_RESISTANT);
            check(fireResistant == new ItemStack(original).has(DataComponents.FIRE_RESISTANT) && fireResistant, name + ": fire resistance");
            ItemEntity dropped = new ItemEntity(helper.getLevel(), 0, 0, 0, new ItemStack(fused));
            check(dropped.fireImmune(), name + ": dropped item burns");
            ElytraChestplate.LOGGER.info("[TEST] {}: armor {}, toughness {}, knockback {}, durability {}, enchantability {}, fire resistant {}",
                    name, fused.getDefense(), fused.getToughness(), fused.getMaterial().value().knockbackResistance(),
                    new ItemStack(fused).getMaxDamage(), fused.getEnchantmentValue(), fireResistant);
        }
        helper.succeed();
    }

    /**
     * Perks: with only the chestplate on, each mob is calmed exactly like with the original chestplate, and exactly
     * as Advanced Netherite's settings say (its config on 1.20.1, its item tags on 1.21.1). Where the settings can be
     * changed while the game runs, every one is flipped and checked again, and put back.
     */
    public static void perksFollowOriginalAndConfig(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        EnderMan enderman = helper.spawn(EntityType.ENDERMAN, 1, 1, 1);
        Phantom phantom = helper.spawn(EntityType.PHANTOM, 1, 2, 1);
        Piglin piglin = helper.spawn(EntityType.PIGLIN, 1, 1, 1);

        check(perks(player, enderman, phantom, piglin, ItemStack.EMPTY).equals("---"), "no chestplate should give no perks");
        check(perks(player, enderman, phantom, piglin, new ItemStack(ModItems.NETHERITE_ELYTRA_CHESTPLATE.get())).equals("---"),
                "vanilla netherite elytra chestplate should give no perks");

        for (boolean flipped : new boolean[]{false, true}) {
            for (FusedChestplates.Entry entry : entries()) {
                List<DevTestHooks.ConfigSwitch> switches = hooks().advancedNetheriteArmorSwitches(entry.original());
                check(switches.size() == 3, name(entry) + ": expected 3 config switches, got " + switches.size());
                if (flipped && !switches.stream().allMatch(DevTestHooks.ConfigSwitch::canSet)) {
                    ElytraChestplate.LOGGER.info("[TEST] {} perks (flipped config): skipped, Advanced Netherite's settings can't be changed while the game runs here",
                            name(entry));
                    continue;
                }
                List<Boolean> saved = switches.stream().map(DevTestHooks.ConfigSwitch::get).toList();
                try {
                    if (flipped) {
                        switches.forEach(s -> s.set(!s.get()));
                    }
                    String expected = (switches.get(0).get() ? "E" : "-") + (switches.get(1).get() ? "P" : "-") + (switches.get(2).get() ? "G" : "-");
                    String original = perks(player, enderman, phantom, piglin, new ItemStack(entry.original()));
                    String fused = perks(player, enderman, phantom, piglin, new ItemStack(entry.fused()));
                    ElytraChestplate.LOGGER.info("[TEST] {} perks ({} config): config {}, original {}, elytra version {}  (E=Endermen P=Phantoms G=Piglins)",
                            name(entry), flipped ? "flipped" : "default", expected, original, fused);
                    check(original.equals(expected), name(entry) + ": original gives " + original + ", config says " + expected);
                    check(fused.equals(expected), name(entry) + ": elytra version gives " + fused + ", config says " + expected);
                } finally {
                    for (int i = 0; i < switches.size(); i++) {
                        if (switches.get(i).canSet()) {
                            switches.get(i).set(saved.get(i));
                        }
                    }
                }
            }
        }
        enderman.discard();
        phantom.discard();
        piglin.discard();
        helper.succeed();
    }

    /** Fusing each tier at the smithing table gives its elytra version and keeps enchantments, damage, name and trim. */
    public static void fusionRecipeEachTier(GameTestHelper helper) {
        Level level = helper.getLevel();
        for (FusedChestplates.Entry entry : entries()) {
            ItemStack base = new ItemStack(entry.original());
            base.enchant(level.registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(Enchantments.PROTECTION), 4);
            base.setDamageValue(25);
            base.set(DataComponents.CUSTOM_NAME, Component.literal("My chestplate"));
            base.set(DataComponents.TRIM, trim(level.registryAccess()));

            SmithingRecipeInput input = new SmithingRecipeInput(new ItemStack(ModItems.ELYTRA_FUSION_SMITHING_TEMPLATE.get()), base,
                    new ItemStack(ModItems.SKY_FUSION_CORE.get()));
            List<RecipeHolder<SmithingRecipe>> recipes = level.getRecipeManager().getRecipesFor(RecipeType.SMITHING, input, level);
            check(recipes.size() == 1, name(entry) + ": " + recipes.size() + " matching recipes");
            ItemStack result = recipes.get(0).value().assemble(input, level.registryAccess());
            check(result.is(entry.fused()), name(entry) + ": result is " + result);
            // Everything that was added to the chestplate (its "components patch"), and nothing else, is on the result.
            check(result.getComponentsPatch().equals(base.getComponentsPatch()), name(entry) + ": enchantments/damage/name/trim not kept: "
                    + result.getComponentsPatch() + " vs " + base.getComponentsPatch());

            SmithingRecipeInput wrong = new SmithingRecipeInput(new ItemStack(ModItems.ELYTRA_FUSION_SMITHING_TEMPLATE.get()), new ItemStack(entry.original()),
                    new ItemStack(Items.DIAMOND));
            check(level.getRecipeManager().getRecipesFor(RecipeType.SMITHING, wrong, level).isEmpty(), name(entry) + ": fused without a Sky Fusion Core");
        }
        helper.succeed();
    }

    /** The elytra versions accept armor trims at the smithing table, and the wing trim file names are valid. */
    public static void trimsOnElytraVersion(GameTestHelper helper) {
        Level level = helper.getLevel();
        for (FusedChestplates.Entry entry : entries()) {
            SmithingRecipeInput input = new SmithingRecipeInput(new ItemStack(Items.COAST_ARMOR_TRIM_SMITHING_TEMPLATE), new ItemStack(entry.fused()),
                    new ItemStack(Items.GOLD_INGOT));
            List<RecipeHolder<SmithingRecipe>> recipes = level.getRecipeManager().getRecipesFor(RecipeType.SMITHING, input, level);
            check(recipes.size() == 1, name(entry) + ": " + recipes.size() + " trim recipes");
            ItemStack result = recipes.get(0).value().assemble(input, level.registryAccess());
            check(result.is(entry.fused()) && result.has(DataComponents.TRIM), name(entry) + ": trim not applied");

            List<String> overlays = WingTrimOverlays.candidates(((ArmorItem) entry.fused()).getMaterial(), TrimPatterns.COAST.location());
            String name = ((ArmorItem) entry.fused()).getMaterial().getRegisteredName();
            String tier = name.substring(name.indexOf(':') + 1); // "advancednetherite:netherite_iron" -> "netherite_iron"
            check(overlays.get(0).equals("trims/overlays/" + tier + "/coast"), name(entry) + ": " + overlays);
        }
        helper.succeed();
    }

    /** An Advanced Netherite elytra chestplate + trim template + trim material in a real smithing table gives it trimmed. */
    public static void smithingTableTrimsAdvancedNetheriteElytraChestplates(GameTestHelper helper) {
        List<String> problems = SmithingTableTrimCheck.problems(helper, entries().stream().map(FusedChestplates.Entry::fused).toList());
        check(problems.isEmpty(), String.join("; ", problems));
        helper.succeed();
    }

    /** Gliding works, and never damages the elytra versions. */
    public static void flightNoDamage(GameTestHelper helper) {
        for (FusedChestplates.Entry entry : entries()) {
            Player player = hooks().glidingTestPlayer(helper);
            ItemStack chestplate = new ItemStack(entry.fused());
            player.setItemSlot(EquipmentSlot.CHEST, chestplate);
            check(player.tryToStartFallFlying(), name(entry) + ": can't start gliding");
            for (int tick = 0; tick < 2000; tick++) {
                check(hooks().glideTick(player, chestplate, tick), name(entry) + ": gliding stopped at tick " + tick);
            }
            check(chestplate.getDamageValue() == 0, name(entry) + ": damaged by gliding: " + chestplate.getDamageValue());

            player.stopFallFlying();
            player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(entry.original()));
            check(!player.tryToStartFallFlying(), name(entry) + ": control: the original chestplate should NOT glide");
        }
        helper.succeed();
    }

    // ---------------------------------------------------------------------------------------------------------------

    private static List<FusedChestplates.Entry> entries() {
        check(FusedChestplates.all().size() == 4, "expected 4 elytra versions, got " + FusedChestplates.all().size());
        return FusedChestplates.all();
    }

    private static String name(FusedChestplates.Entry entry) {
        return BuiltInRegistries.ITEM.getKey(entry.fused()).getPath();
    }

    /** "E" if Endermen stay calm, "P" phantoms, "G" piglins, "-" if not, wearing only this chestplate. */
    private static String perks(Player player, EnderMan enderman, Phantom phantom, Piglin piglin, ItemStack chestplate) {
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            player.setItemSlot(slot, ItemStack.EMPTY);
        }
        player.setItemSlot(EquipmentSlot.CHEST, chestplate);
        return hooks().advancedNetheritePerks(player, enderman, phantom, piglin);
    }

    private static Map<String, List<Double>> attributes(Item item) {
        Map<String, List<Double>> result = new TreeMap<>();
        new ItemStack(item).forEachModifier(EquipmentSlot.CHEST,
                (attribute, modifier) -> result.computeIfAbsent(attribute.value().getDescriptionId(), k -> new ArrayList<>()).add(modifier.amount()));
        result.values().forEach(list -> list.sort(Double::compare));
        return result;
    }

    private static ArmorTrim trim(RegistryAccess registries) {
        Holder<TrimMaterial> gold = registries.registryOrThrow(Registries.TRIM_MATERIAL).getHolderOrThrow(TrimMaterials.GOLD);
        Holder<TrimPattern> coast = registries.registryOrThrow(Registries.TRIM_PATTERN).getHolderOrThrow(TrimPatterns.COAST);
        return new ArmorTrim(gold, coast);
    }
}
