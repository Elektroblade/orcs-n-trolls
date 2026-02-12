package net.elektrosonikai.orcsntrolls.entity.client;

import net.elektrosonikai.orcsntrolls.entity.custom.CaveTroll1Entity;
import net.elektrosonikai.orcsntrolls.entity.custom.FlameWheelEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.*;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public class FlameWheelRenderer extends EntityRenderer<FlameWheelEntity>
{
    private static final Identifier FLAME_WHEEL_IDLE_TEXTURE =
            new Identifier("orcsntrolls", "textures/entity/flaming_eye_idle.png");
    private static final Identifier SILHOUETTE_FORMING_TEXTURE =
            new Identifier("orcsntrolls", "textures/entity/gorthir_silhouette_forming.png");
    private static final Identifier SILHOUETTE_IDLE_TEXTURE =
            new Identifier("orcsntrolls", "textures/entity/gorthir_silhouette_idle.png");

    private static final int IDLE_FRAMES = 8;
    private static final int FORMING_FRAMES = 16;


    public FlameWheelRenderer(EntityRendererFactory.Context ctx) {
        super(ctx);
        this.shadowRadius = 0.0F;
    }

    @Override
    public void render(
            FlameWheelEntity entity,
            float yaw,
            float tickDelta,
            MatrixStack matrices,
            VertexConsumerProvider vertexConsumers,
            int light
    ) {
        if (entity.isRemoved()) return;
        matrices.push();
        matrices.translate(0.0, 2.25, 0.0);

        // ===== ROTATION =====
        if (entity.getState() == FlameWheelEntity.State.IDLE) {
            Camera camera = MinecraftClient.getInstance()
                    .gameRenderer.getCamera();
            matrices.multiply(RotationAxis.POSITIVE_Y
                    .rotationDegrees(-camera.getYaw()));
        } else {
            float lockedYaw = entity.getLockedYaw();
            lockedYaw = Math.round(lockedYaw / 5f) * 5f;
            matrices.multiply(RotationAxis.POSITIVE_Y
                    .rotationDegrees(-lockedYaw));
        }

        // ===== FLAME WHEEL (IDLE or FORMING) =====
        int flameFrame;
        int flameFrames;

        if (entity.getState() == FlameWheelEntity.State.IDLE) {
            flameFrames = IDLE_FRAMES;
            flameFrame = (entity.age / 2) % IDLE_FRAMES;
        } else {
            int elapsed = entity.age - entity.getFormingStartTick();
            flameFrames = FORMING_FRAMES;
            flameFrame = Math.min(elapsed / 2, FORMING_FRAMES - 1);
        }

        float u0 = flameFrame / (float) IDLE_FRAMES;
        float u1 = (flameFrame + 1) / (float) IDLE_FRAMES;

        int fullBright = LightmapTextureManager.MAX_LIGHT_COORDINATE;

        renderQuad(
                matrices,
                vertexConsumers,
                fullBright, // flames glow
                FLAME_WHEEL_IDLE_TEXTURE,
                RenderLayer.getEntityTranslucentEmissive(FLAME_WHEEL_IDLE_TEXTURE),
                8.0f,
                u0, 0.0f,
                u1, 1.0f
        );

        // ===== SILHOUETTE (FORMING ONLY) =====
        if (entity.getState() == FlameWheelEntity.State.FORMING) {
            matrices.translate(0.0, 0.0, 0.001); // avoid Z-fighting

            int elapsed = entity.age - entity.getFormingStartTick();
            int frame = Math.min(elapsed / 2, FORMING_FRAMES - 1);

            float su0 = frame / (float) FORMING_FRAMES;
            float su1 = (frame + 1) / (float) FORMING_FRAMES;

            renderQuad(
                    matrices,
                    vertexConsumers,
                    light, // silhouette respects lighting
                    SILHOUETTE_FORMING_TEXTURE,
                    RenderLayer.getEntityTranslucent(SILHOUETTE_FORMING_TEXTURE),
                    8.0f,
                    su0, 0.0f,
                    su1, 1.0f
            );
        }
        else {
            matrices.translate(0.0, 0.0, 0.001); // avoid Z-fighting

            int elapsed = entity.age - entity.getFormingStartTick();
            int frame = Math.min(elapsed / 2, IDLE_FRAMES - 1);

            float su0 = frame / (float) IDLE_FRAMES;
            float su1 = (frame + 1) / (float) IDLE_FRAMES;

            renderQuad(
                    matrices,
                    vertexConsumers,
                    light, // silhouette respects lighting
                    SILHOUETTE_IDLE_TEXTURE,
                    RenderLayer.getEntityTranslucent(SILHOUETTE_IDLE_TEXTURE),
                    8.0f,
                    su0, 0.0f,
                    su1, 1.0f
            );
        }

        matrices.pop();
    }

    @Override
    public Identifier getTexture(FlameWheelEntity entity) {
        // unused, required by superclass
        return FLAME_WHEEL_IDLE_TEXTURE;
    }

    private void renderQuad(
            MatrixStack matrices,
            VertexConsumerProvider vertexConsumers,
            int light,
            Identifier texture,
            RenderLayer layer,
            float size,
            float u0,
            float v0,
            float u1,
            float v1
    ) {
        MatrixStack.Entry entry = matrices.peek();
        Matrix4f pos = entry.getPositionMatrix();
        Matrix3f normal = entry.getNormalMatrix();

        VertexConsumer consumer = vertexConsumers.getBuffer(layer);

        float h = size / 2f;

        consumer.vertex(pos, -h, -h, 0).color(255,255,255,255)
                .texture(u0, v1).overlay(OverlayTexture.DEFAULT_UV)
                .light(light).normal(normal, 0,0,1).next();

        consumer.vertex(pos,  h, -h, 0).color(255,255,255,255)
                .texture(u1, v1).overlay(OverlayTexture.DEFAULT_UV)
                .light(light).normal(normal, 0,0,1).next();

        consumer.vertex(pos,  h,  h, 0).color(255,255,255,255)
                .texture(u1, v0).overlay(OverlayTexture.DEFAULT_UV)
                .light(light).normal(normal, 0,0,1).next();

        consumer.vertex(pos, -h,  h, 0).color(255,255,255,255)
                .texture(u0, v0).overlay(OverlayTexture.DEFAULT_UV)
                .light(light).normal(normal, 0,0,1).next();
    }


}
