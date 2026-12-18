package com.rustercraft.elytrachestplate;

import com.rustercraft.elytrachestplate.platform.ForgePlatformHelper;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraftforge.event.AddPackFindersEvent;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

/**
 * Entry point of the mod on Forge. Forge creates this class once when the game starts, and gives it the mod's
 * loading context (which has the mod's event buses). The shared start-up steps are in ElytraChestplate (common); this
 * class calls them at Forge's moments.
 *
 * No Advanced Netherite support on Forge 1.21.11: Advanced Netherite has no Forge version for this Minecraft version.
 */
@Mod(ElytraChestplate.MODID)
public class ElytraChestplateMod {
    /** The same as ElytraChestplate.MODID / LOGGER (kept here so Forge-side code can keep using these names). */
    public static final String MODID = ElytraChestplate.MODID;
    public static final Logger LOGGER = ElytraChestplate.LOGGER;

    public ElytraChestplateMod(FMLJavaModLoadingContext context) {
        BusGroup modBus = context.getModBusGroup();
        ElytraChestplate.init();
        ForgePlatformHelper.ITEMS.register(modBus);
        ForgePlatformHelper.RECIPE_SERIALIZERS.register(modBus);
        FMLCommonSetupEvent.getBus(modBus).addListener(this::commonSetup);
        BuildCreativeModeTabContentsEvent.BUS.addListener(ElytraChestplateMod::addToCreativeTabs);
        // The advancements that depend on Advanced Netherite being installed (a built-in data pack, see ForgeAdvancementPack).
        AddPackFindersEvent.BUS.addListener(ForgeAdvancementPack::onAddPackFinders);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(ElytraChestplate::registerCauldronInteractions);
    }

    private static void addToCreativeTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.COMBAT) {
            ElytraChestplate.combatTabItems().forEach(item -> event.accept(() -> item));
        } else if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            ElytraChestplate.ingredientsTabItems().forEach(item -> event.accept(() -> item));
        }
    }
}
