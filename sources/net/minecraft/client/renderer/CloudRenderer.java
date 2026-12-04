package net.minecraft.client.renderer;

import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.buffers.Std140SizeCalculator;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.util.Optional;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.level.lighting.ChunkSkyLightSources;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/client/renderer/CloudRenderer.class */
public class CloudRenderer extends SimplePreparableReloadListener<Optional<TextureData>> implements AutoCloseable {
    private static final int FLAG_INSIDE_FACE = 16;
    private static final int FLAG_USE_TOP_COLOR = 32;
    private static final float CELL_SIZE_IN_BLOCKS = 12.0f;
    private static final int TICKS_PER_CELL = 400;
    private static final float BLOCKS_PER_SECOND = 0.6f;
    private static final int UBO_SIZE = new Std140SizeCalculator().putVec4().putVec3().putVec3().get();
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Identifier TEXTURE_LOCATION = Identifier.withDefaultNamespace("textures/environment/clouds.png");
    private static final long EMPTY_CELL = 0;
    private static final int COLOR_OFFSET = 4;
    private static final int NORTH_OFFSET = 3;
    private static final int EAST_OFFSET = 2;
    private static final int SOUTH_OFFSET = 1;
    private static final int WEST_OFFSET = 0;
    private CloudStatus prevCloudStatus;
    private TextureData texture;
    private MappableRingBuffer utb;
    private boolean needsRebuild = true;
    private int prevCellX = ChunkSkyLightSources.NEGATIVE_INFINITY;
    private int prevCellZ = ChunkSkyLightSources.NEGATIVE_INFINITY;
    private RelativeCameraPos prevRelativeCameraPos = RelativeCameraPos.INSIDE_CLOUDS;
    private int quadCount = 0;
    private final MappableRingBuffer ubo = new MappableRingBuffer(() -> {
        return "Cloud UBO";
    }, 130, UBO_SIZE);

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/renderer/CloudRenderer$RelativeCameraPos.class */
    public enum RelativeCameraPos {
        ABOVE_CLOUDS,
        INSIDE_CLOUDS,
        BELOW_CLOUDS
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Can't rename method to resolve collision */
    @Override // net.minecraft.server.packs.resources.SimplePreparableReloadListener
    public Optional<TextureData> prepare(final ResourceManager manager, final ProfilerFiller profiler) {
        try {
            InputStream input = manager.open(TEXTURE_LOCATION);
            NativeImage texture = NativeImage.read(input);
            try {
                int width = texture.getWidth();
                int height = texture.getHeight();
                long[] cells = new long[width * height];
                for (int y = 0; y < height; y++) {
                    for (int x = 0; x < width; x++) {
                        int color = texture.getPixel(x, y);
                        if (isCellEmpty(color)) {
                            cells[x + (y * width)] = 0;
                        } else {
                            boolean north = isCellEmpty(texture.getPixel(x, Math.floorMod(y - 1, height)));
                            boolean east = isCellEmpty(texture.getPixel(Math.floorMod(x + 1, height), y));
                            boolean south = isCellEmpty(texture.getPixel(x, Math.floorMod(y + 1, height)));
                            boolean west = isCellEmpty(texture.getPixel(Math.floorMod(x - 1, height), y));
                            cells[x + (y * width)] = packCellData(color, north, east, south, west);
                        }
                    }
                }
                Optional<TextureData> of = Optional.of(new TextureData(cells, width, height));
                if (texture != null) {
                    texture.close();
                }
                if (input != null) {
                    input.close();
                }
                return of;
            } catch (Throwable th) {
                if (texture != null) {
                    try {
                        texture.close();
                    } catch (Throwable th2) {
                        th.addSuppressed(th2);
                    }
                }
                throw th;
            }
        } catch (IOException e) {
            LOGGER.error("Failed to load cloud texture", e);
            return Optional.empty();
        }
    }

    private static int getSizeForCloudDistance(final int radiusCells) {
        int maxCells = (((radiusCells + 1) * 2) * ((radiusCells + 1) * 2)) / 2;
        int maxFaces = (maxCells * 4) + 54;
        return maxFaces * 3;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.server.packs.resources.SimplePreparableReloadListener
    public void apply(final Optional<TextureData> preparations, final ResourceManager manager, final ProfilerFiller profiler) {
        this.texture = preparations.orElse(null);
        this.needsRebuild = true;
    }

    private static boolean isCellEmpty(final int color) {
        return ARGB.alpha(color) < 10;
    }

    private static long packCellData(final int color, final boolean north, final boolean east, final boolean south, final boolean west) {
        return (color << 4) | ((north ? 1 : 0) << 3) | ((east ? 1 : 0) << 2) | ((south ? 1 : 0) << 1) | ((west ? 1 : 0) << 0);
    }

    private static boolean isNorthEmpty(final long cellData) {
        return ((cellData >> 3) & 1) != 0;
    }

    private static boolean isEastEmpty(final long cellData) {
        return ((cellData >> 2) & 1) != 0;
    }

    private static boolean isSouthEmpty(final long cellData) {
        return ((cellData >> 1) & 1) != 0;
    }

    private static boolean isWestEmpty(final long cellData) {
        return ((cellData >> 0) & 1) != 0;
    }

    public void prepare(final int color, final CloudStatus cloudStatus, final float bottomY, final int range, final Vec3 cameraPosition, final long gameTime, final float partialTicks) {
        RelativeCameraPos relativeCameraPos;
        GpuBufferSlice.MappedView view;
        if (this.texture == null) {
            return;
        }
        int radiusBlocks = range * 16;
        int radiusCells = Mth.ceil(radiusBlocks / CELL_SIZE_IN_BLOCKS);
        int utbSize = getSizeForCloudDistance(radiusCells);
        if (this.utb == null || this.utb.currentBuffer().size() != utbSize) {
            if (this.utb != null) {
                this.utb.close();
            }
            this.utb = new MappableRingBuffer(() -> {
                return "Cloud UTB";
            }, 258, utbSize);
        }
        float relativeBottomY = (float) (bottomY - cameraPosition.y);
        float relativeTopY = relativeBottomY + 4.0f;
        if (relativeTopY < 0.0f) {
            relativeCameraPos = RelativeCameraPos.ABOVE_CLOUDS;
        } else if (relativeBottomY > 0.0f) {
            relativeCameraPos = RelativeCameraPos.BELOW_CLOUDS;
        } else {
            relativeCameraPos = RelativeCameraPos.INSIDE_CLOUDS;
        }
        float cloudOffset = ((float) (gameTime % (this.texture.width * 400))) + partialTicks;
        double cloudX = cameraPosition.x + (cloudOffset * 0.030000001f);
        double cloudZ = cameraPosition.z + 3.9600000381469727d;
        double textureWidthBlocks = this.texture.width * 12.0d;
        double textureHeightBlocks = this.texture.height * 12.0d;
        double cloudX2 = cloudX - (Mth.floor(cloudX / textureWidthBlocks) * textureWidthBlocks);
        double cloudZ2 = cloudZ - (Mth.floor(cloudZ / textureHeightBlocks) * textureHeightBlocks);
        int cellX = Mth.floor(cloudX2 / 12.0d);
        int cellZ = Mth.floor(cloudZ2 / 12.0d);
        float xInCell = (float) (cloudX2 - (cellX * CELL_SIZE_IN_BLOCKS));
        float zInCell = (float) (cloudZ2 - (cellZ * CELL_SIZE_IN_BLOCKS));
        boolean fancyClouds = cloudStatus == CloudStatus.FANCY;
        if (this.needsRebuild || cellX != this.prevCellX || cellZ != this.prevCellZ || relativeCameraPos != this.prevRelativeCameraPos || cloudStatus != this.prevCloudStatus) {
            this.needsRebuild = false;
            this.prevCellX = cellX;
            this.prevCellZ = cellZ;
            this.prevRelativeCameraPos = relativeCameraPos;
            this.prevCloudStatus = cloudStatus;
            this.utb.rotate();
            view = this.utb.currentBuffer().map(false, true);
            try {
                buildMesh(relativeCameraPos, view.data(), cellX, cellZ, fancyClouds, radiusCells);
                this.quadCount = view.data().position() / 3;
                if (view != null) {
                    view.close();
                }
            } finally {
            }
        }
        if (this.quadCount == 0) {
            return;
        }
        RenderSystem.AutoStorageIndexBuffer indices = RenderSystem.getSequentialBuffer(PrimitiveTopology.QUADS);
        indices.requestIndexCount(6 * this.quadCount);
        view = this.ubo.currentBuffer().map(false, true);
        try {
            Std140Builder.intoBuffer(view.data()).putVec4(ARGB.vector4fFromARGB32(color)).putVec3(-xInCell, relativeBottomY, -zInCell).putVec3(CELL_SIZE_IN_BLOCKS, 4.0f, CELL_SIZE_IN_BLOCKS);
            if (view != null) {
                view.close();
            }
        } finally {
        }
    }

    public void render(final CloudStatus cloudStatus, final RenderPass renderPass) {
        if (this.texture == null || this.quadCount == 0) {
            return;
        }
        RenderPipeline renderPipeline = RenderPipelines.clouds(new RenderPipelines.CloudParameters(cloudStatus == CloudStatus.FANCY));
        renderPass.pushDebugGroup(() -> {
            return "Clouds";
        });
        RenderSystem.bindDefaultUniforms(renderPass);
        render(renderPass, renderPipeline);
        renderPass.popDebugGroup();
    }

    private void render(final RenderPass renderPass, final RenderPipeline renderPipeline) {
        GpuBufferSlice dynamicTransforms = RenderSystem.getDynamicUniforms().writeTransform(RenderSystem.getModelViewMatrixCopy());
        RenderSystem.AutoStorageIndexBuffer indices = RenderSystem.getSequentialBuffer(PrimitiveTopology.QUADS);
        GpuBuffer indexBuffer = indices.getBuffer();
        renderPass.setPipeline(RenderSystem.getCompiledPipeline(renderPipeline, renderPass.activeSubpass()));
        renderPass.setUniform("DynamicTransforms", dynamicTransforms);
        renderPass.setIndexBuffer(indexBuffer, indices.type());
        renderPass.setVertexBuffer(0, null);
        renderPass.setUniform("CloudInfo", this.ubo.currentBuffer());
        renderPass.setUniform("CloudFaces", this.utb.currentBuffer());
        renderPass.drawIndexed(6 * this.quadCount, 1, 0, 0, 0);
    }

    private void buildMesh(final RelativeCameraPos relativePos, final ByteBuffer faceBuffer, final int centerCellX, final int centerCellZ, final boolean extrude, final int radiusCells) {
        if (this.texture == null) {
            return;
        }
        long[] cells = this.texture.cells;
        int textureWidth = this.texture.width;
        int textureHeight = this.texture.height;
        for (int ring = 0; ring <= 2 * radiusCells; ring++) {
            for (int relativeCellX = -ring; relativeCellX <= ring; relativeCellX++) {
                int relativeCellZ = ring - Math.abs(relativeCellX);
                if (relativeCellZ >= 0 && relativeCellZ <= radiusCells && (relativeCellX * relativeCellX) + (relativeCellZ * relativeCellZ) <= radiusCells * radiusCells) {
                    if (relativeCellZ != 0) {
                        tryBuildCell(relativePos, faceBuffer, centerCellX, centerCellZ, extrude, relativeCellX, textureWidth, -relativeCellZ, textureHeight, cells);
                    }
                    tryBuildCell(relativePos, faceBuffer, centerCellX, centerCellZ, extrude, relativeCellX, textureWidth, relativeCellZ, textureHeight, cells);
                }
            }
        }
    }

    private void tryBuildCell(final RelativeCameraPos relativePos, final ByteBuffer faceBuffer, final int cellX, final int cellZ, final boolean extrude, final int relativeCellX, final int textureWidth, final int relativeCellZ, final int textureHeight, final long[] cells) {
        int indexX = Math.floorMod(cellX + relativeCellX, textureWidth);
        int indexY = Math.floorMod(cellZ + relativeCellZ, textureHeight);
        long cellData = cells[indexX + (indexY * textureWidth)];
        if (cellData == 0) {
            return;
        }
        if (extrude) {
            buildExtrudedCell(relativePos, faceBuffer, relativeCellX, relativeCellZ, cellData);
        } else {
            buildFlatCell(faceBuffer, relativeCellX, relativeCellZ);
        }
    }

    private void buildFlatCell(final ByteBuffer faceBuffer, final int x, final int z) {
        encodeFace(faceBuffer, x, z, Direction.DOWN, 32);
    }

    private void encodeFace(final ByteBuffer faceBuffer, final int x, final int z, final Direction direction, final int flags) {
        int dirAndFlags = direction.get3DDataValue() | flags;
        faceBuffer.put((byte) (x >> 1)).put((byte) (z >> 1)).put((byte) (dirAndFlags | ((x & 1) << 7) | ((z & 1) << 6)));
    }

    private void buildExtrudedCell(final RelativeCameraPos relativePos, final ByteBuffer faceBuffer, final int x, final int z, final long cellData) {
        Direction[] values;
        if (relativePos != RelativeCameraPos.BELOW_CLOUDS) {
            encodeFace(faceBuffer, x, z, Direction.UP, 0);
        }
        if (relativePos != RelativeCameraPos.ABOVE_CLOUDS) {
            encodeFace(faceBuffer, x, z, Direction.DOWN, 0);
        }
        if (isNorthEmpty(cellData) && z > 0) {
            encodeFace(faceBuffer, x, z, Direction.NORTH, 0);
        }
        if (isSouthEmpty(cellData) && z < 0) {
            encodeFace(faceBuffer, x, z, Direction.SOUTH, 0);
        }
        if (isWestEmpty(cellData) && x > 0) {
            encodeFace(faceBuffer, x, z, Direction.WEST, 0);
        }
        if (isEastEmpty(cellData) && x < 0) {
            encodeFace(faceBuffer, x, z, Direction.EAST, 0);
        }
        boolean addInteriorFaces = Math.abs(x) <= 1 && Math.abs(z) <= 1;
        if (addInteriorFaces) {
            for (Direction direction : Direction.values()) {
                encodeFace(faceBuffer, x, z, direction, 16);
            }
        }
    }

    public void markForRebuild() {
        this.needsRebuild = true;
    }

    public void endFrame() {
        this.ubo.rotate();
    }

    @Override // java.lang.AutoCloseable
    public void close() {
        this.ubo.close();
        if (this.utb != null) {
            this.utb.close();
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/renderer/CloudRenderer$TextureData.class */
    public static final class TextureData extends Record {
        private final long[] cells;
        private final int width;
        private final int height;

        /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.renderer.CloudRenderer.TextureData.toString():java.lang.String
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:115)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final java.lang.String toString() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.renderer.CloudRenderer.TextureData.toString():java.lang.String");
        }

        /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.renderer.CloudRenderer.TextureData.hashCode():int
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:115)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final int hashCode() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.renderer.CloudRenderer.TextureData.hashCode():int");
        }

        /*  JADX ERROR: Dependency scan failed at insn: 0x0002: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.client.renderer.CloudRenderer.TextureData.equals(java.lang.Object):boolean
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:115)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final boolean equals(java.lang.Object r4) {
            /*
                r3 = this;
                r0 = r3
                r1 = r4
                // decode failed: Can't encode constant CLASS as encoded value
                r2 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.renderer.CloudRenderer.TextureData.equals(java.lang.Object):boolean");
        }

        public TextureData(long[] cells, int width, int height) {
            this.cells = cells;
            this.width = width;
            this.height = height;
        }

        public long[] cells() {
            return this.cells;
        }

        public int width() {
            return this.width;
        }

        public int height() {
            return this.height;
        }
    }
}
