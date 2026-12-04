package com.mojang.blaze3d.vertex;

import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.renderpearl.api.pipeline.IndexType;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.ArrayList;
import java.util.Iterator;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.util.ARGB;
import org.joml.Vector3fc;
import org.lwjgl.system.MemoryUtil;

/* loaded from: client (1).jar:com/mojang/blaze3d/vertex/SectionBufferBuilder.class */
public class SectionBufferBuilder {
    private static final int MAX_VERTEX_COUNT = 16777215;
    private static final int NO_QUAD = -1;
    private final ByteBufferBuilder buffer;
    private int vertices;
    private final ChunkSectionLayer layer;
    private final PrimitiveTopology primitiveTopology;
    private final Object2IntMap<BakedQuad> bakedQuadCache = new Object2IntOpenHashMap();
    private final ArrayList<BakedQuad> bakedQuads = new ArrayList<>();
    private boolean building = true;

    public SectionBufferBuilder(final ByteBufferBuilder buffer, final PrimitiveTopology primitiveTopology, final ChunkSectionLayer layer) {
        this.buffer = buffer;
        this.primitiveTopology = primitiveTopology;
        this.layer = layer;
        this.bakedQuadCache.defaultReturnValue(-1);
    }

    public MeshData build() {
        ensureBuilding();
        Iterator<BakedQuad> it = this.bakedQuads.iterator();
        while (it.hasNext()) {
            BakedQuad bakedQuad = it.next();
            writeBakedQuad(bakedQuad);
        }
        MeshData mesh = storeMesh();
        this.building = false;
        return mesh;
    }

    private void ensureBuilding() {
        if (!this.building) {
            throw new IllegalStateException("Not building!");
        }
    }

    private MeshData storeMesh() {
        ByteBufferBuilder.Result vertexBuffer;
        if (this.vertices == 0 || (vertexBuffer = this.buffer.build()) == null) {
            return null;
        }
        int indices = this.primitiveTopology.indexCount(this.vertices);
        IndexType indexType = IndexType.least(this.vertices);
        return new MeshData(vertexBuffer, new MeshData.DrawState(this.vertices, indices, this.primitiveTopology, indexType));
    }

    private int getOrRegisterBakedQuad(final BakedQuad quad) {
        int newQuadIndex = this.bakedQuads.size();
        int existingQuadIndex = this.bakedQuadCache.putIfAbsent(quad, newQuadIndex);
        if (existingQuadIndex != -1) {
            return existingQuadIndex;
        }
        this.bakedQuads.add(quad);
        return newQuadIndex;
    }

    public void addQuad(final float x, final float y, final float z, final BakedQuad quad, final QuadInstance instance) {
        int lightEmission = quad.materialInfo().lightEmission();
        int brightnessPacked = 0;
        long lightCoordsPacked = 0;
        for (int vertex = 0; vertex < 4; vertex++) {
            int light = instance.getLightCoordsWithEmission(vertex, lightEmission);
            long lightPackedRG8 = (light & 255) | ((light >>> 8) & 65280);
            long lightCoordShiftVal = 16 * vertex;
            lightCoordsPacked |= (lightPackedRG8 & 65535) << ((int) lightCoordShiftVal);
            int brightnessShiftVal = 8 * vertex;
            brightnessPacked |= (instance.getBrightness(vertex) & 255) << brightnessShiftVal;
        }
        addQuad(quad, x, y, z, instance.getColor(), brightnessPacked, lightCoordsPacked);
    }

    public void addFluidQuad(final float x, final float y, final float z, final BakedQuad quad, final int color, final int brightness, final int lightCoords) {
        int brightnessPacked = (brightness << 24) | (brightness << 16) | (brightness << 8) | brightness;
        long lightPackedRG8 = ((lightCoords & 255) | ((lightCoords >>> 8) & 65280)) & 65535;
        long lightCoordsPacked = (lightPackedRG8 << 48) | (lightPackedRG8 << 32) | (lightPackedRG8 << 16) | lightPackedRG8;
        addQuad(quad, x, y, z, color, brightnessPacked, lightCoordsPacked);
    }

    public static int packPositionChannel(final float f) {
        return (Math.round(f * 15.0f) + 7) & 255;
    }

    public static float unpackPositionChannel(final int x) {
        return ((x & 255) - 7) / 15.0f;
    }

    private void addQuad(final BakedQuad quad, final float x, final float y, final float z, final int color, final int brightnessPacked, final long lightCoordsPacked) {
        ensureBuilding();
        if (this.vertices >= MAX_VERTEX_COUNT) {
            throw new IllegalStateException("Trying to write too many vertices (>16777215) into BufferBuilder");
        }
        this.vertices += 4;
        int bakedQuadIndex = getOrRegisterBakedQuad(quad);
        long pointer = this.buffer.reserve(this.layer.vertexBufferFaceSize());
        int positionPacked = (packPositionChannel(z) << 16) | (packPositionChannel(y) << 8) | packPositionChannel(x);
        MemoryUtil.memPutInt(pointer + 0, positionPacked);
        int abgr = ARGB.toABGR(color);
        MemoryUtil.memPutInt(pointer + 5, abgr);
        MemoryUtil.memPutInt(pointer + 8, brightnessPacked);
        MemoryUtil.memPutLong(pointer + 12, lightCoordsPacked);
        MemoryUtil.memPutInt(pointer + 20, bakedQuadIndex);
    }

    private void writeBakedQuad(final BakedQuad bakedQuad) {
        ensureBuilding();
        long pointer = this.buffer.reserve(this.layer.vertexBufferBakedFaceSize());
        int vertexBufferBakedFaceCornerSize = this.layer.vertexBufferBakedFaceSize() / 4;
        for (int i = 0; i < 4; i++) {
            Vector3fc pos = bakedQuad.position(i);
            MemoryUtil.memPutFloat(pointer + 0, pos.x());
            MemoryUtil.memPutFloat(pointer + 4, pos.y());
            MemoryUtil.memPutFloat(pointer + 8, pos.z());
            MemoryUtil.memPutLong(pointer + 12, bakedQuad.packedUV(i));
            pointer += vertexBufferBakedFaceCornerSize;
        }
    }
}
