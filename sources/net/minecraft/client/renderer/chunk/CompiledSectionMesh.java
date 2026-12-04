package net.minecraft.client.renderer.chunk;

import com.mojang.blaze3d.vertex.MeshData;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.client.renderer.chunk.SectionCompiler;
import net.minecraft.client.renderer.chunk.SectionMesh;
import net.minecraft.core.Direction;
import net.minecraft.util.Util;
import net.minecraft.world.level.block.entity.BlockEntity;

/* loaded from: client (1).jar:net/minecraft/client/renderer/chunk/CompiledSectionMesh.class */
public class CompiledSectionMesh implements SectionMesh {
    public static final SectionMesh UNCOMPILED = new SectionMesh() { // from class: net.minecraft.client.renderer.chunk.CompiledSectionMesh.1
        @Override // net.minecraft.client.renderer.chunk.SectionMesh
        public boolean facesCanSeeEachother(final Direction direction1, final Direction direction2) {
            return false;
        }
    };
    public static final SectionMesh EMPTY = new SectionMesh() { // from class: net.minecraft.client.renderer.chunk.CompiledSectionMesh.2
        @Override // net.minecraft.client.renderer.chunk.SectionMesh
        public boolean facesCanSeeEachother(final Direction direction1, final Direction direction2) {
            return true;
        }
    };
    private final List<BlockEntity> renderableBlockEntities;
    private final VisibilitySet visibilitySet;
    private final MeshData.SortState transparencyState;
    private TranslucencyPointOfView translucencyPointOfView;
    private final Map<ChunkSectionLayer, SectionMesh.SectionDraw> draws = new EnumMap(ChunkSectionLayer.class);
    private final Map<ChunkSectionLayer, AtomicBoolean> vertexBufferUploaded = Util.makeEnumMap(ChunkSectionLayer.class, layer -> {
        return new AtomicBoolean();
    });
    private final Map<ChunkSectionLayer, AtomicBoolean> indexBufferUploaded = Util.makeEnumMap(ChunkSectionLayer.class, layer -> {
        return new AtomicBoolean();
    });
    private final long compileTaskStartTimeNs;

    public CompiledSectionMesh(final TranslucencyPointOfView translucencyPointOfView, final SectionCompiler.Results results, final long compileTaskStartTimeNs) {
        this.translucencyPointOfView = translucencyPointOfView;
        this.visibilitySet = results.visibilitySet;
        this.renderableBlockEntities = results.blockEntities;
        this.transparencyState = results.transparencyState;
        results.renderedLayers.forEach(layer, mesh -> {
            this.draws.put(layer, new SectionMesh.SectionDraw(mesh.drawState().indexCount(), mesh.drawState().indexType(), mesh.indexBuffer() != null));
        });
        this.compileTaskStartTimeNs = compileTaskStartTimeNs;
    }

    public void setTranslucencyPointOfView(final TranslucencyPointOfView translucencyPointOfView) {
        this.translucencyPointOfView = translucencyPointOfView;
    }

    @Override // net.minecraft.client.renderer.chunk.SectionMesh
    public boolean isDifferentPointOfView(final TranslucencyPointOfView pointOfView) {
        return !pointOfView.equals(this.translucencyPointOfView);
    }

    @Override // net.minecraft.client.renderer.chunk.SectionMesh
    public boolean hasRenderableLayers() {
        return !this.draws.isEmpty();
    }

    @Override // net.minecraft.client.renderer.chunk.SectionMesh
    public boolean isEmpty(final ChunkSectionLayer layer) {
        return !this.draws.containsKey(layer);
    }

    @Override // net.minecraft.client.renderer.chunk.SectionMesh
    public List<BlockEntity> getRenderableBlockEntities() {
        return this.renderableBlockEntities;
    }

    @Override // net.minecraft.client.renderer.chunk.SectionMesh
    public boolean facesCanSeeEachother(final Direction direction1, final Direction direction2) {
        return this.visibilitySet.visibilityBetween(direction1, direction2);
    }

    @Override // net.minecraft.client.renderer.chunk.SectionMesh
    public SectionMesh.SectionDraw getSectionDraw(final ChunkSectionLayer layer) {
        return this.draws.get(layer);
    }

    @Override // net.minecraft.client.renderer.chunk.SectionMesh
    public long getCompileTaskStartTime() {
        return this.compileTaskStartTimeNs;
    }

    public boolean isVertexBufferUploaded(final ChunkSectionLayer layer) {
        return this.vertexBufferUploaded.get(layer).get();
    }

    public boolean isIndexBufferUploaded(final ChunkSectionLayer layer) {
        return this.indexBufferUploaded.get(layer).get();
    }

    public void setVertexBufferUploaded(final ChunkSectionLayer layer) {
        this.vertexBufferUploaded.get(layer).set(true);
    }

    public void setIndexBufferUploaded(final ChunkSectionLayer layer) {
        this.indexBufferUploaded.get(layer).set(true);
    }

    @Override // net.minecraft.client.renderer.chunk.SectionMesh
    public boolean hasTranslucentGeometry() {
        return this.draws.containsKey(ChunkSectionLayer.TRANSLUCENT);
    }

    public MeshData.SortState getTransparencyState() {
        return this.transparencyState;
    }

    @Override // net.minecraft.client.renderer.chunk.SectionMesh, java.lang.AutoCloseable
    public void close() {
        this.draws.clear();
        this.vertexBufferUploaded.clear();
        this.indexBufferUploaded.clear();
    }
}
