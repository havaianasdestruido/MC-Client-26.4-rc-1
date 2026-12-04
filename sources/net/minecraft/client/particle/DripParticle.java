package net.minecraft.client.particle;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;

/* loaded from: client (1).jar:net/minecraft/client/particle/DripParticle.class */
public class DripParticle extends SingleQuadParticle {
    private final Fluid type;
    protected boolean isGlowing;

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/particle/DripParticle$DripHangParticle.class */
    public static class DripHangParticle extends DripParticle {
        private final ParticleOptions fallingParticle;

        private DripHangParticle(final ClientLevel level, final double x, final double y, final double z, final Fluid type, final ParticleOptions fallingParticle, final TextureAtlasSprite sprite) {
            super(level, x, y, z, type, sprite);
            this.fallingParticle = fallingParticle;
            this.gravity *= 0.02f;
            this.lifetime = 40;
        }

        @Override // net.minecraft.client.particle.DripParticle
        protected void preMoveUpdate() {
            int i = this.lifetime;
            this.lifetime = i - 1;
            if (i <= 0) {
                remove();
                this.level.addParticle(this.fallingParticle, this.x, this.y, this.z, this.xd, this.yd, this.zd);
            }
        }

        @Override // net.minecraft.client.particle.DripParticle
        protected void postMoveUpdate() {
            this.xd *= 0.02d;
            this.yd *= 0.02d;
            this.zd *= 0.02d;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/particle/DripParticle$CoolingDripHangParticle.class */
    public static class CoolingDripHangParticle extends DripHangParticle {
        private CoolingDripHangParticle(final ClientLevel level, final double x, final double y, final double z, final Fluid type, final ParticleOptions fallingParticle, final TextureAtlasSprite sprite) {
            super(level, x, y, z, type, fallingParticle, sprite);
        }

        @Override // net.minecraft.client.particle.DripParticle.DripHangParticle, net.minecraft.client.particle.DripParticle
        protected void preMoveUpdate() {
            this.rCol = 1.0f;
            this.gCol = 16.0f / ((40 - this.lifetime) + 16);
            this.bCol = 4.0f / ((40 - this.lifetime) + 8);
            super.preMoveUpdate();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/particle/DripParticle$FallAndLandParticle.class */
    public static class FallAndLandParticle extends FallingParticle {
        protected final ParticleOptions landParticle;

        private FallAndLandParticle(final ClientLevel level, final double x, final double y, final double z, final Fluid type, final ParticleOptions landParticle, final TextureAtlasSprite sprite) {
            super(level, x, y, z, type, sprite);
            this.lifetime = (int) (64.0d / ((this.random.nextFloat() * 0.8d) + 0.2d));
            this.landParticle = landParticle;
        }

        @Override // net.minecraft.client.particle.DripParticle.FallingParticle, net.minecraft.client.particle.DripParticle
        protected void postMoveUpdate() {
            if (this.onGround) {
                remove();
                this.level.addParticle(this.landParticle, this.x, this.y, this.z, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/particle/DripParticle$HoneyFallAndLandParticle.class */
    public static class HoneyFallAndLandParticle extends FallAndLandParticle {
        private HoneyFallAndLandParticle(final ClientLevel level, final double x, final double y, final double z, final Fluid type, final ParticleOptions landParticle, final TextureAtlasSprite sprite) {
            super(level, x, y, z, type, landParticle, sprite);
        }

        @Override // net.minecraft.client.particle.DripParticle.FallAndLandParticle, net.minecraft.client.particle.DripParticle.FallingParticle, net.minecraft.client.particle.DripParticle
        protected void postMoveUpdate() {
            if (this.onGround) {
                remove();
                this.level.addParticle(this.landParticle, this.x, this.y, this.z, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
                float volume = Mth.randomBetween(this.random, 0.3f, 1.0f);
                this.level.playLocalSound(this.x, this.y, this.z, SoundEvents.BEEHIVE_DRIP, SoundSource.BLOCKS, volume, 1.0f, false);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/particle/DripParticle$DripstoneFallAndLandParticle.class */
    public static class DripstoneFallAndLandParticle extends FallAndLandParticle {
        private DripstoneFallAndLandParticle(final ClientLevel level, final double x, final double y, final double z, final Fluid type, final ParticleOptions landParticle, final TextureAtlasSprite sprite) {
            super(level, x, y, z, type, landParticle, sprite);
        }

        @Override // net.minecraft.client.particle.DripParticle.FallAndLandParticle, net.minecraft.client.particle.DripParticle.FallingParticle, net.minecraft.client.particle.DripParticle
        protected void postMoveUpdate() {
            if (this.onGround) {
                remove();
                this.level.addParticle(this.landParticle, this.x, this.y, this.z, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
                SoundEvent sound = getType() == Fluids.LAVA ? SoundEvents.POINTED_DRIPSTONE_DRIP_LAVA : SoundEvents.POINTED_DRIPSTONE_DRIP_WATER;
                float volume = Mth.randomBetween(this.random, 0.3f, 1.0f);
                this.level.playLocalSound(this.x, this.y, this.z, sound, SoundSource.BLOCKS, volume, 1.0f, false);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/particle/DripParticle$FallingParticle.class */
    public static class FallingParticle extends DripParticle {
        private FallingParticle(final ClientLevel level, final double x, final double y, final double z, final Fluid type, final TextureAtlasSprite sprite) {
            super(level, x, y, z, type, sprite);
        }

        @Override // net.minecraft.client.particle.DripParticle
        protected void postMoveUpdate() {
            if (this.onGround) {
                remove();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/particle/DripParticle$DripLandParticle.class */
    public static class DripLandParticle extends DripParticle {
        private DripLandParticle(final ClientLevel level, final double x, final double y, final double z, final Fluid type, final TextureAtlasSprite sprite) {
            super(level, x, y, z, type, sprite);
            this.lifetime = (int) (16.0d / ((this.random.nextFloat() * 0.8d) + 0.2d));
        }
    }

    private DripParticle(final ClientLevel level, final double x, final double y, final double z, final Fluid type, final TextureAtlasSprite sprite) {
        super(level, x, y, z, sprite);
        setSize(0.01f, 0.01f);
        this.gravity = 0.06f;
        this.type = type;
    }

    protected Fluid getType() {
        return this.type;
    }

    @Override // net.minecraft.client.particle.SingleQuadParticle
    public SingleQuadParticle.Layer getLayer() {
        return SingleQuadParticle.Layer.OPAQUE;
    }

    @Override // net.minecraft.client.particle.Particle
    public int getLightCoords(final float a) {
        if (this.isGlowing) {
            return LightCoordsUtil.withBlock(super.getLightCoords(a), 15);
        }
        return super.getLightCoords(a);
    }

    @Override // net.minecraft.client.particle.Particle
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        preMoveUpdate();
        if (this.removed) {
            return;
        }
        this.yd -= this.gravity;
        move(this.xd, this.yd, this.zd);
        postMoveUpdate();
        if (this.removed) {
            return;
        }
        this.xd *= 0.9800000190734863d;
        this.yd *= 0.9800000190734863d;
        this.zd *= 0.9800000190734863d;
        if (this.type == Fluids.EMPTY) {
            return;
        }
        BlockPos pos = BlockPos.containing(this.x, this.y, this.z);
        FluidState fluidState = this.level.getFluidState(pos);
        if (fluidState.is((FluidState) this.type) && this.y < pos.getY() + fluidState.getHeight(this.level, pos)) {
            remove();
        }
    }

    protected void preMoveUpdate() {
        int i = this.lifetime;
        this.lifetime = i - 1;
        if (i <= 0) {
            remove();
        }
    }

    protected void postMoveUpdate() {
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/DripParticle$WaterHangProvider.class */
    public static class WaterHangProvider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprite;

        public WaterHangProvider(final SpriteSet sprite) {
            this.sprite = sprite;
        }

        @Override // net.minecraft.client.particle.ParticleProvider
        public Particle createParticle(final SimpleParticleType options, final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final RandomSource random) {
            DripParticle particle = new DripHangParticle(level, x, y, z, Fluids.WATER, ParticleTypes.FALLING_WATER, this.sprite.get(random));
            particle.setColor(0.2f, 0.3f, 1.0f);
            return particle;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/DripParticle$WaterFallProvider.class */
    public static class WaterFallProvider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprite;

        public WaterFallProvider(final SpriteSet sprite) {
            this.sprite = sprite;
        }

        @Override // net.minecraft.client.particle.ParticleProvider
        public Particle createParticle(final SimpleParticleType options, final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final RandomSource random) {
            DripParticle particle = new FallAndLandParticle(level, x, y, z, Fluids.WATER, ParticleTypes.SPLASH, this.sprite.get(random));
            particle.setColor(0.2f, 0.3f, 1.0f);
            return particle;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/DripParticle$LavaHangProvider.class */
    public static class LavaHangProvider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprite;

        public LavaHangProvider(final SpriteSet sprite) {
            this.sprite = sprite;
        }

        @Override // net.minecraft.client.particle.ParticleProvider
        public Particle createParticle(final SimpleParticleType options, final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final RandomSource random) {
            CoolingDripHangParticle particle = new CoolingDripHangParticle(level, x, y, z, Fluids.LAVA, ParticleTypes.FALLING_LAVA, this.sprite.get(random));
            particle.isGlowing = true;
            return particle;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/DripParticle$LavaFallProvider.class */
    public static class LavaFallProvider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprite;

        public LavaFallProvider(final SpriteSet sprite) {
            this.sprite = sprite;
        }

        @Override // net.minecraft.client.particle.ParticleProvider
        public Particle createParticle(final SimpleParticleType options, final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final RandomSource random) {
            DripParticle particle = new FallAndLandParticle(level, x, y, z, Fluids.LAVA, ParticleTypes.LANDING_LAVA, this.sprite.get(random));
            particle.isGlowing = true;
            particle.setColor(1.0f, 0.2857143f, 0.083333336f);
            return particle;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/DripParticle$LavaLandProvider.class */
    public static class LavaLandProvider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprite;

        public LavaLandProvider(final SpriteSet sprite) {
            this.sprite = sprite;
        }

        @Override // net.minecraft.client.particle.ParticleProvider
        public Particle createParticle(final SimpleParticleType options, final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final RandomSource random) {
            DripParticle particle = new DripLandParticle(level, x, y, z, Fluids.LAVA, this.sprite.get(random));
            particle.isGlowing = true;
            particle.setColor(1.0f, 0.2857143f, 0.083333336f);
            return particle;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/DripParticle$HoneyHangProvider.class */
    public static class HoneyHangProvider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprite;

        public HoneyHangProvider(final SpriteSet sprite) {
            this.sprite = sprite;
        }

        @Override // net.minecraft.client.particle.ParticleProvider
        public Particle createParticle(final SimpleParticleType options, final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final RandomSource random) {
            DripHangParticle particle = new DripHangParticle(level, x, y, z, Fluids.EMPTY, ParticleTypes.FALLING_HONEY, this.sprite.get(random));
            particle.gravity *= 0.01f;
            particle.lifetime = 100;
            particle.setColor(0.622f, 0.508f, 0.082f);
            return particle;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/DripParticle$HoneyFallProvider.class */
    public static class HoneyFallProvider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprite;

        public HoneyFallProvider(final SpriteSet sprite) {
            this.sprite = sprite;
        }

        @Override // net.minecraft.client.particle.ParticleProvider
        public Particle createParticle(final SimpleParticleType options, final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final RandomSource random) {
            DripParticle particle = new HoneyFallAndLandParticle(level, x, y, z, Fluids.EMPTY, ParticleTypes.LANDING_HONEY, this.sprite.get(random));
            particle.gravity = 0.01f;
            particle.setColor(0.582f, 0.448f, 0.082f);
            return particle;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/DripParticle$HoneyLandProvider.class */
    public static class HoneyLandProvider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprite;

        public HoneyLandProvider(final SpriteSet sprite) {
            this.sprite = sprite;
        }

        @Override // net.minecraft.client.particle.ParticleProvider
        public Particle createParticle(final SimpleParticleType options, final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final RandomSource random) {
            DripParticle particle = new DripLandParticle(level, x, y, z, Fluids.EMPTY, this.sprite.get(random));
            particle.lifetime = (int) (128.0d / ((random.nextFloat() * 0.8d) + 0.2d));
            particle.setColor(0.522f, 0.408f, 0.082f);
            return particle;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/DripParticle$DripstoneWaterHangProvider.class */
    public static class DripstoneWaterHangProvider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprite;

        public DripstoneWaterHangProvider(final SpriteSet sprite) {
            this.sprite = sprite;
        }

        @Override // net.minecraft.client.particle.ParticleProvider
        public Particle createParticle(final SimpleParticleType options, final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final RandomSource random) {
            DripParticle particle = new DripHangParticle(level, x, y, z, Fluids.WATER, ParticleTypes.FALLING_DRIPSTONE_WATER, this.sprite.get(random));
            particle.setColor(0.2f, 0.3f, 1.0f);
            return particle;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/DripParticle$DripstoneWaterFallProvider.class */
    public static class DripstoneWaterFallProvider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprite;

        public DripstoneWaterFallProvider(final SpriteSet sprite) {
            this.sprite = sprite;
        }

        @Override // net.minecraft.client.particle.ParticleProvider
        public Particle createParticle(final SimpleParticleType options, final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final RandomSource random) {
            DripParticle particle = new DripstoneFallAndLandParticle(level, x, y, z, Fluids.WATER, ParticleTypes.SPLASH, this.sprite.get(random));
            particle.setColor(0.2f, 0.3f, 1.0f);
            return particle;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/DripParticle$DripstoneLavaHangProvider.class */
    public static class DripstoneLavaHangProvider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprite;

        public DripstoneLavaHangProvider(final SpriteSet sprite) {
            this.sprite = sprite;
        }

        @Override // net.minecraft.client.particle.ParticleProvider
        public Particle createParticle(final SimpleParticleType options, final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final RandomSource random) {
            CoolingDripHangParticle particle = new CoolingDripHangParticle(level, x, y, z, Fluids.LAVA, ParticleTypes.FALLING_DRIPSTONE_LAVA, this.sprite.get(random));
            particle.isGlowing = true;
            return particle;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/DripParticle$DripstoneLavaFallProvider.class */
    public static class DripstoneLavaFallProvider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprite;

        public DripstoneLavaFallProvider(final SpriteSet sprite) {
            this.sprite = sprite;
        }

        @Override // net.minecraft.client.particle.ParticleProvider
        public Particle createParticle(final SimpleParticleType options, final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final RandomSource random) {
            DripParticle particle = new DripstoneFallAndLandParticle(level, x, y, z, Fluids.LAVA, ParticleTypes.LANDING_LAVA, this.sprite.get(random));
            particle.isGlowing = true;
            particle.setColor(1.0f, 0.2857143f, 0.083333336f);
            return particle;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/DripParticle$NectarFallProvider.class */
    public static class NectarFallProvider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprite;

        public NectarFallProvider(final SpriteSet sprite) {
            this.sprite = sprite;
        }

        @Override // net.minecraft.client.particle.ParticleProvider
        public Particle createParticle(final SimpleParticleType options, final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final RandomSource random) {
            DripParticle particle = new FallingParticle(level, x, y, z, Fluids.EMPTY, this.sprite.get(random));
            particle.lifetime = (int) (16.0d / ((random.nextFloat() * 0.8d) + 0.2d));
            particle.gravity = 0.007f;
            particle.setColor(0.92f, 0.782f, 0.72f);
            return particle;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/DripParticle$SporeBlossomFallProvider.class */
    public static class SporeBlossomFallProvider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprite;

        public SporeBlossomFallProvider(final SpriteSet sprite) {
            this.sprite = sprite;
        }

        @Override // net.minecraft.client.particle.ParticleProvider
        public Particle createParticle(final SimpleParticleType options, final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final RandomSource random) {
            DripParticle particle = new FallingParticle(level, x, y, z, Fluids.EMPTY, this.sprite.get(random));
            particle.lifetime = (int) (64.0f / Mth.randomBetween(particle.random, 0.1f, 0.9f));
            particle.gravity = 0.005f;
            particle.setColor(0.32f, 0.5f, 0.22f);
            return particle;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/DripParticle$ObsidianTearHangProvider.class */
    public static class ObsidianTearHangProvider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprite;

        public ObsidianTearHangProvider(final SpriteSet sprite) {
            this.sprite = sprite;
        }

        @Override // net.minecraft.client.particle.ParticleProvider
        public Particle createParticle(final SimpleParticleType options, final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final RandomSource random) {
            DripHangParticle particle = new DripHangParticle(level, x, y, z, Fluids.EMPTY, ParticleTypes.FALLING_OBSIDIAN_TEAR, this.sprite.get(random));
            particle.isGlowing = true;
            particle.gravity *= 0.01f;
            particle.lifetime = 100;
            particle.setColor(0.51171875f, 0.03125f, 0.890625f);
            return particle;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/DripParticle$ObsidianTearFallProvider.class */
    public static class ObsidianTearFallProvider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprite;

        public ObsidianTearFallProvider(final SpriteSet sprite) {
            this.sprite = sprite;
        }

        @Override // net.minecraft.client.particle.ParticleProvider
        public Particle createParticle(final SimpleParticleType options, final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final RandomSource random) {
            DripParticle particle = new FallAndLandParticle(level, x, y, z, Fluids.EMPTY, ParticleTypes.LANDING_OBSIDIAN_TEAR, this.sprite.get(random));
            particle.isGlowing = true;
            particle.gravity = 0.01f;
            particle.setColor(0.51171875f, 0.03125f, 0.890625f);
            return particle;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/DripParticle$ObsidianTearLandProvider.class */
    public static class ObsidianTearLandProvider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprite;

        public ObsidianTearLandProvider(final SpriteSet sprite) {
            this.sprite = sprite;
        }

        @Override // net.minecraft.client.particle.ParticleProvider
        public Particle createParticle(final SimpleParticleType options, final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final RandomSource random) {
            DripParticle particle = new DripLandParticle(level, x, y, z, Fluids.EMPTY, this.sprite.get(random));
            particle.isGlowing = true;
            particle.lifetime = (int) (28.0d / ((random.nextFloat() * 0.8d) + 0.2d));
            particle.setColor(0.51171875f, 0.03125f, 0.890625f);
            return particle;
        }
    }
}
