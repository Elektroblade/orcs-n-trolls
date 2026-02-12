package net.elektrosonikai.orcsntrolls.item.client;

import net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;

public class MurynstilArmorRenderer implements ArmorRenderer {

    private static final Identifier[] FRAMES_LAYER_1 = {
            new Identifier("orcsntrolls", "textures/models/armor/murynstil_layer_1_0.png"),
            new Identifier("orcsntrolls", "textures/models/armor/murynstil_layer_1_1.png"),
            new Identifier("orcsntrolls", "textures/models/armor/murynstil_layer_1_2.png"),
            new Identifier("orcsntrolls", "textures/models/armor/murynstil_layer_1_3.png")
    };

    private static final Identifier[] FRAMES_LAYER_2 = {
            new Identifier("orcsntrolls", "textures/models/armor/murynstil_layer_2_0.png"),
            new Identifier("orcsntrolls", "textures/models/armor/murynstil_layer_2_1.png"),
            new Identifier("orcsntrolls", "textures/models/armor/murynstil_layer_2_2.png"),
            new Identifier("orcsntrolls", "textures/models/armor/murynstil_layer_2_3.png")
    };


    private static final int TICKS_PER_FRAME = 2;

    private BipedEntityModel<LivingEntity> innerModel;
    private BipedEntityModel<LivingEntity> outerModel;

    public MurynstilArmorRenderer() {
        // Do nothing
    }

    @Override
    public void render(MatrixStack matrices,
                       VertexConsumerProvider vertexConsumers,
                       ItemStack stack,
                       LivingEntity entity,
                       EquipmentSlot slot,
                       int light,
                       BipedEntityModel<LivingEntity> contextModel) {

        int frame = (entity.age / TICKS_PER_FRAME) % FRAMES_LAYER_1.length;

        boolean isLeggings = slot == EquipmentSlot.LEGS;

        BipedEntityModel<LivingEntity> model = isLeggings
                ? getInnerModel()
                : getOuterModel();

        Identifier texture = isLeggings
                ? FRAMES_LAYER_2[frame]
                : FRAMES_LAYER_1[frame];

        contextModel.copyBipedStateTo(model);
        setModelVisibleForSlot(model, slot);

        VertexConsumer vc = vertexConsumers.getBuffer(
                RenderLayer.getArmorCutoutNoCull(texture)
        );

        model.render(
                matrices,
                vc,
                light,
                OverlayTexture.DEFAULT_UV,
                1.0F, 1.0F, 1.0F, 1.0F
        );

        if (stack.hasGlint()) {
            VertexConsumer glintVc = vertexConsumers.getBuffer(
                    MurynstilRenderLayers.getMurynstilArmorGlint()
            );

            model.render(
                    matrices,
                    glintVc,
                    light,
                    OverlayTexture.DEFAULT_UV,
                    1.0F, 1.0F, 1.0F, 1.0F
            );
        }
    }

    private void setModelVisibleForSlot(BipedEntityModel<LivingEntity> model, EquipmentSlot slot) {
        model.setVisible(false);

        switch (slot) {
            case HEAD -> {
                model.head.visible = true;
                model.hat.visible = true;
            }
            case CHEST -> {
                model.body.visible = true;
                model.rightArm.visible = true;
                model.leftArm.visible = true;
            }
            case LEGS -> {
                model.body.visible = true;
                model.rightLeg.visible = true;
                model.leftLeg.visible = true;
            }
            case FEET -> {
                model.rightLeg.visible = true;
                model.leftLeg.visible = true;
            }
        }
    }

    private BipedEntityModel<LivingEntity> getInnerModel() {
        if (innerModel == null) {
            innerModel = new BipedEntityModel<>(
                    MinecraftClient.getInstance()
                            .getEntityModelLoader()
                            .getModelPart(EntityModelLayers.PLAYER_INNER_ARMOR)
            );
        }
        return innerModel;
    }

    private BipedEntityModel<LivingEntity> getOuterModel() {
        if (outerModel == null) {
            outerModel = new BipedEntityModel<>(
                    MinecraftClient.getInstance()
                            .getEntityModelLoader()
                            .getModelPart(EntityModelLayers.PLAYER_OUTER_ARMOR)
            );
        }
        return outerModel;
    }
}
