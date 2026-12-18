package com.rustercraft.elytrachestplate.mixin.client;

import com.rustercraft.elytrachestplate.ElytraChestplate;
import com.rustercraft.elytrachestplate.compat.FusedChestplates;
import net.minecraft.client.renderer.item.ClientItem;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.HashMap;
import java.util.Map;

/**
 * Fabric: elytra chestplates made for other mods' chestplates. One with no item file yet (for example a new tier from a
 * later version of that mod) uses the original chestplate's item file, so it shows the original's icon instead of the
 * purple-black "missing" picture. (The same result as ClientModEvents.onModifyBakingResult on NeoForge; Fabric API's
 * model events only see item files that exist, so this is done here, just before the icons are baked.)
 * Listed in elytrachestplate.fabric.mixins.json.
 */
@Mixin(ModelBakery.class)
public abstract class ModelBakeryMixin {
    /** The item files (assets/[namespace]/items/*.json) the game found. */
    @Shadow
    @Final
    @Mutable
    private Map<Identifier, ClientItem> clientInfos;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void elytrachestplate$originalIconFallback(CallbackInfo ci) {
        Map<Identifier, ClientItem> result = null;
        for (FusedChestplates.Entry entry : FusedChestplates.all()) {
            Identifier fused = entry.fused().components().get(DataComponents.ITEM_MODEL);
            Identifier original = entry.original().components().get(DataComponents.ITEM_MODEL);
            if (fused != null && original != null && !clientInfos.containsKey(fused) && clientInfos.containsKey(original)) {
                if (result == null) {
                    result = new HashMap<>(clientInfos);
                }
                result.put(fused, clientInfos.get(original));
                ElytraChestplate.LOGGER.info("{} has no item file: it uses the icon of {}", fused, original);
            }
        }
        if (result != null) {
            clientInfos = result;
        }
    }
}
