package net.minecraft.client.particle;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Optional;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.particles.VibrationParticleOption;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.gameevent.PositionSource;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

/* loaded from: client (1).jar:net/minecraft/client/particle/VibrationSignalParticle.class */
public class VibrationSignalParticle extends SingleQuadParticle {
    private final PositionSource target;
    private float rot;
    private float rotO;
    private float pitch;
    private float pitchO;

    private VibrationSignalParticle(final ClientLevel level, final double x, final double y, final double z, final PositionSource target, final int arrivalInTicks, final TextureAtlasSprite sprite) {
        super(level, x, y, z, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, sprite);
        this.quadSize = 0.3f;
        this.target = target;
        this.lifetime = arrivalInTicks;
        Optional<Vec3> position = target.getPosition(level);
        if (position.isPresent()) {
            Vec3 destination = position.get();
            double dx = x - destination.x();
            double dy = y - destination.y();
            double dz = z - destination.z();
            float atan2 = (float) Mth.atan2(dx, dz);
            this.rot = atan2;
            this.rotO = atan2;
            float atan22 = (float) Mth.atan2(dy, Math.sqrt((dx * dx) + (dz * dz)));
            this.pitch = atan22;
            this.pitchO = atan22;
        }
    }

    @Override // net.minecraft.client.particle.SingleQuadParticle
    public void extract(final QuadParticleRenderState particleTypeRenderState, final Camera camera, final float partialTickTime) {
        float randomSway = Mth.sin(((this.age + partialTickTime) - 6.2831855f) * 0.05f) * 2.0f;
        float lerpedRotation = Mth.lerp(partialTickTime, this.rotO, this.rot);
        float lerpedPitch = Mth.lerp(partialTickTime, this.pitchO, this.pitch) + 1.5707964f;
        Quaternionf rotation = new Quaternionf();
        rotation.rotationY(lerpedRotation).rotateX(-lerpedPitch).rotateY(randomSway);
        extractRotatedQuad(particleTypeRenderState, camera, rotation, partialTickTime);
        rotation.rotationY((-3.1415927f) + lerpedRotation).rotateX(lerpedPitch).rotateY(randomSway);
        extractRotatedQuad(particleTypeRenderState, camera, rotation, partialTickTime);
    }

    @Override // net.minecraft.client.particle.Particle
    public int getLightCoords(final float a) {
        return LightCoordsUtil.withBlock(super.getLightCoords(a), 15);
    }

    @Override // net.minecraft.client.particle.SingleQuadParticle
    public SingleQuadParticle.Layer getLayer() {
        return SingleQuadParticle.Layer.TRANSLUCENT;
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
        Optional<Vec3> position = this.target.getPosition(this.level);
        if (position.isEmpty()) {
            remove();
            return;
        }
        int ticksRemaining = this.lifetime - this.age;
        double alpha = 1.0d / ticksRemaining;
        Vec3 destination = position.get();
        this.x = Mth.lerp(alpha, this.x, destination.x());
        this.y = Mth.lerp(alpha, this.y, destination.y());
        this.z = Mth.lerp(alpha, this.z, destination.z());
        double dx = this.x - destination.x();
        double dy = this.y - destination.y();
        double dz = this.z - destination.z();
        this.rotO = this.rot;
        this.rot = (float) Mth.atan2(dx, dz);
        this.pitchO = this.pitch;
        this.pitch = (float) Mth.atan2(dy, Math.sqrt((dx * dx) + (dz * dz)));
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/VibrationSignalParticle$Provider.class */
    public static class Provider implements ParticleProvider<VibrationParticleOption> {
        private final SpriteSet sprite;

        public Provider(final SpriteSet sprite) {
            this.sprite = sprite;
        }

        @Override // net.minecraft.client.particle.ParticleProvider
        public Particle createParticle(final VibrationParticleOption options, final ClientLevel level, final double x, final double y, final double z, final double xAux, final double yAux, final double zAux, final RandomSource random) {
            VibrationSignalParticle particle = new VibrationSignalParticle(level, x, y, z, options.getDestination(), options.getArrivalInTicks(), this.sprite.get(random));
            particle.setAlpha(1.0f);
            return particle;
        }
    }
}
