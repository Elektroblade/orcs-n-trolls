package net.elektrosonikai.orcsntrolls.entity;

import net.minecraft.entity.ai.brain.MemoryModuleType;
import net.minecraft.util.Identifier;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

import java.util.Optional;

public class ModMemoryTypes {
    // Your custom "begging" memory
    public static final MemoryModuleType<Boolean> BEGGING = register("begging");

    private static <T> MemoryModuleType<T> register(String name) {
        return Registry.register(Registries.MEMORY_MODULE_TYPE, new Identifier("orcsntrolls", name), new MemoryModuleType<T>(Optional.empty()));
    }
}