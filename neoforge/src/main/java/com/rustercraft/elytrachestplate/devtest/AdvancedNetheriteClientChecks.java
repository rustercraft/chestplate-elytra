package com.rustercraft.elytrachestplate.devtest;

import com.autovw.advancednetherite.config.Config;
import com.rustercraft.elytrachestplate.compat.FusedChestplates;
import net.minecraft.ChatFormatting;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import static com.rustercraft.elytrachestplate.devtest.ClientSelfTest.result;
import static com.rustercraft.elytrachestplate.devtest.ClientSelfTest.tooltip;

/**
 * DEVELOPMENT ONLY. The client checks that need Advanced Netherite's client config (tooltips on/off, matching
 * durability bars). Only called when Advanced Netherite is installed. Every switch is put back afterwards.
 */
final class AdvancedNetheriteClientChecks {
    private AdvancedNetheriteClientChecks() {
    }

    static void run() {
        boolean savedTooltips = Config.Client.showTooltips.get();
        boolean savedBars = Config.Client.matchingDurabilityBars.get();
        try {
            for (FusedChestplates.Entry entry : FusedChestplates.all()) {
                String path = DevTest.path(entry.fused());
                Item original = entry.original();
                Item fused = entry.fused();

                Config.Client.showTooltips.set(false);
                result(tooltip(fused).isEmpty() && tooltip(original).isEmpty(), path + " tooltip hidden when Advanced Netherite's showTooltips is off");
                Config.Client.showTooltips.set(true);

                for (boolean matching : new boolean[]{false, true}) {
                    Config.Client.matchingDurabilityBars.set(matching);
                    int fusedColor = barColor(fused);
                    int originalColor = barColor(original);
                    result(fusedColor == originalColor, String.format("%s durability bar color (matchingDurabilityBars=%s): %06X = original %06X",
                            path, matching, fusedColor, originalColor));
                    if (matching) {
                        result(fusedColor == expectedColor((ArmorItem) original), path + " bar color is the tier color");
                    }
                }
            }
        } finally {
            Config.Client.showTooltips.set(savedTooltips);
            Config.Client.matchingDurabilityBars.set(savedBars);
        }
    }

    private static int barColor(Item item) {
        ItemStack stack = new ItemStack(item);
        stack.setDamageValue(stack.getMaxDamage() / 2);
        return item.getBarColor(stack);
    }

    private static int expectedColor(ArmorItem original) {
        ChatFormatting color = switch (original.getMaterial().getRegisteredName()) {
            case "advancednetherite:netherite_iron" -> ChatFormatting.GRAY;
            case "advancednetherite:netherite_gold" -> ChatFormatting.GOLD;
            case "advancednetherite:netherite_emerald" -> ChatFormatting.DARK_GREEN;
            default -> ChatFormatting.AQUA;
        };
        return color.getColor();
    }
}
