package net.minecraft.client.renderer.state.level;

import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.SubmitNodeCollector;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/* loaded from: client (1).jar:net/minecraft/client/renderer/state/level/QuadParticleRenderState.class */
public class QuadParticleRenderState implements ParticleGroupRenderState {
    private static final int INITIAL_PARTICLE_CAPACITY = 1024;
    private static final int FLOATS_PER_PARTICLE = 12;
    private static final int INTS_PER_PARTICLE = 2;
    private final Map<SingleQuadParticle.Layer, Storage> particles = new HashMap();
    private int particleCount;

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/client/renderer/state/level/QuadParticleRenderState$ParticleConsumer.class */
    public interface ParticleConsumer {
        void consume(final float x, final float y, final float z, final float xRot, final float yRot, final float zRot, final float wRot, final float scale, final float u0, final float u1, final float v0, final float v1, final int color, final int lightCoords);
    }

    public void add(final SingleQuadParticle.Layer layer, final float x, final float y, final float z, final float xRot, final float yRot, final float zRot, final float wRot, final float scale, final float u0, final float u1, final float v0, final float v1, final int color, final int lightCoords) {
        this.particles.computeIfAbsent(layer, ignored -> {
            return new Storage();
        }).add(x, y, z, xRot, yRot, zRot, wRot, scale, u0, u1, v0, v1, color, lightCoords);
        this.particleCount++;
    }

    @Override // net.minecraft.client.renderer.state.level.ParticleGroupRenderState
    public void clear() {
        this.particles.values().forEach((v0) -> {
            v0.clear();
        });
        this.particleCount = 0;
    }

    public boolean isEmpty() {
        return this.particleCount == 0;
    }

    public void buildLayer(final SingleQuadParticle.Layer layer, final VertexConsumer bufferBuilder) {
        Storage storage = this.particles.get(layer);
        if (storage == null) {
            return;
        }
        storage.forEachParticle(x, y, z, xRot, yRot, zRot, wRot, scale, u0, u1, v0, v1, color, lightCoords -> {
            renderRotatedQuad(bufferBuilder, x, y, z, xRot, yRot, zRot, wRot, scale, u0, u1, v0, v1, color, lightCoords);
        });
    }

    public Set<SingleQuadParticle.Layer> layers() {
        return this.particles.keySet();
    }

    protected void renderRotatedQuad(final VertexConsumer builder, final float x, final float y, final float z, final float xRot, final float yRot, final float zRot, final float wRot, final float scale, final float u0, final float u1, final float v0, final float v1, final int color, final int lightCoords) {
        Quaternionf rotation = new Quaternionf(xRot, yRot, zRot, wRot);
        renderVertex(builder, rotation, x, y, z, 1.0f, -1.0f, scale, u1, v1, color, lightCoords);
        renderVertex(builder, rotation, x, y, z, 1.0f, 1.0f, scale, u1, v0, color, lightCoords);
        renderVertex(builder, rotation, x, y, z, -1.0f, 1.0f, scale, u0, v0, color, lightCoords);
        renderVertex(builder, rotation, x, y, z, -1.0f, -1.0f, scale, u0, v1, color, lightCoords);
    }

    private void renderVertex(final VertexConsumer builder, final Quaternionf rotation, final float x, final float y, final float z, final float nx, final float ny, final float scale, final float u, final float v, final int color, final int lightCoords) {
        Vector3f scratch = new Vector3f(nx, ny, 0.0f).rotate(rotation).mul(scale).add(x, y, z);
        builder.addVertex(scratch.x(), scratch.y(), scratch.z()).setUv(u, v).setColor(color).setLight(lightCoords);
    }

    @Override // net.minecraft.client.renderer.state.level.ParticleGroupRenderState
    public void submit(final SubmitNodeCollector submitNodeCollector, final CameraRenderState camera) {
        if (this.particleCount > 0) {
            submitNodeCollector.submitQuadParticleGroup(this);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/renderer/state/level/QuadParticleRenderState$Storage.class */
    public static class Storage {
        private int capacity = 1024;
        private float[] floatValues = new float[12288];
        private int[] intValues = new int[2048];
        private int currentParticleIndex;

        private Storage() {
        }

        public void add(final float x, final float y, final float z, final float xRot, final float yRot, final float zRot, final float wRot, final float scale, final float u0, final float u1, final float v0, final float v1, final int color, final int lightCoords) {
            if (this.currentParticleIndex >= this.capacity) {
                grow();
            }
            int index = this.currentParticleIndex * 12;
            int index2 = index + 1;
            this.floatValues[index] = x;
            int index3 = index2 + 1;
            this.floatValues[index2] = y;
            int index4 = index3 + 1;
            this.floatValues[index3] = z;
            int index5 = index4 + 1;
            this.floatValues[index4] = xRot;
            int index6 = index5 + 1;
            this.floatValues[index5] = yRot;
            int index7 = index6 + 1;
            this.floatValues[index6] = zRot;
            int index8 = index7 + 1;
            this.floatValues[index7] = wRot;
            int index9 = index8 + 1;
            this.floatValues[index8] = scale;
            int index10 = index9 + 1;
            this.floatValues[index9] = u0;
            int index11 = index10 + 1;
            this.floatValues[index10] = u1;
            this.floatValues[index11] = v0;
            this.floatValues[index11 + 1] = v1;
            int index12 = this.currentParticleIndex * 2;
            this.intValues[index12] = color;
            this.intValues[index12 + 1] = lightCoords;
            this.currentParticleIndex++;
        }

        public void forEachParticle(final ParticleConsumer consumer) {
            for (int particleIndex = 0; particleIndex < this.currentParticleIndex; particleIndex++) {
                int floatIndex = particleIndex * 12;
                int intIndex = particleIndex * 2;
                int floatIndex2 = floatIndex + 1;
                float f = this.floatValues[floatIndex];
                int floatIndex3 = floatIndex2 + 1;
                float f2 = this.floatValues[floatIndex2];
                int floatIndex4 = floatIndex3 + 1;
                float f3 = this.floatValues[floatIndex3];
                int floatIndex5 = floatIndex4 + 1;
                float f4 = this.floatValues[floatIndex4];
                int floatIndex6 = floatIndex5 + 1;
                float f5 = this.floatValues[floatIndex5];
                int floatIndex7 = floatIndex6 + 1;
                float f6 = this.floatValues[floatIndex6];
                int floatIndex8 = floatIndex7 + 1;
                float f7 = this.floatValues[floatIndex7];
                int floatIndex9 = floatIndex8 + 1;
                float f8 = this.floatValues[floatIndex8];
                int floatIndex10 = floatIndex9 + 1;
                float f9 = this.floatValues[floatIndex9];
                int floatIndex11 = floatIndex10 + 1;
                consumer.consume(f, f2, f3, f4, f5, f6, f7, f8, f9, this.floatValues[floatIndex10], this.floatValues[floatIndex11], this.floatValues[floatIndex11 + 1], this.intValues[intIndex], this.intValues[intIndex + 1]);
            }
        }

        public void clear() {
            this.currentParticleIndex = 0;
        }

        private void grow() {
            this.capacity *= 2;
            this.floatValues = Arrays.copyOf(this.floatValues, this.capacity * 12);
            this.intValues = Arrays.copyOf(this.intValues, this.capacity * 2);
        }

        public int count() {
            return this.currentParticleIndex;
        }
    }
}
