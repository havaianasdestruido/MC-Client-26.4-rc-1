package net.minecraft.client.particle;

import it.unimi.dsi.fastutil.objects.Reference2IntOpenHashMap;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Queue;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.state.level.ParticlesRenderState;
import net.minecraft.core.particles.ParticleLimit;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.util.RandomSource;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.world.entity.Entity;

/* loaded from: client (1).jar:net/minecraft/client/particle/ParticleEngine.class */
public class ParticleEngine {
    private static final List<ParticleRenderType> RENDER_ORDER = List.of(ParticleRenderType.SINGLE_QUADS, ParticleRenderType.ITEM_PICKUP, ParticleRenderType.ELDER_GUARDIANS);
    protected ClientLevel level;
    private final ParticleResources resourceManager;
    private final Map<ParticleRenderType, ParticleGroup<?>> particles = new IdentityHashMap();
    private final Queue<TrackingEmitter> trackingEmitters = new ArrayDeque();
    private final Queue<Particle> particlesToAdd = new ArrayDeque();
    private final Reference2IntOpenHashMap<ParticleLimit> trackedParticleCounts = new Reference2IntOpenHashMap<>();
    private final RandomSource random = RandomSource.create();

    public ParticleEngine(final ClientLevel level, final ParticleResources resourceManager) {
        this.level = level;
        this.resourceManager = resourceManager;
    }

    public void createTrackingEmitter(final Entity entity, final ParticleOptions particle) {
        this.trackingEmitters.add(new TrackingEmitter(this.level, entity, particle));
    }

    public void createTrackingEmitter(final Entity entity, final ParticleOptions particle, final int lifeTime) {
        this.trackingEmitters.add(new TrackingEmitter(this.level, entity, particle, lifeTime));
    }

    public Particle createParticle(final ParticleOptions options, final double x, final double y, final double z, final double xa, final double ya, final double za) {
        Particle particle = makeParticle(options, x, y, z, xa, ya, za);
        if (particle != null) {
            add(particle);
            return particle;
        }
        return null;
    }

    private <T extends ParticleOptions> Particle makeParticle(final T options, final double x, final double y, final double z, final double xa, final double ya, final double za) {
        ParticleProvider<T> provider = this.resourceManager.getProvider(options);
        if (provider == null) {
            return null;
        }
        return provider.createParticle(options, this.level, x, y, z, xa, ya, za, this.random);
    }

    public void add(final Particle p) {
        Optional<ParticleLimit> limit = p.getParticleLimit();
        if (limit.isPresent()) {
            if (hasSpaceInParticleLimit(limit.get())) {
                this.particlesToAdd.add(p);
                updateCount(limit.get(), 1);
                return;
            }
            return;
        }
        this.particlesToAdd.add(p);
    }

    public void tick() {
        this.particles.forEach(type, group -> {
            Profiler.get().push(type.name());
            group.tickParticles();
            Profiler.get().pop();
        });
        if (!this.trackingEmitters.isEmpty()) {
            List<TrackingEmitter> removed = new ArrayList<>();
            for (TrackingEmitter emitter : this.trackingEmitters) {
                emitter.tick();
                if (!emitter.isAlive()) {
                    removed.add(emitter);
                }
            }
            this.trackingEmitters.removeAll(removed);
        }
        if (this.particlesToAdd.isEmpty()) {
            return;
        }
        while (true) {
            Particle particle = this.particlesToAdd.poll();
            if (particle != null) {
                if (!this.particles.computeIfAbsent(particle.getGroup(), this::createParticleGroup).add(particle)) {
                    particle.getParticleLimit().ifPresent(options -> {
                        updateCount(options, -1);
                    });
                }
            } else {
                return;
            }
        }
    }

    private ParticleGroup<?> createParticleGroup(final ParticleRenderType type) {
        if (type == ParticleRenderType.ITEM_PICKUP) {
            return new ItemPickupParticleGroup(this);
        }
        if (type == ParticleRenderType.ELDER_GUARDIANS) {
            return new ElderGuardianParticleGroup(this);
        }
        if (type == ParticleRenderType.NO_RENDER) {
            return new NoRenderParticleGroup(this);
        }
        return new QuadParticleGroup(this, type);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void updateCount(final ParticleLimit limit, final int change) {
        this.trackedParticleCounts.addTo(limit, change);
    }

    public void extract(final ParticlesRenderState particlesRenderState, final Frustum frustum, final Camera camera, final float partialTickTime) {
        for (ParticleRenderType particleType : RENDER_ORDER) {
            ParticleGroup<?> particles = this.particles.get(particleType);
            if (particles != null && !particles.isEmpty()) {
                particlesRenderState.add(particles.extractRenderState(frustum, camera, partialTickTime));
            }
        }
    }

    public void setLevel(final ClientLevel level) {
        this.level = level;
        clearParticles();
        this.trackingEmitters.clear();
    }

    public String countParticles() {
        StringBuilder builder = new StringBuilder();
        int total = 0;
        for (Map.Entry<ParticleRenderType, ParticleGroup<?>> group : this.particles.entrySet()) {
            builder.append(group.getKey().shorthand()).append(" ");
            int size = group.getValue().size();
            builder.append(size).append(" ");
            total += size;
        }
        builder.append("T ");
        builder.append(total);
        return builder.toString();
    }

    private boolean hasSpaceInParticleLimit(final ParticleLimit limit) {
        return this.trackedParticleCounts.getInt(limit) < limit.limit();
    }

    public void clearParticles() {
        this.particles.clear();
        this.particlesToAdd.clear();
        this.trackingEmitters.clear();
        this.trackedParticleCounts.clear();
    }

    public RandomSource getRandom() {
        return this.random;
    }
}
