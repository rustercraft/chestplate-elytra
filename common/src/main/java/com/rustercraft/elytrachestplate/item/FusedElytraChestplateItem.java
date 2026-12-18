package com.rustercraft.elytrachestplate.item;

import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * The elytra version of a chestplate from ANOTHER mod (the "original").
 * It uses the original's armor material, so armor, toughness, knockback resistance, durability, enchantability,
 * repair item, equip sound and the armor picture on the player are exactly the original's.
 * The things the original changes in its own code are asked from the original every time, so they always match it
 * (also when that mod's config changes): the tooltip, fire resistance and the durability bar color.
 * Gliding without wearing out is added by the loader, like for the vanilla ones (on Forge: ForgeElytraFlight).
 */
public class FusedElytraChestplateItem extends ElytraChestplateItem {
    private final ArmorItem original;

    public FusedElytraChestplateItem(ArmorItem original, Properties properties, ResourceLocation wingsTexture, ResourceLocation fallbackWingsTexture) {
        super(original.getMaterial(), properties, wingsTexture, fallbackWingsTexture);
        this.original = original;
    }

    public ArmorItem getOriginal() {
        return original;
    }

    /** Same as the original (for example "doesn't burn in lava when dropped"). */
    @Override
    public boolean isFireResistant() {
        return original.isFireResistant();
    }

    /** The original's tooltip lines (for example its perks). */
    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        original.appendHoverText(stack, level, tooltip, flag);
    }

    /** The original's durability bar color (some mods color it to match the material). */
    @Override
    public int getBarColor(ItemStack stack) {
        return original.getBarColor(stack);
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
