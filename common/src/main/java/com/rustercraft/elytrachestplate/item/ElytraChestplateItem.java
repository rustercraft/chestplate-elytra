package com.rustercraft.elytrachestplate.item;

import com.rustercraft.elytrachestplate.ElytraChestplate;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.item.equipment.Equippable;

import java.util.Optional;

/**
 * A normal chestplate that can also glide like an elytra.
 * Since Minecraft 1.21.5 there is no armor item class any more: everything is a data component on a plain item.
 * - Armor, toughness, knockback resistance, durability, enchantability, repair item and equip sound come from the
 *   vanilla armor material (humanoidArmor), so it behaves exactly like the vanilla chestplate.
 * - Gliding is vanilla's minecraft:glider component (the same as the vanilla elytra).
 * - What is drawn on the player is the item's own equipment asset (assets/elytrachestplate/equipment/[name].json):
 *   the vanilla chestplate on the body (the "humanoid" layer) and this tier's wings on the back (the "wings" layer).
 *   Vanilla then also draws the dye, the trim and the enchantment glint on both, and hides the cape.
 * "Never wears out": on Forge and Fabric (and Quilt) the gliding mixin (mixin/LivingEntityMixin, in its own list
 * elytrachestplate.glide.mixins.json); on NeoForge its own hook, onGlideDamage below.
 */
public class ElytraChestplateItem extends Item {
    public ElytraChestplateItem(Properties properties) {
        super(properties);
    }

    /**
     * NeoForge only (since NeoForge 26.2): NeoForge calls this every second of gliding instead of vanilla's
     * "take 1 durability" (IItemExtension.onGlideDamage, whose default does exactly that). Doing nothing here means
     * gliding never wears the chestplate out. Forge and Fabric never call it: there the gliding mixin does the same.
     * (No @Override, because the common code is compiled against plain Minecraft, which doesn't have this method.)
     */
    public void onGlideDamage(ItemStack stack, LivingEntity wearer, EquipmentSlot slot) {
    }

    /** elytrachestplate:[name], the equipment asset in assets/elytrachestplate/equipment/[name].json. */
    public static ResourceKey<EquipmentAsset> asset(String name) {
        return ResourceKey.create(EquipmentAssets.ROOT_ID, Identifier.fromNamespaceAndPath(ElytraChestplate.MODID, name));
    }

    /**
     * Everything the vanilla chestplate of this armor material has, plus gliding, drawn with the equipment asset
     * elytrachestplate:[assetName] instead of the vanilla one.
     */
    public static Properties properties(Properties properties, ArmorMaterial vanillaMaterial, String assetName) {
        EquipmentAssetAliases.add(asset(assetName), vanillaMaterial.assetId());
        ArmorMaterial material = new ArmorMaterial(vanillaMaterial.durability(), vanillaMaterial.defense(), vanillaMaterial.enchantmentValue(),
                vanillaMaterial.equipSound(), vanillaMaterial.toughness(), vanillaMaterial.knockbackResistance(), vanillaMaterial.repairIngredient(),
                asset(assetName));
        return properties.humanoidArmor(material, ArmorType.CHESTPLATE).component(DataComponents.GLIDER, Unit.INSTANCE);
    }

    /** The same equippable component (slot, sounds, ...), drawn with another equipment asset. */
    public static Equippable withAsset(Equippable equippable, ResourceKey<EquipmentAsset> asset) {
        return new Equippable(equippable.slot(), equippable.equipSound(), Optional.of(asset), equippable.cameraOverlay(),
                equippable.allowedEntities(), equippable.dispensable(), equippable.swappable(), equippable.damageOnHurt(),
                equippable.equipOnInteract(), equippable.canBeSheared(), equippable.shearingSound());
    }
}
