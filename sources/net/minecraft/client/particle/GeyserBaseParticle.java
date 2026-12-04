package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.GeyserBaseParticleOptions;
import net.minecraft.util.RandomSource;

/* loaded from: client (1).jar:net/minecraft/client/particle/GeyserBaseParticle.class */
public class GeyserBaseParticle extends BaseAshSmokeParticle {
    private static final float BURST_IMPULSE_FACTOR = 0.25f;
    private static final float PARTICLE_SIZE_BASE = 3.0f;
    private static final float PARTICLE_SIZE_FACTOR = 0.125f;
    private static final float SPAWN_OFFSET_Y = 0.2f;
    private static final float RANDOM_SPAWN_SPREAD = 0.5f;
    private static final int MAX_LIFETIME = 25;
    private static final float FRICTION = 0.725f;

    /* JADX WARN: Illegal instructions before constructor call */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    private GeyserBaseParticle(final net.minecraft.client.multiplayer.ClientLevel r25, final double r26, final double r28, final double r30, final double r32, final double r34, final double r36, final int r38, final float r39, final net.minecraft.client.particle.SpriteSet r40) {
        /*
            r24 = this;
            r0 = r39
            r1 = 1048576000(0x3e800000, float:0.25)
            r2 = r38
            float r2 = (float) r2
            float r1 = r1 * r2
            float r0 = r0 + r1
            r41 = r0
            r0 = 1077936128(0x40400000, float:3.0)
            r1 = 1040187392(0x3e000000, float:0.125)
            r2 = r38
            float r2 = (float) r2
            float r1 = r1 * r2
            float r0 = r0 + r1
            r42 = r0
            r0 = r24
            r1 = r25
            r2 = r26
            r3 = r28
            r4 = r30
            r5 = r41
            r6 = r41
            r7 = r41
            r8 = r32
            r9 = r34
            r10 = r36
            r11 = r42
            r12 = r40
            r13 = 0
            r14 = 0
            r15 = 0
            r16 = 1
            r0.<init>(r1, r2, r3, r4, r5, r6, r7, r8, r9, r10, r11, r12, r13, r14, r15, r16)
            r0 = r24
            r1 = 1060739482(0x3f39999a, float:0.725)
            r0.friction = r1
            r0 = r24
            r1 = 1065353216(0x3f800000, float:1.0)
            r0.rCol = r1
            r0 = r24
            r1 = 1065353216(0x3f800000, float:1.0)
            r0.gCol = r1
            r0 = r24
            r1 = 1065353216(0x3f800000, float:1.0)
            r0.bCol = r1
            r0 = r24
            r1 = r24
            double r1 = r1.yd
            double r1 = java.lang.Math.abs(r1)
            r0.yd = r1
            r0 = 1061997773(0x3f4ccccd, float:0.8)
            r1 = 1045220557(0x3e4ccccd, float:0.2)
            r2 = r25
            net.minecraft.util.RandomSource r2 = r2.getRandom()
            float r2 = r2.nextFloat()
            float r1 = r1 * r2
            float r0 = r0 + r1
            r43 = r0
            r0 = r24
            r1 = 1103626240(0x41c80000, float:25.0)
            r2 = r43
            float r1 = r1 * r2
            int r1 = (int) r1
            r0.lifetime = r1
            return
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.particle.GeyserBaseParticle.<init>(net.minecraft.client.multiplayer.ClientLevel, double, double, double, double, double, double, int, float, net.minecraft.client.particle.SpriteSet):void");
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/GeyserBaseParticle$Provider.class */
    public static class Provider implements ParticleProvider<GeyserBaseParticleOptions> {
        private final SpriteSet sprites;

        public Provider(final SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override // net.minecraft.client.particle.ParticleProvider
        public Particle createParticle(final GeyserBaseParticleOptions options, final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final RandomSource random) {
            double randomX = x + ((random.nextFloat() - 0.5f) * 0.5f);
            double randomY = y + ((random.nextFloat() - 0.5f) * 0.5f) + 0.20000000298023224d;
            double randomZ = z + ((random.nextFloat() - 0.5f) * 0.5f);
            return new GeyserBaseParticle(level, randomX, randomY, randomZ, xAux, yAux, zAux, options.waterBlocks(), options.burstImpulseBase(), this.sprites);
        }
    }
}
