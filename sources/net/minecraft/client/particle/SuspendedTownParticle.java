package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;

/* loaded from: client (1).jar:net/minecraft/client/particle/SuspendedTownParticle.class */
public class SuspendedTownParticle extends SingleQuadParticle {
    private SuspendedTownParticle(final ClientLevel level, final double x, final double y, final double z, final double xa, final double ya, final double za, final TextureAtlasSprite sprite) {
        super(level, x, y, z, xa, ya, za, sprite);
        float br = (this.random.nextFloat() * 0.1f) + 0.2f;
        this.rCol = br;
        this.gCol = br;
        this.bCol = br;
        setSize(0.02f, 0.02f);
        this.quadSize *= (this.random.nextFloat() * 0.6f) + 0.5f;
        this.xd *= 0.019999999552965164d;
        this.yd *= 0.019999999552965164d;
        this.zd *= 0.019999999552965164d;
        this.lifetime = (int) (20.0d / ((this.random.nextFloat() * 0.8d) + 0.2d));
    }

    @Override // net.minecraft.client.particle.SingleQuadParticle
    public SingleQuadParticle.Layer getLayer() {
        return SingleQuadParticle.Layer.OPAQUE;
    }

    @Override // net.minecraft.client.particle.Particle
    public void move(final double xa, final double ya, final double za) {
        setBoundingBox(getBoundingBox().move(xa, ya, za));
        setLocationFromBoundingbox();
    }

    @Override // net.minecraft.client.particle.Particle
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        int i = this.lifetime;
        this.lifetime = i - 1;
        if (i <= 0) {
            remove();
            return;
        }
        move(this.xd, this.yd, this.zd);
        this.xd *= 0.99d;
        this.yd *= 0.99d;
        this.zd *= 0.99d;
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/SuspendedTownParticle$Provider.class */
    public static class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprite;

        public Provider(final SpriteSet sprite) {
            this.sprite = sprite;
        }

        @Override // net.minecraft.client.particle.ParticleProvider
        public Particle createParticle(final SimpleParticleType options, final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final RandomSource random) {
            return new SuspendedTownParticle(level, x, y, z, xAux, yAux, zAux, this.sprite.get(random));
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/SuspendedTownParticle$HappyVillagerProvider.class */
    public static class HappyVillagerProvider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprite;

        public HappyVillagerProvider(final SpriteSet sprite) {
            this.sprite = sprite;
        }

        @Override // net.minecraft.client.particle.ParticleProvider
        public Particle createParticle(final SimpleParticleType options, final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final RandomSource random) {
            SuspendedTownParticle particle = new SuspendedTownParticle(level, x, y, z, xAux, yAux, zAux, this.sprite.get(random));
            particle.setColor(1.0f, 1.0f, 1.0f);
            return particle;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/SuspendedTownParticle$ComposterFillProvider.class */
    public static class ComposterFillProvider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprite;

        public ComposterFillProvider(final SpriteSet sprite) {
            this.sprite = sprite;
        }

        @Override // net.minecraft.client.particle.ParticleProvider
        public Particle createParticle(final SimpleParticleType options, final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final RandomSource random) {
            SuspendedTownParticle particle = new SuspendedTownParticle(level, x, y, z, xAux, yAux, zAux, this.sprite.get(random));
            particle.setColor(1.0f, 1.0f, 1.0f);
            particle.setLifetime(3 + level.getRandom().nextInt(5));
            return particle;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/SuspendedTownParticle$DolphinSpeedProvider.class */
    public static class DolphinSpeedProvider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprite;

        public DolphinSpeedProvider(final SpriteSet sprite) {
            this.sprite = sprite;
        }

        @Override // net.minecraft.client.particle.ParticleProvider
        public Particle createParticle(final SimpleParticleType options, final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final RandomSource random) {
            SuspendedTownParticle particle = new SuspendedTownParticle(level, x, y, z, xAux, yAux, zAux, this.sprite.get(random));
            particle.setColor(0.3f, 0.5f, 1.0f);
            particle.setAlpha(1.0f - (random.nextFloat() * 0.7f));
            particle.setLifetime(particle.getLifetime() / 2);
            return particle;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/SuspendedTownParticle$EggCrackProvider.class */
    public static class EggCrackProvider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprite;

        public EggCrackProvider(final SpriteSet sprite) {
            this.sprite = sprite;
        }

        @Override // net.minecraft.client.particle.ParticleProvider
        public Particle createParticle(final SimpleParticleType options, final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final RandomSource random) {
            SuspendedTownParticle particle = new SuspendedTownParticle(level, x, y, z, xAux, yAux, zAux, this.sprite.get(random));
            particle.setColor(1.0f, 1.0f, 1.0f);
            return particle;
        }
    }
}
