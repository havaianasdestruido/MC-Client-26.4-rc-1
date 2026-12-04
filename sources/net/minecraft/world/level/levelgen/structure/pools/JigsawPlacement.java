package net.minecraft.world.level.levelgen.structure.pools;

import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.Pools;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.util.SequencedPriorityIterator;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.block.JigsawBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.densityfunction.SamplerContext;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.PiecesContainer;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.pools.alias.PoolAliasLookup;
import net.minecraft.world.level.levelgen.structure.structures.JigsawStructure;
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.apache.commons.lang3.mutable.MutableObject;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/structure/pools/JigsawPlacement.class */
public class JigsawPlacement {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int UNSET_HEIGHT = Integer.MIN_VALUE;

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/world/level/levelgen/structure/pools/JigsawPlacement$PieceState.class */
    public static final class PieceState extends Record {
        private final PoolElementStructurePiece piece;
        private final MutableObject<VoxelShape> free;
        private final int depth;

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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.levelgen.structure.pools.JigsawPlacement.PieceState.toString():java.lang.String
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
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.levelgen.structure.pools.JigsawPlacement.PieceState.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.levelgen.structure.pools.JigsawPlacement.PieceState.hashCode():int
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
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.levelgen.structure.pools.JigsawPlacement.PieceState.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.world.level.levelgen.structure.pools.JigsawPlacement.PieceState.equals(java.lang.Object):boolean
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
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.levelgen.structure.pools.JigsawPlacement.PieceState.equals(java.lang.Object):boolean");
        }

        private PieceState(PoolElementStructurePiece piece, MutableObject<VoxelShape> free, int depth) {
            this.piece = piece;
            this.free = free;
            this.depth = depth;
        }

        public PoolElementStructurePiece piece() {
            return this.piece;
        }

        public MutableObject<VoxelShape> free() {
            return this.free;
        }

        public int depth() {
            return this.depth;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/world/level/levelgen/structure/pools/JigsawPlacement$Placer.class */
    public static final class Placer {
        private final HolderGetter<StructureTemplatePool> pools;
        private final int maxDepth;
        private final ChunkGenerator chunkGenerator;
        private final StructureTemplateManager structureTemplateManager;
        private final List<? super PoolElementStructurePiece> pieces;
        private final RandomSource random;
        private final SequencedPriorityIterator<PieceState> placing = new SequencedPriorityIterator<>();

        private Placer(final HolderGetter<StructureTemplatePool> pools, final int maxDepth, final ChunkGenerator chunkGenerator, final StructureTemplateManager structureTemplateManager, final List<? super PoolElementStructurePiece> pieces, final RandomSource random) {
            this.pools = pools;
            this.maxDepth = maxDepth;
            this.chunkGenerator = chunkGenerator;
            this.structureTemplateManager = structureTemplateManager;
            this.pieces = pieces;
            this.random = random;
        }

        private void tryPlacingChildren(final PoolElementStructurePiece sourcePiece, final MutableObject<VoxelShape> contextFree, final int depth, final boolean doExpansionHack, final LevelHeightAccessor heightAccessor, final RandomState randomState, final PoolAliasLookup poolAliasLookup, final LiquidSettings liquidSettings) {
            MutableObject<VoxelShape> childrenFree;
            StructurePoolElement targetElement;
            int expandTo;
            int targetBoxY;
            int targetGroundLevelDelta;
            int junctionY;
            StructurePoolElement sourceElement = sourcePiece.getElement();
            BlockPos sourceBoxPosition = sourcePiece.getPosition();
            Rotation sourceRotation = sourcePiece.getRotation();
            StructureTemplatePool.Projection sourceProjection = sourceElement.getProjection();
            boolean sourceRigid = sourceProjection == StructureTemplatePool.Projection.RIGID;
            MutableObject<VoxelShape> sourceFree = new MutableObject<>();
            BoundingBox sourceBB = sourcePiece.getBoundingBox();
            int sourceBoxY = sourceBB.minY();
            for (StructureTemplate.JigsawBlockInfo sourceJigsaw : sourceElement.getShuffledJigsawBlocks(this.structureTemplateManager, sourceBoxPosition, sourceRotation, this.random)) {
                Direction sourceDirection = JigsawBlock.getFrontFacing(sourceJigsaw.state());
                BlockPos sourceJigsawPos = sourceJigsaw.pos();
                BlockPos targetJigsawPos = sourceJigsawPos.relative(sourceDirection);
                int sourceJigsawLocalY = sourceJigsawPos.getY() - sourceBoxY;
                int sourceJigsawBaseHeight = Integer.MIN_VALUE;
                ResourceKey<StructureTemplatePool> poolName = poolAliasLookup.lookup(sourceJigsaw.pool());
                Optional<? extends Holder<StructureTemplatePool>> maybeTargetPool = this.pools.get(poolName);
                if (maybeTargetPool.isEmpty()) {
                    JigsawPlacement.LOGGER.warn("Empty or non-existent pool: {}", poolName.identifier());
                } else {
                    Holder<StructureTemplatePool> targetPool = maybeTargetPool.get();
                    if (targetPool.value().size() == 0 && !targetPool.is(Pools.EMPTY)) {
                        JigsawPlacement.LOGGER.warn("Empty or non-existent pool: {}", poolName.identifier());
                    } else {
                        Holder<StructureTemplatePool> fallback = targetPool.value().getFallback();
                        if (fallback.value().size() == 0 && !fallback.is(Pools.EMPTY)) {
                            JigsawPlacement.LOGGER.warn("Empty or non-existent fallback pool: {}", fallback.unwrapKey().map(e -> {
                                return e.identifier().toString();
                            }).orElse("<unregistered>"));
                        } else {
                            boolean attachInsideSource = sourceBB.isInside(targetJigsawPos);
                            if (attachInsideSource) {
                                childrenFree = sourceFree;
                                if (sourceFree.get() == null) {
                                    sourceFree.setValue(Shapes.create(AABB.of(sourceBB)));
                                }
                            } else {
                                childrenFree = contextFree;
                            }
                            List<StructurePoolElement> targetPieces = new ArrayList<>();
                            if (depth != this.maxDepth) {
                                targetPieces.addAll(targetPool.value().getShuffledTemplates(this.random));
                            }
                            targetPieces.addAll(fallback.value().getShuffledTemplates(this.random));
                            int placementPriority = sourceJigsaw.placementPriority();
                            Iterator<StructurePoolElement> it = targetPieces.iterator();
                            while (it.hasNext() && (targetElement = it.next()) != EmptyPoolElement.INSTANCE) {
                                for (Rotation targetRotation : Rotation.getShuffled(this.random)) {
                                    List<StructureTemplate.JigsawBlockInfo> targetJigsaws = targetElement.getShuffledJigsawBlocks(this.structureTemplateManager, BlockPos.ZERO, targetRotation, this.random);
                                    BoundingBox hackBox = targetElement.getBoundingBox(this.structureTemplateManager, BlockPos.ZERO, targetRotation);
                                    if (!doExpansionHack || hackBox.getYSpan() > 16) {
                                        expandTo = 0;
                                    } else {
                                        expandTo = targetJigsaws.stream().mapToInt(targetJigsaw -> {
                                            if (!hackBox.isInside(targetJigsaw.pos().relative(JigsawBlock.getFrontFacing(targetJigsaw.state())))) {
                                                return 0;
                                            }
                                            ResourceKey<StructureTemplatePool> childPoolName = poolAliasLookup.lookup(targetJigsaw.pool());
                                            Optional<? extends Holder<StructureTemplatePool>> childPool = this.pools.get(childPoolName);
                                            Optional<U> map = childPool.map(p -> {
                                                return ((StructureTemplatePool) p.value()).getFallback();
                                            });
                                            int childPoolSize = ((Integer) childPool.map(p2 -> {
                                                return Integer.valueOf(((StructureTemplatePool) p2.value()).getMaxSize(this.structureTemplateManager));
                                            }).orElse(0)).intValue();
                                            int childFallbackSize = ((Integer) map.map(p3 -> {
                                                return Integer.valueOf(((StructureTemplatePool) p3.value()).getMaxSize(this.structureTemplateManager));
                                            }).orElse(0)).intValue();
                                            return Math.max(childPoolSize, childFallbackSize);
                                        }).max().orElse(0);
                                    }
                                    for (StructureTemplate.JigsawBlockInfo targetJigsaw2 : targetJigsaws) {
                                        if (JigsawBlock.canAttach(sourceJigsaw, targetJigsaw2)) {
                                            BlockPos targetJigsawLocalPos = targetJigsaw2.pos();
                                            BlockPos rawTargetBoxPos = targetJigsawPos.subtract((Vec3i) targetJigsawLocalPos);
                                            BoundingBox rawTargetBB = targetElement.getBoundingBox(this.structureTemplateManager, rawTargetBoxPos, targetRotation);
                                            int rawTargetY = rawTargetBB.minY();
                                            StructureTemplatePool.Projection targetProjection = targetElement.getProjection();
                                            boolean targetRigid = targetProjection == StructureTemplatePool.Projection.RIGID;
                                            int targetJigsawLocalY = targetJigsawLocalPos.getY();
                                            int deltaY = (sourceJigsawLocalY - targetJigsawLocalY) + JigsawBlock.getFrontFacing(sourceJigsaw.state()).getStepY();
                                            if (sourceRigid && targetRigid) {
                                                targetBoxY = sourceBoxY + deltaY;
                                            } else {
                                                if (sourceJigsawBaseHeight == Integer.MIN_VALUE) {
                                                    sourceJigsawBaseHeight = this.chunkGenerator.getFirstFreeHeight(sourceJigsawPos.getX(), sourceJigsawPos.getZ(), Heightmap.Types.WORLD_SURFACE_WG, heightAccessor, randomState);
                                                }
                                                targetBoxY = sourceJigsawBaseHeight - targetJigsawLocalY;
                                            }
                                            int yOffset = targetBoxY - rawTargetY;
                                            BoundingBox targetBB = rawTargetBB.moved(0, yOffset, 0);
                                            BlockPos targetBoxPosition = rawTargetBoxPos.offset(0, yOffset, 0);
                                            if (expandTo > 0) {
                                                int newSize = Math.max(expandTo + 1, targetBB.maxY() - targetBB.minY());
                                                targetBB.encapsulate(new BlockPos(targetBB.minX(), targetBB.minY() + newSize, targetBB.minZ()));
                                            }
                                            if (Shapes.joinIsNotEmpty((VoxelShape) childrenFree.get(), Shapes.create(AABB.of(targetBB).deflate(0.25d)), BooleanOp.ONLY_SECOND)) {
                                                continue;
                                            } else {
                                                int sourceGroundLevelDelta = sourcePiece.getGroundLevelDelta();
                                                if (targetRigid) {
                                                    targetGroundLevelDelta = sourceGroundLevelDelta - deltaY;
                                                } else {
                                                    targetGroundLevelDelta = targetElement.getGroundLevelDelta();
                                                }
                                                if (!targetElement.getCornerConstraint().isPresent() || targetElement.getCornerConstraint().get().test(targetBB, randomState)) {
                                                    childrenFree.setValue(Shapes.joinUnoptimized((VoxelShape) childrenFree.get(), Shapes.create(AABB.of(targetBB)), BooleanOp.ONLY_FIRST));
                                                    PoolElementStructurePiece targetPiece = new PoolElementStructurePiece(this.structureTemplateManager, targetElement, targetBoxPosition, targetGroundLevelDelta, targetRotation, targetBB, liquidSettings);
                                                    if (sourceRigid) {
                                                        junctionY = sourceBoxY + sourceJigsawLocalY;
                                                    } else if (targetRigid) {
                                                        junctionY = targetBoxY + targetJigsawLocalY;
                                                    } else {
                                                        if (sourceJigsawBaseHeight == Integer.MIN_VALUE) {
                                                            sourceJigsawBaseHeight = this.chunkGenerator.getFirstFreeHeight(sourceJigsawPos.getX(), sourceJigsawPos.getZ(), Heightmap.Types.WORLD_SURFACE_WG, heightAccessor, randomState);
                                                        }
                                                        junctionY = sourceJigsawBaseHeight + (deltaY / 2);
                                                    }
                                                    sourcePiece.addJunction(new JigsawJunction(targetJigsawPos.getX(), (junctionY - sourceJigsawLocalY) + sourceGroundLevelDelta, targetJigsawPos.getZ(), deltaY, targetProjection));
                                                    targetPiece.addJunction(new JigsawJunction(sourceJigsawPos.getX(), (junctionY - targetJigsawLocalY) + targetGroundLevelDelta, sourceJigsawPos.getZ(), -deltaY, sourceProjection));
                                                    this.pieces.add(targetPiece);
                                                    if (depth + 1 <= this.maxDepth) {
                                                        PieceState state = new PieceState(targetPiece, childrenFree, depth + 1);
                                                        this.placing.add(state, placementPriority);
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    public static Optional<Structure.GenerationStub> addPieces(final Structure.GenerationContext context, final Holder<StructureTemplatePool> startPool, final Optional<Identifier> startJigsaw, final int maxDepth, final BlockPos position, final boolean doExpansionHack, final Optional<Heightmap.Types> projectStartToHeightmap, final JigsawStructure.MaxDistance maxDistanceFromCenter, final PoolAliasLookup poolAliasLookup, final DimensionPadding dimensionPadding, final LiquidSettings liquidSettings) {
        BlockPos anchoredPosition;
        int bottomY;
        HolderGetter.Provider registryAccess = context.registryAccess();
        ChunkGenerator chunkGenerator = context.chunkGenerator();
        StructureTemplateManager structureTemplateManager = context.structureTemplateManager();
        LevelHeightAccessor heightAccessor = context.heightAccessor();
        WorldgenRandom random = context.random();
        HolderGetter<StructureTemplatePool> pools = registryAccess.lookupOrThrow(Registries.TEMPLATE_POOL);
        Rotation centerRotation = Rotation.getRandom(random);
        StructureTemplatePool centerPool = (StructureTemplatePool) startPool.unwrapKey().flatMap(key -> {
            return pools.get(poolAliasLookup.lookup(key));
        }).map((v0) -> {
            return v0.value();
        }).orElse(startPool.value());
        StructurePoolElement centerElement = centerPool.getRandomTemplate(random);
        if (centerElement == EmptyPoolElement.INSTANCE) {
            return Optional.empty();
        }
        if (startJigsaw.isPresent()) {
            Identifier targetJigsawId = startJigsaw.get();
            Optional<BlockPos> anchor = getRandomNamedJigsaw(centerElement, targetJigsawId, position, centerRotation, structureTemplateManager, random);
            if (anchor.isEmpty()) {
                LOGGER.error("No starting jigsaw {} found in start pool {}", targetJigsawId, startPool.unwrapKey().map(key2 -> {
                    return key2.identifier().toString();
                }).orElse("<unregistered>"));
                return Optional.empty();
            }
            anchoredPosition = anchor.get();
        } else {
            anchoredPosition = position;
        }
        Vec3i localAnchorPosition = anchoredPosition.subtract((Vec3i) position);
        BlockPos adjustedPosition = position.subtract(localAnchorPosition);
        PoolElementStructurePiece centerPiece = new PoolElementStructurePiece(structureTemplateManager, centerElement, adjustedPosition, centerElement.getGroundLevelDelta(), centerRotation, centerElement.getBoundingBox(structureTemplateManager, adjustedPosition, centerRotation), liquidSettings);
        BoundingBox box = centerPiece.getBoundingBox();
        int centerX = (box.maxX() + box.minX()) / 2;
        int centerZ = (box.maxZ() + box.minZ()) / 2;
        if (projectStartToHeightmap.isEmpty()) {
            bottomY = adjustedPosition.getY();
        } else if (!context.couldStructureExistInColumn(centerX, centerZ, heightAccessor.getMinY(), heightAccessor.getMaxY())) {
            return Optional.empty();
        } else {
            bottomY = position.getY() + chunkGenerator.getFirstFreeHeight(centerX, centerZ, projectStartToHeightmap.get(), heightAccessor, context.randomState());
        }
        int oldAbsoluteGroundY = box.minY() + centerPiece.getGroundLevelDelta();
        centerPiece.move(0, bottomY - oldAbsoluteGroundY, 0);
        if (isStartTooCloseToWorldHeightLimits(heightAccessor, dimensionPadding, centerPiece.getBoundingBox())) {
            LOGGER.debug("Center piece {} with bounding box {} does not fit dimension padding {}", new Object[]{centerElement, centerPiece.getBoundingBox(), dimensionPadding});
            return Optional.empty();
        }
        int centerY = bottomY + localAnchorPosition.getY();
        if (centerElement.getCornerConstraint().isPresent() && !centerElement.getCornerConstraint().get().test(centerPiece.getBoundingBox(), context.randomState())) {
            return Optional.empty();
        }
        return Optional.of(new Structure.GenerationStub(new BlockPos(centerX, centerY, centerZ), builder -> {
            List<PoolElementStructurePiece> pieces = new ArrayList<>();
            pieces.add(centerPiece);
            if (maxDepth <= 0) {
                return;
            }
            AABB aabb = new AABB(centerX - maxDistanceFromCenter.horizontal(), Math.max(centerY - maxDistanceFromCenter.vertical(), heightAccessor.getMinY() + dimensionPadding.bottom()), centerZ - maxDistanceFromCenter.horizontal(), centerX + maxDistanceFromCenter.horizontal() + 1, Math.min(centerY + maxDistanceFromCenter.vertical() + 1, (heightAccessor.getMaxY() + 1) - dimensionPadding.top()), centerZ + maxDistanceFromCenter.horizontal() + 1);
            VoxelShape shape = Shapes.join(Shapes.create(aabb), Shapes.create(AABB.of(box)), BooleanOp.ONLY_FIRST);
            addPieces(context.randomState(), maxDepth, doExpansionHack, chunkGenerator, structureTemplateManager, heightAccessor, random, pools, centerPiece, pieces, shape, poolAliasLookup, liquidSettings);
            Objects.requireNonNull(builder);
            pieces.forEach((v1) -> {
                r1.addPiece(v1);
            });
        }));
    }

    private static boolean isStartTooCloseToWorldHeightLimits(final LevelHeightAccessor heightAccessor, final DimensionPadding dimensionPadding, final BoundingBox centerPieceBb) {
        if (dimensionPadding == DimensionPadding.ZERO) {
            return false;
        }
        int minYWithPadding = heightAccessor.getMinY() + dimensionPadding.bottom();
        int maxYWithPadding = heightAccessor.getMaxY() - dimensionPadding.top();
        return centerPieceBb.minY() < minYWithPadding || centerPieceBb.maxY() > maxYWithPadding;
    }

    private static Optional<BlockPos> getRandomNamedJigsaw(final StructurePoolElement element, final Identifier targetJigsawId, final BlockPos position, final Rotation rotation, final StructureTemplateManager structureTemplateManager, final WorldgenRandom random) {
        List<StructureTemplate.JigsawBlockInfo> jigsaws = element.getShuffledJigsawBlocks(structureTemplateManager, position, rotation, random);
        for (StructureTemplate.JigsawBlockInfo jigsaw : jigsaws) {
            if (targetJigsawId.equals(jigsaw.name())) {
                return Optional.of(jigsaw.pos());
            }
        }
        return Optional.empty();
    }

    private static void addPieces(final RandomState randomState, final int maxDepth, final boolean doExpansionHack, final ChunkGenerator chunkGenerator, final StructureTemplateManager structureTemplateManager, final LevelHeightAccessor heightAccessor, final RandomSource random, final HolderGetter<StructureTemplatePool> pools, final PoolElementStructurePiece centerPiece, final List<PoolElementStructurePiece> pieces, final VoxelShape shape, final PoolAliasLookup poolAliasLookup, final LiquidSettings liquidSettings) {
        Placer placer = new Placer(pools, maxDepth, chunkGenerator, structureTemplateManager, pieces, random);
        placer.tryPlacingChildren(centerPiece, new MutableObject<>(shape), 0, doExpansionHack, heightAccessor, randomState, poolAliasLookup, liquidSettings);
        while (placer.placing.hasNext()) {
            PieceState state = (PieceState) placer.placing.next();
            placer.tryPlacingChildren(state.piece, state.free, state.depth, doExpansionHack, heightAccessor, randomState, poolAliasLookup, liquidSettings);
        }
    }

    public static boolean generateJigsaw(final ServerLevel level, final Holder<StructureTemplatePool> pool, final Identifier target, final int maxDepth, final BlockPos position, final boolean keepJigsaws) {
        ChunkGenerator generator = level.getChunkSource().getGenerator();
        StructureTemplateManager structureTemplateManager = level.getStructureTemplateManager();
        StructureManager structureManager = level.structureManager();
        RandomSource random = level.getRandom();
        RandomState randomState = level.getChunkSource().randomState();
        Structure.GenerationContext generationContext = new Structure.GenerationContext(level.registryAccess(), generator, generator.getBiomeSource(), randomState.createClimateSampler(SamplerContext.EMPTY_UNCACHED), randomState, structureTemplateManager, level.getSeed(), ChunkPos.containing(position), level, b -> {
            return true;
        });
        Optional<Structure.GenerationStub> stub = addPieces(generationContext, pool, Optional.of(target), maxDepth, position, false, Optional.empty(), new JigsawStructure.MaxDistance(128), PoolAliasLookup.EMPTY, JigsawStructure.DEFAULT_DIMENSION_PADDING, JigsawStructure.DEFAULT_LIQUID_SETTINGS);
        if (stub.isPresent()) {
            PiecesContainer pieces = stub.get().getPiecesBuilder().build();
            if (pieces == null) {
                return true;
            }
            for (StructurePiece piece : pieces.pieces()) {
                if (piece instanceof PoolElementStructurePiece) {
                    PoolElementStructurePiece poolPiece = (PoolElementStructurePiece) piece;
                    poolPiece.place(level, structureManager, generator, random, BoundingBox.infinite(), position, keepJigsaws);
                }
            }
            return true;
        }
        return false;
    }
}
