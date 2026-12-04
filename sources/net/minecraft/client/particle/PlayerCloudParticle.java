package net.minecraft.client.particle;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;

/* loaded from: client (1).jar:net/minecraft/client/particle/PlayerCloudParticle.class */
public class PlayerCloudParticle extends SingleQuadParticle {
    private final SpriteSet sprites;

    private PlayerCloudParticle(final ClientLevel level, final double x, final double y, final double z, final double xa, final double ya, final double za, final SpriteSet sprites) {
        super(level, x, y, z, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, sprites.first());
        this.friction = 0.96f;
        this.sprites = sprites;
        this.xd *= 0.10000000149011612d;
        this.yd *= 0.10000000149011612d;
        this.zd *= 0.10000000149011612d;
        this.xd += xa;
        this.yd += ya;
        this.zd += za;
        float col = 1.0f - (this.random.nextFloat() * 0.3f);
        this.rCol = col;
        this.gCol = col;
        this.bCol = col;
        this.quadSize *= 1.875f;
        int baseLifetime = (int) (8.0d / ((this.random.nextFloat() * 0.8d) + 0.3d));
        this.lifetime = (int) Math.max(baseLifetime * 2.5f, 1.0f);
        this.hasPhysics = false;
        setSpriteFromAge(sprites);
    }

    @Override // net.minecraft.client.particle.SingleQuadParticle
    public SingleQuadParticle.Layer getLayer() {
        return SingleQuadParticle.Layer.TRANSLUCENT;
    }

    @Override // net.minecraft.client.particle.SingleQuadParticle
    public float getQuadSize(final float a) {
        return this.quadSize * Math.clamp(((this.age + a) / this.lifetime) * 32.0f, 0.0f, 1.0f);
    }

    @Override // net.minecraft.client.particle.Particle
    public void tick() {
        super.tick();
        if (!this.removed) {
            setSpriteFromAge(this.sprites);
            Player player = this.level.getNearestPlayer(this.x, this.y, this.z, 2.0d, false);
            if (player != null) {
                double playerY = player.getY();
                if (this.y > playerY) {
                    this.y += (playerY - this.y) * 0.2d;
                    this.yd += (player.getDeltaMovement().y - this.yd) * 0.2d;
                    setPos(this.x, this.y, this.z);
                }
            }
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/PlayerCloudParticle$Provider.class */
    public static class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;

        public Provider(final SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override // net.minecraft.client.particle.ParticleProvider
        public Particle createParticle(final SimpleParticleType options, final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final RandomSource random) {
            return new PlayerCloudParticle(level, x, y, z, xAux, yAux, zAux, this.sprites);
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/PlayerCloudParticle$SneezeProvider.class */
    public static class SneezeProvider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;

        public SneezeProvider(final SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override // net.minecraft.client.particle.ParticleProvider
        public Particle createParticle(final SimpleParticleType options, final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final RandomSource random) {
            PlayerCloudParticle particle = new PlayerCloudParticle(level, x, y, z, xAux, yAux, zAux, this.sprites);
            particle.setColor(0.22f, 1.0f, 0.53f);
            particle.setAlpha(0.4f);
            return particle;
        }
    }
}
