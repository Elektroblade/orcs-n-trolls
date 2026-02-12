package net.elektrosonikai.orcsntrolls.mixin.client;

import net.elektrosonikai.orcsntrolls.item.core.OrcsNTrollsItemCore;
import net.elektrosonikai.orcsntrolls.mixin.TridentEntityAccessor;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.TridentEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.projectile.TridentEntity;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TridentEntityRenderer.class)
@Environment(EnvType.CLIENT)
public abstract class MurynstilTridentRendererMixin extends EntityRenderer<TridentEntity> {

    protected MurynstilTridentRendererMixin(EntityRendererFactory.Context ctx) {
        super(ctx);
    }

    @Inject(
        method = "render",
        at = @At("HEAD")
    )
    private void murynstil$setRenderStack(
            TridentEntity trident,
            float yaw,
            float tickDelta,
            MatrixStack matrices,
            VertexConsumerProvider vertexConsumers,
            int light,
            CallbackInfo ci
    ) {
        // Access the ItemStack in the trident entity
        ItemStack stack = ((TridentEntityAccessor) trident).getTridentStack();

        // Store it in your render context
        OrcsNTrollsItemCore.setTargetStack(stack);
    }
}
