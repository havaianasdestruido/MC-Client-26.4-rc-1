package net.minecraft.client.renderer.chunk;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.Transparency;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.Locale;
import net.minecraft.client.renderer.oit.OitStage;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.pipeline.variant.TerrainRenderPipelineVariant;
import net.minecraft.client.renderer.rendertype.RenderType;

/* loaded from: client (1).jar:net/minecraft/client/renderer/chunk/ChunkSectionLayer.class */
public enum ChunkSectionLayer {
    SOLID(TerrainRenderPipelineVariant.SOLID, 4194304, false),
    CUTOUT(TerrainRenderPipelineVariant.CUTOUT, 4194304, false),
    TRANSLUCENT(TerrainRenderPipelineVariant.TRANSLUCENT, RenderType.SMALL_BUFFER_SIZE, true);
    
    private final TerrainRenderPipelineVariant variant;
    private VertexFormat vertexFormat;
    private final int bufferSize;
    private final boolean translucent;
    private final String label = toString().toLowerCase(Locale.ROOT);

    ChunkSectionLayer(final TerrainRenderPipelineVariant variant, final int bufferSize, final boolean translucent) {
        this.variant = variant;
        this.bufferSize = bufferSize;
        this.translucent = translucent;
    }

    public static ChunkSectionLayer byTransparency(final Transparency transparency) {
        if (transparency.hasTranslucent()) {
            return TRANSLUCENT;
        }
        if (transparency.hasTransparent()) {
            return CUTOUT;
        }
        return SOLID;
    }

    public RenderPipeline pipeline(final boolean multiDraw, final boolean improvedFog, final boolean cloudsInFog, final boolean wireframe, final OitStage oitStage, final boolean hasWaterMask) {
        return RenderPipelines.terrain(new RenderPipelines.TerrainParameters(this.variant, improvedFog, cloudsInFog, multiDraw, wireframe, oitStage, hasWaterMask));
    }

    public int bufferSize() {
        return this.bufferSize;
    }

    public String label() {
        return this.label;
    }

    public boolean translucent() {
        return this.translucent;
    }

    public int vertexBufferFaceSize() {
        return this.variant.vertexFaceSize();
    }

    public int vertexBufferBakedFaceSize() {
        return this.variant.vertexBakedFaceSize();
    }
}
