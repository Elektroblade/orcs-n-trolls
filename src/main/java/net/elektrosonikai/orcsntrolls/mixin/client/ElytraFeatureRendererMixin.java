package net.elektrosonikai.orcsntrolls.mixin.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.ElytraFeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.elektrosonikai.orcsntrolls.item.core.OrcsNTrollsItemCore;

@Mixin(ElytraFeatureRenderer.class)
@Environment(EnvType.CLIENT)
public abstract class ElytraFeatureRendererMixin<
        T extends LivingEntity,
        M extends EntityModel<T>
> extends FeatureRenderer<T, M> {

    public ElytraFeatureRendererMixin(FeatureRendererContext<T, M> context) {
        super(context);
    }

    @Inject(
        method = "render",
        at = @At("HEAD")
    )
    private void enchantTheRainbow$setTargetStack(
            MatrixStack matrices,
            VertexConsumerProvider vertexConsumers,
            int light,
            T entity,
            float limbAngle,
            float limbDistance,
            float tickDelta,
            float customAngle,
            float headYaw,
            float headPitch,
            CallbackInfo ci
    ) {
        ItemStack chestStack = entity.getEquippedStack(EquipmentSlot.CHEST);
        OrcsNTrollsItemCore.setTargetStack(chestStack);
    }
}
