package net.minecraft.world.level.levelgen;

import com.google.common.annotations.VisibleForTesting;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Interval;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.levelgen.densityfunction.DensityBuffer;
import net.minecraft.world.level.levelgen.densityfunction.DensitySampler;
import net.minecraft.world.level.levelgen.densityfunction.DensityVolume;
import net.minecraft.world.level.levelgen.densityfunction.SamplerContext;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.TerrainAdjustment;
import net.minecraft.world.level.levelgen.structure.pools.JigsawJunction;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/Beardifier.class */
public class Beardifier implements DensitySampler {
    public static final int BEARD_KERNEL_RADIUS = 12;
    private static final int BEARD_KERNEL_SIZE = 24;
    private static final float MAX_BURY_DISTANCE = 6.0f;
    private final List<Rigid> pieces;
    private final List<JigsawJunction> junctions;
    private final BoundingBox affectedBox;
    public static final Interval RANGE = Interval.INFINITE;
    public static final ContextKey<Beardifier> CONTEXT_KEY = ContextKey.vanilla("beardifier");
    private static final float[] BEARD_KERNEL = (float[]) Util.make(new float[13824], kernel -> {
        for (int zi = 0; zi < 24; zi++) {
            for (int xi = 0; xi < 24; xi++) {
                for (int yi = 0; yi < 24; yi++) {
                    kernel[(zi * 24 * 24) + (xi * 24) + yi] = (float) computeBeardContribution(xi - 12, yi - 12, zi - 12);
                }
            }
        }
    });
    public static final Beardifier EMPTY = new Beardifier(List.of(), List.of(), null);

    @VisibleForTesting
    /* loaded from: client (1).jar:net/minecraft/world/level/levelgen/Beardifier$Rigid.class */
    public static final class Rigid extends Record {
        private final BoundingBox box;
        private final TerrainAdjustment terrainAdjustment;
        private final int groundLevelDelta;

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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.levelgen.Beardifier.Rigid.toString():java.lang.String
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.levelgen.Beardifier.Rigid.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.levelgen.Beardifier.Rigid.hashCode():int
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.levelgen.Beardifier.Rigid.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.world.level.levelgen.Beardifier.Rigid.equals(java.lang.Object):boolean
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.levelgen.Beardifier.Rigid.equals(java.lang.Object):boolean");
        }

        public BoundingBox box() {
            return this.box;
        }

        public TerrainAdjustment terrainAdjustment() {
            return this.terrainAdjustment;
        }

        public int groundLevelDelta() {
            return this.groundLevelDelta;
        }

        public Rigid(BoundingBox box, TerrainAdjustment terrainAdjustment, int groundLevelDelta) {
            this.box = box;
            this.terrainAdjustment = terrainAdjustment;
            this.groundLevelDelta = groundLevelDelta;
        }
    }

    public static Beardifier forStructuresInChunk(final StructureManager structureManager, final ChunkPos chunkPos) {
        List<StructureStart> structureStarts = structureManager.startsForStructure(chunkPos.x(), chunkPos.z(), s -> {
            return s.terrainAdaptation() != TerrainAdjustment.NONE;
        });
        if (structureStarts.isEmpty()) {
            return EMPTY;
        }
        int chunkStartBlockX = chunkPos.getMinBlockX();
        int chunkStartBlockZ = chunkPos.getMinBlockZ();
        List<Rigid> rigids = new ArrayList<>();
        List<JigsawJunction> junctions = new ArrayList<>();
        BoundingBox anyPieceBoundingBox = null;
        for (StructureStart start : structureStarts) {
            TerrainAdjustment terrainAdjustment = start.getStructure().terrainAdaptation();
            for (StructurePiece piece : start.getPieces()) {
                if (piece.isCloseToChunk(chunkPos, 12)) {
                    if (piece instanceof PoolElementStructurePiece) {
                        PoolElementStructurePiece poolPiece = (PoolElementStructurePiece) piece;
                        StructureTemplatePool.Projection projection = poolPiece.getElement().getProjection();
                        if (projection == StructureTemplatePool.Projection.RIGID) {
                            rigids.add(new Rigid(poolPiece.getBoundingBox(), terrainAdjustment, poolPiece.getGroundLevelDelta()));
                            anyPieceBoundingBox = includeBoundingBox(anyPieceBoundingBox, piece.getBoundingBox());
                        }
                        for (JigsawJunction junction : poolPiece.getJunctions()) {
                            int junctionX = junction.getSourceX();
                            int junctionZ = junction.getSourceZ();
                            if (junctionX > chunkStartBlockX - 12 && junctionZ > chunkStartBlockZ - 12 && junctionX < chunkStartBlockX + 15 + 12 && junctionZ < chunkStartBlockZ + 15 + 12) {
                                junctions.add(junction);
                                BoundingBox junctionBox = new BoundingBox(new BlockPos(junctionX, junction.getSourceGroundY(), junctionZ));
                                anyPieceBoundingBox = includeBoundingBox(anyPieceBoundingBox, junctionBox);
                            }
                        }
                    } else {
                        rigids.add(new Rigid(piece.getBoundingBox(), terrainAdjustment, 0));
                        anyPieceBoundingBox = includeBoundingBox(anyPieceBoundingBox, piece.getBoundingBox());
                    }
                }
            }
        }
        if (anyPieceBoundingBox == null) {
            return EMPTY;
        }
        BoundingBox affectedBox = anyPieceBoundingBox.inflatedBy(24);
        return new Beardifier(List.copyOf(rigids), List.copyOf(junctions), affectedBox);
    }

    private static BoundingBox includeBoundingBox(final BoundingBox encompassingBox, final BoundingBox newBox) {
        if (encompassingBox == null) {
            return newBox;
        }
        return BoundingBox.encapsulating(encompassingBox, newBox);
    }

    @VisibleForTesting
    public Beardifier(final List<Rigid> pieces, final List<JigsawJunction> junctions, final BoundingBox affectedBox) {
        this.pieces = pieces;
        this.junctions = junctions;
        this.affectedBox = affectedBox;
    }

    @Override // net.minecraft.world.level.levelgen.densityfunction.DensitySampler
    public void sampleVolume(final SamplerContext context, final DensityBuffer outputBuffer, final DensityVolume volume) {
        outputBuffer.fill(0.0f);
        if (this.affectedBox == null || !volume.intersects(this.affectedBox)) {
            return;
        }
        int minX = Math.floorDiv(Math.max(0, this.affectedBox.minX() - volume.minBlockX()), volume.stepBlockX());
        int minY = Math.floorDiv(Math.max(0, this.affectedBox.minY() - volume.minBlockY()), volume.stepBlockY());
        int minZ = Math.floorDiv(Math.max(0, this.affectedBox.minZ() - volume.minBlockZ()), volume.stepBlockZ());
        int maxX = Math.min(volume.sizeX() - 1, Math.floorDiv(this.affectedBox.maxX() - volume.minBlockX(), volume.stepBlockX()));
        int maxY = Math.min(volume.sizeY() - 1, Math.floorDiv(this.affectedBox.maxY() - volume.minBlockY(), volume.stepBlockY()));
        int maxZ = Math.min(volume.sizeZ() - 1, Math.floorDiv(this.affectedBox.maxZ() - volume.minBlockZ(), volume.stepBlockZ()));
        for (int x = minX; x <= maxX; x++) {
            int blockX = volume.blockX(x);
            for (int z = minZ; z <= maxZ; z++) {
                int blockZ = volume.blockZ(z);
                for (int y = minY; y <= maxY; y++) {
                    int index = volume.indexUnchecked(x, y, z);
                    int blockY = volume.blockY(y);
                    outputBuffer.set(index, sampleValueUnchecked(blockX, blockY, blockZ));
                }
            }
        }
    }

    @Override // net.minecraft.world.level.levelgen.densityfunction.DensitySampler
    public float sampleValue(final SamplerContext context, final int blockX, final int blockY, final int blockZ) {
        if (this.affectedBox == null || !this.affectedBox.isInside(blockX, blockY, blockZ)) {
            return 0.0f;
        }
        return sampleValueUnchecked(blockX, blockY, blockZ);
    }

    private float sampleValueUnchecked(final int blockX, final int blockY, final int blockZ) {
        int max;
        float buryContribution;
        float noiseValue = 0.0f;
        int piecesSize = this.pieces.size();
        for (int i = 0; i < piecesSize; i++) {
            Rigid rigid = this.pieces.get(i);
            BoundingBox box = rigid.box();
            int groundLevelDelta = rigid.groundLevelDelta();
            int dx = Math.max(0, Math.max(box.minX() - blockX, blockX - box.maxX()));
            int dz = Math.max(0, Math.max(box.minZ() - blockZ, blockZ - box.maxZ()));
            int groundY = box.minY() + groundLevelDelta;
            int dyToGround = blockY - groundY;
            switch (rigid.terrainAdjustment()) {
                case NONE:
                    max = 0;
                    break;
                case BURY:
                case BEARD_THIN:
                    max = dyToGround;
                    break;
                case BEARD_BOX:
                    max = Math.max(0, Math.max(groundY - blockY, blockY - box.maxY()));
                    break;
                case ENCAPSULATE:
                    max = Math.max(0, Math.max(box.minY() - blockY, blockY - box.maxY()));
                    break;
                default:
                    throw new MatchException((String) null, (Throwable) null);
            }
            int dy = max;
            float f = noiseValue;
            switch (rigid.terrainAdjustment()) {
                case NONE:
                    buryContribution = 0.0f;
                    break;
                case BURY:
                    buryContribution = getBuryContribution(dx, dy / 2.0f, dz);
                    break;
                case BEARD_THIN:
                case BEARD_BOX:
                    buryContribution = getBeardContribution(dx, dy, dz, dyToGround) * 0.8f;
                    break;
                case ENCAPSULATE:
                    buryContribution = getBuryContribution(dx / 2.0f, dy / 2.0f, dz / 2.0f) * 0.8f;
                    break;
                default:
                    throw new MatchException((String) null, (Throwable) null);
            }
            noiseValue = f + buryContribution;
        }
        int junctionsSize = this.junctions.size();
        for (int i2 = 0; i2 < junctionsSize; i2++) {
            JigsawJunction junction = this.junctions.get(i2);
            int dx2 = blockX - junction.getSourceX();
            int dy2 = blockY - junction.getSourceGroundY();
            noiseValue += getBeardContribution(dx2, dy2, blockZ - junction.getSourceZ(), dy2) * 0.4f;
        }
        return noiseValue;
    }

    private static float getBuryContribution(final float dx, final float dy, final float dz) {
        float distanceSq = Mth.lengthSquared(dx, dy, dz);
        if (distanceSq >= 36.0f) {
            return 0.0f;
        }
        return 1.0f - (Mth.sqrt(distanceSq) / 6.0f);
    }

    private static float getBeardContribution(final int dx, final int dy, final int dz, final int yToGround) {
        int xi = dx + 12;
        int yi = dy + 12;
        int zi = dz + 12;
        if (!isInKernelRange(xi) || !isInKernelRange(yi) || !isInKernelRange(zi)) {
            return 0.0f;
        }
        float dyWithOffset = yToGround + 0.5f;
        float distanceSqr = Mth.lengthSquared(dx, dyWithOffset, dz);
        float value = ((-dyWithOffset) * ((float) Mth.fastInvSqrt(distanceSqr / 2.0f))) / 2.0f;
        return value * BEARD_KERNEL[(zi * 24 * 24) + (xi * 24) + yi];
    }

    private static boolean isInKernelRange(final int xi) {
        return xi >= 0 && xi < 24;
    }

    private static double computeBeardContribution(final int dx, final int dy, final int dz) {
        return computeBeardContribution(dx, dy + 0.5d, dz);
    }

    private static double computeBeardContribution(final int dx, final double dy, final int dz) {
        double distanceSqr = Mth.lengthSquared(dx, dy, dz);
        double pieceWeight = Math.pow(2.718281828459045d, (-distanceSqr) / 16.0d);
        return pieceWeight;
    }
}
