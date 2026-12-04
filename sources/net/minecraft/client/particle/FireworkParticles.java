package net.minecraft.client.particle;

import com.mojang.blaze3d.systems.RenderSystem;
import it.unimi.dsi.fastutil.ints.IntList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.world.item.component.FireworkExplosion;

/* loaded from: client (1).jar:net/minecraft/client/particle/FireworkParticles.class */
public class FireworkParticles {

    /* loaded from: client (1).jar:net/minecraft/client/particle/FireworkParticles$Starter.class */
    public static class Starter extends NoRenderParticle {
        private static final double[][] CREEPER_PARTICLE_COORDS = {new double[]{RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.2d}, new double[]{0.2d, 0.2d}, new double[]{0.2d, 0.6d}, new double[]{0.6d, 0.6d}, new double[]{0.6d, 0.2d}, new double[]{0.2d, 0.2d}, new double[]{0.2d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE}, new double[]{0.4d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE}, new double[]{0.4d, -0.6d}, new double[]{0.2d, -0.6d}, new double[]{0.2d, -0.4d}, new double[]{RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, -0.4d}};
        private static final double[][] STAR_PARTICLE_COORDS = {new double[]{RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 1.0d}, new double[]{0.3455d, 0.309d}, new double[]{0.9511d, 0.309d}, new double[]{0.3795918367346939d, -0.12653061224489795d}, new double[]{0.6122448979591837d, -0.8040816326530612d}, new double[]{RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, -0.35918367346938773d}};
        private final boolean playSound;
        private int life;
        private final ParticleEngine engine;
        private final List<FireworkExplosion> explosions;
        private boolean twinkleDelay;

        public Starter(final ClientLevel level, final double x, final double y, final double z, final double xd, final double yd, final double zd, final ParticleEngine engine, final List<FireworkExplosion> explosions, final boolean playSound) {
            super(level, x, y, z);
            this.xd = xd;
            this.yd = yd;
            this.zd = zd;
            this.engine = engine;
            this.playSound = playSound;
            if (explosions.isEmpty()) {
                throw new IllegalArgumentException("Cannot create firework starter with no explosions");
            }
            this.explosions = explosions;
            this.lifetime = (explosions.size() * 2) - 1;
            for (FireworkExplosion explosion : explosions) {
                if (explosion.hasTwinkle()) {
                    this.twinkleDelay = true;
                    this.lifetime += 15;
                    return;
                }
            }
        }

        @Override // net.minecraft.client.particle.Particle
        public void tick() {
            SoundEvent sound;
            if (this.life == 0 && this.playSound) {
                boolean farEffect = isFarAwayFromCamera();
                boolean largeExplosion = false;
                if (this.explosions.size() >= 3) {
                    largeExplosion = true;
                } else {
                    Iterator<FireworkExplosion> it = this.explosions.iterator();
                    while (true) {
                        if (!it.hasNext()) {
                            break;
                        } else if (it.next().shape() == FireworkExplosion.Shape.LARGE_BALL) {
                            largeExplosion = true;
                            break;
                        }
                    }
                }
                if (largeExplosion) {
                    sound = farEffect ? SoundEvents.FIREWORK_ROCKET_LARGE_BLAST_FAR : SoundEvents.FIREWORK_ROCKET_LARGE_BLAST;
                } else {
                    sound = farEffect ? SoundEvents.FIREWORK_ROCKET_BLAST_FAR : SoundEvents.FIREWORK_ROCKET_BLAST;
                }
                this.level.playLocalSound(this.x, this.y, this.z, sound, SoundSource.AMBIENT, 20.0f, 0.95f + (this.random.nextFloat() * 0.1f), true);
            }
            if (this.life % 2 == 0 && this.life / 2 < this.explosions.size()) {
                int eIndex = this.life / 2;
                FireworkExplosion explosion = this.explosions.get(eIndex);
                boolean trail = explosion.hasTrail();
                boolean twinkle = explosion.hasTwinkle();
                IntList colors = explosion.colors();
                IntList fadeColors = explosion.fadeColors();
                if (colors.isEmpty()) {
                    colors = IntList.of(FireworkExplosion.DEFAULT_COLOR_TINTS.black().intValue());
                }
                switch (explosion.shape()) {
                    case SMALL_BALL:
                        createParticleBall(0.25d, 2, colors, fadeColors, trail, twinkle);
                        break;
                    case LARGE_BALL:
                        createParticleBall(0.5d, 4, colors, fadeColors, trail, twinkle);
                        break;
                    case STAR:
                        createParticleShape(0.5d, STAR_PARTICLE_COORDS, colors, fadeColors, trail, twinkle, false);
                        break;
                    case CREEPER:
                        createParticleShape(0.5d, CREEPER_PARTICLE_COORDS, colors, fadeColors, trail, twinkle, true);
                        break;
                    case BURST:
                        createParticleBurst(colors, fadeColors, trail, twinkle);
                        break;
                }
                int color = colors.getInt(0);
                this.engine.createParticle(ColorParticleOption.create(ParticleTypes.FLASH, color), this.x, this.y, this.z, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
            }
            this.life++;
            if (this.life > this.lifetime) {
                if (this.twinkleDelay && this.playSound) {
                    SoundEvent sound2 = isFarAwayFromCamera() ? SoundEvents.FIREWORK_ROCKET_TWINKLE_FAR : SoundEvents.FIREWORK_ROCKET_TWINKLE;
                    this.level.playLocalSound(this.x, this.y, this.z, sound2, SoundSource.AMBIENT, 20.0f, 0.9f + (this.random.nextFloat() * 0.15f), true);
                }
                remove();
            }
        }

        private boolean isFarAwayFromCamera() {
            Minecraft instance = Minecraft.getInstance();
            return instance.gameRenderer.mainCamera().position().distanceToSqr(this.x, this.y, this.z) >= 256.0d;
        }

        private void createParticle(final double x, final double y, final double z, final double xa, final double ya, final double za, final IntList rgbColors, final IntList fadeColors, final boolean trail, final boolean twinkle) {
            SparkParticle sparkParticle = (SparkParticle) this.engine.createParticle(ParticleTypes.FIREWORK, x, y, z, xa, ya, za);
            sparkParticle.setTrail(trail);
            sparkParticle.setTwinkle(twinkle);
            sparkParticle.setAlpha(0.99f);
            sparkParticle.setColor(((Integer) Util.getRandom((List<Object>) rgbColors, this.random)).intValue());
            if (!fadeColors.isEmpty()) {
                sparkParticle.setFadeColor(((Integer) Util.getRandom((List<Object>) fadeColors, this.random)).intValue());
            }
        }

        private void createParticleBall(final double baseSpeed, final int steps, final IntList rgbColors, final IntList fadeColors, final boolean trail, final boolean twinkle) {
            double xx = this.x;
            double yy = this.y;
            double zz = this.z;
            for (int yStep = -steps; yStep <= steps; yStep++) {
                for (int xStep = -steps; xStep <= steps; xStep++) {
                    int zStep = -steps;
                    while (zStep <= steps) {
                        double xa = xStep + ((this.random.nextDouble() - this.random.nextDouble()) * 0.5d);
                        double ya = yStep + ((this.random.nextDouble() - this.random.nextDouble()) * 0.5d);
                        double za = zStep + ((this.random.nextDouble() - this.random.nextDouble()) * 0.5d);
                        double len = (Math.sqrt(((xa * xa) + (ya * ya)) + (za * za)) / baseSpeed) + (this.random.nextGaussian() * 0.05d);
                        createParticle(xx, yy, zz, xa / len, ya / len, za / len, rgbColors, fadeColors, trail, twinkle);
                        if (yStep != (-steps) && yStep != steps && xStep != (-steps) && xStep != steps) {
                            zStep += (steps * 2) - 1;
                        }
                        zStep++;
                    }
                }
            }
        }

        private void createParticleShape(final double baseSpeed, final double[][] coords, final IntList rgbColors, final IntList fadeColors, final boolean trail, final boolean twinkle, final boolean flat) {
            double sx = coords[0][0];
            double sy = coords[0][1];
            createParticle(this.x, this.y, this.z, sx * baseSpeed, sy * baseSpeed, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, rgbColors, fadeColors, trail, twinkle);
            float baseAngle = this.random.nextFloat() * 3.1415927f;
            double angleMod = flat ? 0.034d : 0.34d;
            for (int angleStep = 0; angleStep < 3; angleStep++) {
                double angle = baseAngle + (angleStep * 3.1415927f * angleMod);
                double ox = sx;
                double oy = sy;
                for (int c = 1; c < coords.length; c++) {
                    double tx = coords[c][0];
                    double ty = coords[c][1];
                    double d = 0.25d;
                    while (true) {
                        double subStep = d;
                        if (subStep <= 1.0d) {
                            double xa = Mth.lerp(subStep, ox, tx) * baseSpeed;
                            double ya = Mth.lerp(subStep, oy, ty) * baseSpeed;
                            double za = xa * Math.sin(angle);
                            double xa2 = xa * Math.cos(angle);
                            double d2 = -1.0d;
                            while (true) {
                                double flip = d2;
                                if (flip <= 1.0d) {
                                    createParticle(this.x, this.y, this.z, xa2 * flip, ya, za * flip, rgbColors, fadeColors, trail, twinkle);
                                    d2 = flip + 2.0d;
                                }
                            }
                            d = subStep + 0.25d;
                        }
                    }
                    ox = tx;
                    oy = ty;
                }
            }
        }

        private void createParticleBurst(final IntList rgbColors, final IntList fadeColors, final boolean trail, final boolean twinkle) {
            double baseOffX = this.random.nextGaussian() * 0.05d;
            double baseOffZ = this.random.nextGaussian() * 0.05d;
            for (int i = 0; i < 70; i++) {
                double xa = (this.xd * 0.5d) + (this.random.nextGaussian() * 0.15d) + baseOffX;
                double za = (this.zd * 0.5d) + (this.random.nextGaussian() * 0.15d) + baseOffZ;
                double ya = (this.yd * 0.5d) + (this.random.nextDouble() * 0.5d);
                createParticle(this.x, this.y, this.z, xa, ya, za, rgbColors, fadeColors, trail, twinkle);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/particle/FireworkParticles$SparkParticle.class */
    public static class SparkParticle extends SimpleAnimatedParticle {
        private boolean trail;
        private boolean twinkle;
        private final ParticleEngine engine;
        private float fadeR;
        private float fadeG;
        private float fadeB;
        private boolean hasFade;

        private SparkParticle(final ClientLevel level, final double x, final double y, final double z, final double xa, final double ya, final double za, final ParticleEngine engine, final SpriteSet sprites) {
            super(level, x, y, z, sprites, 0.1f);
            this.xd = xa;
            this.yd = ya;
            this.zd = za;
            this.engine = engine;
            this.quadSize *= 0.75f;
            this.lifetime = 48 + this.random.nextInt(12);
            setSpriteFromAge(sprites);
        }

        public void setTrail(final boolean trail) {
            this.trail = trail;
        }

        public void setTwinkle(final boolean twinkle) {
            this.twinkle = twinkle;
        }

        @Override // net.minecraft.client.particle.SingleQuadParticle
        public void extract(final QuadParticleRenderState particleTypeRenderState, final Camera camera, final float partialTickTime) {
            if (!this.twinkle || this.age < this.lifetime / 3 || ((this.age + this.lifetime) / 3) % 2 == 0) {
                super.extract(particleTypeRenderState, camera, partialTickTime);
            }
        }

        @Override // net.minecraft.client.particle.SimpleAnimatedParticle, net.minecraft.client.particle.Particle
        public void tick() {
            super.tick();
            if (this.trail && this.age < this.lifetime / 2 && (this.age + this.lifetime) % 2 == 0) {
                SparkParticle sparkParticle = new SparkParticle(this.level, this.x, this.y, this.z, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, this.engine, this.sprites);
                sparkParticle.setAlpha(0.99f);
                sparkParticle.setColor(this.rCol, this.gCol, this.bCol);
                sparkParticle.age = sparkParticle.lifetime / 2;
                if (this.hasFade) {
                    sparkParticle.hasFade = true;
                    sparkParticle.fadeR = this.fadeR;
                    sparkParticle.fadeG = this.fadeG;
                    sparkParticle.fadeB = this.fadeB;
                }
                sparkParticle.twinkle = this.twinkle;
                this.engine.add(sparkParticle);
            }
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/FireworkParticles$OverlayParticle.class */
    public static class OverlayParticle extends SingleQuadParticle {
        private OverlayParticle(final ClientLevel level, final double x, final double y, final double z, final TextureAtlasSprite sprite) {
            super(level, x, y, z, sprite);
            this.lifetime = 4;
        }

        @Override // net.minecraft.client.particle.SingleQuadParticle
        public SingleQuadParticle.Layer getLayer() {
            return SingleQuadParticle.Layer.TRANSLUCENT;
        }

        @Override // net.minecraft.client.particle.SingleQuadParticle
        public void extract(final QuadParticleRenderState particleTypeRenderState, final Camera camera, final float partialTickTime) {
            setAlpha(0.6f - ((((this.age + partialTickTime) - 1.0f) * 0.25f) * 0.5f));
            super.extract(particleTypeRenderState, camera, partialTickTime);
        }

        @Override // net.minecraft.client.particle.SingleQuadParticle
        public float getQuadSize(final float a) {
            return 7.1f * Mth.sin(((this.age + a) - 1.0f) * 0.25f * 3.1415927f);
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/FireworkParticles$FlashProvider.class */
    public static class FlashProvider implements ParticleProvider<ColorParticleOption> {
        private final SpriteSet sprite;

        public FlashProvider(final SpriteSet sprite) {
            this.sprite = sprite;
        }

        @Override // net.minecraft.client.particle.ParticleProvider
        public Particle createParticle(final ColorParticleOption options, final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final RandomSource random) {
            OverlayParticle particle = new OverlayParticle(level, x, y, z, this.sprite.get(random));
            particle.setColor(options.getRed(), options.getGreen(), options.getBlue());
            particle.setAlpha(options.getAlpha());
            return particle;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/FireworkParticles$SparkProvider.class */
    public static class SparkProvider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;

        public SparkProvider(final SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override // net.minecraft.client.particle.ParticleProvider
        public Particle createParticle(final SimpleParticleType options, final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final RandomSource random) {
            SparkParticle particle = new SparkParticle(level, x, y, z, xAux, yAux, zAux, Minecraft.getInstance().particleEngine, this.sprites);
            particle.setAlpha(0.99f);
            return particle;
        }
    }
}
