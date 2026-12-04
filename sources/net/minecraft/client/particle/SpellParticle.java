package net.minecraft.client.particle;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.particles.SpellParticleOption;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

/* loaded from: client (1).jar:net/minecraft/client/particle/SpellParticle.class */
public class SpellParticle extends SingleQuadParticle {
    private static final RandomSource RANDOM = RandomSource.create();
    private final SpriteSet sprites;
    private float originalAlpha;

    private SpellParticle(final ClientLevel level, final double x, final double y, final double z, final double xa, final double ya, final double za, final SpriteSet sprites) {
        super(level, x, y, z, 0.5d - RANDOM.nextDouble(), ya, 0.5d - RANDOM.nextDouble(), sprites.first());
        this.originalAlpha = 1.0f;
        this.friction = 0.96f;
        this.gravity = -0.1f;
        this.speedUpWhenYMotionIsBlocked = true;
        this.sprites = sprites;
        this.yd *= 0.20000000298023224d;
        if (xa == RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE && za == RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
            this.xd *= 0.10000000149011612d;
            this.zd *= 0.10000000149011612d;
        }
        this.quadSize *= 0.75f;
        this.lifetime = (int) (8.0d / ((this.random.nextFloat() * 0.8d) + 0.2d));
        this.hasPhysics = false;
        setSpriteFromAge(sprites);
        if (isCloseToScopingPlayer()) {
            setAlpha(0.0f);
        }
    }

    @Override // net.minecraft.client.particle.SingleQuadParticle
    public SingleQuadParticle.Layer getLayer() {
        return SingleQuadParticle.Layer.TRANSLUCENT;
    }

    @Override // net.minecraft.client.particle.Particle
    public void tick() {
        super.tick();
        setSpriteFromAge(this.sprites);
        if (isCloseToScopingPlayer()) {
            this.alpha = 0.0f;
        } else {
            this.alpha = Mth.lerp(0.05f, this.alpha, this.originalAlpha);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.particle.SingleQuadParticle
    public void setAlpha(final float alpha) {
        super.setAlpha(alpha);
        this.originalAlpha = alpha;
    }

    private boolean isCloseToScopingPlayer() {
        Minecraft instance = Minecraft.getInstance();
        LocalPlayer player = instance.player;
        return player != null && player.getEyePosition().distanceToSqr(this.x, this.y, this.z) <= 9.0d && instance.options.getCameraType().isFirstPerson() && player.isScoping();
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/SpellParticle$Provider.class */
    public static class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprite;

        public Provider(final SpriteSet sprite) {
            this.sprite = sprite;
        }

        @Override // net.minecraft.client.particle.ParticleProvider
        public Particle createParticle(final SimpleParticleType options, final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final RandomSource random) {
            return new SpellParticle(level, x, y, z, xAux, yAux, zAux, this.sprite);
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/SpellParticle$MobEffectProvider.class */
    public static class MobEffectProvider implements ParticleProvider<ColorParticleOption> {
        private final SpriteSet sprite;

        public MobEffectProvider(final SpriteSet sprite) {
            this.sprite = sprite;
        }

        @Override // net.minecraft.client.particle.ParticleProvider
        public Particle createParticle(final ColorParticleOption options, final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final RandomSource random) {
            SpellParticle particle = new SpellParticle(level, x, y, z, xAux, yAux, zAux, this.sprite);
            particle.setColor(options.getRed(), options.getGreen(), options.getBlue());
            particle.setAlpha(options.getAlpha());
            return particle;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/SpellParticle$WitchProvider.class */
    public static class WitchProvider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprite;

        public WitchProvider(final SpriteSet sprite) {
            this.sprite = sprite;
        }

        @Override // net.minecraft.client.particle.ParticleProvider
        public Particle createParticle(final SimpleParticleType options, final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final RandomSource random) {
            SpellParticle particle = new SpellParticle(level, x, y, z, xAux, yAux, zAux, this.sprite);
            float randBrightness = (random.nextFloat() * 0.5f) + 0.35f;
            particle.setColor(1.0f * randBrightness, 0.0f * randBrightness, 1.0f * randBrightness);
            return particle;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/SpellParticle$InstantProvider.class */
    public static class InstantProvider implements ParticleProvider<SpellParticleOption> {
        private final SpriteSet sprite;

        public InstantProvider(final SpriteSet sprite) {
            this.sprite = sprite;
        }

        @Override // net.minecraft.client.particle.ParticleProvider
        public Particle createParticle(final SpellParticleOption options, final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final RandomSource random) {
            SpellParticle particle = new SpellParticle(level, x, y, z, xAux, yAux, zAux, this.sprite);
            particle.setColor(options.getRed(), options.getGreen(), options.getBlue());
            particle.setPower(options.getPower());
            return particle;
        }
    }
}
