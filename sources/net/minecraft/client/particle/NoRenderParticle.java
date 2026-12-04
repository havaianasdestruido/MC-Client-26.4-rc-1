package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;

/* loaded from: client (1).jar:net/minecraft/client/particle/NoRenderParticle.class */
public class NoRenderParticle extends Particle {
    /* JADX INFO: Access modifiers changed from: protected */
    public NoRenderParticle(final ClientLevel level, final double x, final double y, final double z) {
        super(level, x, y, z);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public NoRenderParticle(final ClientLevel level, final double x, final double y, final double z, final double xa, final double ya, final double za) {
        super(level, x, y, z, xa, ya, za);
    }

    @Override // net.minecraft.client.particle.Particle
    public ParticleRenderType getGroup() {
        return ParticleRenderType.NO_RENDER;
    }
}
