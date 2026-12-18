package com.rustercraft.elytrachestplate.compat.advancednetherite;

import com.rustercraft.elytrachestplate.ElytraChestplateMod;
import com.rustercraft.elytrachestplate.compat.FusedChestplates;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.util.List;
import java.util.Map;

/**
 * Optional support for Advanced Netherite on NeoForge. ElytraChestplateMod only calls this when Advanced Netherite is
 * installed, so without it this class (and everything that mentions Advanced Netherite) is never loaded.
 *
 * While items are registered, it looks at every chestplate Advanced Netherite has (no fixed list, so a new tier in a
 * later version is picked up too) and makes an elytra version of each one, for example
 * advancednetherite:netherite_iron_chestplate -> elytrachestplate:netherite_iron_elytra_chestplate.
 * neoforge.mods.toml makes this mod load AFTER Advanced Netherite, so its chestplates already exist at that moment.
 * The names, equipment assets and which items count are shared with other loaders (AdvancedNetherite, in common).
 */
public final class AdvancedNetheriteCompat {
    public static final String MOD_ID = AdvancedNetherite.MOD_ID;

    private AdvancedNetheriteCompat() {
    }

    public static void init(IEventBus modBus) {
        modBus.addListener(AdvancedNetheriteCompat::onRegister);
    }

    private static void onRegister(RegisterEvent event) {
        event.register(Registries.ITEM, helper -> {
            // Copy their chestplates first: we add new items to the same list we are looking at.
            List<Map.Entry<ResourceKey<Item>, Item>> chestplates = BuiltInRegistries.ITEM.entrySet().stream()
                    .filter(entry -> AdvancedNetherite.isChestplate(entry.getKey().identifier(), entry.getValue()))
                    .toList();

            for (Map.Entry<ResourceKey<Item>, Item> entry : chestplates) {
                Item original = entry.getValue();
                Identifier id = Identifier.fromNamespaceAndPath(ElytraChestplateMod.MODID, AdvancedNetherite.fusedName(entry.getKey().identifier().getPath()));
                Item fused = new AdvancedNetheriteElytraChestplateItem(original,
                        new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)), AdvancedNetherite.fusedAsset(original));
                helper.register(id, fused);
                FusedChestplates.add(original, fused);
            }
            ElytraChestplateMod.LOGGER.info("Advanced Netherite found: made {} elytra chestplate(s)", chestplates.size());
        });
    }
}
