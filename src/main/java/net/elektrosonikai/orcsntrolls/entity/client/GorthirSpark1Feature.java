package net.elektrosonikai.orcsntrolls.entity.client;

import net.elektrosonikai.orcsntrolls.OrcsNTrolls;
import net.elektrosonikai.orcsntrolls.entity.ai.Spark1Attack;
import net.elektrosonikai.orcsntrolls.entity.client.Spark1Paths.Bone;
import net.elektrosonikai.orcsntrolls.entity.custom.GorthirEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.Map;

/**
 * Draws the sparks, hand fire and halo of spark1 on top of Gorthir, without touching his own texture.
 * Everything is timed by spark1AnimationState, so it cannot drift from the animation.
 */
@Environment(EnvType.CLIENT)
public class GorthirSpark1Feature extends FeatureRenderer<GorthirEntity, GorthirModel<GorthirEntity>> {
    private static final Identifier SPARK_TEXTURE = texture("spark");
    private static final Identifier FIRE_TEXTURE = texture("gorthir_hand_fire");
    static final Identifier HALO_TEXTURE = texture("gorthir_laser_halo_50pc");
    private static final int FIRE_FRAMES = 16;

    // Animation ticks, see docs/design/gorthir-spark1.md
    private static final float FIRE_START = 13;
    private static final float FIRE_SMALL = 20;     // 0:01:00
    private static final float FIRE_END = 21;       // 0:01:05
    private static final float HALO_END = 24;       // 0:01:20

    private Spark1Sparks sparks = new Spark1Sparks(0);

    public GorthirSpark1Feature(FeatureRendererContext<GorthirEntity, GorthirModel<GorthirEntity>> context) {
        super(context);
    }

    static Identifier texture(String name) {
        return new Identifier(OrcsNTrolls.MOD_ID, "textures/entity/" + name + ".png");
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, GorthirEntity entity,
                       float limbAngle, float limbDistance, float tickDelta, float animationProgress,
                       float headYaw, float headPitch) {
        if (!entity.spark1AnimationState.isRunning() || entity.isInvisible()) {
            return;
        }
        float time = entity.spark1AnimationState.getTimeRunning() / 50.0F;
        if (time < Spark1Attack.LOCK_TICK || time >= HALO_END) {
            return;
        }

        Vector3f up = GlowQuads.worldUp(matrices.peek(), -1);
        Map<Bone, Matrix4f> pose = Spark1Paths.getPose(this.getContextModel().getPart(), matrices);

        if (time < Spark1Sparks.LAST_ARRIVAL) {
            long seed = entity.animations.getAttackSeed();
            if (this.sparks.seed != seed) {
                this.sparks = new Spark1Sparks(seed);
            }
            this.sparks.render(quads(vertexConsumers, SPARK_TEXTURE, up), pose, time);
        }
        if (time >= FIRE_START && time < FIRE_END) {
            this.renderHandFire(quads(vertexConsumers, FIRE_TEXTURE, up), pose.get(Bone.ELBOW_LEFT), up, time);
        }
        if (time >= Spark1Attack.FIRE_TICK) {
            this.renderHalo(quads(vertexConsumers, HALO_TEXTURE, up), pose.get(Bone.ELBOW_LEFT), time);
        }
    }

    private static GlowQuads quads(VertexConsumerProvider vertexConsumers, Identifier texture, Vector3f up) {
        return new GlowQuads(vertexConsumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(texture)), up);
    }

    private void renderHandFire(GlowQuads quads, Matrix4f forearm, Vector3f up, float time) {
        float charge = MathHelper.clamp((time - FIRE_START) / (Spark1Attack.FIRE_TICK - FIRE_START), 0, 1);
        float size = charge;
        if (time > Spark1Attack.FIRE_TICK) {
            // Shrinks into his palm until 0:01:00, and the last of it is gone by 0:01:05
            size = time < FIRE_SMALL
                    ? MathHelper.lerp((time - Spark1Attack.FIRE_TICK) / (FIRE_SMALL - Spark1Attack.FIRE_TICK), 1, 0.25F)
                    : MathHelper.lerp((time - FIRE_SMALL) / (FIRE_END - FIRE_SMALL), 0.25F, 0);
        }
        // Speeds up from under 1 frame per tick to over 3, just before the laser fires
        float charging = Math.min(time, Spark1Attack.FIRE_TICK) - FIRE_START;
        int frame = (int) (charging * 0.8F + charging * charging * 0.25F
                + Math.max(0, time - Spark1Attack.FIRE_TICK) * 3);
        int color = Spark1Palette.mix(Spark1Palette.get(0.35F), Spark1Palette.WHITE, charge);

        this.renderWristFire(quads, forearm, size, frame, color);

        // Flames that rise from the hand, whichever way his arm points
        Vector3f right = new Vector3f(up).cross(0, 0, 1);
        if (right.lengthSquared() < 0.01F) {
            right.set(1, 0, 0);
        }
        right.normalize();
        for (int i = 0; i < 3; i++) {
            float wobble = time * (1 + charge * 1.6F) + i * 2.1F;
            float flicker = 1 + MathHelper.sin(wobble * 1.7F) * 0.22F * charge;
            float halfHeight = (0.1F + 0.3F * size) * size * flicker * (1 - i * 0.16F) + 0.02F;
            float halfWidth = halfHeight * 0.85F;
            float sideways = MathHelper.sin(wobble) * 0.13F * size * charge + (i - 1) * 0.09F * size;
            Vector3f center = Spark1Paths.transform(forearm, 0, 9, 0)
                    .add(new Vector3f(up).mul(halfHeight * 0.55F))
                    .add(new Vector3f(right).mul(sideways))
                    .add(0, 0, 0.02F * i);
            quads.color(color, 1).frame(frame + i * 5, FIRE_FRAMES)
                    .quad(center, new Vector3f(right).mul(i == 1 ? -halfWidth : halfWidth), new Vector3f(up).mul(halfHeight));
        }
    }

    /** Flames on all four sides of the forearm, licking from the hand towards the elbow. */
    private void renderWristFire(GlowQuads quads, Matrix4f forearm, float size, int frame, int color) {
        float length = 1 + 7 * size;
        float width = (2.2F + 0.5F * size) / 16;
        Vector3f center = Spark1Paths.transform(forearm, 0, 10.6F - length / 2, 0);
        Vector3f x = forearm.transformDirection(width, 0, 0, new Vector3f());
        Vector3f y = forearm.transformDirection(0, -length / 2 / 16, 0, new Vector3f());
        Vector3f z = forearm.transformDirection(0, 0, width, new Vector3f());
        quads.color(color, 1);
        quads.frame(frame, FIRE_FRAMES).quad(new Vector3f(center).add(z), x, y);
        quads.frame(frame + 4, FIRE_FRAMES).quad(new Vector3f(center).sub(z), x, y);
        quads.frame(frame + 8, FIRE_FRAMES).quad(new Vector3f(center).add(x), z, y);
        quads.frame(frame + 12, FIRE_FRAMES).quad(new Vector3f(center).sub(x), z, y);
    }

    /** A bloom in front of the hand that flashes as the laser leaves, then spreads out and fades. Faces the camera. */
    private void renderHalo(GlowQuads quads, Matrix4f forearm, float time) {
        float progress = (time - Spark1Attack.FIRE_TICK) / (HALO_END - Spark1Attack.FIRE_TICK);
        float fade = (1 - progress) * (1 - progress * 0.4F);
        Vector3f center = Spark1Paths.transform(forearm, 0, 13, 0);
        for (int layer = 0; layer < 2; layer++) {
            float radius = layer == 0 ? 0.375F + 0.45F * progress : 0.225F + 0.1F * progress;
            float angle = layer == 0 ? time * 0.05F : 1 - time * 0.12F;
            float cos = MathHelper.cos(angle) * radius;
            float sin = MathHelper.sin(angle) * radius;
            // Cools towards orange as it fades
            int color = Spark1Palette.mix(Spark1Palette.WHITE, Spark1Palette.get(0.65F), progress);
            quads.color(color, layer == 0 ? fade * 0.85F : fade)
                    .texture(0, 0, 1, 1)
                    .quad(new Vector3f(center).add(0, 0, 0.03F * layer), new Vector3f(cos, sin, 0), new Vector3f(-sin, cos, 0));
        }
    }
}
