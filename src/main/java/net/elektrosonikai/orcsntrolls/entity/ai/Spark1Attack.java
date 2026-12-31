package net.elektrosonikai.orcsntrolls.entity.ai;

import net.elektrosonikai.orcsntrolls.entity.custom.GorthirEntity;
import net.elektrosonikai.orcsntrolls.entity.custom.GorthirLaserEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/**
 * Server side of Gorthir's laser attack: timing, aiming and firing.
 * The ticks match the keyframes of GORTHIR_SPARK_1. See docs/design/gorthir-spark1.md.
 */
public class Spark1Attack {
    public static final int TOTAL_TICKS = 33;
    public static final int LOCK_TICK = 7;     // 0:00:35, the target's location is frozen
    public static final int FIRE_TICK = 18;    // 0:00:90, the laser is fired
    private static final int COOLDOWN_TICKS = 160;

    // Finished a little before FIRE_TICK, because clients smooth rotation over a few ticks
    private static final int AIMED_TICK = 14;
    private static final float MAX_TRACKING_TURN = 15.0F;

    // The pose of the left arm from 0:00:80 to 0:01:20, relative to his feet and body yaw
    private static final double HAND_FORWARD = 1.196;
    private static final double HAND_LEFT = 0.341;
    private static final double HAND_UP = 1.897;
    private static final float FOREARM_YAW = 5.333F;   // clockwise of his body
    private static final double AIM_LINE_LEFT = 0.451; // distance from his feet to the line his forearm points along

    private final GorthirEntity gorthir;
    private LivingEntity target;
    private Vec3d targetPos = Vec3d.ZERO;
    private boolean active;
    private int ticks;
    private int cooldown;

    public Spark1Attack(GorthirEntity gorthir) {
        this.gorthir = gorthir;
    }

    public boolean isActive() {
        return this.active;
    }

    public boolean isReady() {
        return !this.active && this.cooldown <= 0;
    }

    public void start(LivingEntity target) {
        this.active = true;
        this.target = target;
        this.targetPos = target.getBoundingBox().getCenter();
        this.ticks = -1; // tick() still runs in the tick this is called, and brings it to 0
    }

    /** Runs every server tick, whether he is attacking or not. */
    public void tick() {
        if (!this.active) {
            if (this.cooldown > 0) {
                this.cooldown--;
            }
            return;
        }

        this.ticks++;
        this.holdStill();

        if (this.ticks <= LOCK_TICK && this.target != null && this.target.isAlive()
                && this.target.getWorld() == this.gorthir.getWorld()) {
            this.targetPos = this.target.getBoundingBox().getCenter();
        }
        this.turnTowardsTarget();

        if (this.ticks == FIRE_TICK && this.gorthir.isAlive()) {
            this.fire();
        }
        if (this.ticks >= TOTAL_TICKS) {
            this.active = false;
            this.target = null;
            this.cooldown = COOLDOWN_TICKS;
        }
    }

    private void holdStill() {
        this.gorthir.getNavigation().stop();
        this.gorthir.setVelocity(0.0, this.gorthir.getVelocity().y, 0.0);
        this.gorthir.velocityDirty = true;
    }

    private void turnTowardsTarget() {
        float remaining = MathHelper.wrapDegrees(this.getAimYaw() - this.gorthir.getYaw());
        float step;
        if (this.ticks < LOCK_TICK) {
            step = MathHelper.clamp(remaining, -MAX_TRACKING_TURN, MAX_TRACKING_TURN);
        } else if (this.ticks < AIMED_TICK) {
            step = remaining / (AIMED_TICK - this.ticks + 1);
        } else {
            step = remaining;
        }
        this.gorthir.faceYaw(this.gorthir.getYaw() + step);
    }

    /** The body yaw at which his left forearm and the laser line up, seen from above. */
    private float getAimYaw() {
        double dx = this.targetPos.x - this.gorthir.getX();
        double dz = this.targetPos.z - this.gorthir.getZ();
        double distance = Math.sqrt(dx * dx + dz * dz);
        float yawToTarget = (float) Math.toDegrees(MathHelper.atan2(dz, dx)) - 90.0F;
        // Closer than this his hand is level with or past the target, so no yaw lines up
        double offset = Math.asin(AIM_LINE_LEFT / Math.max(distance, 1.0));
        return yawToTarget + (float) Math.toDegrees(offset) - FOREARM_YAW;
    }

    private Vec3d getHandPos() {
        double yaw = Math.toRadians(this.gorthir.getYaw());
        double sin = Math.sin(yaw);
        double cos = Math.cos(yaw);
        return this.gorthir.getPos().add(
                -sin * HAND_FORWARD + cos * HAND_LEFT,
                HAND_UP,
                cos * HAND_FORWARD + sin * HAND_LEFT
        );
    }

    private void fire() {
        Vec3d hand = this.getHandPos();
        Vec3d direction = this.targetPos.subtract(hand);
        double yaw = Math.toRadians(this.gorthir.getYaw() + FOREARM_YAW);
        Vec3d forearm = new Vec3d(-Math.sin(yaw), 0.0, Math.cos(yaw));
        if (direction.dotProduct(forearm) <= 0.0) {
            // The frozen location is level with or behind his hand, so there is nothing sensible to aim at
            direction = forearm;
        }

        GorthirLaserEntity laser = new GorthirLaserEntity(this.gorthir, hand, direction.normalize());
        Vec3d shoulderHeight = new Vec3d(this.gorthir.getX(), hand.y, this.gorthir.getZ());
        this.gorthir.getWorld().spawnEntity(laser);
        this.gorthir.playSound(SoundEvents.ENTITY_WITHER_SHOOT, 2.0F, 0.8F);
        laser.hitAnythingBetween(shoulderHeight, hand);
    }
}
