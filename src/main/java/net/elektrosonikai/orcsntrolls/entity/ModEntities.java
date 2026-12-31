package net.elektrosonikai.orcsntrolls.entity;

import net.elektrosonikai.orcsntrolls.entity.custom.*;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.elektrosonikai.orcsntrolls.OrcsNTrolls;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class ModEntities {
    public static final EntityType<PorcupineEntity> PORCUPINE = Registry.register(Registries.ENTITY_TYPE,
            new Identifier(OrcsNTrolls.MOD_ID, "porcupine"),
            FabricEntityTypeBuilder.create(SpawnGroup.CREATURE, PorcupineEntity::new)
                    .dimensions(EntityDimensions.fixed(1f, 1f)).build());

    public static final EntityType<OrcSoldier1Entity> ORC_SOLDIER_1 = Registry.register(
            Registries.ENTITY_TYPE,
            new Identifier(OrcsNTrolls.MOD_ID, "orc_soldier_1"),
            FabricEntityTypeBuilder.create(SpawnGroup.MONSTER, OrcSoldier1Entity::new)
                    .dimensions(EntityDimensions.fixed(0.9f, 1.7f)).build()
    );

    public static final EntityType<UrukIsen1Entity> URUK_ISEN_1 = Registry.register(
            Registries.ENTITY_TYPE,
            new Identifier(OrcsNTrolls.MOD_ID, "uruk_isen_1"),
            FabricEntityTypeBuilder.create(SpawnGroup.MONSTER, UrukIsen1Entity::new)
                    .dimensions(EntityDimensions.fixed(0.9f, 1.9f)).build()
    );

    public static final EntityType<CaveTroll1Entity> CAVE_TROLL_1 = Registry.register(
            Registries.ENTITY_TYPE,
            new Identifier(OrcsNTrolls.MOD_ID, "cave_troll_1"),
            FabricEntityTypeBuilder.create(SpawnGroup.MONSTER, CaveTroll1Entity::new)
                    .dimensions(EntityDimensions.fixed(2.4f, 5.5f)).build()
    );

    public static final EntityType<GorthirEntity> GORTHIR = Registry.register(
            Registries.ENTITY_TYPE,
            new Identifier(OrcsNTrolls.MOD_ID, "gorthir"),
            FabricEntityTypeBuilder.create(SpawnGroup.MONSTER, GorthirEntity::new)
                    .dimensions(EntityDimensions.fixed(1.2f, 4.0f))
                    .trackRangeBlocks(96)
                    .trackedUpdateRate(1)
                    .fireImmune()
                    .build()
    );


    public static final EntityType<DiceProjectileEntity> DICE_PROJECTILE = Registry.register(Registries.ENTITY_TYPE,
            new Identifier(OrcsNTrolls.MOD_ID, "dice_projectile"),
            FabricEntityTypeBuilder.<DiceProjectileEntity>create(SpawnGroup.MISC, DiceProjectileEntity::new)
                    .dimensions(EntityDimensions.fixed(0.25f, 0.25f)).build());

    public static final EntityType<FlameWheelEntity> FLAME_WHEEL = Registry.register(
            Registries.ENTITY_TYPE,
            new Identifier(OrcsNTrolls.MOD_ID, "flame_wheel"),
            FabricEntityTypeBuilder.create(SpawnGroup.MISC, FlameWheelEntity::new)
                    .dimensions(EntityDimensions.fixed(4.0f, 4.0f))
                    .trackRangeBlocks(64)
                    .trackedUpdateRate(1)
                    .build()
    );

    public static final EntityType<GorthirLaserEntity> GORTHIR_LASER = Registry.register(
            Registries.ENTITY_TYPE,
            new Identifier(OrcsNTrolls.MOD_ID, "gorthir_laser"),
            FabricEntityTypeBuilder.<GorthirLaserEntity>create(SpawnGroup.MISC, GorthirLaserEntity::new)
                    .dimensions(EntityDimensions.fixed(0.25f, 0.25f))
                    .trackRangeBlocks(160) // it flies 128 blocks, away from a player who may be behind Gorthir
                    .trackedUpdateRate(20)
                    .fireImmune()
                    .disableSaving()
                    .disableSummon()
                    .build()
    );

    public static void registerModEntities() {
        OrcsNTrolls.LOGGER.info("Registering Entities for " + OrcsNTrolls.MOD_ID);
    }
}
