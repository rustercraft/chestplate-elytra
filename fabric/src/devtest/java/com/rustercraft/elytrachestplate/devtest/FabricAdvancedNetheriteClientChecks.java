package com.rustercraft.elytrachestplate.devtest;

import net.minecraft.network.chat.Style;
import com.autovw.advancednetherite.config.ConfigHelper;
import com.autovw.advancednetherite.config.IClientConfig;
import com.rustercraft.elytrachestplate.compat.FusedChestplates;
import net.minecraft.ChatFormatting;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import static com.rustercraft.elytrachestplate.devtest.ClientSelfTest.result;
import static com.rustercraft.elytrachestplate.devtest.ClientSelfTest.tooltip;

/**
 * DEVELOPMENT ONLY. The Fabric version of AdvancedNetheriteClientChecks (NeoForge). Advanced Netherite on Fabric has fixed
 * client config values, so the checks run with those values only (they can't be switched like on NeoForge).
 */
final class FabricAdvancedNetheriteClientChecks {
    private FabricAdvancedNetheriteClientChecks() {
    }

    static void run() {
        IClientConfig config = ConfigHelper.get().getClient();
        boolean tooltips = config.showTooltips();
        boolean matching = config.matchingDurabilityBars();
        for (FusedChestplates.Entry entry : FusedChestplates.all()) {
            String path = DevTest.path(entry.fused());
            Item original = entry.original();
            Item fused = entry.fused();

            result(tooltip(fused).equals(tooltip(original)), path + " tooltip matches the original (Advanced Netherite's showTooltips is fixed at "
                    + tooltips + " on Fabric)");

            int fusedColor = barColor(fused);
            int originalColor = barColor(original);
            result(fusedColor == originalColor, String.format("%s durability bar color (matchingDurabilityBars=%s, fixed on Fabric): %06X = original %06X",
                    path, matching, fusedColor, originalColor));
            if (matching) {
                result(fusedColor == expectedColor(original), path + " bar color is the tier color");
            }
        }
    }

    private static int barColor(Item item) {
        ItemStack stack = new ItemStack(item);
        stack.setDamageValue(stack.getMaxDamage() / 2);
        return item.getBarColor(stack);
    }

    /** The same tier colors as AdvancedNetheriteClientChecks on NeoForge (by the original chestplate's name). */
    private static int expectedColor(Item original) {
        ChatFormatting color = switch (DevTest.path(original)) {
            case "netherite_iron_chestplate" -> ChatFormatting.GRAY;
            case "netherite_gold_chestplate" -> ChatFormatting.GOLD;
            case "netherite_emerald_chestplate" -> ChatFormatting.DARK_GREEN;
            default -> ChatFormatting.AQUA;
        };
        // The same value Advanced Netherite itself uses (Style.withColor(...).getColor()).
        return Style.EMPTY.withColor(color).getColor().getValue();
    }
}
