package net.elektrosonikai.orcsntrolls.entity.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Vector3f;

/**
 * Draws full-bright shapes for RenderLayer.getEntityTranslucentEmissive. That layer ignores light levels but still
 * shades by direction, so every shape uses the same normal: straight up in the world, which is never shaded.
 */
@Environment(EnvType.CLIENT)
final class GlowQuads {
    private final VertexConsumer consumer;
    private final Vector3f normal;
    private int red, green, blue, alpha;
    private float u0 = 0, v0 = 0, u1 = 1, v1 = 1;

    /** @param worldUp straight up in the world, in the same space as the points that are passed in */
    GlowQuads(VertexConsumer consumer, Vector3f worldUp) {
        this.consumer = consumer;
        this.normal = worldUp;
    }

    /** Living entities are drawn upside down, so up is -Y for a FeatureRenderer and +Y for other renderers. */
    static Vector3f worldUp(MatrixStack.Entry entry, float modelUp) {
        return entry.getNormalMatrix().transform(new Vector3f(0, modelUp, 0)).normalize();
    }

    GlowQuads color(int rgb, float alpha) {
        this.red = rgb >> 16 & 255;
        this.green = rgb >> 8 & 255;
        this.blue = rgb & 255;
        this.alpha = Math.round(Math.max(0, Math.min(1, alpha)) * 255);
        return this;
    }

    GlowQuads texture(float u0, float v0, float u1, float v1) {
        this.u0 = u0;
        this.v0 = v0;
        this.u1 = u1;
        this.v1 = v1;
        return this;
    }

    /** One frame of a sheet whose frames are side by side. */
    GlowQuads frame(int frame, int frames) {
        int f = Math.floorMod(frame, frames);
        return this.texture(f / (float) frames, 0, (f + 1) / (float) frames, 1);
    }

    /** A flat rectangle. right and up run from its centre to its edges. */
    void quad(Vector3f center, Vector3f right, Vector3f up) {
        this.vertex(center, right, up, -1, -1, this.u0, this.v1);
        this.vertex(center, right, up, 1, -1, this.u1, this.v1);
        this.vertex(center, right, up, 1, 1, this.u1, this.v0);
        this.vertex(center, right, up, -1, 1, this.u0, this.v0);
    }

    /** A box. The arguments run from its centre to the middle of its faces. The texture's height runs along y. */
    void box(Vector3f center, Vector3f x, Vector3f y, Vector3f z) {
        this.sides(center, x, y, z);
        this.quad(new Vector3f(center).add(y), x, z);
        this.quad(new Vector3f(center).sub(y), x, z);
    }

    /** The four sides of a box, without its ends. */
    void sides(Vector3f center, Vector3f x, Vector3f y, Vector3f z) {
        this.quad(new Vector3f(center).add(z), x, y);
        this.quad(new Vector3f(center).sub(z), x, y);
        this.quad(new Vector3f(center).add(x), z, y);
        this.quad(new Vector3f(center).sub(x), z, y);
    }

    private void vertex(Vector3f center, Vector3f right, Vector3f up, int r, int u, float texU, float texV) {
        this.consumer.vertex(
                        center.x + right.x * r + up.x * u,
                        center.y + right.y * r + up.y * u,
                        center.z + right.z * r + up.z * u)
                .color(this.red, this.green, this.blue, this.alpha)
                .texture(texU, texV)
                .overlay(OverlayTexture.DEFAULT_UV)
                .light(LightmapTextureManager.MAX_LIGHT_COORDINATE)
                .normal(this.normal.x, this.normal.y, this.normal.z)
                .next();
    }
}
