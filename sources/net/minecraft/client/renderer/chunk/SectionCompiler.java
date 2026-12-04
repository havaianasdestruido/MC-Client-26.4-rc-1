package net.minecraft.client.renderer.chunk;

import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.SectionBufferBuilder;
import com.mojang.blaze3d.vertex.VertexSorting;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.CrashReportUtil;
import net.minecraft.ReportedException;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.renderer.SectionBufferBuilderPack;
import net.minecraft.client.renderer.block.BlockModelLighter;
import net.minecraft.client.renderer.block.BlockQuadOutput;
import net.minecraft.client.renderer.block.BlockStateModelSet;
import net.minecraft.client.renderer.block.FluidRenderer;
import net.minecraft.client.renderer.block.FluidStateModelSet;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;

/* loaded from: client (1).jar:net/minecraft/client/renderer/chunk/SectionCompiler.class */
public class SectionCompiler {
    private final boolean ambientOcclusion;
    private final boolean cutoutLeaves;
    private final BlockStateModelSet blockModelSet;
    private final FluidStateModelSet fluidModelSet;
    private final BlockColors blockColors;

    public SectionCompiler(final boolean ambientOcclusion, final boolean cutoutLeaves, final BlockStateModelSet blockModelSet, final FluidStateModelSet fluidModelSet, final BlockColors blockColors) {
        this.ambientOcclusion = ambientOcclusion;
        this.cutoutLeaves = cutoutLeaves;
        this.blockModelSet = blockModelSet;
        this.fluidModelSet = fluidModelSet;
        this.blockColors = blockColors;
    }

    public Results compile(final SectionPos sectionPos, final RenderSectionRegion region, final VertexSorting vertexSorting, final SectionBufferBuilderPack builders) {
        BlockEntity blockEntity;
        Results results = new Results();
        BlockPos minPos = sectionPos.origin();
        BlockPos maxPos = minPos.offset(15, 15, 15);
        VisGraph visGraph = new VisGraph();
        BlockModelLighter.enableCaching();
        ModelBlockRenderer blockRenderer = new ModelBlockRenderer(this.ambientOcclusion, true, this.blockColors);
        FluidRenderer fluidRenderer = new FluidRenderer(this.fluidModelSet);
        Map<ChunkSectionLayer, SectionBufferBuilder> startedLayers = new EnumMap<>(ChunkSectionLayer.class);
        BlockQuadOutput quadOutput = x, y, z, quad, instance -> {
            ChunkSectionLayer layer = quad.materialInfo().layer();
            SectionBufferBuilder builder = getOrBeginLayer(startedLayers, builders, layer);
            builder.addQuad(x, y, z, quad, instance);
        };
        BlockQuadOutput opaqueQuadOutput = x2, y2, z2, quad2, instance2 -> {
            SectionBufferBuilder builder = getOrBeginLayer(startedLayers, builders, ChunkSectionLayer.SOLID);
            builder.addQuad(x2, y2, z2, quad2, instance2);
        };
        FluidRenderer.Output fluidOutput = layer, x3, y3, z3, quad3, color, brightness, lightCoords -> {
            SectionBufferBuilder builder = getOrBeginLayer(startedLayers, builders, layer);
            builder.addFluidQuad(x3, y3, z3, quad3, color, brightness, lightCoords);
        };
        for (BlockPos pos : BlockPos.betweenClosed(minPos, maxPos)) {
            BlockState blockState = region.getBlockState(pos);
            if (!blockState.isAir()) {
                try {
                    if (blockState.isSolidRender()) {
                        visGraph.setOpaque(pos);
                    }
                    if (blockState.hasBlockEntity() && (blockEntity = region.getBlockEntity(pos)) != null) {
                        handleBlockEntity(results, blockEntity);
                    }
                    FluidState fluidState = blockState.getFluidState();
                    if (!fluidState.isEmpty()) {
                        fluidRenderer.tesselate(region, pos, fluidOutput, blockState, fluidState);
                    }
                    if (blockState.getRenderShape() == RenderShape.MODEL) {
                        blockRenderer.tesselateBlock(ModelBlockRenderer.forceOpaque(this.cutoutLeaves, blockState) ? opaqueQuadOutput : quadOutput, SectionPos.sectionRelative(pos.getX()), SectionPos.sectionRelative(pos.getY()), SectionPos.sectionRelative(pos.getZ()), region, pos, blockState, this.blockModelSet.get(blockState), blockState.getSeed(pos));
                    }
                } catch (Throwable t) {
                    CrashReport report = CrashReport.forThrowable(t, "Tesselating block in world");
                    CrashReportCategory category = report.addCategory("Block being tesselated");
                    CrashReportUtil.populateBlockDetails(category, region, pos, blockState);
                    throw new ReportedException(report);
                }
            }
        }
        for (Map.Entry<ChunkSectionLayer, SectionBufferBuilder> entry : startedLayers.entrySet()) {
            ChunkSectionLayer layer2 = entry.getKey();
            SectionBufferBuilder builder = entry.getValue();
            MeshData mesh = builder.build();
            if (mesh != null) {
                if (layer2 == ChunkSectionLayer.TRANSLUCENT) {
                    results.transparencyState = mesh.sortQuads(builders.buffer(layer2), vertexSorting, layer2);
                }
                results.renderedLayers.put(layer2, mesh);
            }
        }
        BlockModelLighter.clearCache();
        results.visibilitySet = visGraph.resolve();
        return results;
    }

    private SectionBufferBuilder getOrBeginLayer(final Map<ChunkSectionLayer, SectionBufferBuilder> startedLayers, final SectionBufferBuilderPack buffers, final ChunkSectionLayer layer) {
        SectionBufferBuilder builder = startedLayers.get(layer);
        if (builder == null) {
            ByteBufferBuilder buffer = buffers.buffer(layer);
            builder = new SectionBufferBuilder(buffer, PrimitiveTopology.QUADS, layer);
            startedLayers.put(layer, builder);
        }
        return builder;
    }

    private <E extends BlockEntity> void handleBlockEntity(final Results results, final E blockEntity) {
        results.blockEntities.add(blockEntity);
    }

    /* loaded from: client (1).jar:net/minecraft/client/renderer/chunk/SectionCompiler$Results.class */
    public static final class Results {
        public final List<BlockEntity> blockEntities = new ArrayList();
        public final Map<ChunkSectionLayer, MeshData> renderedLayers = new EnumMap(ChunkSectionLayer.class);
        public VisibilitySet visibilitySet = new VisibilitySet();
        public MeshData.SortState transparencyState;

        public void release() {
            this.renderedLayers.values().forEach((v0) -> {
                v0.close();
            });
        }
    }
}
