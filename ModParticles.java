package com.elementaltomes;

import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;

public final class ModParticles {
    public static SimpleParticleType FIRE;
    public static SimpleParticleType BLUE_FLAME;
    public static SimpleParticleType WATER;
    public static SimpleParticleType WIND;
    public static SimpleParticleType LIGHTNING;
    public static SimpleParticleType VOID;
    public static SimpleParticleType EARTH;
    public static SimpleParticleType ICE;

    private ModParticles() {}

    public static void register() {
        FIRE = reg("fire");
        BLUE_FLAME = reg("blue_flame");
        WATER = reg("water");
        WIND = reg("wind");
        LIGHTNING = reg("lightning");
        VOID = reg("void");
        EARTH = reg("earth");
        ICE = reg("ice");
    }

    private static SimpleParticleType reg(String name) {
        return Registry.register(BuiltInRegistries.PARTICLE_TYPE, ElementalTomes.id(name),
                FabricParticleTypes.simple());
    }
}
