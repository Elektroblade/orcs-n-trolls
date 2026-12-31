package net.elektrosonikai.orcsntrolls.particle;

import net.elektrosonikai.orcsntrolls.OrcsNTrolls;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.particle.DefaultParticleType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class ModParticles {
    /** Flies out of Gorthir's hand when his laser appears. Drawn by GorthirSparkParticle. */
    public static final DefaultParticleType GORTHIR_SPARK = Registry.register(
            Registries.PARTICLE_TYPE,
            new Identifier(OrcsNTrolls.MOD_ID, "gorthir_spark"),
            FabricParticleTypes.simple(true) // shown whatever the player's particle setting is
    );

    public static void registerParticles() {
        OrcsNTrolls.LOGGER.info("Registering Particles for " + OrcsNTrolls.MOD_ID);
    }
}
