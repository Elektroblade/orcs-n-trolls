package net.elektrosonikai.orcsntrolls.entity.client;

import net.elektrosonikai.orcsntrolls.entity.custom.GorthirLaserEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** Draws the laser as a glowing beam that trails behind its position. */
@Environment(EnvType.CLIENT)
public class GorthirLaserRenderer extends EntityRenderer<GorthirLaserEntity> {
    private static final Identifier BEAM_TEXTURE = GorthirSpark1Feature.texture("gorthir_laser");
    private static final int BEAM_FRAMES = 16;
    private static final float TICKS_PER_FRAME = 1.5F;
    private static final double BEAM_LENGTH = 3.0;
    private static final float CORE_HALF_WIDTH = 0.125F; // the texture is 4 x 48 pixels, so its pixels come out square
    private static final float SHELL_HALF_WIDTH = 0.19F;
    private static final float GLOW_RADIUS = 0.45F; // the flare at the front, which uses the same image as the halo

    public GorthirLaserRenderer(EntityRendererFactory.Context context) {
        super(context);
    }

    @Override
    public void render(GorthirLaserEntity entity, float yaw, float tickDelta, MatrixStack matrices,
                       VertexConsumerProvider vertexConsumers, int light) {
        Vec3d direction = entity.getVelocity().normalize();
        // The beam grows out of his hand instead of starting at full length inside his arm
        float length = (float) Math.min(BEAM_LENGTH, entity.getLerpedPos(tickDelta).distanceTo(entity.getSpawnPos()));
        if (direction.lengthSquared() < 0.5 || length < 0.05F) {
            return;
        }

        Matrix4f matrix = matrices.peek().getPositionMatrix();
        Vector3f up = GlowQuads.worldUp(matrices.peek(), 1);
        Vec3d side = direction.crossProduct(Math.abs(direction.y) > 0.99 ? new Vec3d(1, 0, 0) : new Vec3d(0, 1, 0)).normalize();
        Vec3d top = side.crossProduct(direction);

        Vector3f head = matrix.transformPosition(new Vector3f());
        Vector3f center = matrix.transformPosition(direction.multiply(-length / 2).toVector3f());
        Vector3f along = matrix.transformDirection(direction.multiply(length / 2).toVector3f());
        Vector3f x = matrix.transformDirection(side.toVector3f());
        Vector3f z = matrix.transformDirection(top.toVector3f());

        int frame = Math.floorMod((int) ((entity.age + tickDelta) / TICKS_PER_FRAME), BEAM_FRAMES);
        float u0 = frame / (float) BEAM_FRAMES;
        float u1 = (frame + 1) / (float) BEAM_FRAMES;
        float v1 = (float) (length / BEAM_LENGTH);

        GlowQuads beam = new GlowQuads(vertexConsumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(BEAM_TEXTURE)), up);
        beam.texture(u0, 0, u1, v1).color(Spark1Palette.WHITE, 1)
                .box(center, new Vector3f(x).mul(CORE_HALF_WIDTH), along, new Vector3f(z).mul(CORE_HALF_WIDTH));
        beam.color(Spark1Palette.WHITE, 0.35F)
                .sides(center, new Vector3f(x).mul(SHELL_HALF_WIDTH), along, new Vector3f(z).mul(SHELL_HALF_WIDTH));

        GlowQuads glow = new GlowQuads(vertexConsumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(GorthirSpark1Feature.HALO_TEXTURE)), up);
        glow.color(Spark1Palette.WHITE, 0.8F).quad(head, new Vector3f(GLOW_RADIUS, 0, 0), new Vector3f(0, GLOW_RADIUS, 0));

        super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
    }

    @Override
    protected int getBlockLight(GorthirLaserEntity entity, BlockPos pos) {
        return 15;
    }

    @Override
    public Identifier getTexture(GorthirLaserEntity entity) {
        return BEAM_TEXTURE;
    }
}
