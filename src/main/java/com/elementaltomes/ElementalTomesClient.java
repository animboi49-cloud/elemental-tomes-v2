package com.elementaltomes;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.minecraft.client.particle.EndRodParticle;
import net.minecraft.client.particle.FlameParticle;
import net.minecraft.client.particle.WaterDropParticle;

/**
 * Hooks our particle types up to the sprites in assets/elemental_tomes/particles/*.json.
 * We borrow vanilla particle behaviour (flame, water drop, end-rod drift) and just swap the art.
 */
public class ElementalTomesClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ParticleProviderRegistry r = ParticleProviderRegistry.getInstance();
        r.register(ModParticles.FIRE, FlameParticle.Provider::new);
        r.register(ModParticles.BLUE_FLAME, FlameParticle.Provider::new);
        r.register(ModParticles.WATER, WaterDropParticle.Provider::new);
        r.register(ModParticles.WIND, EndRodParticle.Provider::new);
        r.register(ModParticles.LIGHTNING, EndRodParticle.Provider::new);
        r.register(ModParticles.VOID, EndRodParticle.Provider::new);
        r.register(ModParticles.EARTH, EndRodParticle.Provider::new);
        r.register(ModParticles.ICE, EndRodParticle.Provider::new);
    }
}
