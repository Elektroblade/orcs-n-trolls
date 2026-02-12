package net.elektrosonikai.orcsntrolls.mixin.client;

import net.elektrosonikai.orcsntrolls.item.client.MurynstilRenderLayers;
import net.elektrosonikai.orcsntrolls.item.core.OrcsNTrollsItemCore;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemRenderer.class)
@Environment(EnvType.CLIENT)
public class MurynstilItemRendererMixin {

    @Inject(
        method = "renderItem",
        at = @At("HEAD")
    )
    private void murynstil$setRenderStack(
            ItemStack stack,
            ModelTransformationMode renderMode,
            boolean leftHanded,
            MatrixStack matrices,
            VertexConsumerProvider vertexConsumers,
            int light,
            int overlay,
            BakedModel model,
            CallbackInfo ci
    ) {
        // Only set the ThreadLocal for Murynstil items if needed

        OrcsNTrollsItemCore.setTargetStack(stack);

    }

    @Redirect(
        method = "getItemGlintConsumer",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/render/RenderLayer;getGlint()Lnet/minecraft/client/render/RenderLayer;"
        )
    )
    private static RenderLayer murynstil$getGlint() {
        return OrcsNTrollsItemCore.isMurynstil()
                ? MurynstilRenderLayers.getMurynstilItemGlint()
                : RenderLayer.getGlint();
    }

    @Redirect(
        method = "getItemGlintConsumer",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/render/RenderLayer;getEntityGlint()Lnet/minecraft/client/render/RenderLayer;"
        )
    )
    private static RenderLayer murynstil$getEntityGlint() {
        return OrcsNTrollsItemCore.isMurynstil()
                ? MurynstilRenderLayers.getMurynstilArmorGlint()
                : RenderLayer.getEntityGlint();
    }

    // Optional: override direct item glint if needed
    @Redirect(
        method = "getDirectItemGlintConsumer",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/render/RenderLayer;getDirectGlint()Lnet/minecraft/client/render/RenderLayer;"
        )
    )
    private static RenderLayer murynstil$getDirectGlint() {
        return OrcsNTrollsItemCore.isMurynstil()
                ? MurynstilRenderLayers.getMurynstilItemGlint()
                : RenderLayer.getDirectGlint();
    }

    @Redirect(
        method = "getDirectItemGlintConsumer",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/render/RenderLayer;getDirectEntityGlint()Lnet/minecraft/client/render/RenderLayer;"
        )
    )
    private static RenderLayer murynstil$getEntityDirectGlint() {
        return OrcsNTrollsItemCore.isMurynstil()
                ? MurynstilRenderLayers.getMurynstilArmorGlint()
                : RenderLayer.getDirectEntityGlint();
    }
}
