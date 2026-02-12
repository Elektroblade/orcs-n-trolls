package net.elektrosonikai.orcsntrolls.entity.custom;

import net.elektrosonikai.orcsntrolls.entity.ModEntities;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class FlameWheelEntity extends Entity {
    private boolean bossSpawned = false;

    public enum State {
        IDLE,        // rotating flame
        FORMING,     // silhouette forming animation
        COMPLETE     // finished, about to despawn
    }

    private static final TrackedData<Integer> STATE =
        DataTracker.registerData(FlameWheelEntity.class, TrackedDataHandlerRegistry.INTEGER);

    private static final TrackedData<Float> LOCKED_YAW =
            DataTracker.registerData(FlameWheelEntity.class, TrackedDataHandlerRegistry.FLOAT);

    private static final TrackedData<Integer> FORMING_START_TICK =
            DataTracker.registerData(FlameWheelEntity.class, TrackedDataHandlerRegistry.INTEGER);

    public FlameWheelEntity(EntityType<?> type, World world) {
        super(type, world);
    }

    @Override
    protected void initDataTracker() {
        this.dataTracker.startTracking(STATE, State.IDLE.ordinal());
        this.dataTracker.startTracking(LOCKED_YAW, 0.0f);
        this.dataTracker.startTracking(FORMING_START_TICK, 0);
    }

    @Override
    public void tick() {
        super.tick();

        if (!getWorld().isClient) {
            PlayerEntity player = getWorld().getClosestPlayer(this, 6.0);

            // === TRIGGER FORMING ===
            if (player != null && getState() == State.IDLE) {
                // Lock state
                setState(State.FORMING);

                // Capture player's yaw
                Vec3d toPlayer = player.getPos().subtract(this.getPos());
                float yaw = (float)(MathHelper.atan2(toPlayer.z, toPlayer.x) * (180F / Math.PI)) - 90F;
                dataTracker.set(LOCKED_YAW, yaw);

                // VERY IMPORTANT: sync animation start
                dataTracker.set(FORMING_START_TICK, this.age);
            }

            // === SPAWN BOSS 8 TICKS LATER ===
            if (getState() == State.FORMING && !bossSpawned) {
                int elapsed = this.age - dataTracker.get(FORMING_START_TICK);

                if (elapsed >= 8) {
                    spawnBoss();
                    bossSpawned = true;
                }
            }
        }
    }


    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
        nbt.putBoolean("BossSpawned", bossSpawned);
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
        bossSpawned = nbt.getBoolean("BossSpawned");
    }

    public void deactivate() {
        discard();         // removes entity from world
    }

    public int getFormingStartTick() {
        return dataTracker.get(FORMING_START_TICK);
    }

    public void setState(State state) {
        this.dataTracker.set(STATE, state.ordinal());
    }

    public State getState() {
        return State.values()[this.dataTracker.get(STATE)];
    }

    public float getLockedYaw() {
        return dataTracker.get(LOCKED_YAW);
    }

    private void spawnBoss() {
        GorthirEntity boss = ModEntities.GORTHIR.create(getWorld());

        float yaw = getLockedYaw();
        float yawRad = (float) Math.toRadians(yaw);

        Vec3d forward = new Vec3d(
                -Math.sin(yawRad),
                0,
                Math.cos(yawRad)
        );

        Vec3d spawnPos = getPos().subtract(forward.multiply(2.5));

        assert boss != null;
        boss.refreshPositionAndAngles(
                spawnPos.x,
                spawnPos.y,
                spawnPos.z,
                yaw,
                0
        );

        getWorld().spawnEntity(boss);

        // Tell boss where to walk
        boss.requestEntrance(getPos().subtract(forward.multiply(-1.5)), this);
    }

}
