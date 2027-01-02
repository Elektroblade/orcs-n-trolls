package net.elektrosonikai.orcsntrolls.entity.custom;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.Dynamic;
import net.elektrosonikai.orcsntrolls.entity.ModEntities;
import net.elektrosonikai.orcsntrolls.entity.ModMemoryTypes;
import net.elektrosonikai.orcsntrolls.entity.ai.CaveTroll1BegGoal;
import net.elektrosonikai.orcsntrolls.entity.dig.TrollDigging;
import net.elektrosonikai.orcsntrolls.entity.inventory.CaveTroll1ScreenHandler;
import net.elektrosonikai.orcsntrolls.item.custom.TrollhammerItem;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory;
import net.minecraft.block.BlockState;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.*;
import net.minecraft.entity.ai.brain.*;
import net.minecraft.entity.ai.brain.sensor.Sensor;
import net.minecraft.entity.ai.brain.sensor.SensorType;
import net.minecraft.entity.ai.brain.task.*;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.AbstractHorseEntity;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventories;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.StackReference;
import net.minecraft.item.*;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.registry.Registries;
import net.minecraft.screen.NamedScreenHandlerFactory;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.server.network.DebugInfoSender;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.intprovider.UniformIntProvider;
import net.minecraft.world.Difficulty;
import net.minecraft.world.EntityView;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.Optional;
import java.util.UUID;

import net.minecraft.util.ActionResult;

public class CaveTroll1Entity extends AbstractHorseEntity implements ExtendedScreenHandlerFactory, NamedScreenHandlerFactory {
    private static final UUID HORSE_ARMOR_BONUS_ID = UUID.fromString("556E1665-8B10-40C8-8F9D-CF9B1667F295");
    private static final int field_30514 = 40;
    private static final int field_30505 = 1;
    private static final float DEFAULT_KNOCKBACK_RESISTANCE = 0.6F;
    private static final int DEFAULT_ATTACK_DAMAGE = 6;
    private static final int ADULT_MELEE_ATTACK_COOLDOWN = 40;
    private static final int ATTACK_TARGET_DURATION = 200;
    private static final float DEFAULT_MOVEMENT_SPEED = 0.3F;
    private static final float field_30513 = 0.4F;
    private int movementCooldownTicks;
    protected static final ImmutableList<? extends SensorType<? extends Sensor<? super CaveTroll1Entity>>> USED_SENSORS;
    protected static final ImmutableList<? extends MemoryModuleType<?>> USED_MEMORY_MODULES;
    public final AnimationState idleAnimationState = new AnimationState();
    public final AnimationState attackAnimationState = new AnimationState();
    public final AnimationState sitAnimationState = new AnimationState();
    public final AnimationState jumpAnimationState = new AnimationState();
    public final AnimationState landAnimationState = new AnimationState();
    public final AnimationState begAnimationState = new AnimationState();
    public final AnimationState mineAnimationState = new AnimationState();
    private int idleAnimationCooldown = 0;
    public int attackAnimationCooldown = 0;
    private int attackTicks = 0;
    private LivingEntity pendingAttackTarget = null;
    private boolean isAttacking = false;
    protected int melee1DamageTick = 24;
    protected int melee1Ticks = 40;
    protected int melee1CommitTick = 2;
    protected SoundEvent hurtSoundEvent;
    protected SoundEvent stepSoundEvent;
    protected SoundEvent attackSoundEvent;
    protected SoundEvent deathSoundEvent;
    protected SoundEvent angrySoundEvent;
    protected SoundEvent ambientSoundEvent;
    public static final byte BEG_STATUS = 5;
    public static final byte BEG_STOP_STATUS = 6;
    public static final byte SIT_STATUS = 7;
    public static final byte SIT_STOP_STATUS = 8;
    private boolean beggingAnimationPlaying = false;
    private PlayerEntity targetPlayer = null;
    private CaveTroll1BegGoal caveTroll1BegGoal;
    protected Item itemForTaming = Items.COOKED_MUTTON;
    protected UUID customOwnerUuid;
    protected boolean isTamedCustom;
    private static final TrackedData<ItemStack> SADDLE;
    private static final TrackedData<ItemStack> ARMOR;
    private static final TrackedData<ItemStack> TOOL; // your custom slot
    private static final TrackedData<Boolean> DIGGING =
            DataTracker.registerData(CaveTroll1Entity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private final CaveTroll1Inventory inventory = new CaveTroll1Inventory(this);
    private final TrollDigging digging = new TrollDigging(this);
    public CaveTroll1Entity(EntityType<?  extends AbstractHorseEntity> entityType, World world) {
        super(entityType, world);

        this.experiencePoints = 15;

        melee1DamageTick = 24;
        melee1Ticks = 40;
        melee1CommitTick = 2;

        this.setStepHeight(3.0F);

        hurtSoundEvent = SoundEvents.ENTITY_RAVAGER_HURT;
        stepSoundEvent = SoundEvents.ENTITY_RAVAGER_STEP;
        attackSoundEvent = SoundEvents.ENTITY_RAVAGER_ATTACK;
        deathSoundEvent = SoundEvents.ENTITY_RAVAGER_DEATH;
        angrySoundEvent = SoundEvents.ENTITY_ZOGLIN_ANGRY;
        ambientSoundEvent = SoundEvents.ENTITY_RAVAGER_AMBIENT;
    }

    protected boolean burnsInDaylight() {
        return !isHorseArmor(getArmorStack());
    }

    protected Brain.Profile<CaveTroll1Entity> createBrainProfile() {
        return Brain.createProfile(USED_MEMORY_MODULES, USED_SENSORS);
    }

    private static void addCoreTasks(Brain<CaveTroll1Entity> brain) {
        brain.setTaskList(Activity.CORE, 0, ImmutableList.of(new LookAroundTask(45, 90), new WanderAroundTask()));
    }

    public static final MemoryModuleType<Boolean> BEGGING =
            new MemoryModuleType<>(Optional.of(Codec.BOOL));


    private static void addIdleTasks(Brain<CaveTroll1Entity> brain) {
        brain.setTaskList(Activity.IDLE, 10,
                ImmutableList.of(
                        //new CaveTroll1BegTask(),

                        // Update attack target task
                        UpdateAttackTargetTask.create(CaveTroll1Entity::getTrollTarget),

                        // Look at nearby mobs occasionally
                        LookAtMobWithIntervalTask.follow(
                                8.0F,
                                UniformIntProvider.create(30, 60)
                        ),

                        // Random movement tasks
                        (Task<? super CaveTroll1Entity>) new RandomTask(
                                ImmutableList.of(
                                        Pair.of(StrollTask.create(0.4F), 2),
                                        Pair.of(GoTowardsLookTargetTask.create(0.4F, 3), 2),
                                        Pair.of(new WaitTask(30, 60), 1)
                                )
                        )
                )
        );
    }

    private static void addFightTasks(Brain<CaveTroll1Entity> brain) {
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


    @Override
    public void setAttacker(@Nullable LivingEntity attacker) {
        super.setAttacker(attacker);

        if (attacker != null) {
            this.getBrain().forget(ModMemoryTypes.BEGGING);
        }
    }

    protected Brain<?> deserializeBrain(Dynamic<?> dynamic) {
        Brain<CaveTroll1Entity> brain = this.createBrainProfile().deserialize(dynamic);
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
        if (!(target instanceof LivingEntity living) || this.isToolUsedByRider()) {
            return false;
        }

        // A troll that was hunting its new owner still has them as its target
        if (!this.canTarget(living)) {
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

    public boolean getIsAttacking()
    {
        return isAttacking;
    }

    @Override
    protected void initGoals() {
        caveTroll1BegGoal = new CaveTroll1BegGoal(this);
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(1, new RevengeGoal(this));
        this.goalSelector.add(2, caveTroll1BegGoal);
        this.goalSelector.add(3, new LookAtEntityGoal(this, PlayerEntity.class, 4f));
    }

    private Optional<? extends LivingEntity> getTrollTarget() {
        return ((LivingTargetCache) this.getBrain().getOptionalRegisteredMemory(MemoryModuleType.VISIBLE_MOBS).orElse(LivingTargetCache.empty())).findFirst(this::shouldAttack);
    }

    private boolean shouldAttack(LivingEntity entity) {
        if (this.isToolUsedByRider()) return false;

        EntityType<?> entityType = entity.getType();
        if (!isTamedCustom())
        {
            return entityType != ModEntities.ORC_SOLDIER_1 && entityType != ModEntities.URUK_ISEN_1
                    && entityType != ModEntities.CAVE_TROLL_1
                    && entityType != EntityType.CREEPER
                    && !this.getBrain().hasMemoryModule(ModMemoryTypes.BEGGING)
                    && Sensor.testAttackableTargetPredicate(this, entity);
        }
        else
        {
            return entityType != EntityType.CREEPER
                    && entityType != EntityType.PLAYER
                    && Sensor.testAttackableTargetPredicate(this, entity);
        }
    }

    public static DefaultAttributeContainer.Builder createCaveTroll1Attributes() {
        return MobEntity.createMobAttributes().add(EntityAttributes.GENERIC_MAX_HEALTH, (double) 70.0F).add(
                EntityAttributes.GENERIC_MOVEMENT_SPEED, (double) DEFAULT_MOVEMENT_SPEED).add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, (double) 0.8F).add(EntityAttributes.GENERIC_ATTACK_KNOCKBACK, (double) 1.05F).add(
                EntityAttributes.GENERIC_ATTACK_DAMAGE, (double) 14.0F).add(EntityAttributes.HORSE_JUMP_STRENGTH, 1.6F).add(
                EntityAttributes.GENERIC_ARMOR, 0.0F
        );
    }

    protected Vector3f getPassengerAttachmentPos(Entity passenger, EntityDimensions dimensions, float scaleFactor) {
        return new Vector3f(0.0F, dimensions.height + 0.09375F * scaleFactor, 0.0F);
    }

    public boolean damage(DamageSource source, float amount) {
        boolean bl = super.damage(source, amount);
        if (this.getWorld().isClient) {
            stopBegging();
        }
        else
        {
            this.setSit(false);
            this.getWorld().sendEntityStatus(this, SIT_STOP_STATUS);
        }
        if (bl && source.getAttacker() instanceof LivingEntity) {
            LivingEntity livingEntity = (LivingEntity) source.getAttacker();
            if (this.canTarget(livingEntity) && !LookTargetUtil.isNewTargetTooFar(this, livingEntity, (double) 4.0F)) {
                this.setAttackTarget(livingEntity);
            }

            return bl;
        } else {
            return bl;
        }
    }

    @Override
    public boolean canTarget(LivingEntity target) {
        if (isTamedCustom() && this.getCustomOwner() != null && target == getCustomOwner())
        {
            return false;
        }
        return super.canTarget(target);
    }

    private void setAttackTarget(LivingEntity entity) {
        this.brain.forget(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE);
        this.brain.forget(ModMemoryTypes.BEGGING);
        this.brain.remember(MemoryModuleType.ATTACK_TARGET, entity, 200L);
    }

    public Brain<CaveTroll1Entity> getBrain() {
        return (Brain<CaveTroll1Entity>) super.getBrain();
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
        this.getWorld().getProfiler().push("cave_troll_1");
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
        }
        else if (status == BEG_STATUS && !begAnimationState.isRunning()) {
            this.begAnimationState.start(this.age);
        } else if (status == BEG_STOP_STATUS) {
            this.begAnimationState.stop();
        } else if (status == SIT_STATUS && !sitAnimationState.isRunning()) {
            this.sitAnimationState.start(this.age);
        } else if (status == SIT_STOP_STATUS) {
            this.sitAnimationState.stop();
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

    public void playAngrySound() {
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
        USED_MEMORY_MODULES = ImmutableList.of(MemoryModuleType.MOBS, MemoryModuleType.VISIBLE_MOBS, MemoryModuleType.NEAREST_VISIBLE_PLAYER, MemoryModuleType.NEAREST_VISIBLE_TARGETABLE_PLAYER, MemoryModuleType.LOOK_TARGET, MemoryModuleType.WALK_TARGET, MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE, MemoryModuleType.PATH, MemoryModuleType.ATTACK_TARGET, MemoryModuleType.ATTACK_COOLING_DOWN,
                ModMemoryTypes.BEGGING);
        SADDLE = DataTracker.registerData(CaveTroll1Entity.class, TrackedDataHandlerRegistry.ITEM_STACK);
        ARMOR = DataTracker.registerData(CaveTroll1Entity.class, TrackedDataHandlerRegistry.ITEM_STACK);
        TOOL = DataTracker.registerData(CaveTroll1Entity.class, TrackedDataHandlerRegistry.ITEM_STACK);
    }

    private void updateAnimations() {
        // Follows the synced state, so players who did not see the troll sit down also see it sitting
        this.sitAnimationState.setRunning(this.isSitting(), this.age);

        // IDLE
        if (!this.isAttacking && !this.isSitting())
        {
            if (this.idleAnimationCooldown <= 0) {
                this.idleAnimationCooldown = this.random.nextInt(40) + 80;
                this.idleAnimationState.start(this.age);
            } else {
                --this.idleAnimationCooldown;
            }
        }
        else if (!this.isSitting())
        {
            attackAnimationState.stop();
        }
    }

    public void startBegging() {
        if (!this.getWorld().isClient && !beggingAnimationPlaying) {
            beggingAnimationPlaying = true;
            this.getWorld().sendEntityStatus(this, BEG_STATUS);
        }
    }

    public void stopBegging() {
        if (!this.getWorld().isClient && beggingAnimationPlaying) {
            beggingAnimationPlaying = false;
            this.getWorld().sendEntityStatus(this, BEG_STOP_STATUS);
        }
    }

    protected float getDifficultyDamageMultiplier() {
        return switch (this.getWorld().getDifficulty()) {
            case EASY -> 0.5F;
            case NORMAL -> 1.0F;
            case HARD -> 1.5F;
            default -> 1.0F;
        };
    }

    @Override
    public void tick() {
        super.tick();

        if (this.getBrain().hasMemoryModule(ModMemoryTypes.BEGGING))
        {
            getLookControl().lookAt(targetPlayer, 30.0F, 30.0F);
            if (!caveTroll1BegGoal.shouldContinue())
                caveTroll1BegGoal.stop();
        }

        // ===== ATTACK STATE MACHINE =====
        if (this.isAttacking) {
            this.attackTicks++;

            // ===== WIND-UP: keep tracking target =====
            if (this.attackTicks < melee1CommitTick) {
                this.getLookControl().lookAt(
                        this.pendingAttackTarget,
                        30.0F,
                        30.0F
                );
            }

            // ===== COMMIT: snap rotation ONCE =====
            if (this.attackTicks == melee1CommitTick) {
                double dx = this.pendingAttackTarget.getX() - this.getX();
                double dz = this.pendingAttackTarget.getZ() - this.getZ();
                float yaw = (float)(MathHelper.atan2(dz, dx) * 57.295776F) - 90.0F;

                this.setYaw(yaw);
                this.bodyYaw = yaw;
                this.headYaw = yaw;
                this.prevBodyYaw = this.bodyYaw;
                this.getNavigation().stop();
            }

            // ===== LOCK: hold rotation =====
            if (this.attackTicks > melee1CommitTick && this.attackTicks < melee1Ticks) {
                this.setYaw(this.bodyYaw);
                this.headYaw = this.bodyYaw;
            }

            // ===== DAMAGE FRAME (tick 9) =====
            if (this.attackTicks == melee1DamageTick) {
                if (this.pendingAttackTarget != null) {
                    Vec3d look = this.getRotationVec(1.0F);
                    Box attackBox = this.getBoundingBox()
                            .expand(1.0D, 0.75D, 1.0)
                            .offset(look.x * 2.5, 0.0, look.z * 2.5);
                    if (this.pendingAttackTarget.isAlive()
                            && attackBox.intersects(this.pendingAttackTarget.getBoundingBox())) {

                        applyAttack(this, pendingAttackTarget);

                        this.playSound(attackSoundEvent, 1.0F, this.getSoundPitch());
                    }
                }
            }

            // ===== END RECOVERY (1 second = 20 ticks) =====
            if (this.attackTicks >= melee1Ticks) {
                this.isAttacking = false;
                this.attackTicks = 0;
                this.pendingAttackTarget = null;
                this.movementCooldownTicks = 0;
            }
        }

        // ===== GLOBAL COOLDOWN (failsafe) =====
        if (this.attackAnimationCooldown > 0) {
            this.attackAnimationCooldown--;
        }

        if (!this.getWorld().isClient && !ItemStack.areEqual(this.dataTracker.get(TOOL), this.getToolStack())) {
            this.dataTracker.set(TOOL, this.getToolStack().copy());
        }
        this.digging.tick();

        // Sync vanilla attacking flag (important!)
        this.setAttacking(this.isAttacking);

        if (this.getWorld().isClient()) {
            updateAnimations();
        }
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

    static boolean applyAttack(CaveTroll1Entity attacker, LivingEntity target) {
        float f =
                (float)attacker.getAttributeValue(EntityAttributes.GENERIC_ATTACK_DAMAGE)
                        * attacker.getDifficultyDamageMultiplier();
        float g;
        if (!attacker.isBaby() && (int)f > 0) {
            g = f / 2.0F + (float)attacker.getWorld().random.nextInt((int)f);
        } else {
            g = f;
        }
        if (attacker.getToolStack().getItem() instanceof TrollhammerItem hammer) {
            g = hammer.getTrollDamage();
        }

        boolean bl = target.damage(attacker.getDamageSources().mobAttack(attacker), g);
        if (bl) {
            attacker.applyDamageEffects(attacker, target);
            if (!attacker.isBaby()) {
                knockback(attacker, target);
            }
            if (attacker.getToolStack().getItem() instanceof TrollhammerItem) {
                attacker.getToolStack().damage(1, attacker, CaveTroll1Entity::playToolBreakSound);
            }
        }

        return bl;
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

    @Override
    protected void fall(double heightDifference, boolean onGround, BlockState state, BlockPos landedPosition) {
        float blocksFallen = this.fallDistance; // landing resets it
        super.fall(heightDifference, onGround, state, landedPosition);

        if (onGround && blocksFallen > 6.0F && !this.isTouchingWater()) {
            // heavy landing feedback
            this.getWorld().playSound(
                    null,
                    this.getBlockPos(),
                    SoundEvents.ENTITY_IRON_GOLEM_STEP,
                    this.getSoundCategory(),
                    2.0F,
                    0.6F
            );
        }
    }

    @Override
    public EntityView method_48926() {
        return null;
    }

    @Override
    public @Nullable PassiveEntity createChild(ServerWorld world, PassiveEntity entity) {
        return null;
    }

    @Override
    public boolean cannotBeSilenced() {
        return super.cannotBeSilenced();
    }

    @Override
    public boolean cannotDespawn() {
        return this.isTamedCustom();
    }

    /** Lets wild trolls despawn like other monsters. AnimalEntity forbids it. */
    @Override
    public boolean canImmediatelyDespawn(double distanceSquared) {
        return !this.isTamedCustom();
    }

    @Override
    protected boolean isDisallowedInPeaceful() {
        return !this.isTamedCustom();
    }

    /** Same as HostileEntity: trolls spawn in the dark. AnimalEntity wants bright light or grass. */
    @Override
    public float getPathfindingFavor(BlockPos pos, WorldView world) {
        return -world.getPhototaxisFavor(pos);
    }

    /** Vanilla horses can be mounted before they are tamed. Wild trolls cannot. */
    @Override
    protected void putPlayerOnBack(PlayerEntity player) {
        if (this.isTamedCustom()) {
            super.putPlayerOnBack(player);
        }
    }

    @Override
    public int getXpToDrop() {
        return this.experiencePoints; // AnimalEntity always gives 1 to 3
    }

    /** No rearing. Horses do it when hurt or jumping, and it stops all AI for a second. */
    @Override
    protected boolean shouldAmbientStand() {
        return false;
    }

    @Override
    public boolean eatsGrass() {
        return false;
    }

    @Override
    public boolean isImmobile() {
        return super.isImmobile() || this.getBrain().hasMemoryModule(ModMemoryTypes.BEGGING) || isSitting();
    }

    public void setTargetPlayer(PlayerEntity targetPlayer) {
        this.targetPlayer = targetPlayer;
    }

    /* TAMEABLE ENTITY */
    private static final TrackedData<Boolean> SITTING =
            DataTracker.registerData(CaveTroll1Entity.class, TrackedDataHandlerRegistry.BOOLEAN);

    @Override
    public ActionResult interactMob(PlayerEntity player, Hand hand) {
        ItemStack stack = player.getStackInHand(hand);

        boolean isFood = stack.isOf(Items.COOKED_MUTTON) || stack.isOf(Items.COOKED_PORKCHOP);
        if (isFood && this.getWorld().isClient()) {
            return ActionResult.CONSUME; // only the server knows what it does. This keeps the player from eating it too.
        }

        boolean feeds = isFood && this.canBeFed(stack);
        if (isFood && !feeds && !(isTamedCustom() && player.isSneaking())) {
            return ActionResult.PASS;
        }

        if (feeds) {
            if (!player.getAbilities().creativeMode) {
                stack.decrement(1);
            }

            if (!isTamedCustom())
            {
                setCustomOwner(player);
                setTamedCustom(true);
                var attr = this.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED);
                if (attr != null) {
                    attr.setBaseValue(isTamedCustom ? 0.5F : DEFAULT_MOVEMENT_SPEED);
                }
                this.navigation.recalculatePath();
                this.setTarget(null);
                this.getWorld().sendEntityStatus(this, BEG_STOP_STATUS);
                this.getWorld().sendEntityStatus(this, SIT_STATUS);
                setSit(true);

                // Optional: clear begging memory
                this.getBrain().forget(ModMemoryTypes.BEGGING);

                // Optional: tame particles
                this.getWorld().sendEntityStatus(this, EntityStatuses.ADD_POSITIVE_PLAYER_REACTION_PARTICLES);
            }
            else
            {
                this.heal(20.0F);

                this.playSound(SoundEvents.ENTITY_HORSE_EAT, 1.0F, 1.0F);
            }
            return ActionResult.SUCCESS;
        }
        else if (isTamedCustom && !this.isSaddled() && stack.getItem() == Items.SADDLE) {
            if (!player.getAbilities().creativeMode) {
                stack.decrement(1);
            }
            this.setSaddleStack(new ItemStack(Items.SADDLE));
            this.playSound(SoundEvents.ENTITY_HORSE_SADDLE, 1.0F, 1.0F);
            return ActionResult.SUCCESS;
        }
        // As on a vanilla horse, armour it already wears stays on, and the player mounts instead
        else if (isTamedCustom && isHorseArmor(stack) && !this.hasArmorInSlot()) {
            this.equipHorseArmor(player, stack);

            return ActionResult.SUCCESS;
        }
        else if (isTamedCustom() && !this.getWorld().isClient() && hand == Hand.MAIN_HAND) {
            if (player.isSneaking())
            {
                setSit(!isSitting());
                if (isSitting()) {
                    this.getWorld().sendEntityStatus(this, SIT_STATUS);
                }
                else {
                    this.getWorld().sendEntityStatus(this, SIT_STOP_STATUS);
                }
                return ActionResult.SUCCESS;
            }
            else{
                // The server may still remember input from an earlier ride, which would make a sitting troll stand up
                player.forwardSpeed = 0.0F;
                player.sidewaysSpeed = 0.0F;
                player.startRiding(this); // or use custom ride logic
                return ActionResult.SUCCESS;
            }
        }

        if (isFood) {
            return ActionResult.PASS;
        }

        // Vanilla would put it on. Like a wild horse, a wild troll refuses. Clients get here for tamed trolls too.
        if (!isTamedCustom() && isHorseArmor(stack)) {
            if (!this.getWorld().isClient()) {
                this.playAngrySound();
            }
            return ActionResult.success(this.getWorld().isClient());
        }

        return super.interactMob(player, hand);
    }

    /** Food tames a begging wild troll and heals a hurt tamed one. Otherwise it must not be used up. */
    private boolean canBeFed(ItemStack food) {
        boolean begging = this.getBrain().hasMemoryModule(ModMemoryTypes.BEGGING);
        if (!isTamedCustom()) {
            return begging;
        }
        return this.getHealth() < this.getMaxHealth() && (begging || food.isOf(Items.COOKED_MUTTON));
    }

    /** A sitting troll stands up as soon as its rider steers it. */
    @Override
    protected void tickControlled(PlayerEntity controllingPlayer, Vec3d movementInput) {
        if (movementInput.horizontalLengthSquared() > 0.0) {
            this.standUp();
        }
        super.tickControlled(controllingPlayer, movementInput);
    }

    @Override
    public void startJumping(int height) {
        this.standUp();
        super.startJumping(height);
    }

    private void standUp() {
        if (!this.getWorld().isClient && this.isSitting()) {
            this.setSit(false);
            this.getWorld().sendEntityStatus(this, SIT_STOP_STATUS);
        }
    }

    public void setSit(boolean sitting) {
        this.dataTracker.set(SITTING, sitting);
    }

    public boolean isSitting() {
        return this.dataTracker.get(SITTING);
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putBoolean("isSitting", this.dataTracker.get(SITTING));
        if (!inventory.getStack(2).isEmpty()) {
            nbt.put("ToolItem", inventory.getStack(2).writeNbt(new NbtCompound()));
        }
        if (!this.items.getStack(1).isEmpty()) {
            nbt.put("ArmorItem", this.items.getStack(1).writeNbt(new NbtCompound()));
        }
        nbt.putBoolean("IsTamedCustom", this.isTamedCustom);

        if (this.customOwnerUuid != null) {
            nbt.putUuid("CustomOwner", this.customOwnerUuid);
        }
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        this.setEatingGrass(false); // a troll saved by an older version while eating would never stop
        this.dataTracker.set(SITTING, nbt.getBoolean("isSitting"));
        setToolStack(ItemStack.fromNbt(nbt.getCompound("ToolItem")));
        if (nbt.contains("ArmorItem", 10)) {
            ItemStack itemStack = ItemStack.fromNbt(nbt.getCompound("ArmorItem"));
            if (!itemStack.isEmpty() && this.isHorseArmor(itemStack)) {
                this.items.setStack(1, itemStack);
            }
        }
        this.updateSaddle();

        this.isTamedCustom = nbt.getBoolean("IsTamedCustom");

        if (nbt.containsUuid("CustomOwner")) {
            this.customOwnerUuid = nbt.getUuid("CustomOwner");
        } else {
            this.customOwnerUuid = null;
        }

        this.onInventoryChanged(this.items);
    }

    public boolean canBeLeashedBy(PlayerEntity player) {
        return isTamedCustom();
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(SITTING, false);
        this.dataTracker.startTracking(SADDLE, ItemStack.EMPTY);
        this.dataTracker.startTracking(ARMOR, ItemStack.EMPTY);
        this.dataTracker.startTracking(TOOL, ItemStack.EMPTY);
        this.dataTracker.startTracking(DIGGING, false);
    }

    public boolean isTamedCustom()
    {
        return isTamedCustom;
    }

    @Nullable
    public PlayerEntity getCustomOwner() {
        if (this.customOwnerUuid == null) return null;
        return this.getWorld().getPlayerByUuid(this.customOwnerUuid);
    }

    public void setTamedCustom(boolean isTamedCustom)
    {
        this.isTamedCustom = isTamedCustom;
    }

    public void setCustomOwner(PlayerEntity customOwner) {
        this.customOwnerUuid = customOwner.getUuid();
    }

    public ItemStack getSaddleStack() {
        return this.items.getStack(0);
    }

    public void setSaddleStack(ItemStack stack) {
        if (!canEquipSaddle(stack)) return;

        this.items.setStack(0, stack);
        this.updateSaddle(); // IMPORTANT
    }

    protected void updateSaddle() {
        if (!this.getWorld().isClient) {
            super.updateSaddle();
            this.setArmorTypeFromStack(this.items.getStack(1));
            this.setEquipmentDropChance(EquipmentSlot.CHEST, 0.0F);
            // apply tool effects
        }
    }

    private void setArmorTypeFromStack(ItemStack stack) {
        this.equipArmor(stack);
        if (!this.getWorld().isClient) {
            this.getAttributeInstance(EntityAttributes.GENERIC_ARMOR).removeModifier(HORSE_ARMOR_BONUS_ID);
            if (this.isHorseArmor(stack)) {
                int i = ((HorseArmorItem)stack.getItem()).getBonus();
                if (i != 0) {
                    this.getAttributeInstance(EntityAttributes.GENERIC_ARMOR).addTemporaryModifier(new EntityAttributeModifier(HORSE_ARMOR_BONUS_ID, "Horse armor bonus", (double)i, EntityAttributeModifier.Operation.ADDITION));
                    System.out.println("Horse armor bonus = " + i);
                }
            }
        }

    }

    private void equipArmor(ItemStack stack) {
        this.equipStack(EquipmentSlot.CHEST, stack);
        this.setEquipmentDropChance(EquipmentSlot.CHEST, 0.0F);
    }

    public ItemStack getArmorType() {
        return this.getEquippedStack(EquipmentSlot.CHEST);
    }

    public ItemStack getArmorStack() {
        return this.items.getStack(1);
    }

    public void setArmorStack(ItemStack stack) {
        if (!canEquipArmor(stack)) return;

        this.items.setStack(1, stack);
        this.equipStack(EquipmentSlot.CHEST, stack);
        this.onInventoryChanged(this.items); // IMPORTANT
    }

    private void updateArmorAttributes(ItemStack stack) {
        if (!this.getWorld().isClient) {
            var armorAttr = this.getAttributeInstance(EntityAttributes.GENERIC_ARMOR);
            if (armorAttr != null)
                armorAttr.removeModifier(HORSE_ARMOR_BONUS_ID);

            if (isHorseArmor(stack)) {
                int bonus = ((HorseArmorItem) stack.getItem()).getBonus();
                System.out.println("horse armor bonus = " + bonus);
                if (bonus != 0) {
                    armorAttr.addTemporaryModifier(new EntityAttributeModifier(
                            HORSE_ARMOR_BONUS_ID,
                            "Troll armor bonus",
                            bonus,
                            EntityAttributeModifier.Operation.ADDITION
                    ));
                }
            }
        }
    }

    public boolean isHorseArmor(ItemStack stack) {
        return stack.getItem() instanceof HorseArmorItem;
    }

    // Tool slot
    public ItemStack getToolStack() {
        return inventory.getStack(CaveTroll1Inventory.SLOT_TOOL);
    }

    public void setToolStack(ItemStack stack) {
        inventory.setStack(CaveTroll1Inventory.SLOT_TOOL, stack);

        // Older versions also held it in the main hand and saved that copy, so a dying troll dropped it twice
        this.equipStack(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
    }

    /** The tool as clients know it. Their own inventory is only filled while the troll's screen is open. */
    public ItemStack getSyncedTool() {
        return this.dataTracker.get(TOOL);
    }

    public boolean canEquipTool(ItemStack stack) {
        return stack.isEmpty() || stack.getItem() instanceof TrollhammerItem;
    }

    /** A rider decides what the trollhammer does, so the troll does not attack on its own. */
    private boolean isToolUsedByRider() {
        return this.getToolStack().getItem() instanceof TrollhammerItem && this.getFirstPassenger() instanceof PlayerEntity;
    }

    public void playToolBreakSound() {
        this.playSound(SoundEvents.ENTITY_ITEM_BREAK, 1.0F, 0.8F);
    }

    public TrollDigging getDigging() {
        return this.digging;
    }

    public boolean isDigging() {
        return this.dataTracker.get(DIGGING);
    }

    public void setDigging(boolean digging) {
        this.dataTracker.set(DIGGING, digging);
    }

    // Access to full inventory if needed
    public CaveTroll1Inventory getInventory() {
        return inventory;
    }

    @Override
    public void openInventory(PlayerEntity player) {
        if (!this.getWorld().isClient && this.isTamedCustom() && this.hasPassenger(player)) {
            player.openHandledScreen(this);
        }
    }

    @Override
    public void onInventoryChanged(Inventory sender) {
        ItemStack itemStack = this.getArmorType();
        super.onInventoryChanged(sender);
        ItemStack itemStack2 = this.getArmorType();
        if (this.age > 20 && this.isHorseArmor(itemStack2) && itemStack != itemStack2) {
            this.playSound(SoundEvents.ENTITY_HORSE_ARMOR, 0.5F, 1.0F);
        }
    }

    @Override
    protected void updatePassengerPosition(Entity passenger, Entity.PositionUpdater positionUpdater) {
        if (!this.hasPassenger(passenger)) return;

        // Base X/Z positioning (keep vanilla behavior)
        float yawRad = this.bodyYaw * ((float) Math.PI / 180F);
        float xOffset = MathHelper.sin(yawRad) * 0.0F;
        float zOffset = -MathHelper.cos(yawRad) * 0.0F;

        // THIS IS THE IMPORTANT PART
        double yOffset =
                this.getY()
                        + this.getHeight() * 0.9
                        + (passenger.getBoundingBox().maxY - passenger.getBoundingBox().minY) * 0.1;

        positionUpdater.accept(
                passenger,
                this.getX() + xOffset,
                yOffset,
                this.getZ() + zOffset
        );

        if (passenger instanceof LivingEntity living) {
            living.bodyYaw = this.bodyYaw;
        }
    }

    @Override
    public void writeScreenOpeningData(ServerPlayerEntity player, PacketByteBuf buf) {
        buf.writeInt(this.getId());
    }

    public boolean hasArmorSlot() {
        return true;
    }

    @Override
    public ScreenHandler createMenu(int syncId, PlayerInventory playerInventory, PlayerEntity player) {
        // Directly pass the troll's inventory
        return new CaveTroll1ScreenHandler(syncId, playerInventory, this.inventory);
    }


    public boolean canEquipSaddle(ItemStack stack) {
        return stack.isEmpty() || stack.isOf(Items.SADDLE);
    }

    public boolean canEquipArmor(ItemStack stack) {
        return stack.isEmpty() || isHorseArmor(stack);
    }

    public void copyDataFrom(CaveTroll1Entity troll) {
        // Health and other data
        this.setTamedCustom(troll.isTamedCustom()); // your custom flag
    }

    @Override
    public StackReference getStackReference(int mappedIndex) {
        int slot = mappedIndex - 400;

        if (slot == 0) {
            return StackReference.of(
                    this.items, 0,
                    stack -> stack.isEmpty() || stack.isOf(Items.SADDLE)
            );
        }

        if (slot == 1) {
            return StackReference.of(
                    this.items, 1,
                    stack -> stack.isEmpty() || this.isHorseArmor(stack)
            );
        }

        return super.getStackReference(mappedIndex);
    }

    @Override
    public void travel(Vec3d movementInput) {
        if (this.isAlive() && this.hasPassengers() && this.isTouchingWater()) {

            super.travel(movementInput);

            boolean hasInput = movementInput.lengthSquared() > 1.0E-6;
            if (hasInput) {
                Vec3d v = this.getVelocity();

                float yawRad = this.getYaw() * ((float) Math.PI / 180F);
                double sin = MathHelper.sin(yawRad);
                double cos = MathHelper.cos(yawRad);

                // Rotate local input → world space
                double worldX = movementInput.x * cos - movementInput.z * sin;
                double worldZ = movementInput.z * cos + movementInput.x * sin;

                // Compensate water drag (≈15% slowdown)
                double accel = 0.02D * 6.5D;

                this.setVelocity(
                        v.x + worldX * accel,
                        v.y < 0 ? 0.0D : v.y,
                        v.z + worldZ * accel
                );
            }

            // buoyancy
            this.setVelocity(this.getVelocity().add(0.0D, 0.04D, 0.0D));
            return;
        }

        super.travel(movementInput);
    }

    @Override
    protected void dropInventory() {
        super.dropInventory(); // saddle and armour

        ItemStack tool = inventory.getStack(CaveTroll1Inventory.SLOT_TOOL);
        if (!tool.isEmpty() && !EnchantmentHelper.hasVanishingCurse(tool)) {
            this.dropStack(tool);
        }
        inventory.setStack(CaveTroll1Inventory.SLOT_TOOL, ItemStack.EMPTY); // or an open screen could still take it
    }

    public class CaveTroll1Inventory implements Inventory {
        public static final int SLOT_SADDLE = 0;
        public static final int SLOT_ARMOR = 1;
        public static final int SLOT_TOOL = 2;
        private CaveTroll1Entity myTroll;

        private ItemStack toolStack;

        public CaveTroll1Inventory(CaveTroll1Entity troll) {
            this.toolStack = ItemStack.EMPTY; // 3 slots
            this.myTroll = troll;
        }

        @Override
        public int size() {
            if (this.toolStack != null)
                return 3;
            return 0;
        }

        @Override
        public boolean isEmpty() {
            return toolStack.isEmpty() || myTroll.items.isEmpty();
        }

        @Override
        public ItemStack getStack(int slot) {
            if (slot >= 2) {
                return toolStack;
            }
            return myTroll.items.getStack(slot);
        }

        @Override
        public ItemStack removeStack(int slot, int amount) {
            if (slot < 2)
                return myTroll.items.removeStack(slot, amount);
            return slot == 2 && !(toolStack).isEmpty() && amount > 0 ? (toolStack).split(amount) : ItemStack.EMPTY;
        }

        @Override
        public ItemStack removeStack(int slot) {
            if (slot < 2)
                return myTroll.items.removeStack(slot);
            if (toolStack.isEmpty()) {
                return ItemStack.EMPTY;
            } else {
                ItemStack removed = this.toolStack;
                this.toolStack = ItemStack.EMPTY;
                return removed;
            }
        }

        @Override
        public void setStack(int slot, ItemStack stack) {
            if (!isValid(slot, stack)) {
                return; // reject silently
            }

            if (slot < 2)
                myTroll.items.setStack(slot, stack);
            else if (slot == 2)
            toolStack = stack;

            markDirty();
            if (slot == SLOT_SADDLE || slot == SLOT_ARMOR) CaveTroll1Entity.this.updateSaddle();
        }

        @Override
        public boolean canPlayerUse(PlayerEntity player) {
            return true; // Optionally add distance check
        }

        @Override
        public void clear() {
            myTroll.items.clear();
            toolStack = ItemStack.EMPTY;
        }
        public CaveTroll1Entity getMyTroll()
        {
            return myTroll;
        }

        public boolean isValid(int slot, ItemStack stack) {
            if (stack.isEmpty()) return true;

            return switch (slot) {
                case SLOT_SADDLE -> stack.isOf(Items.SADDLE);
                case SLOT_ARMOR -> myTroll.isHorseArmor(stack);
                case SLOT_TOOL  -> true; // allow anything or restrict
                default -> false;
            };
        }

        @Override
        public void markDirty() {
            if (myTroll == null || myTroll.getWorld().isClient) return;
        }
    }
}
