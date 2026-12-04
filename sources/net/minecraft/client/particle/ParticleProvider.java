package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.util.RandomSource;

/* loaded from: client (1).jar:net/minecraft/client/particle/ParticleProvider.class */
public interface ParticleProvider<T extends ParticleOptions> {

    /* loaded from: client (1).jar:net/minecraft/client/particle/ParticleProvider$Sprite.class */
    public interface Sprite<T extends ParticleOptions> {
        SingleQuadParticle createParticle(T options, ClientLevel level, double x, double y, double z, double xAux, double yAux, double zAux, RandomSource random);
    }

    Particle createParticle(T options, ClientLevel level, double x, double y, double z, double xAux, double yAux, double zAux, RandomSource random);
}
