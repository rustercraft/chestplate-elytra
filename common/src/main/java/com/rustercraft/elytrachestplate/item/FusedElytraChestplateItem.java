package com.rustercraft.elytrachestplate.item;

import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Unit;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.Equippable;

import java.util.List;
import java.util.function.Consumer;

/**
 * The elytra version of a chestplate from ANOTHER mod (the "original").
 * Since Minecraft 1.21.5 armor is a set of data components, so this copies the original's: armor, toughness and
 * knockback resistance (attribute modifiers), durability, enchantability, repair item, equip sound and fire resistance
 * are exactly the original's. Only the equipment asset (what is drawn on the player) is our own, so it gets wings.
 * The things the original changes in its own code are asked from the original every time, so they always match it
 * (also when that mod's settings change): the tooltip and the durability bar color.
 */
public class FusedElytraChestplateItem extends ElytraChestplateItem {
    /** The components copied from the original, as they are. */
    private static final List<DataComponentType<?>> COPIED = List.of(DataComponents.ATTRIBUTE_MODIFIERS, DataComponents.MAX_DAMAGE,
            DataComponents.MAX_STACK_SIZE, DataComponents.DAMAGE, DataComponents.ENCHANTABLE, DataComponents.REPAIRABLE,
            DataComponents.DAMAGE_RESISTANT);

    private final Item original;

    /** asset: our equipment asset for it (the original's chestplate on the body, and wings). */
    public FusedElytraChestplateItem(Item original, Properties properties, ResourceKey<EquipmentAsset> asset) {
        super(copyFromOriginal(original, properties, asset));
        this.original = original;
    }

    private static Properties copyFromOriginal(Item original, Properties properties, ResourceKey<EquipmentAsset> asset) {
        DataComponentMap components = original.components();
        for (DataComponentType<?> type : COPIED) {
            copy(components, properties, type);
        }
        Equippable equippable = components.get(DataComponents.EQUIPPABLE);
        if (equippable != null) {
            equippable.assetId().ifPresent(originalAsset -> EquipmentAssetAliases.add(asset, originalAsset));
            properties.component(DataComponents.EQUIPPABLE, withAsset(equippable, asset));
        }
        return properties.component(DataComponents.GLIDER, Unit.INSTANCE);
    }

    private static <T> void copy(DataComponentMap from, Properties to, DataComponentType<T> type) {
        T value = from.get(type);
        if (value != null) {
            to.component(type, value);
        }
    }

    public Item getOriginal() {
        return original;
    }

    /**
     * A copy of this stack turned into the original chestplate (same enchantments, damage, trim, name...), for asking
     * the original about it. Some mods answer by checking the item itself (for example with item tags, like Advanced
     * Netherite), so asking with our own item would get a different answer.
     */
    public ItemStack asOriginal(ItemStack stack) {
        return stack.transmuteCopy(original, stack.getCount());
    }

    /** The original's tooltip lines (for example its perks). */
    @Override
    @SuppressWarnings("deprecation")
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        original.appendHoverText(asOriginal(stack), context, display, tooltip, flag);
    }

    /** The original's durability bar color (some mods color it to match the material). */
    @Override
    public int getBarColor(ItemStack stack) {
        return original.getBarColor(asOriginal(stack));
    }

    /**
     * The name from the language file. A chestplate with no name there yet (for example a new tier added by a later
     * version of the other mod) is called "[original name] with Elytra" instead of showing the raw key.
     */
    @Override
    public Component getName(ItemStack stack) {
        if (Language.getInstance().has(getDescriptionId())) {
            return super.getName(stack);
        }
        return Component.translatable("item.elytrachestplate.fused_chestplate", original.getName());
    }
}
