package com.hogwartsmagic.mixin.client;

import com.hogwartsmagic.client.enchant.SpellEnchantClient;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Cave Inimicum: the wearer's armour fades with the body ({@link CaveInimicumVeilMixin}). The armour pass swaps its
 * cutout type (which ignores alpha) for the translucent entity type, and its colour gets the veil's alpha. Trims and
 * the enchantment glint stay as they are.
 */
@Mixin(HumanoidArmorLayer.class)
public abstract class CaveInimicumArmorVeilMixin {
    @Unique
    private float hogwartsmagic$armorVeil = 1.0f;

    @Inject(method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/world/entity/LivingEntity;FFFFFF)V",
            at = @At("HEAD"))
    private void hogwartsmagic$armorVeilStart(PoseStack pose, MultiBufferSource buffers, int light, LivingEntity entity,
                                              float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks,
                                              float netHeadYaw, float headPitch, CallbackInfo ci) {
        hogwartsmagic$armorVeil = entity.isInvisible() ? 1.0f : SpellEnchantClient.veilAlpha(entity);
    }

    @Inject(method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/world/entity/LivingEntity;FFFFFF)V",
            at = @At("RETURN"))
    private void hogwartsmagic$armorVeilEnd(PoseStack pose, MultiBufferSource buffers, int light, LivingEntity entity,
                                            float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks,
                                            float netHeadYaw, float headPitch, CallbackInfo ci) {
        hogwartsmagic$armorVeil = 1.0f;
    }

    @Redirect(method = "renderModel(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/client/model/Model;ILnet/minecraft/resources/ResourceLocation;)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/RenderType;armorCutoutNoCull(Lnet/minecraft/resources/ResourceLocation;)Lnet/minecraft/client/renderer/RenderType;"))
    private RenderType hogwartsmagic$armorVeilType(ResourceLocation texture) {
        return hogwartsmagic$armorVeil < 1.0f ? RenderType.entityTranslucent(texture) : RenderType.armorCutoutNoCull(texture);
    }

    @ModifyArg(method = "renderModel(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/client/model/Model;ILnet/minecraft/resources/ResourceLocation;)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/model/Model;renderToBuffer(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;III)V"),
            index = 4)
    private int hogwartsmagic$armorVeilAlpha(int colour) {
        if (hogwartsmagic$armorVeil >= 1.0f) {
            return colour;
        }
        int alpha = Math.round(((colour >>> 24) & 0xFF) * hogwartsmagic$armorVeil);
        return (alpha << 24) | (colour & 0x00FFFFFF);
    }
}
