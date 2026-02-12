package net.elektrosonikai.orcsntrolls.entity.custom;

import net.elektrosonikai.orcsntrolls.entity.ModEntities;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.brain.sensor.Sensor;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.world.World;

public class UrukIsen1Entity extends OrcSoldier1Entity {
    public UrukIsen1Entity(EntityType<? extends HostileEntity> entityType, World world) {
        super(entityType, world);

        this.experiencePoints = 10;

        super.melee1DamageTick = 17;
        super.melee1Ticks = 28;

        hurtSoundEvent = SoundEvents.ENTITY_ZOGLIN_HURT;
        stepSoundEvent = SoundEvents.ENTITY_ZOGLIN_STEP;
        attackSoundEvent = SoundEvents.ENTITY_ZOGLIN_ATTACK;
        deathSoundEvent = SoundEvents.ENTITY_ZOGLIN_DEATH;
        angrySoundEvent = SoundEvents.ENTITY_ZOGLIN_ANGRY;
        ambientSoundEvent = SoundEvents.ENTITY_ZOGLIN_AMBIENT;
    }

    protected boolean burnsInDaylight() {
        return false;
    }

    public static DefaultAttributeContainer.Builder createOrcSoldier1Attributes() {
        return HostileEntity.createHostileAttributes().add(EntityAttributes.GENERIC_MAX_HEALTH, (double) 22.0F).add(EntityAttributes.GENERIC_MOVEMENT_SPEED, (double) 0.2F).add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, (double) 0.3F).add(EntityAttributes.GENERIC_ATTACK_KNOCKBACK, (double) 0.4F).add(EntityAttributes.GENERIC_ATTACK_DAMAGE, (double) 6.0F);
    }
}
