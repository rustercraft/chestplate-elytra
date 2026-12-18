package com.rustercraft.elytrachestplate;

import com.rustercraft.elytrachestplate.client.ElytraChestplateClient;
import com.rustercraft.elytrachestplate.compat.advancednetherite.AdvancedNetheriteCompat;
import com.rustercraft.elytrachestplate.platform.ForgePlatformHelper;
import com.rustercraft.elytrachestplate.platform.Services;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import org.slf4j.Logger;

/**
 * Entry point of the mod on Forge. Forge creates this class once when the game starts, and gives it the mod's
 * loading context (which has the mod's event bus). The shared start-up steps are in ElytraChestplate (common); this class calls them at Forge's moments.
 */
@Mod(ElytraChestplate.MODID)
public class ElytraChestplateMod {
    /** The same as ElytraChestplate.MODID / LOGGER (kept here so Forge-side code can keep using these names). */
    public static final String MODID = ElytraChestplate.MODID;
    public static final Logger LOGGER = ElytraChestplate.LOGGER;

    public ElytraChestplateMod(FMLJavaModLoadingContext context) {
        IEventBus modBus = context.getModEventBus();
        ElytraChestplate.init();
        ForgePlatformHelper.ITEMS.register(modBus);
        ForgePlatformHelper.RECIPE_SERIALIZERS.register(modBus);
        modBus.addListener(this::commonSetup);
        modBus.addListener(this::addToCreativeTabs);
        // The advancements that depend on Advanced Netherite being installed (a built-in data pack, see ForgeAdvancementPack).
        modBus.addListener(ForgeAdvancementPack::onAddPackFinders);

        // Optional mods: their code is only touched when they are installed, so this mod also runs without them.
        if (Services.PLATFORM.isModLoaded(AdvancedNetheriteCompat.MOD_ID)) {
            AdvancedNetheriteCompat.init(modBus);
        }

        // Only in the game window: the wings layers (they are added later, in ClientModEvents.onAddLayers).
        if (FMLEnvironment.dist == Dist.CLIENT) {
            ElytraChestplateClient.init();
        }
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(ElytraChestplate::registerCauldronInteractions);
    }

    private void addToCreativeTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.COMBAT) {
            ElytraChestplate.combatTabItems().forEach(event::accept);
        } else if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            ElytraChestplate.ingredientsTabItems().forEach(event::accept);
        }
    }
}
