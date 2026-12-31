package net.elektrosonikai.orcsntrolls.entity.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleFactory;
import net.minecraft.client.particle.ParticleTextureSheet;
import net.minecraft.client.particle.SpriteBillboardParticle;
import net.minecraft.client.particle.SpriteProvider;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.DefaultParticleType;
import net.minecraft.util.math.MathHelper;

/** A glowing spark, one pixel wide, that flies in a straight line while it darkens and fades away. */
@Environment(EnvType.CLIENT)
public class GorthirSparkParticle extends SpriteBillboardParticle {
    private static final double MIN_DISTANCE = 3.0; // blocks
    private static final double MAX_DISTANCE = 6.0;
    private static final float MIN_BRIGHTNESS = 0.55F; // from orange to pale yellow, see Spark1Palette
    private static final float MAX_BRIGHTNESS = 0.85F;
    private static final float END_COLOR = 0.5F;     // 50% darker than it started

    private final float startRed, startGreen, startBlue;

    GorthirSparkParticle(ClientWorld world, double x, double y, double z,
                         double velocityX, double velocityY, double velocityZ, SpriteProvider sprites) {
        super(world, x, y, z);
        this.setSprite(sprites);
        this.velocityMultiplier = 1.0F; // no drag, so the distance below is exact
        this.gravityStrength = 0.0F;
        this.collidesWithWorld = false;
        this.scale = 0.5F / 16;

        double speed = Math.sqrt(velocityX * velocityX + velocityY * velocityY + velocityZ * velocityZ);
        double distance = MIN_DISTANCE + this.random.nextDouble() * (MAX_DISTANCE - MIN_DISTANCE);
        this.maxAge = Math.max(1, (int) Math.round(distance / Math.max(speed, 0.01)));
        // Its life is a whole number of ticks, so the speed is adjusted slightly to end at the chosen distance
        double adjust = distance / (this.maxAge * Math.max(speed, 0.01));
        this.velocityX = velocityX * adjust;
        this.velocityY = velocityY * adjust;
        this.velocityZ = velocityZ * adjust;

        int color = Spark1Palette.get(MIN_BRIGHTNESS + this.random.nextFloat() * (MAX_BRIGHTNESS - MIN_BRIGHTNESS));
        this.startRed = (color >> 16 & 255) / 255.0F;
        this.startGreen = (color >> 8 & 255) / 255.0F;
        this.startBlue = (color & 255) / 255.0F;

        // Vanilla holds new particles still for a tick, which would leave the sparks behind the laser
        this.tick();
    }

    /** Colour and opacity change every frame instead of every tick, because a flight only lasts a few ticks. */
    @Override
    public void buildGeometry(VertexConsumer vertexConsumer, Camera camera, float tickDelta) {
        // The position is drawn one tick behind as well, so all of them reach the end together
        float progress = MathHelper.clamp((this.age - 1 + tickDelta) / this.maxAge, 0, 1);
        float brightness = 1 + (END_COLOR - 1) * progress;
        this.setColor(this.startRed * brightness, this.startGreen * brightness, this.startBlue * brightness);
        this.alpha = 1 - progress;
        super.buildGeometry(vertexConsumer, camera, tickDelta);
    }

    @Override
    protected int getBrightness(float tint) {
        return LightmapTextureManager.MAX_LIGHT_COORDINATE;
    }

    @Override
    public ParticleTextureSheet getType() {
        return ParticleTextureSheet.PARTICLE_SHEET_TRANSLUCENT;
    }

    @Environment(EnvType.CLIENT)
    public static class Factory implements ParticleFactory<DefaultParticleType> {
        private final SpriteProvider sprites;

        public Factory(SpriteProvider sprites) {
            this.sprites = sprites;
        }

        @Override
        public Particle createParticle(DefaultParticleType type, ClientWorld world, double x, double y, double z,
                                       double velocityX, double velocityY, double velocityZ) {
            return new GorthirSparkParticle(world, x, y, z, velocityX, velocityY, velocityZ, this.sprites);
        }
    }
}
