package net.elektrosonikai.orcsntrolls.mixin.client;

import net.elektrosonikai.orcsntrolls.item.client.MurynstilRenderLayers;
import net.elektrosonikai.orcsntrolls.item.custom.MurynstilArmorItem;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.ArmorFeatureRenderer;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ArmorFeatureRenderer.class)
public abstract class ArmorFeatureRendererMixin<
        T extends LivingEntity,
        M extends BipedEntityModel<T>,
        A extends BipedEntityModel<T>
        > {

    @Inject(
            method = "renderArmor",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/render/entity/feature/ArmorFeatureRenderer;renderGlint(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;ILnet/minecraft/client/render/entity/model/BipedEntityModel;)V"
            ),
            cancellable = true
    )
    private void murynstil$replaceArmorGlint(
            MatrixStack matrices,
            VertexConsumerProvider vertexConsumers,
            T entity,
            EquipmentSlot armorSlot,
            int light,
            A model,
            CallbackInfo ci
    ) {
        ItemStack stack = entity.getEquippedStack(armorSlot);

        if (!(stack.getItem() instanceof MurynstilArmorItem)) {
            return; // let vanilla handle others
        }

        VertexConsumer consumer =
                vertexConsumers.getBuffer(MurynstilRenderLayers.getMurynstilArmorGlint());

        model.render(
                matrices,
                consumer,
                light,
                OverlayTexture.DEFAULT_UV,
                1f, 1f, 1f, 1f
        );

        ci.cancel(); // cancel vanilla purple glint
    }
}
