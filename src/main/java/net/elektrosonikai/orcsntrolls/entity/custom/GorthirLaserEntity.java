package net.elektrosonikai.orcsntrolls.entity.custom;

import net.elektrosonikai.orcsntrolls.entity.ModDamageTypes;
import net.elektrosonikai.orcsntrolls.entity.ModEntities;
import net.elektrosonikai.orcsntrolls.particle.ModParticles;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.projectile.thrown.ThrownEntity;
import net.minecraft.network.packet.s2c.play.EntitySpawnS2CPacket;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.Map;

/**
 * The laser fired by spark1. It flies straight at a constant speed, and explodes on the first thing it hits.
 * It only extends ThrownEntity for the owner handling: tick() replaces vanilla's gravity, drag and collision.
 */
public class GorthirLaserEntity extends ThrownEntity {
    public static final double SPEED = 2.0;
    private static final double MAX_DISTANCE = 128.0;
    private static final float EXPLOSION_POWER = 2.0F;
    private static final float EXTRA_DIRECT_DAMAGE = 2.0F;
    private static final double MAX_VISIBLE_DISTANCE = 192.0;

    private static final double HIT_MARGIN = 0.3;     // the same as vanilla projectiles
    private static final double WATCH_DISTANCE = 6.0; // mobs this close to the path have their movement tracked
    private static final double MAX_MOB_STEP = 6.0;   // further than this in one tick is a teleport, not movement

    private static final int BURST_SPARKS = 13;
    private static final double BURST_SPEED = 2.0 / 20; // 2 blocks per second

    private final Map<Integer, Vec3d> lastMobPositions = new HashMap<>();
    private double distanceTravelled;
    private float directDamage;
    private Vec3d spawnPos = Vec3d.ZERO;

    public GorthirLaserEntity(EntityType<? extends GorthirLaserEntity> type, World world) {
        super(type, world);
        this.setNoGravity(true);
        this.ignoreCameraFrustum = true; // the beam is drawn well outside the hit box
    }

    public GorthirLaserEntity(GorthirEntity owner, Vec3d pos, Vec3d direction) {
        this(ModEntities.GORTHIR_LASER, owner.getWorld());
        this.setOwner(owner);
        this.setPosition(pos);
        this.setVelocity(direction.multiply(SPEED));
        this.spawnPos = pos;
        this.directDamage = owner.rollAttackDamage() + EXTRA_DIRECT_DAMAGE;
    }

    @Override
    protected void initDataTracker() {
    }

    @Override
    public void tick() {
        this.baseTick();
        Vec3d start = this.getPos();
        Vec3d velocity = this.getVelocity();
        Vec3d end = start.add(velocity);

        if (this.getWorld().isClient) {
            // Only the server decides what is hit, but the beam should not be seen going through walls until it does
            this.setPosition(this.raycastBlocks(start, end).getPos());
            return;
        }

        if (this.hitAnythingBetween(start, end)) {
            return;
        }
        this.setPosition(end);
        this.distanceTravelled += velocity.length();
        if (this.distanceTravelled >= MAX_DISTANCE || !this.isSimulatedAt(end.add(velocity))) {
            this.discard();
        }
    }

    /** Entities stop moving outside the simulation distance, which would leave the laser hanging in the air. */
    private boolean isSimulatedAt(Vec3d pos) {
        return this.getWorld() instanceof ServerWorld world && world.shouldTickEntity(BlockPos.ofFloored(pos));
    }

    /** Explodes at the first block or entity between two points. Server only. */
    public boolean hitAnythingBetween(Vec3d start, Vec3d end) {
        BlockHitResult blockHit = this.raycastBlocks(start, end);
        double length = end.distanceTo(start);
        double limit = blockHit.getType() == HitResult.Type.MISS ? 1.0 : blockHit.getPos().distanceTo(start) / length;

        EntityHitResult entityHit = this.sweepEntities(start, end, limit);
        if (entityHit != null) {
            this.onCollision(entityHit);
            return true;
        }
        if (blockHit.getType() != HitResult.Type.MISS) {
            this.onCollision(blockHit);
            return true;
        }
        return false;
    }

    private BlockHitResult raycastBlocks(Vec3d start, Vec3d end) {
        return this.getWorld().raycast(new RaycastContext(
                start, end, RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, this));
    }

    /**
     * Finds the first entity on the path, up to a fraction of its length. Each entity's own movement since the last
     * tick is subtracted from the laser's, so one that runs past the laser between two ticks is still hit.
     */
    private EntityHitResult sweepEntities(Vec3d start, Vec3d end, double limit) {
        Map<Integer, Vec3d> positions = new HashMap<>();
        Entity closest = null;
        double closestFraction = Double.MAX_VALUE;

        Box searchBox = new Box(start, end).expand(WATCH_DISTANCE);
        for (Entity entity : this.getWorld().getOtherEntities(this, searchBox, this::canHit)) {
            Vec3d now = entity.getPos();
            positions.put(entity.getId(), now);

            Vec3d moved = now.subtract(this.lastMobPositions.getOrDefault(entity.getId(), now));
            if (moved.length() > MAX_MOB_STEP) {
                moved = Vec3d.ZERO;
            }
            Box box = entity.getBoundingBox().offset(moved.negate()).expand(HIT_MARGIN);
            double fraction = getHitFraction(box, start, end.subtract(moved));
            if (fraction <= limit && fraction < closestFraction) {
                closest = entity;
                closestFraction = fraction;
            }
        }

        this.lastMobPositions.clear();
        this.lastMobPositions.putAll(positions);
        return closest == null ? null : new EntityHitResult(closest, start.lerp(end, closestFraction));
    }

    /** How far along the line the box is hit, from 0 to 1, or a very large number if it is missed. */
    private static double getHitFraction(Box box, Vec3d start, Vec3d end) {
        if (box.contains(start)) {
            return 0.0;
        }
        double length = end.distanceTo(start);
        return box.raycast(start, end).map(hit -> hit.distanceTo(start) / length).orElse(Double.MAX_VALUE);
    }

    @Override
    protected void onCollision(HitResult hit) {
        // Slightly before the point of impact, so the explosion does not start inside the block it hit
        this.setPosition(hit.getPos().subtract(this.getVelocity().normalize().multiply(0.1)));
        super.onCollision(hit);
        this.explode();
        this.discard();
    }

    @Override
    protected void onEntityHit(EntityHitResult hit) {
        hit.getEntity().damage(
                ModDamageTypes.create(ModDamageTypes.GORTHIR_LASER, this, this.getOwner()), this.directDamage);
    }

    private void explode() {
        Entity owner = this.getOwner();
        this.getWorld().createExplosion(
                owner != null ? owner : this, // whoever is given here is not hurt by the explosion
                ModDamageTypes.create(ModDamageTypes.GORTHIR_LASER_EXPLOSION, this, owner),
                null,
                this.getPos(),
                EXPLOSION_POWER,
                true,
                World.ExplosionSourceType.MOB
        );
    }

    /** Where the laser left his hand. The beam is not drawn any further back than this. */
    public Vec3d getSpawnPos() {
        return this.spawnPos;
    }

    @Override
    public void onSpawnPacket(EntitySpawnS2CPacket packet) {
        super.onSpawnPacket(packet);
        this.spawnPos = this.getPos();
        this.setVelocity(packet.getVelocityX(), packet.getVelocityY(), packet.getVelocityZ());

        // Clients also get this packet when a laser already in flight comes into range, far from the hand
        Entity owner = this.getOwner();
        if (owner != null && owner.squaredDistanceTo(this) < 4 * 4) {
            this.spawnBurst();
        }
    }

    /** Sparks that fly out of his hand in all directions. They are spread evenly over a sphere, with some noise. */
    private void spawnBurst() {
        double turn = this.random.nextDouble() * Math.PI * 2;
        for (int i = 0; i < BURST_SPARKS; i++) {
            double y = 1 - 2 * (i + 0.5) / BURST_SPARKS;
            double angle = turn + i * Math.PI * (3 - Math.sqrt(5)); // the golden angle keeps neighbours apart
            double radius = Math.sqrt(1 - y * y);
            Vec3d velocity = new Vec3d(Math.cos(angle) * radius, y, Math.sin(angle) * radius)
                    .addRandom(this.random, 0.35F)
                    .normalize()
                    .multiply(BURST_SPEED * (0.9 + this.random.nextDouble() * 0.2));
            this.getWorld().addParticle(ModParticles.GORTHIR_SPARK, true,
                    this.spawnPos.x, this.spawnPos.y, this.spawnPos.z, velocity.x, velocity.y, velocity.z);
        }
    }

    @Override
    public boolean shouldRender(double squaredDistance) {
        return squaredDistance < MAX_VISIBLE_DISTANCE * MAX_VISIBLE_DISTANCE;
    }

    @Override
    public boolean shouldSave() {
        return false;
    }
}
