package com.rustercraft.elytrachestplate.devtest;

import net.minecraft.world.entity.EntityTypes;
import com.rustercraft.elytrachestplate.ElytraChestplate;
import com.rustercraft.elytrachestplate.client.WingTrims;
import com.rustercraft.elytrachestplate.compat.FusedChestplates;
import com.rustercraft.elytrachestplate.registry.ModItems;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enderman;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SmithingRecipe;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.item.equipment.trim.ArmorTrim;
import net.minecraft.world.item.equipment.trim.TrimMaterials;
import net.minecraft.world.item.equipment.trim.TrimPatterns;
import net.minecraft.world.level.GameType;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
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
    /** Everything that makes the chestplate what it is, copied from the original (since 1.21.2 these are item components). */
    private static final List<DataComponentType<?>> COPIED = List.of(DataComponents.ATTRIBUTE_MODIFIERS, DataComponents.MAX_DAMAGE,
            DataComponents.MAX_STACK_SIZE, DataComponents.ENCHANTABLE, DataComponents.REPAIRABLE, DataComponents.DAMAGE_RESISTANT,
            DataComponents.RARITY);

    private AdvancedNetheriteChecks() {
    }

    /** Every Advanced Netherite chestplate has an elytra version with the expected name. */
    public static void everyChestplateHasElytraVersion(GameTestHelper helper) {
        List<Item> theirs = DevTest.advancedNetheriteChestplates();
        check(theirs.size() == 4, "expected 4 Advanced Netherite chestplates, found " + theirs.size());
        for (Item original : theirs) {
            Item fused = FusedChestplates.fusedFor(original);
            String originalId = DevTest.path(original);
            check(fused != null, "no elytra version of " + originalId);
            String fusedId = DevTest.id(fused);
            String expected = NS + ":" + originalId.replace("_chestplate", "_elytra_chestplate");
            check(fusedId.equals(expected), "name " + fusedId + ", expected " + expected);
            check(hooks().usesAdvancedHooks(fused), fusedId + " doesn't use IAdvancedHooks");
            ElytraChestplate.LOGGER.info("[TEST] {} -> {}", originalId, fusedId);
        }
        helper.succeed();
    }

    /**
     * Armor, toughness, knockback, durability, enchantability, repair item, rarity and fire resistance match (all item
     * components since 1.21.2), and it is worn the same way (same slot and sound); only its look and gliding differ.
     */
    public static void statsMatchOriginal(GameTestHelper helper) {
        for (FusedChestplates.Entry entry : entries()) {
            ItemStack original = new ItemStack(entry.original());
            ItemStack fused = new ItemStack(entry.fused());
            String name = name(entry);
            for (DataComponentType<?> type : COPIED) {
                check(Objects.equals(fused.get(type), original.get(type)), name + ": " + BuiltInRegistries.DATA_COMPONENT_TYPE.getKey(type)
                        + " is " + fused.get(type) + ", original " + original.get(type));
            }
            check(attributes(fused).equals(attributes(original)), name + ": attributes " + attributes(fused) + " vs " + attributes(original));
            Equippable a = fused.get(DataComponents.EQUIPPABLE);
            Equippable b = original.get(DataComponents.EQUIPPABLE);
            check(a.slot() == b.slot() && a.equipSound().equals(b.equipSound()) && a.dispensable() == b.dispensable() && a.swappable() == b.swappable()
                    && a.damageOnHurt() == b.damageOnHurt(), name + ": worn differently: " + a + " vs " + b);
            check(a.assetId().isPresent() && a.assetId().get().identifier().getNamespace().equals(NS), name + ": look " + a.assetId());
            check(fused.has(DataComponents.GLIDER) && !original.has(DataComponents.GLIDER), name + ": glider component");
            check(fused.has(DataComponents.DAMAGE_RESISTANT), name + ": not fire resistant");
            check(new ItemEntity(helper.getLevel(), 0, 0, 0, fused.copy()).fireImmune(), name + ": dropped item burns");
            ElytraChestplate.LOGGER.info("[TEST] {}: attributes {}, durability {}, enchantability {}, rarity {}, fire resistant {}",
                    name, attributes(fused), fused.getMaxDamage(), fused.get(DataComponents.ENCHANTABLE), fused.getRarity(), fused.has(DataComponents.DAMAGE_RESISTANT));
        }
        helper.succeed();
    }

    /**
     * Perks: with only the chestplate on, each mob is calmed exactly like with the original chestplate, and exactly
     * as Advanced Netherite's settings say (its item tags since its 1.21.1 versions). Where the settings can be
     * changed while the game runs, every one is flipped and checked again, and put back.
     */
    public static void perksFollowOriginalAndConfig(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        Enderman enderman = helper.spawn(EntityTypes.ENDERMAN, 1, 1, 1);
        Phantom phantom = helper.spawn(EntityTypes.PHANTOM, 1, 2, 1);
        Piglin piglin = helper.spawn(EntityTypes.PIGLIN, 1, 1, 1);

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
        ServerLevel level = helper.getLevel();
        for (FusedChestplates.Entry entry : entries()) {
            ItemStack base = new ItemStack(entry.original());
            base.enchant(CoreChecks.enchantment(level, Enchantments.PROTECTION), 4);
            base.setDamageValue(25);
            base.set(DataComponents.CUSTOM_NAME, Component.literal("My chestplate"));
            base.set(DataComponents.TRIM, trim(level));

            SmithingRecipeInput input = new SmithingRecipeInput(new ItemStack(ModItems.ELYTRA_FUSION_SMITHING_TEMPLATE.get()), base,
                    new ItemStack(ModItems.SKY_FUSION_CORE.get()));
            List<RecipeHolder<SmithingRecipe>> recipes = CoreChecks.smithingRecipesFor(level, input);
            check(recipes.size() == 1, name(entry) + ": " + recipes.size() + " matching recipes");
            ItemStack result = recipes.get(0).value().assemble(input);
            check(result.is(entry.fused()), name(entry) + ": result is " + result);
            // Everything that was added to the chestplate (its "components patch"), and nothing else, is on the result.
            check(result.getComponentsPatch().equals(base.getComponentsPatch()), name(entry) + ": enchantments/damage/name/trim not kept: "
                    + result.getComponentsPatch() + " vs " + base.getComponentsPatch());

            SmithingRecipeInput wrong = new SmithingRecipeInput(new ItemStack(ModItems.ELYTRA_FUSION_SMITHING_TEMPLATE.get()), new ItemStack(entry.original()),
                    new ItemStack(Items.DIAMOND));
            check(CoreChecks.smithingRecipesFor(level, wrong).isEmpty(), name(entry) + ": fused without a Sky Fusion Core");
        }
        helper.succeed();
    }

    /** The elytra versions accept armor trims at the smithing table, and their own wing trim pictures are looked for first. */
    public static void trimsOnElytraVersion(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        for (FusedChestplates.Entry entry : entries()) {
            SmithingRecipeInput input = new SmithingRecipeInput(new ItemStack(Items.COAST_ARMOR_TRIM_SMITHING_TEMPLATE), new ItemStack(entry.fused()),
                    new ItemStack(Items.GOLD_INGOT));
            List<RecipeHolder<SmithingRecipe>> recipes = CoreChecks.smithingRecipesFor(level, input);
            check(recipes.size() == 1, name(entry) + ": " + recipes.size() + " trim recipes");
            ItemStack result = recipes.get(0).value().assemble(input);
            check(result.is(entry.fused()) && result.has(DataComponents.TRIM), name(entry) + ": trim not applied");

            List<Identifier> pictures = WingTrims.candidates(TrimPatterns.COAST.identifier(), CoreChecks.asset(entry.fused()));
            String tier = DevTest.path(entry.original()).replace("_chestplate", ""); // "netherite_iron"
            check(pictures.get(0).equals(Identifier.fromNamespaceAndPath(NS, "trims/entity/wings/" + tier + "/coast")), name(entry) + ": " + pictures);
        }
        helper.succeed();
    }

    /** An Advanced Netherite elytra chestplate + trim template + trim material in a real smithing table gives it trimmed. */
    public static void smithingTableTrimsAdvancedNetheriteElytraChestplates(GameTestHelper helper) {
        List<String> problems = SmithingTableTrimCheck.problems(helper, entries().stream().map(FusedChestplates.Entry::fused).toList());
        check(problems.isEmpty(), String.join("; ", problems));
        helper.succeed();
    }

    /** Gliding works, and never damages the elytra versions; the original chestplates can't glide. */
    public static void flightNoDamage(GameTestHelper helper) {
        for (FusedChestplates.Entry entry : entries()) {
            GlidingTestPlayer player = new GlidingTestPlayer(helper.getLevel());
            ItemStack chestplate = new ItemStack(entry.fused());
            player.setItemSlot(EquipmentSlot.CHEST, chestplate);
            check(player.tryToStartFallFlying(), name(entry) + ": can't start gliding");
            for (int tick = 0; tick < 2000; tick++) {
                check(player.glideTick(), name(entry) + ": gliding stopped at tick " + tick);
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
        return DevTest.path(entry.fused());
    }

    /** "E" if Endermen stay calm, "P" phantoms, "G" piglins, "-" if not, wearing only this chestplate. */
    private static String perks(Player player, Enderman enderman, Phantom phantom, Piglin piglin, ItemStack chestplate) {
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            player.setItemSlot(slot, ItemStack.EMPTY);
        }
        player.setItemSlot(EquipmentSlot.CHEST, chestplate);
        return hooks().advancedNetheritePerks(player, enderman, phantom, piglin);
    }

    /**
     * The stack's attributes when worn on the chest. Leaves out NeoForge's neoforge:gliding_flight (since NeoForge
     * 26.2): NeoForge gives it to every item that can glide, so only the elytra version has it, on purpose.
     */
    private static Map<String, List<Double>> attributes(ItemStack stack) {
        Map<String, List<Double>> result = new TreeMap<>();
        stack.forEachModifier(EquipmentSlot.CHEST, (attribute, modifier) -> {
            if (!attribute.is(Identifier.fromNamespaceAndPath("neoforge", "gliding_flight"))) {
                result.computeIfAbsent(attribute.value().getDescriptionId(), k -> new ArrayList<>()).add(modifier.amount());
            }
        });
        result.values().forEach(list -> list.sort(Double::compare));
        return result;
    }

    private static ArmorTrim trim(ServerLevel level) {
        return new ArmorTrim(level.registryAccess().lookupOrThrow(Registries.TRIM_MATERIAL).getOrThrow(TrimMaterials.GOLD),
                CoreChecks.pattern(level, TrimPatterns.COAST));
    }
}
