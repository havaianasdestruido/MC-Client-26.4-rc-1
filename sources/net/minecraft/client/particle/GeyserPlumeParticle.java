package net.minecraft.client.particle;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.core.particles.GeyserParticleOptions;
import net.minecraft.util.RandomSource;

/* loaded from: client (1).jar:net/minecraft/client/particle/GeyserPlumeParticle.class */
public class GeyserPlumeParticle extends SingleQuadParticle {
    private static final float NO_FRICTION = 1.0f;
    private static final float MAX_FRICTION = 0.0f;
    private static final float INITIAL_PROPULSION_FACTOR = 1.45f;
    private static final float GRAVITY_EXPONENT = 3.0f;
    private static final float GRADUAL_GRAVITY_FACTOR = 0.12f;
    private static final float INITIAL_SPRAY_SPREAD = 0.2f;
    private static final float LINEAR_SPRAY_SPREAD = 0.2f;
    private static final int REMAINING_FRAMES_AFTER_REACHING_MAX_HEIGHT = 5;
    private static final float MIN_SCALE_FACTOR = 2.0f;
    private static final float MAX_SCALE_FACTOR = 3.0f;
    private final SpriteSet sprites;
    private final double startY;
    private final double maxY;
    private final float initialPropulsion;
    private final float horizontalSprayX;
    private final float horizontalSprayZ;
    private final float minSize;
    private final float maxSize;
    private boolean done;

    private GeyserPlumeParticle(final ClientLevel level, final double x, final double y, final double z, final double xa, final double ya, final double za, final GeyserParticleOptions options, final SpriteSet sprites) {
        super(level, x, y, z, xa, ya, za, sprites.first());
        int plumeHeight = 5 * Math.max(1, options.waterBlocks());
        this.hasPhysics = true;
        this.speedUpWhenYMotionIsBlocked = true;
        this.lifetime = plumeHeight * 5;
        this.yd = RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
        this.startY = y;
        this.maxY = (this.startY + plumeHeight) - 1.0d;
        this.horizontalSprayX = (level.getRandom().nextFloat() - 0.5f) * 0.2f;
        this.horizontalSprayZ = (level.getRandom().nextFloat() - 0.5f) * 0.2f;
        this.friction = 1.0f;
        this.initialPropulsion = (options.waterBlocks() == 1 ? 1.5f : 1.0f) * plumeHeight * INITIAL_PROPULSION_FACTOR;
        this.gravity = -this.initialPropulsion;
        float initiallyRandomizedSize = this.quadSize * 0.75f;
        this.minSize = initiallyRandomizedSize * (2.0f + (plumeHeight / 8.0f));
        this.maxSize = initiallyRandomizedSize * (3.0f + (plumeHeight / 8.0f));
        this.quadSize = this.minSize;
        this.sprites = sprites;
        setSpriteFromAge(sprites);
    }

    @Override // net.minecraft.client.particle.Particle
    public void tick() {
        super.tick();
        if (!this.done && (this.yd < RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE || this.y > this.maxY || this.y == this.yo)) {
            this.lifetime = Math.min(this.lifetime, this.age + 5);
            this.friction = 0.0f;
            this.done = true;
        }
        double yProgressLinear = Math.clamp((this.y - this.startY) / (this.maxY - this.startY), RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 1.0d);
        double yProgressExponential = Math.pow(yProgressLinear, 3.0d);
        this.gravity = this.initialPropulsion * ((float) yProgressExponential) * GRADUAL_GRAVITY_FACTOR;
        this.xd = yProgressLinear * this.horizontalSprayX;
        this.zd = yProgressLinear * this.horizontalSprayZ;
        setSpriteFromAge(this.sprites);
        this.quadSize = this.minSize + ((float) (yProgressLinear * (this.maxSize - this.minSize)));
    }

    @Override // net.minecraft.client.particle.SingleQuadParticle
    protected SingleQuadParticle.Layer getLayer() {
        return SingleQuadParticle.Layer.OPAQUE;
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/GeyserPlumeParticle$Provider.class */
    public static class Provider implements ParticleProvider<GeyserParticleOptions> {
        private final SpriteSet sprites;

        public Provider(final SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override // net.minecraft.client.particle.ParticleProvider
        public Particle createParticle(final GeyserParticleOptions options, final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final RandomSource random) {
            double randomX = x + ((random.nextFloat() - 0.5f) * 0.2f);
            double randomY = y + random.nextFloat();
            double randomZ = z + ((random.nextFloat() - 0.5f) * 0.2f);
            return new GeyserPlumeParticle(level, randomX, randomY, randomZ, xAux, yAux, zAux, options, this.sprites);
        }
    }
}
