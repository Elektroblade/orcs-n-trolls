package net.elektrosonikai.orcsntrolls.entity.custom;

import com.google.common.collect.ImmutableList;
import net.elektrosonikai.orcsntrolls.entity.ai.GorthirSpark1Goal;
import net.elektrosonikai.orcsntrolls.entity.ai.MeleeCombo;
import net.elektrosonikai.orcsntrolls.entity.ai.Spark1Attack;
import net.elektrosonikai.orcsntrolls.item.ModItems;
import net.minecraft.entity.*;
import net.minecraft.entity.ai.TargetPredicate;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.entity.boss.WitherEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.WitherSkeletonEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.RangedWeaponItem;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.Difficulty;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.ServerWorldAccess;
import net.minecraft.world.World;
import net.minecraft.util.math.Vec3d;

import java.util.List;
import java.util.function.Predicate;

public class GorthirEntity extends WitherSkeletonEntity {
    private static final TrackedData<Integer> TRACKED_ENTITY_ID_1;
    private static final TrackedData<Integer> TRACKED_ENTITY_ID_2;
    private static final TrackedData<Integer> TRACKED_ENTITY_ID_3;
    private static final List<TrackedData<Integer>> TRACKED_ENTITY_IDS;
    private static final TrackedData<Integer> INVUL_TIMER;
    private static final TrackedData<Integer> ACTIVE_COMBO =
            DataTracker.registerData(GorthirEntity.class, TrackedDataHandlerRegistry.INTEGER);

    private static final int DEFAULT_INVUL_TIMER = 16;
    private static final byte SPARK1_STATUS = 6; // 4 and 5 are melee1 and melee2
    private static final Predicate<LivingEntity> CAN_ATTACK_PREDICATE;

    private final ServerBossBar bossBar;

    private static final TargetPredicate HAND_TARGET_PREDICATE;

    public final AnimationState idleAnimationState = new AnimationState();
    public final AnimationState melee1AnimationState = new AnimationState();
    public final AnimationState melee2AnimationState = new AnimationState();
    public final AnimationState spark1AnimationState = new AnimationState();
    public final AnimationState deathAnimationState = new AnimationState();
    public final MeleeCombo melee1;
    public final MeleeCombo melee2;
    public MeleeCombo activeCombo;
    public int lastComboId = 1;
    private final Spark1Attack spark1 = new Spark1Attack(this);
    public final GorthirAnimations animations = new GorthirAnimations(this);
    public int attackAnimationCooldown = 0;
    private int attackTicks = 0;
    private LivingEntity pendingAttackTarget = null;
    private boolean isAttacking = false;
    private int movementCooldownTicks;
    private static final float DEFAULT_MOVEMENT_SPEED = 0.3F;
    protected FlameWheelEntity entranceWheel;
    protected Vec3d entranceTarget;
    private boolean startEntranceNextTick = false;

    private static final TrackedData<Integer> BOSS_STATE =
            DataTracker.registerData(GorthirEntity.class, TrackedDataHandlerRegistry.INTEGER);

    public enum BossState {
        ENTRANCE,
        COMBAT
    }

    public GorthirEntity(EntityType<? extends WitherSkeletonEntity> entityType, World world) {
        super(entityType, world);
        this.bossBar = (ServerBossBar) (new ServerBossBar(this.getDisplayName(), BossBar.Color.RED, BossBar.Style.PROGRESS)).setDarkenSky(true);
        this.setHealth(this.getMaxHealth());
        this.experiencePoints = 500;

        // Initialize Melee Combo 1
        this.melee1 = new MeleeCombo(0,
                59,                 // totalTicks
                2,                  // commitTick
                new int[]{12, 26, 43}, // damageTicks
                1.0, 0.75, 1.0,      // x,y,z offsets for attack box
                1.5, 0.0, 1.5
        );

        this.melee2 = new MeleeCombo(1,
                50,                 // totalTicks
                2,                  // commitTick
                new int[]{19, 32}, // damageTicks
                1.0, 0.75, 1.0,      // x,y,z offsets for attack box
                1.5, 0.0, 1.5
        );
        activeCombo = melee1;
    }

    public static DefaultAttributeContainer.Builder createGorthirAttributes() {
        return MobEntity.createMobAttributes().add(EntityAttributes.GENERIC_MAX_HEALTH, (double) 250.0F).add(
                EntityAttributes.GENERIC_MOVEMENT_SPEED, (double) DEFAULT_MOVEMENT_SPEED).add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, (double) 0.8F).add(EntityAttributes.GENERIC_ATTACK_KNOCKBACK, (double) 1.5F).add(
                EntityAttributes.GENERIC_ATTACK_DAMAGE, (double) 13.0F).add(
                EntityAttributes.GENERIC_ARMOR, 0.0F
        );
    }

    @Override
    public void tick() {
        super.tick();
        if (!getWorld().isClient && startEntranceNextTick) {
            startEntranceNextTick = false;

            beginEntrance();
        } else if (!getWorld().isClient
                && getBossState() == BossState.ENTRANCE) {
            if (entranceTarget != null) {
                Vec3d dir = entranceTarget.subtract(getPos());
                dir = new Vec3d(dir.x, 0, dir.z); // stay grounded

                if (dir.lengthSquared() < 0.1) {
                    setVelocity(Vec3d.ZERO);
                    finishEntrance();
                } else {
                    dir = dir.normalize().multiply(0.15);
                    setVelocity(dir);
                }
            } else {
                // No flame wheel entrance (spawn egg, /summon, or reloaded from disk): go straight to combat
                finishEntrance();
            }
        }

        if (this.isAttacking && this.pendingAttackTarget != null && activeCombo != null) {
            this.attackTicks++;

            // ===== WIND-UP: keep tracking target =====
            if (this.attackTicks < activeCombo.getCommitTick()) {
                this.getLookControl().lookAt(
                        this.pendingAttackTarget,
                        30.0F,
                        30.0F
                );
            }

            // ===== COMMIT: snap rotation ONCE =====
            if (this.attackTicks == activeCombo.getCommitTick()) {
                double dx = this.pendingAttackTarget.getX() - this.getX();
                double dz = this.pendingAttackTarget.getZ() - this.getZ();
                float yaw = (float) (MathHelper.atan2(dz, dx) * 57.295776F) - 90.0F;

                this.setYaw(yaw);
                this.bodyYaw = yaw;
                this.headYaw = yaw;
                this.prevBodyYaw = this.bodyYaw;
                this.getNavigation().stop();
                this.getMoveControl().strafeTo(0.0F, 0.0F);
                Vec3d v = this.getVelocity();
                this.setVelocity(0.0, v.y, 0.0);
                this.velocityDirty = true;
            }

            // ===== LOCK: hold rotation =====
            if (this.attackTicks > activeCombo.getCommitTick() && this.attackTicks < activeCombo.getTotalTicks()) {
                this.setYaw(this.bodyYaw);
                this.headYaw = this.bodyYaw;
                this.getMoveControl().strafeTo(0.0F, 0.0F);
                Vec3d v = this.getVelocity();
                this.setVelocity(0.0, v.y, 0.0);
                this.velocityDirty = true;
            }

            // ===== DAMAGE FRAMES =====
            if (activeCombo.isDamageTick(this.attackTicks)) {
                Vec3d look = this.getRotationVec(1.0F);
                Box attackBox = this.getBoundingBox()
                        .expand(activeCombo.getScaleX(), activeCombo.getScaleY(), activeCombo.getScaleZ())
                        .offset(look.x * activeCombo.getOffsetX(), activeCombo.getOffsetY(), look.z * activeCombo.getOffsetZ());

                if (this.pendingAttackTarget.isAlive()
                        && attackBox.intersects(this.pendingAttackTarget.getBoundingBox())) {

                    applyAttack(this, pendingAttackTarget);
                    this.playSound(getAttackSound(), 1.0F, this.getSoundPitch());
                }
            }

            // ===== END RECOVERY =====
            if (this.attackTicks >= activeCombo.getTotalTicks()) {
                this.isAttacking = false;
                this.attackTicks = 0;
                this.pendingAttackTarget = null;
                this.movementCooldownTicks = 0;
            }
        }

        // ===== SPARK1 =====
        if (!this.getWorld().isClient) {
            boolean wasUsingSpark1 = this.spark1.isActive();
            this.spark1.tick();
            if (wasUsingSpark1 && !this.spark1.isActive()) {
                this.isAttacking = false;
            }
        }

        // ===== GLOBAL COOLDOWN (failsafe) =====
        if (this.attackAnimationCooldown > 0) {
            this.attackAnimationCooldown--;
        }

        this.setAttacking(this.isAttacking);

        if (this.getWorld().isClient()) {
            this.animations.tick();
            if (this.spark1AnimationState.isRunning()) {
                // Clients otherwise let the body lag behind the head, and his arm would not line up with the laser
                this.bodyYaw = this.prevBodyYaw + MathHelper.wrapDegrees(this.getYaw() - this.prevBodyYaw);
            }
        }
    }

    @Override
    public void tickMovement()
    {
        if (this.movementCooldownTicks > 0) {
            --this.movementCooldownTicks;
        }

        super.tickMovement();
    }

    @Override
    public boolean tryAttack(Entity target) {
        if (!(target instanceof LivingEntity living)) {
            return false;
        }

        // Already attacking or recovering
        if (this.isAttacking || this.attackAnimationCooldown > 0) {
            return false;
        }

        // Start attack state
        this.isAttacking = true;
        this.attackTicks = 0;
        this.pendingAttackTarget = living;

        int comboId = (lastComboId == 0) ? 1 : 0;

        this.dataTracker.set(ACTIVE_COMBO, comboId);
        lastComboId = comboId;


        // Start telegraph animation
        if (comboId == 1)
        {
            activeCombo = melee2;
            this.idleAnimationState.stop();
            this.melee1AnimationState.stop();
            this.melee2AnimationState.start(this.age);
        }
        else
        {
            activeCombo = melee1;
            this.idleAnimationState.stop();
            this.melee2AnimationState.stop();
            this.melee1AnimationState.start(this.age);
        }

        // Full attack duration lock (telegraph + damage + recovery)
        this.attackAnimationCooldown = activeCombo.getTotalTicks();

        // Prevent movement during wind-up
        this.getNavigation().stop();
        this.getMoveControl().strafeTo(0.0F, 0.0F);
        this.movementCooldownTicks = activeCombo.getTotalTicks();

        this.getWorld().sendEntityStatus(this, (byte) (4 + comboId));

        return true; // attack started, damage happens later
    }

    @Override
    public void handleStatus(byte status) {
        if (status == 4) {
            this.movementCooldownTicks = melee1.getTotalTicks();
            this.playSound(getAttackSound(), 1.0F, this.getSoundPitch());
            this.animations.startAttack(this.melee1AnimationState, melee1.getTotalTicks());
        }
        else if (status == 5)
        {
            this.movementCooldownTicks = melee2.getTotalTicks();
            this.playSound(getAttackSound(), 1.0F, this.getSoundPitch());
            this.animations.startAttack(this.melee2AnimationState, melee2.getTotalTicks());
        }
        else if (status == SPARK1_STATUS)
        {
            this.animations.startAttack(this.spark1AnimationState, Spark1Attack.TOTAL_TICKS);
        } else {
            super.handleStatus(status);
        }
    }

    public boolean canStartSpark1() {
        return !this.isAttacking && this.attackAnimationCooldown <= 0 && this.spark1.isReady();
    }

    public boolean isUsingSpark1() {
        return this.spark1.isActive();
    }

    public void startSpark1(LivingEntity target) {
        // pendingAttackTarget stays empty, so the melee part of tick() does nothing meanwhile
        this.isAttacking = true;
        this.pendingAttackTarget = null;
        this.attackAnimationCooldown = Spark1Attack.TOTAL_TICKS;
        this.spark1.start(target);
        this.getWorld().sendEntityStatus(this, SPARK1_STATUS);
    }

    /** Turns his whole body at once, not only his head. */
    public void faceYaw(float yaw) {
        this.setYaw(yaw);
        this.bodyYaw = yaw;
        this.headYaw = yaw;
    }

    @Override
    public void attack(LivingEntity target, float pullProgress)
    {
        // do nothing
    }

    @Override
    protected PersistentProjectileEntity createArrowProjectile(ItemStack arrow, float damageModifier) {
        return null;
    }

    @Override
    public boolean canUseRangedWeapon(RangedWeaponItem weapon) {
        return false;
    }

    protected float getDifficultyDamageMultiplier() {
        return switch (this.getWorld().getDifficulty()) {
            case EASY -> 0.5F;
            case NORMAL -> 1.0F;
            case HARD -> 1.5F;
            default -> 1.0F;
        };
    }

    /** Rolls the damage of one hit. Shared by the melee combos and the laser. */
    float rollAttackDamage() {
        float f = (float)this.getAttributeValue(EntityAttributes.GENERIC_ATTACK_DAMAGE)
                * this.getDifficultyDamageMultiplier();
        if (!this.isBaby() && (int)f > 0) {
            return f / 2.0F + (float)this.getWorld().random.nextInt((int)f);
        }
        return f;
    }

    static boolean applyAttack(GorthirEntity attacker, LivingEntity target) {
        boolean bl = target.damage(attacker.getDamageSources().mobAttack(attacker), attacker.rollAttackDamage());
        if (bl) {
            attacker.applyDamageEffects(attacker, target);
            if (!attacker.isBaby()) {
                knockback(attacker, target);
            }
        }

        return bl;
    }

    static void knockback(LivingEntity attacker, LivingEntity target) {
        float knockback = (float) attacker.getAttributeValue(EntityAttributes.GENERIC_ATTACK_KNOCKBACK);

        if (attacker.getWorld().getDifficulty() == Difficulty.HARD) {
            knockback += 0.5F;
        }
        double d = knockback;
        double e = target.getAttributeValue(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE);
        double f = d - e;
        if (!(f <= (double)0.0F)) {
            double g = target.getX() - attacker.getX();
            double h = target.getZ() - attacker.getZ();
            float i = (float)(attacker.getWorld().random.nextInt(21) - 10);
            double j = f * (double)(attacker.getWorld().random.nextFloat() * 0.5F + 0.2F);
            Vec3d vec3d = (new Vec3d(g, (double)0.0F, h)).normalize().multiply(j).rotateY(i);
            double k = f * (double)attacker.getWorld().random.nextFloat() * (double)0.5F;
            target.addVelocity(vec3d.x, k, vec3d.z);
            target.velocityModified = true;
        }
    }

    @Override
    protected void mobTick() {
        if (this.getInvulnerableTimer() > 0) {
            int i = this.getInvulnerableTimer() - 1;
            this.bossBar.setPercent(1.0F - (float) i / (float) DEFAULT_INVUL_TIMER);
            if (i <= 0) {
                this.getWorld().createExplosion(this, this.getX(), this.getEyeY(), this.getZ(), 5.0F, true, World.ExplosionSourceType.MOB);
                if (!this.isSilent()) {
                    this.getWorld().syncGlobalEvent(1023, this.getBlockPos(), 0);
                }
            }

            this.setInvulTimer(i);
            if (this.age % 4 == 0) {
                this.heal(62.5F);
            }

        } else {
            super.mobTick();

            if (this.getTarget() != null) {
                this.setTrackedEntityId(0, this.getTarget().getId());
            } else {
                this.setTrackedEntityId(0, 0);
            }

            this.bossBar.setPercent(this.getHealth() / this.getMaxHealth());
        }
    }

    // Intentionally skips super: the vanilla wither skeleton setup would lower his attack damage to 4 and
    // give him a stone sword. The flame wheel never calls this, so skipping it keeps every spawn method identical.
    @Override
    public EntityData initialize(ServerWorldAccess world, LocalDifficulty difficulty, SpawnReason spawnReason,
                                 EntityData entityData, NbtCompound entityNbt) {
        return entityData;
    }

    @Override
    protected void initGoals() {
        if (getBossState() == BossState.COMBAT) {
            super.initGoals();
            // Above vanilla's MeleeAttackGoal (4), and above fleeing from wolves and sunlight (3)
            this.goalSelector.add(2, new GorthirSpark1Goal(this));
        }
    }

    @Override
    protected float getActiveEyeHeight(EntityPose pose, EntityDimensions dimensions) {
        return 3.5F;
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(BOSS_STATE, BossState.ENTRANCE.ordinal());
        this.dataTracker.startTracking(TRACKED_ENTITY_ID_1, 0);
        this.dataTracker.startTracking(TRACKED_ENTITY_ID_2, 0);
        this.dataTracker.startTracking(TRACKED_ENTITY_ID_3, 0);
        this.dataTracker.startTracking(INVUL_TIMER, 0);
        this.dataTracker.startTracking(ACTIVE_COMBO, 0);
    }

    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putInt("Invul", this.getInvulnerableTimer());
    }

    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        this.setInvulTimer(nbt.getInt("Invul"));
        if (this.hasCustomName()) {
            this.bossBar.setName(this.getDisplayName());
        }
    }

    public void onSummoned() {
        this.setInvulTimer(16);
        this.bossBar.setPercent(0.0F);
        this.setHealth(this.getMaxHealth() / 3.0F);
    }

    public void onStartedTrackingBy(ServerPlayerEntity player) {
        super.onStartedTrackingBy(player);
        this.bossBar.addPlayer(player);
    }

    public void onStoppedTrackingBy(ServerPlayerEntity player) {
        super.onStoppedTrackingBy(player);
        this.bossBar.removePlayer(player);
    }

    public BossState getBossState() {
        return BossState.values()[dataTracker.get(BOSS_STATE)];
    }

    public void setBossState(BossState state) {
        dataTracker.set(BOSS_STATE, state.ordinal());
    }

    public void requestEntrance(Vec3d wheelCenter, FlameWheelEntity wheel) {
        this.entranceTarget = wheelCenter;
        this.entranceWheel = wheel;
        this.startEntranceNextTick = true;
        onSummoned();
    }

    public void beginEntrance() {
        setBossState(GorthirEntity.BossState.ENTRANCE);

        this.lookControl.lookAt(
                this.entranceTarget.x,
                this.getY() + this.getEyeHeight() - 0.2F,
                this.entranceTarget.z
        );

        this.getNavigation().startMovingTo(
                this.entranceTarget.x,
                this.getY(),
                this.entranceTarget.z,
                0.30
        );
    }

    private float getEyeHeight()
    {
        return 3.5F;
    }

    private void finishEntrance() {
        setBossState(BossState.COMBAT);
        initGoals();

        if (entranceWheel != null && entranceWheel.isAlive()) {
            entranceWheel.deactivate();
        }
    }

    protected void dropEquipment(DamageSource source, int lootingMultiplier, boolean allowDrops) {
        super.dropEquipment(source, lootingMultiplier, allowDrops);
        ItemEntity itemEntity = this.dropItem(ModItems.MURYNSTIL_UPGRADE_SMITHING_TEMPLATE);
        if (itemEntity != null) {
            itemEntity.setCovetedItem();
        }

    }

    @Override
    protected int computeFallDamage(float fallDistance, float damageMultiplier) {
        // Vanilla starts damaging after 3 blocks
        // Reduce effective distance by 6 blocks
        fallDistance -= 9.0F;

        if (fallDistance <= 0.0F) {
            return 0;
        }

        return super.computeFallDamage(fallDistance, damageMultiplier);
    }

    public int getInvulnerableTimer() {
        return (Integer)this.dataTracker.get(INVUL_TIMER);
    }

    public void setInvulTimer(int ticks) {
        this.dataTracker.set(INVUL_TIMER, ticks);
    }

    public int getTrackedEntityId(int headIndex) {
        return (Integer)this.dataTracker.get((TrackedData)TRACKED_ENTITY_IDS.get(headIndex));
    }

    public void setTrackedEntityId(int headIndex, int id) {
        this.dataTracker.set((TrackedData)TRACKED_ENTITY_IDS.get(headIndex), id);
    }

    public boolean shouldRenderOverlay() {
        return this.getHealth() <= this.getMaxHealth() / 2.0F;
    }

    public EntityGroup getGroup() {
        return EntityGroup.UNDEAD;
    }

    // Same as the vanilla Wither: never despawns from distance, only on Peaceful
    @Override
    public void checkDespawn() {
        if (this.getWorld().getDifficulty() == Difficulty.PEACEFUL && this.isDisallowedInPeaceful()) {
            this.discard();
        } else {
            this.despawnCounter = 0;
        }
    }

    protected boolean canStartRiding(Entity entity) {
        return false;
    }

    public boolean canUsePortals() {
        return false;
    }

    static {
        TRACKED_ENTITY_ID_1 = DataTracker.registerData(WitherEntity.class, TrackedDataHandlerRegistry.INTEGER);
        TRACKED_ENTITY_ID_2 = DataTracker.registerData(WitherEntity.class, TrackedDataHandlerRegistry.INTEGER);
        TRACKED_ENTITY_ID_3 = DataTracker.registerData(WitherEntity.class, TrackedDataHandlerRegistry.INTEGER);
        TRACKED_ENTITY_IDS = ImmutableList.of(TRACKED_ENTITY_ID_1, TRACKED_ENTITY_ID_2, TRACKED_ENTITY_ID_3);
        INVUL_TIMER = DataTracker.registerData(WitherEntity.class, TrackedDataHandlerRegistry.INTEGER);
        CAN_ATTACK_PREDICATE = (entity) -> entity.getGroup() != EntityGroup.UNDEAD && entity.isMobOrPlayer();
        HAND_TARGET_PREDICATE = TargetPredicate.createAttackable().setBaseMaxDistance((double)20.0F).setPredicate(CAN_ATTACK_PREDICATE);
    }

    protected SoundEvent getAmbientSound() {
        return SoundEvents.ENTITY_WITHER_AMBIENT;
    }

    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.ENTITY_WITHER_HURT;
    }

    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_WITHER_DEATH;
    }

    protected SoundEvent getAttackSound() {
        return SoundEvents.ENTITY_WITHER_BREAK_BLOCK;
    }

    SoundEvent getStepSound() {
        return SoundEvents.ENTITY_PIGLIN_BRUTE_STEP;
    }

    @Override
    public boolean canHaveStatusEffect(StatusEffectInstance effect)
    {
        return true;
    }
}
