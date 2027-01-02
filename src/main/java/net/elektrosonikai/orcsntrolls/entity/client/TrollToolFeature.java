package net.elektrosonikai.orcsntrolls.entity.client;

import net.elektrosonikai.orcsntrolls.entity.custom.CaveTroll1Entity;
import net.elektrosonikai.orcsntrolls.item.custom.TrollhammerItem;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.RotationAxis;

/**
 * Draws the trollhammer on the model's item_right bone. At this scale its shaft covers the bar that is part of that
 * bone: both reach 24 pixels forward from the hand, where the hammer's head begins.
 */
public class TrollToolFeature extends FeatureRenderer<CaveTroll1Entity, CaveTroll1Model<CaveTroll1Entity>> {
    private static final float SCALE = 3.0F;

    private final ItemRenderer itemRenderer;

    public TrollToolFeature(FeatureRendererContext<CaveTroll1Entity, CaveTroll1Model<CaveTroll1Entity>> context, ItemRenderer itemRenderer) {
        super(context);
        this.itemRenderer = itemRenderer;
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, CaveTroll1Entity troll,
                       float limbAngle, float limbDistance, float tickDelta, float animationProgress, float headYaw, float headPitch) {
        ItemStack tool = troll.getSyncedTool();
        if (!(tool.getItem() instanceof TrollhammerItem) || troll.isInvisible()) return;

        matrices.push();
        this.getContextModel().moveToRightItem(matrices);
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-90.0F)); // the hammer stands upright, the bone points forward
        matrices.scale(SCALE, SCALE, SCALE);
        matrices.translate(0.5F, 0.5F, 0.5F); // undo the item renderer's centring: the model's origin is its grip
        this.itemRenderer.renderItem(tool, ModelTransformationMode.NONE, light, OverlayTexture.DEFAULT_UV,
                matrices, vertexConsumers, troll.getWorld(), troll.getId());
        matrices.pop();
    }
}
