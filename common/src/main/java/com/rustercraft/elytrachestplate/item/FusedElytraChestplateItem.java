package com.rustercraft.elytrachestplate.item;

import net.minecraft.core.component.DataComponents;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/**
 * The elytra version of a chestplate from ANOTHER mod (the "original").
 * It uses the original's armor material, so armor, toughness, knockback resistance, enchantability, repair item,
 * equip sound and the armor picture on the player are exactly the original's. Durability and fire resistance are copied
 * from the original item when this one is made.
 * The things the original changes in its own code are asked from the original every time, so they always match it
 * (also when that mod's settings change): the tooltip and the durability bar color.
 * Gliding without wearing out is added by the loader, like for the vanilla ones (on NeoForge: NeoForgeElytraFlight).
 */
public class FusedElytraChestplateItem extends ElytraChestplateItem {
    private final ArmorItem original;

    public FusedElytraChestplateItem(ArmorItem original, Properties properties, ResourceLocation wingsTexture, ResourceLocation fallbackWingsTexture) {
        super(original.getMaterial(), copyFromOriginal(original, properties), wingsTexture, fallbackWingsTexture);
        this.original = original;
    }

    /** Same durability, and (for example) "doesn't burn in lava when dropped", as the original. */
    private static Properties copyFromOriginal(ArmorItem original, Properties properties) {
        sameDurabilityAs(original, properties);
        if (original.components().has(DataComponents.FIRE_RESISTANT)) {
            properties.fireResistant();
        }
        return properties;
    }

    public ArmorItem getOriginal() {
        return original;
    }

    /**
     * A copy of this stack turned into the original chestplate (same enchantments, damage, trim, name...), for asking
     * the original about it. Some mods answer by checking the item itself (for example with item tags, like Advanced
     * Netherite for 1.21.1), so asking with our own item would get a different answer.
     */
    public ItemStack asOriginal(ItemStack stack) {
        return stack.transmuteCopy(original, stack.getCount());
    }

    /** The original's tooltip lines (for example its perks). */
    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        original.appendHoverText(asOriginal(stack), context, tooltip, flag);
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
        String key = getDescriptionId(stack);
        if (Language.getInstance().has(key)) {
            return Component.translatable(key);
        }
        return Component.translatable("item.elytrachestplate.fused_chestplate", original.getDescription());
    }
}
