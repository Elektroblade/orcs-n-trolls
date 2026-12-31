package net.elektrosonikai.orcsntrolls.entity;

import net.elektrosonikai.orcsntrolls.OrcsNTrolls;
import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageType;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;

/** Damage types are defined in data/orcsntrolls/damage_type. These are the keys used to look them up. */
public class ModDamageTypes {
    // Both are in minecraft:bypasses_cooldown, so neither hit protects the target from the other
    public static final RegistryKey<DamageType> GORTHIR_LASER = key("gorthir_laser");
    public static final RegistryKey<DamageType> GORTHIR_LASER_EXPLOSION = key("gorthir_laser_explosion");

    private static RegistryKey<DamageType> key(String name) {
        return RegistryKey.of(RegistryKeys.DAMAGE_TYPE, new Identifier(OrcsNTrolls.MOD_ID, name));
    }

    public static DamageSource create(RegistryKey<DamageType> type, Entity source, @Nullable Entity attacker) {
        return new DamageSource(
                source.getWorld().getRegistryManager().get(RegistryKeys.DAMAGE_TYPE).entryOf(type),
                source,
                attacker
        );
    }
}
