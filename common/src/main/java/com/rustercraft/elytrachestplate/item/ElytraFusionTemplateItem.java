package com.rustercraft.elytrachestplate.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SmithingTemplateItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.List;
import java.util.function.Consumer;

/**
 * The Elytra Fusion smithing template.
 * Since Minecraft 1.21.2 vanilla templates no longer have their own gray title line in the tooltip (they all say
 * "Smithing Template"), so this puts the "Elytra Fusion" title back, with the rest of the tooltip as vanilla.
 */
public class ElytraFusionTemplateItem extends SmithingTemplateItem {
    private static final String KEY = "item.elytrachestplate.smithing_template.elytra_fusion.";
    private static final Component TITLE = Component.translatable(KEY + "title").withStyle(ChatFormatting.GRAY);
    private static final Component APPLIES_TO_TITLE = Component.translatable("item.minecraft.smithing_template.applies_to").withStyle(ChatFormatting.GRAY);
    private static final Component INGREDIENTS_TITLE = Component.translatable("item.minecraft.smithing_template.ingredients").withStyle(ChatFormatting.GRAY);
    private static final Component APPLIES_TO = Component.translatable(KEY + "applies_to").withStyle(ChatFormatting.BLUE);
    private static final Component INGREDIENTS = Component.translatable(KEY + "ingredients").withStyle(ChatFormatting.BLUE);

    public ElytraFusionTemplateItem(Properties properties) {
        super(APPLIES_TO, INGREDIENTS,
                Component.translatable(KEY + "base_slot_description"),
                Component.translatable(KEY + "additions_slot_description"),
                // Faded pictures shown in the empty smithing table slots (sprites in the GUI atlas: textures/gui/sprites/).
                List.of(Identifier.withDefaultNamespace("container/slot/chestplate")),
                List.of(Identifier.fromNamespaceAndPath("elytrachestplate", "container/slot/sky_fusion_core")),
                properties);
    }

    @Override
    @SuppressWarnings("deprecation")
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        tooltip.accept(TITLE);
        tooltip.accept(CommonComponents.EMPTY);
        tooltip.accept(APPLIES_TO_TITLE);
        tooltip.accept(CommonComponents.space().append(APPLIES_TO));
        tooltip.accept(INGREDIENTS_TITLE);
        tooltip.accept(CommonComponents.space().append(INGREDIENTS));
    }
}
