package com.rustercraft.elytrachestplate.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.rustercraft.elytrachestplate.ElytraChestplate;
import com.rustercraft.elytrachestplate.item.ElytraChestplateItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ElytraModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.DyeableLeatherItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.armortrim.ArmorTrim;
import net.minecraft.world.item.armortrim.TrimMaterial;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Draws the wings on the back of anyone wearing an elytra chestplate.
 * Same model, position and animation as the vanilla elytra layer, but it always uses the chestplate's own
 * wing texture (never the player's cape) and tints it with the dye color for leather.
 * If the chestplate has an armor trim, the trim overlay is drawn on the wings in the trim material's colors.
 */
public class ElytraChestplateWingsLayer<T extends LivingEntity, M extends EntityModel<T>> extends RenderLayer<T, M> {
    /** Remembers whether each wing picture exists, so the files aren't looked up every frame. */
    private static final Map<ResourceLocation, Boolean> TEXTURE_EXISTS = new ConcurrentHashMap<>();

    private final ElytraModel<T> elytraModel;

    public ElytraChestplateWingsLayer(RenderLayerParent<T, M> parent, EntityModelSet models) {
        super(parent);
        this.elytraModel = new ElytraModel<>(models.bakeLayer(ModelLayers.ELYTRA));
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, T entity, float limbSwing, float limbSwingAmount,
                       float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        ItemStack stack = entity.getItemBySlot(EquipmentSlot.CHEST);
        if (!(stack.getItem() instanceof ElytraChestplateItem item)) {
            return;
        }

        float red = 1.0F;
        float green = 1.0F;
        float blue = 1.0F;
        if (item instanceof DyeableLeatherItem dyeable) {
            int color = dyeable.getColor(stack);
            red = (color >> 16 & 255) / 255.0F;
            green = (color >> 8 & 255) / 255.0F;
            blue = (color & 255) / 255.0F;
        }

        poseStack.pushPose();
        poseStack.translate(0.0F, 0.0F, 0.125F);
        this.getParentModel().copyPropertiesTo(this.elytraModel);
        this.elytraModel.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);

        // Same order as vanilla armor: the wings, then the trim on top (never dyed), then the enchantment glint over both.
        this.elytraModel.renderToBuffer(poseStack, buffer.getBuffer(RenderType.armorCutoutNoCull(wingsTexture(item))),
                packedLight, OverlayTexture.NO_OVERLAY, red, green, blue, 1.0F);
        ArmorTrim.getTrim(entity.level().registryAccess(), stack)
                .ifPresent(trim -> renderTrim(poseStack, buffer, packedLight, item.getMaterial(), trim));
        if (stack.hasFoil()) {
            this.elytraModel.renderToBuffer(poseStack, buffer.getBuffer(RenderType.armorEntityGlint()),
                    packedLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
        }
        poseStack.popPose();
    }

    /** The item's wing picture, or its fallback while that file doesn't exist (for example not drawn yet). */
    private static ResourceLocation wingsTexture(ElytraChestplateItem item) {
        ResourceLocation wings = item.getWingsTexture();
        boolean exists = TEXTURE_EXISTS.computeIfAbsent(wings, location -> Minecraft.getInstance().getResourceManager().getResource(location).isPresent());
        return exists ? wings : item.getFallbackWingsTexture();
    }

    /** Forgets which wing pictures exist, when resource packs are reloaded (F3+T), since a pack can add one. */
    static void clearTextureCache() {
        TEXTURE_EXISTS.clear();
    }

    private void renderTrim(PoseStack poseStack, MultiBufferSource buffer, int packedLight, ArmorMaterial armorMaterial, ArmorTrim trim) {
        TextureAtlas atlas = Minecraft.getInstance().getModelManager().getAtlas(Sheets.ARMOR_TRIMS_SHEET);
        String palette = "_" + paletteName(trim.material().value(), armorMaterial);
        ResourceLocation pattern = trim.pattern().value().assetId();

        // The first overlay that exists (see WingTrimOverlays for the order).
        for (String overlay : WingTrimOverlays.candidates(armorMaterial, pattern)) {
            TextureAtlasSprite sprite = atlas.getSprite(new ResourceLocation(ElytraChestplate.MODID, overlay + palette));
            // Not in the atlas: no such overlay, or a trim material added by another mod (which has no colored copies).
            // Draw nothing rather than the purple-black "missing" texture.
            if (!sprite.contents().name().equals(MissingTextureAtlasSprite.getLocation())) {
                this.elytraModel.renderToBuffer(poseStack, sprite.wrap(buffer.getBuffer(Sheets.armorTrimsSheet())),
                        packedLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
                return;
            }
        }
    }

    /**
     * The color palette vanilla uses for this trim on this armor: e.g. "redstone", or "diamond_darker" for a diamond trim
     * on diamond armor, so the trim still stands out from the armor.
     */
    private static String paletteName(TrimMaterial trimMaterial, ArmorMaterial armorMaterial) {
        if (armorMaterial instanceof ArmorMaterials vanillaMaterial && trimMaterial.overrideArmorMaterials().containsKey(vanillaMaterial)) {
            return trimMaterial.overrideArmorMaterials().get(vanillaMaterial);
        }
        return trimMaterial.assetName();
    }
}
