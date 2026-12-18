package com.rustercraft.elytrachestplate.devtest;

import com.rustercraft.elytrachestplate.ElytraChestplate;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SmithingMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.armortrim.ArmorTrim;
import net.minecraft.world.item.armortrim.TrimMaterials;
import net.minecraft.world.item.armortrim.TrimPatterns;
import net.minecraft.core.registries.BuiltInRegistries;

import java.util.ArrayList;
import java.util.List;

/**
 * DEVELOPMENT ONLY. Puts a chestplate in a REAL smithing table screen (the same SmithingMenu a player uses), the way a
 * player does: template, chestplate and trim material into their slots, then reads the result slot.
 * Checks each step: may the item go in its slot? is there a result? does the result have the trim?
 */
final class SmithingTableTrimCheck {
    private SmithingTableTrimCheck() {
    }

    /** Returns one line per chestplate that can't be trimmed (empty list = all fine). */
    static List<String> problems(GameTestHelper helper, List<Item> chestplates) {
        List<String> problems = new ArrayList<>();
        // A plain test player: a test "online" player has no network connection and crashes when the screen messages it.
        Player player = helper.makeMockSurvivalPlayer();
        for (Item chestplate : chestplates) {
            String name = BuiltInRegistries.ITEM.getKey(chestplate).getPath();
            SmithingMenu menu = new SmithingMenu(0, player.getInventory(), ContainerLevelAccess.create(helper.getLevel(), BlockPos.ZERO));
            ItemStack template = new ItemStack(Items.COAST_ARMOR_TRIM_SMITHING_TEMPLATE);
            ItemStack base = new ItemStack(chestplate);
            ItemStack material = new ItemStack(Items.REDSTONE);

            String problem = null;
            if (!menu.getSlot(SmithingMenu.TEMPLATE_SLOT).mayPlace(template)) {
                problem = "trim template not allowed in the template slot";
            } else if (!menu.getSlot(SmithingMenu.BASE_SLOT).mayPlace(base)) {
                problem = "chestplate not allowed in the middle (base) slot";
            } else if (!menu.getSlot(SmithingMenu.ADDITIONAL_SLOT).mayPlace(material)) {
                problem = "trim material not allowed in the material slot";
            } else {
                menu.getSlot(SmithingMenu.TEMPLATE_SLOT).set(template);
                menu.getSlot(SmithingMenu.BASE_SLOT).set(base);
                menu.getSlot(SmithingMenu.ADDITIONAL_SLOT).set(material);
                ItemStack result = menu.getSlot(SmithingMenu.RESULT_SLOT).getItem();
                if (result.isEmpty()) {
                    problem = "no result in the result slot";
                } else if (!result.is(chestplate)) {
                    problem = "result is a different item: " + BuiltInRegistries.ITEM.getKey(result.getItem());
                } else if (ArmorTrim.getTrim(helper.getLevel().registryAccess(), result).isEmpty()) {
                    problem = "result has no trim";
                } else if (!menu.getSlot(SmithingMenu.RESULT_SLOT).mayPickup(player)) {
                    problem = "result can't be taken out";
                } else {
                    // Re-trim the trimmed chestplate with another pattern and material: the new trim must replace the old one.
                    SmithingMenu again = new SmithingMenu(0, player.getInventory(), ContainerLevelAccess.create(helper.getLevel(), BlockPos.ZERO));
                    again.getSlot(SmithingMenu.TEMPLATE_SLOT).set(new ItemStack(Items.WARD_ARMOR_TRIM_SMITHING_TEMPLATE));
                    again.getSlot(SmithingMenu.BASE_SLOT).set(result.copy());
                    again.getSlot(SmithingMenu.ADDITIONAL_SLOT).set(new ItemStack(Items.GOLD_INGOT));
                    ItemStack retrimmed = again.getSlot(SmithingMenu.RESULT_SLOT).getItem();
                    boolean ok = ArmorTrim.getTrim(helper.getLevel().registryAccess(), retrimmed)
                            .map(trim -> trim.pattern().is(TrimPatterns.WARD) && trim.material().is(TrimMaterials.GOLD)).orElse(false);
                    if (!ok) {
                        problem = "re-trimming with ward + gold didn't replace the trim";
                    }
                }
            }
            String line = name + ": " + (problem == null ? "OK, trim applied and re-trimmed" : "FAILS - " + problem);
            ElytraChestplate.LOGGER.info("[TEST] smithing table trim: {}", line);
            if (problem != null) {
                problems.add(line);
            }
        }
        return problems;
    }
}
