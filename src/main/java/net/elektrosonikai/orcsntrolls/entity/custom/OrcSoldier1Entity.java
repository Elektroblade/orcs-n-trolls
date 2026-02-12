package net.elektrosonikai.orcsntrolls.entity.custom;

import com.google.common.collect.ImmutableList;
import net.elektrosonikai.orcsntrolls.entity.ModEntities;
import net.elektrosonikai.orcsntrolls.entity.ai.OrcSoldier1AttackGoal;
import net.minecraft.block.BlockState;
import net.minecraft.client.sound.Sound;
import net.minecraft.entity.*;
import net.minecraft.entity.ai.brain.Activity;
import net.minecraft.entity.ai.brain.Brain;
import net.minecraft.entity.ai.brain.LivingTargetCache;
import net.minecraft.entity.ai.brain.MemoryModuleType;
import net.minecraft.entity.ai.brain.sensor.Sensor;
import net.minecraft.entity.ai.brain.sensor.SensorType;
import net.minecraft.entity.ai.brain.task.*;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.Hoglin;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.mob.ZoglinEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.DebugInfoSender;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.joml.Vector3f;

import java.util.Optional;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Dynamic;
import java.util.Optional;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityGroup;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.brain.Activity;
import net.minecraft.entity.ai.brain.Brain;
import net.minecraft.entity.ai.brain.LivingTargetCache;
import net.minecraft.entity.ai.brain.MemoryModuleType;
import net.minecraft.entity.ai.brain.sensor.Sensor;
import net.minecraft.entity.ai.brain.sensor.SensorType;
import net.minecraft.entity.ai.brain.task.LookTargetUtil;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.DebugInfoSender;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.intprovider.UniformIntProvider;
import net.minecraft.world.World;
import org.joml.Vector3f;

public class OrcSoldier1Entity extends HostileEntity implements Monster {
    private static final int field_30514 = 40;
    private static final int field_30505 = 1;
    private static final float DEFAULT_KNOCKBACK_RESISTANCE = 0.6F;
    private static final int DEFAULT_ATTACK_DAMAGE = 6;
    private static final int ADULT_MELEE_ATTACK_COOLDOWN = 40;
    private static final int ATTACK_TARGET_DURATION = 200;
    private static final float DEFAULT_MOVEMENT_SPEED = 0.3F;
    private static final float field_30513 = 0.4F;
    private int movementCooldownTicks;
    protected static final ImmutableList<? extends SensorType<? extends Sensor<? super OrcSoldier1Entity>>> USED_SENSORS;
    protected static final ImmutableList<? extends MemoryModuleType<?>> USED_MEMORY_MODULES;
    public final AnimationState idleAnimationState = new AnimationState();
    public final AnimationState attackAnimationState = new AnimationState();
    private int idleAnimationCooldown = 0;
    public int attackAnimationCooldown = 0;
    private int attackTicks = 0;
    private LivingEntity pendingAttackTarget = null;
    private boolean isAttacking = false;
    protected int melee1DamageTick = 9;
    protected int melee1Ticks = 20;
    protected SoundEvent hurtSoundEvent = SoundEvents.ENTITY_PIGLIN_HURT;
    protected SoundEvent stepSoundEvent = SoundEvents.ENTITY_PIGLIN_STEP;
    protected SoundEvent attackSoundEvent = SoundEvents.ENTITY_ZOGLIN_ATTACK;
    protected SoundEvent deathSoundEvent = SoundEvents.ENTITY_PIGLIN_DEATH;
    protected SoundEvent angrySoundEvent = SoundEvents.ENTITY_PIGLIN_ANGRY;
    protected SoundEvent ambientSoundEvent = SoundEvents.ENTITY_PIGLIN_AMBIENT;

    public OrcSoldier1Entity(EntityType<? extends HostileEntity> entityType, World world) {
        super(entityType, world);
        this.experiencePoints = 6;
    }

    protected boolean burnsInDaylight() {
        return true;
    }

    protected Brain.Profile<OrcSoldier1Entity> createBrainProfile() {
        return Brain.createProfile(USED_MEMORY_MODULES, USED_SENSORS);
    }

    private static void addCoreTasks(Brain<OrcSoldier1Entity> brain) {
        brain.setTaskList(Activity.CORE, 0, ImmutableList.of(new LookAroundTask(45, 90), new WanderAroundTask()));
    }

    private static void addIdleTasks(Brain<OrcSoldier1Entity> brain) {
        brain.setTaskList(Activity.IDLE, 10,
                ImmutableList.of(
                        // Update attack target task
                        UpdateAttackTargetTask.create(OrcSoldier1Entity::getOrcTarget),

                        // Look at nearby mobs occasionally
                        LookAtMobWithIntervalTask.follow(
                                8.0F,
                                UniformIntProvider.create(30, 60)
                        ),

                        // Random movement tasks
                        (Task<? super OrcSoldier1Entity>) new RandomTask(
                                ImmutableList.of(
                                        Pair.of(StrollTask.create(0.4F), 2),
                                        Pair.of(GoTowardsLookTargetTask.create(0.4F, 3), 2),
                                        Pair.of(new WaitTask(30, 60), 1)
                                )
                        )
                )
        );
    }

    private static void addFightTasks(Brain<OrcSoldier1Entity> brain) {
        brain.setTaskList(
                Activity.FIGHT,
                10,
                ImmutableList.of(
                        RangedApproachTask.create(1.0F),
                        MeleeAttackTask.create(20), // THIS CALLS tryAttack()
                        ForgetAttackTargetTask.create()
                ),
                MemoryModuleType.ATTACK_TARGET
        );
    }

    protected Brain<?> deserializeBrain(Dynamic<?> dynamic) {
        Brain<OrcSoldier1Entity> brain = this.createBrainProfile().deserialize(dynamic);
        addCoreTasks(brain);
        addIdleTasks(brain);
        addFightTasks(brain);
        brain.setCoreActivities(ImmutableSet.of(Activity.CORE));
        brain.setDefaultActivity(Activity.IDLE);
        brain.resetPossibleActivities();
        return brain;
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

        // Full attack duration lock (telegraph + damage + recovery)
        this.attackAnimationCooldown = melee1Ticks;

        // Prevent movement during wind-up
        this.getNavigation().stop();
        this.movementCooldownTicks = melee1Ticks;

        this.getWorld().sendEntityStatus(this, (byte) 4);
        // Start telegraph animation
        this.attackAnimationState.start(this.age);

        // Optional telegraph sound
        this.playSound(angrySoundEvent, 1.0F, 1.0F);

        return true; // attack started, damage happens later
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(1, new RevengeGoal(this));
        this.goalSelector.add(2, new LookAtEntityGoal(this, PlayerEntity.class, 4f));
    }

    private Optional<? extends LivingEntity> getOrcTarget() {
        return ((LivingTargetCache) this.getBrain().getOptionalRegisteredMemory(MemoryModuleType.VISIBLE_MOBS).orElse(LivingTargetCache.empty())).findFirst(this::shouldAttack);
    }

    private boolean shouldAttack(LivingEntity entity) {
        EntityType<?> entityType = entity.getType();
        return entityType != ModEntities.ORC_SOLDIER_1 && entityType != ModEntities.URUK_ISEN_1
                && entityType != ModEntities.CAVE_TROLL_1
                && entityType != EntityType.CREEPER && Sensor.testAttackableTargetPredicate(this, entity);
    }

    public static DefaultAttributeContainer.Builder createOrcSoldier1Attributes() {
        return HostileEntity.createHostileAttributes().add(EntityAttributes.GENERIC_MAX_HEALTH, (double) 18.0F).add(EntityAttributes.GENERIC_MOVEMENT_SPEED, (double) 0.3F).add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, (double) 0.1F).add(EntityAttributes.GENERIC_ATTACK_KNOCKBACK, (double) 0.3F).add(EntityAttributes.GENERIC_ATTACK_DAMAGE, (double) 3.0F);
    }

    protected Vector3f getPassengerAttachmentPos(Entity passenger, EntityDimensions dimensions, float scaleFactor) {
        return new Vector3f(0.0F, dimensions.height + 0.09375F * scaleFactor, 0.0F);
    }

    public boolean damage(DamageSource source, float amount) {
        boolean bl = super.damage(source, amount);
        if (this.getWorld().isClient) {
            return false;
        } else if (bl && source.getAttacker() instanceof LivingEntity) {
            LivingEntity livingEntity = (LivingEntity) source.getAttacker();
            if (this.canTarget(livingEntity) && !LookTargetUtil.isNewTargetTooFar(this, livingEntity, (double) 4.0F)) {
                this.setAttackTarget(livingEntity);
            }

            return bl;
        } else {
            return bl;
        }
    }

    private void setAttackTarget(LivingEntity entity) {
        this.brain.forget(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE);
        this.brain.remember(MemoryModuleType.ATTACK_TARGET, entity, 200L);
    }

    public Brain<OrcSoldier1Entity> getBrain() {
        return (Brain<OrcSoldier1Entity>) super.getBrain();
    }

    protected void tickBrain() {
        Activity activity = (Activity) this.brain.getFirstPossibleNonCoreActivity().orElse(null);
        this.brain.resetPossibleActivities(ImmutableList.of(Activity.FIGHT, Activity.IDLE));
        Activity activity2 = (Activity) this.brain.getFirstPossibleNonCoreActivity().orElse(null);
        if (activity2 == Activity.FIGHT && activity != Activity.FIGHT) {
            this.playAngrySound();
        }

        this.setAttacking(this.isAttacking);
    }

    protected void mobTick() {
        this.getWorld().getProfiler().push("orc_soldier_1");
        this.getBrain().tick((ServerWorld) this.getWorld(), this);
        this.getWorld().getProfiler().pop();
        this.tickBrain();
    }

    public void tickMovement() {

        if (this.isAlive()) {
            boolean bl = this.burnsInDaylight() && this.isAffectedByDaylight();
            if (bl) {
                ItemStack itemStack = this.getEquippedStack(EquipmentSlot.HEAD);
                if (!itemStack.isEmpty()) {
                    if (itemStack.isDamageable()) {
                        itemStack.setDamage(itemStack.getDamage() + this.random.nextInt(2));
                        if (itemStack.getDamage() >= itemStack.getMaxDamage()) {
                            this.sendEquipmentBreakStatus(EquipmentSlot.HEAD);
                            this.equipStack(EquipmentSlot.HEAD, ItemStack.EMPTY);
                        }
                    }

                    bl = false;
                }

                if (bl) {
                    this.setOnFireFor(8);
                }
            }
        }

        if (this.movementCooldownTicks > 0) {
            --this.movementCooldownTicks;
        }

        super.tickMovement();
    }

    public void handleStatus(byte status) {
        if (status == 4) {
            this.movementCooldownTicks = 20;
            this.playSound(attackSoundEvent, 1.0F, this.getSoundPitch());
            this.attackAnimationState.start(this.age);
        } else {
            super.handleStatus(status);
        }
    }

    public int getMovementCooldownTicks() {
        return this.movementCooldownTicks;
    }

    protected SoundEvent getAmbientSound() {
        if (this.getWorld().isClient) {
            return null;
        } else {
            return this.brain.hasMemoryModule(MemoryModuleType.ATTACK_TARGET) ? angrySoundEvent : ambientSoundEvent;
        }
    }

    protected SoundEvent getHurtSound(DamageSource source) {
        return hurtSoundEvent;
    }

    protected SoundEvent getDeathSound() {
        return deathSoundEvent;
    }

    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(stepSoundEvent, 0.15F, 1.0F);
    }

    protected void playAngrySound() {
        this.playSound(angrySoundEvent, 1.0F, this.getSoundPitch());
    }

    protected void sendAiDebugData() {
        super.sendAiDebugData();
        DebugInfoSender.sendBrainDebugData(this);
    }

    public EntityGroup getGroup() {
        return EntityGroup.DEFAULT;
    }

    static {
        USED_SENSORS = ImmutableList.of(SensorType.NEAREST_LIVING_ENTITIES, SensorType.NEAREST_PLAYERS);
        USED_MEMORY_MODULES = ImmutableList.of(MemoryModuleType.MOBS, MemoryModuleType.VISIBLE_MOBS, MemoryModuleType.NEAREST_VISIBLE_PLAYER, MemoryModuleType.NEAREST_VISIBLE_TARGETABLE_PLAYER, MemoryModuleType.LOOK_TARGET, MemoryModuleType.WALK_TARGET, MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE, MemoryModuleType.PATH, MemoryModuleType.ATTACK_TARGET, MemoryModuleType.ATTACK_COOLING_DOWN);
    }

    private void updateAnimations() {
        // IDLE
        if (!this.isAttacking)
        {
            if (this.idleAnimationCooldown <= 0) {
                this.idleAnimationCooldown = this.random.nextInt(40) + 80;
                this.idleAnimationState.start(this.age);
            } else {
                --this.idleAnimationCooldown;
            }
        }
        else
        {
            attackAnimationState.stop();
        }
    }

    @Override
    public void tick() {
        super.tick();

        // ===== ATTACK STATE MACHINE =====
        if (this.isAttacking) {
            this.attackTicks++;

            if (this.attackTicks <= melee1DamageTick) {
                this.bodyYaw = this.getYaw();
                this.headYaw = this.getYaw();
            }

            // ===== DAMAGE FRAME (tick 9) =====
            if (this.attackTicks == melee1DamageTick) {
                if (this.pendingAttackTarget != null) {
                    double reach = this.getWidth() * 1.5D + this.pendingAttackTarget.getWidth();
                    double reachSq = reach * reach;
                    if (this.pendingAttackTarget.isAlive()
                            && this.squaredDistanceTo(this.pendingAttackTarget) < reachSq) {

                        Hoglin.tryAttack(this, this.pendingAttackTarget);
                        this.playSound(attackSoundEvent, 1.0F, this.getSoundPitch());
                    }
                }
            }

            // ===== END RECOVERY (1 second = 20 ticks) =====
            if (this.attackTicks >= melee1Ticks) {
                this.isAttacking = false;
                this.attackTicks = 0;
                this.pendingAttackTarget = null;
            }
        }

        // ===== GLOBAL COOLDOWN (failsafe) =====
        if (this.attackAnimationCooldown > 0) {
            this.attackAnimationCooldown--;
        }

        // Sync vanilla attacking flag (important!)
        this.setAttacking(this.isAttacking);

        if (this.getWorld().isClient()) {
            updateAnimations();
        }
    }
}