package net.minecraft.client.particle;

import java.util.Objects;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.state.level.ParticleGroupRenderState;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;

/* loaded from: client (1).jar:net/minecraft/client/particle/QuadParticleGroup.class */
public class QuadParticleGroup extends ParticleGroup<SingleQuadParticle> {
    private final ParticleRenderType particleType;
    private final QuadParticleRenderState particleTypeRenderState;

    public QuadParticleGroup(final ParticleEngine engine, final ParticleRenderType particleType) {
        super(engine);
        this.particleTypeRenderState = new QuadParticleRenderState();
        this.particleType = particleType;
    }

    @Override // net.minecraft.client.particle.ParticleGroup
    public ParticleGroupRenderState extractRenderState(final Frustum frustum, final Camera camera, final float partialTickTime) {
        for (P particle : this.particles) {
            if (frustum.pointInFrustum(particle.x, particle.y, particle.z)) {
                try {
                    particle.extract(this.particleTypeRenderState, camera, partialTickTime);
                } catch (Throwable throwable) {
                    CrashReport report = CrashReport.forThrowable(throwable, "Rendering Particle");
                    CrashReportCategory category = report.addCategory("Particle being rendered");
                    Objects.requireNonNull(particle);
                    category.setDetail("Particle", this::toString);
                    ParticleRenderType particleRenderType = this.particleType;
                    Objects.requireNonNull(particleRenderType);
                    category.setDetail("Particle Type", this::toString);
                    throw new ReportedException(report);
                }
            }
        }
        return this.particleTypeRenderState;
    }
}
