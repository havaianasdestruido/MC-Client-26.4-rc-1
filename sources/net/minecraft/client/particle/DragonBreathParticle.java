package net.minecraft.client.particle;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.core.particles.PowerParticleOption;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

/* loaded from: client (1).jar:net/minecraft/client/particle/DragonBreathParticle.class */
public class DragonBreathParticle extends SingleQuadParticle {
    private static final int COLOR_MIN = 11993298;
    private static final int COLOR_MAX = 14614777;
    private static final float COLOR_MIN_RED = 0.7176471f;
    private static final float COLOR_MIN_GREEN = 0.0f;
    private static final float COLOR_MIN_BLUE = 0.8235294f;
    private static final float COLOR_MAX_RED = 0.8745098f;
    private static final float COLOR_MAX_GREEN = 0.0f;
    private static final float COLOR_MAX_BLUE = 0.9764706f;
    private boolean hasHitGround;
    private final SpriteSet sprites;

    private DragonBreathParticle(final ClientLevel level, final double x, final double y, final double z, final double xa, final double ya, final double za, final SpriteSet sprites) {
        super(level, x, y, z, sprites.first());
        this.friction = 0.96f;
        this.xd = xa;
        this.yd = ya;
        this.zd = za;
        this.rCol = Mth.nextFloat(this.random, COLOR_MIN_RED, COLOR_MAX_RED);
        this.gCol = Mth.nextFloat(this.random, 0.0f, 0.0f);
        this.bCol = Mth.nextFloat(this.random, COLOR_MIN_BLUE, COLOR_MAX_BLUE);
        this.quadSize *= 0.75f;
        this.lifetime = (int) (20.0d / ((this.random.nextFloat() * 0.8d) + 0.2d));
        this.hasHitGround = false;
        this.hasPhysics = false;
        this.sprites = sprites;
        setSpriteFromAge(sprites);
    }

    @Override // net.minecraft.client.particle.Particle
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        int i = this.age;
        this.age = i + 1;
        if (i >= this.lifetime) {
            remove();
            return;
        }
        setSpriteFromAge(this.sprites);
        if (this.onGround) {
            this.yd = RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
            this.hasHitGround = true;
        }
        if (this.hasHitGround) {
            this.yd += 0.002d;
        }
        move(this.xd, this.yd, this.zd);
        if (this.y == this.yo) {
            this.xd *= 1.1d;
            this.zd *= 1.1d;
        }
        this.xd *= this.friction;
        this.zd *= this.friction;
        if (this.hasHitGround) {
            this.yd *= this.friction;
        }
    }

    @Override // net.minecraft.client.particle.SingleQuadParticle
    public SingleQuadParticle.Layer getLayer() {
        return SingleQuadParticle.Layer.OPAQUE;
    }

    @Override // net.minecraft.client.particle.SingleQuadParticle
    public float getQuadSize(final float a) {
        return this.quadSize * Math.clamp(((this.age + a) / this.lifetime) * 32.0f, 0.0f, 1.0f);
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/DragonBreathParticle$Provider.class */
    public static class Provider implements ParticleProvider<PowerParticleOption> {
        private final SpriteSet sprites;

        public Provider(final SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override // net.minecraft.client.particle.ParticleProvider
        public Particle createParticle(final PowerParticleOption options, final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final RandomSource random) {
            DragonBreathParticle particle = new DragonBreathParticle(level, x, y, z, xAux, yAux, zAux, this.sprites);
            particle.setPower(options.getPower());
            return particle;
        }
    }
}
