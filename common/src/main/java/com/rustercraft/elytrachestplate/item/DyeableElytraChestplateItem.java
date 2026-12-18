package com.rustercraft.elytrachestplate.item;

/**
 * The leather version. Dyeing works through the item tag minecraft:dyeable (data/minecraft/tags/item/dyeable.json):
 * being in it is all vanilla needs to allow dyeing it in the crafting table, store the color and wash it in a water
 * cauldron. The dye color on the player (body and wings) comes from the "dyeable" layers of its equipment asset
 * (assets/elytrachestplate/equipment/leather.json), and on the icon from its item file (assets/elytrachestplate/items/).
 * This class only marks the leather one.
 */
public class DyeableElytraChestplateItem extends ElytraChestplateItem {
    public DyeableElytraChestplateItem(Properties properties) {
        super(properties);
    }
}
