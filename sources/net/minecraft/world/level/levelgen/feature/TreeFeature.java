package net.minecraft.world.level.levelgen.feature;

import com.google.common.collect.Iterables;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.LevelWriter;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.featuresize.FeatureSize;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.rootplacers.RootPlacer;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacer;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.phys.shapes.BitSetDiscreteVoxelShape;
import net.minecraft.world.phys.shapes.DiscreteVoxelShape;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/feature/TreeFeature.class */
public final class TreeFeature extends Record implements Feature {
    private final Holder<BlockStateProvider> trunkProvider;
    private final TrunkPlacer trunkPlacer;
    private final Holder<BlockStateProvider> foliageProvider;
    private final FoliagePlacer foliagePlacer;
    private final Optional<RootPlacer> rootPlacer;
    private final FeatureSize minimumSize;
    private final List<TreeDecorator> decorators;
    private final boolean ignoreVines;
    private final Holder<BlockStateProvider> belowTrunkProvider;
    private static final int BLOCK_UPDATE_FLAGS = 19;
    public static final MapCodec<TreeFeature> CODEC = RecordCodecBuilder.mapCodec(i -> {
        return i.group(BlockStateProvider.CODEC.fieldOf("trunk_provider").forGetter((v0) -> {
            return v0.trunkProvider();
        }), TrunkPlacer.CODEC.fieldOf("trunk_placer").forGetter((v0) -> {
            return v0.trunkPlacer();
        }), BlockStateProvider.CODEC.fieldOf("foliage_provider").forGetter((v0) -> {
            return v0.foliageProvider();
        }), FoliagePlacer.CODEC.fieldOf("foliage_placer").forGetter((v0) -> {
            return v0.foliagePlacer();
        }), RootPlacer.CODEC.optionalFieldOf("root_placer").forGetter((v0) -> {
            return v0.rootPlacer();
        }), FeatureSize.CODEC.fieldOf("minimum_size").forGetter((v0) -> {
            return v0.minimumSize();
        }), TreeDecorator.CODEC.listOf().fieldOf("decorators").forGetter((v0) -> {
            return v0.decorators();
        }), Codec.BOOL.fieldOf("ignore_vines").orElse(false).forGetter((v0) -> {
            return v0.ignoreVines();
        }), BlockStateProvider.CODEC.fieldOf("below_trunk_provider").forGetter((v0) -> {
            return v0.belowTrunkProvider();
        })).apply(i, (v1, v2, v3, v4, v5, v6, v7, v8, v9) -> {
            return new TreeFeature(v1, v2, v3, v4, v5, v6, v7, v8, v9);
        });
    });
    private static final Direction[] DIRECTIONS = Direction.values();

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
    /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.levelgen.feature.TreeFeature.toString():java.lang.String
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
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.levelgen.feature.TreeFeature.toString():java.lang.String");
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
    /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.levelgen.feature.TreeFeature.hashCode():int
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
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.levelgen.feature.TreeFeature.hashCode():int");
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
    /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.world.level.levelgen.feature.TreeFeature.equals(java.lang.Object):boolean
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
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.levelgen.feature.TreeFeature.equals(java.lang.Object):boolean");
    }

    public TreeFeature(Holder<BlockStateProvider> trunkProvider, TrunkPlacer trunkPlacer, Holder<BlockStateProvider> foliageProvider, FoliagePlacer foliagePlacer, Optional<RootPlacer> rootPlacer, FeatureSize minimumSize, List<TreeDecorator> decorators, boolean ignoreVines, Holder<BlockStateProvider> belowTrunkProvider) {
        this.trunkProvider = trunkProvider;
        this.trunkPlacer = trunkPlacer;
        this.foliageProvider = foliageProvider;
        this.foliagePlacer = foliagePlacer;
        this.rootPlacer = rootPlacer;
        this.minimumSize = minimumSize;
        this.decorators = decorators;
        this.ignoreVines = ignoreVines;
        this.belowTrunkProvider = belowTrunkProvider;
    }

    public Holder<BlockStateProvider> trunkProvider() {
        return this.trunkProvider;
    }

    public TrunkPlacer trunkPlacer() {
        return this.trunkPlacer;
    }

    public Holder<BlockStateProvider> foliageProvider() {
        return this.foliageProvider;
    }

    public FoliagePlacer foliagePlacer() {
        return this.foliagePlacer;
    }

    public Optional<RootPlacer> rootPlacer() {
        return this.rootPlacer;
    }

    public FeatureSize minimumSize() {
        return this.minimumSize;
    }

    public List<TreeDecorator> decorators() {
        return this.decorators;
    }

    public boolean ignoreVines() {
        return this.ignoreVines;
    }

    public Holder<BlockStateProvider> belowTrunkProvider() {
        return this.belowTrunkProvider;
    }

    @Override // net.minecraft.world.level.levelgen.feature.Feature
    public MapCodec<TreeFeature> codec() {
        return CODEC;
    }

    public static boolean isVine(final LevelSimulatedReader level, final BlockPos pos) {
        return level.isStateAtPosition(pos, state -> {
            return state.is((BlockState) Blocks.VINE);
        });
    }

    public static boolean isAirOrLeaves(final LevelSimulatedReader level, final BlockPos pos) {
        return level.isStateAtPosition(pos, state -> {
            return state.isAir() || state.is((TagKey) BlockTags.LEAVES);
        });
    }

    private static void setBlockKnownShape(final LevelWriter level, final BlockPos pos, final BlockState blockState) {
        level.setBlock(pos, blockState, 19);
    }

    public static boolean validTreePos(final LevelSimulatedReader level, final BlockPos pos) {
        return level.isStateAtPosition(pos, state -> {
            return state.isAir() || state.is((TagKey) BlockTags.REPLACEABLE_BY_TREES);
        });
    }

    private boolean doPlace(final WorldGenLevel level, final RandomSource random, final BlockPos origin, final BiConsumer<BlockPos, BlockState> rootSetter, final BiConsumer<BlockPos, BlockState> trunkSetter, final FoliagePlacer.FoliageSetter foliageSetter) {
        int treeHeight = this.trunkPlacer.getTreeHeight(random);
        int foliageHeight = this.foliagePlacer.foliageHeight(random, treeHeight, this);
        int trunkHeight = treeHeight - foliageHeight;
        int leafRadius = this.foliagePlacer.foliageRadius(random, trunkHeight);
        BlockPos trunkOrigin = (BlockPos) this.rootPlacer.map(rootPlacer -> {
            return rootPlacer.getTrunkOrigin(origin, random);
        }).orElse(origin);
        int minY = Math.min(origin.getY(), trunkOrigin.getY());
        int maxY = Math.max(origin.getY(), trunkOrigin.getY()) + treeHeight + 1;
        if (minY < level.getMinY() + 1 || maxY > level.getMaxY() + 1) {
            return false;
        }
        OptionalInt minClippedHeight = this.minimumSize.minClippedHeight();
        int clippedTreeHeight = getMaxFreeTreeHeight(level, treeHeight, trunkOrigin);
        if (clippedTreeHeight < treeHeight && (minClippedHeight.isEmpty() || clippedTreeHeight < minClippedHeight.getAsInt())) {
            return false;
        }
        if (this.rootPlacer.isPresent() && !this.rootPlacer.get().placeRoots(level, rootSetter, random, origin, trunkOrigin, this)) {
            return false;
        }
        List<FoliagePlacer.FoliageAttachment> foliageAttachments = this.trunkPlacer.placeTrunk(level, trunkSetter, random, clippedTreeHeight, trunkOrigin, this);
        foliageAttachments.forEach(foliageAttachment -> {
            this.foliagePlacer.createFoliage(level, foliageSetter, random, this, clippedTreeHeight, foliageAttachment, foliageHeight, leafRadius);
        });
        return true;
    }

    private int getMaxFreeTreeHeight(final WorldGenLevel level, final int maxTreeHeight, final BlockPos treePos) {
        BlockPos.MutableBlockPos blockPos = new BlockPos.MutableBlockPos();
        for (int y = 0; y <= maxTreeHeight + 1; y++) {
            int r = this.minimumSize.getSizeAtHeight(maxTreeHeight, y);
            for (int x = -r; x <= r; x++) {
                for (int z = -r; z <= r; z++) {
                    blockPos.setWithOffset(treePos, x, y, z);
                    if (!this.trunkPlacer.isFree(level, blockPos) || (!this.ignoreVines && isVine(level, blockPos))) {
                        return y - 2;
                    }
                }
            }
        }
        return maxTreeHeight;
    }

    @Override // net.minecraft.world.level.levelgen.feature.Feature
    public void setBlock(final LevelWriter level, final BlockPos pos, final BlockState blockState) {
        setBlockKnownShape(level, pos, blockState);
    }

    @Override // net.minecraft.world.level.levelgen.feature.Feature
    public boolean place(final WorldGenLevel level, final ChunkGenerator chunkGenerator, final RandomSource random, final BlockPos origin) {
        Set<BlockPos> roots = new HashSet<>();
        Set<BlockPos> trunks = new HashSet<>();
        final Set<BlockPos> foliage = new HashSet<>();
        Set<BlockPos> decorations = new HashSet<>();
        BiConsumer<BlockPos, BlockState> rootSetter = pos, state -> {
            roots.add(pos.immutable());
            level.setBlock(pos, state, 19);
        };
        BiConsumer<BlockPos, BlockState> trunkSetter = pos2, state2 -> {
            trunks.add(pos2.immutable());
            level.setBlock(pos2, state2, 19);
        };
        FoliagePlacer.FoliageSetter foliageSetter = new FoliagePlacer.FoliageSetter(this) { // from class: net.minecraft.world.level.levelgen.feature.TreeFeature.1
            {
                Objects.requireNonNull(this);
            }

            @Override // net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer.FoliageSetter
            public void set(final BlockPos pos3, final BlockState state3) {
                foliage.add(pos3.immutable());
                level.setBlock(pos3, state3, 19);
            }

            @Override // net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer.FoliageSetter
            public boolean isSet(final BlockPos pos3) {
                return foliage.contains(pos3);
            }
        };
        BiConsumer<BlockPos, BlockState> decorationSetter = pos3, state3 -> {
            decorations.add(pos3.immutable());
            level.setBlock(pos3, state3, 19);
        };
        boolean result = doPlace(level, random, origin, rootSetter, trunkSetter, foliageSetter);
        if (result) {
            if (trunks.isEmpty() && foliage.isEmpty()) {
                return false;
            }
            if (!this.decorators.isEmpty()) {
                TreeDecorator.Context decoratorContext = new TreeDecorator.Context(level, decorationSetter, random, trunks, foliage, roots);
                this.decorators.forEach(decorator -> {
                    decorator.place(decoratorContext);
                });
            }
            return ((Boolean) BoundingBox.encapsulatingPositions(Iterables.concat(roots, trunks, foliage, decorations)).map(bounds -> {
                DiscreteVoxelShape shape = updateLeaves(level, bounds, trunks, decorations, roots);
                foliage.forEach(pos4 -> {
                    int x = pos4.getX() - bounds.minX();
                    int y = pos4.getY() - bounds.minY();
                    int z = pos4.getZ() - bounds.minZ();
                    if (!shape.isFull(x, y, z)) {
                        shape.fill(x, y, z);
                    }
                });
                StructureTemplate.updateShapeAtEdge(level, 3, shape, bounds.minX(), bounds.minY(), bounds.minZ());
                return true;
            }).orElse(false)).booleanValue();
        }
        return false;
    }

    private static DiscreteVoxelShape updateLeaves(final LevelAccessor level, final BoundingBox bounds, final Set<BlockPos> logs, final Set<BlockPos> decorations, final Set<BlockPos> roots) {
        Direction[] directionArr;
        DiscreteVoxelShape updatedShape = new BitSetDiscreteVoxelShape(bounds.getXSpan(), bounds.getYSpan(), bounds.getZSpan());
        Consumer<BlockPos> fillShape = pos -> {
            updatedShape.fill(pos.getX() - bounds.minX(), pos.getY() - bounds.minY(), pos.getZ() - bounds.minZ());
        };
        logs.forEach(fillShape);
        decorations.forEach(fillShape);
        roots.forEach(fillShape);
        BlockPos.MutableBlockPos pos2 = new BlockPos.MutableBlockPos();
        BlockPos.MutableBlockPos neighborPos = new BlockPos.MutableBlockPos();
        int distance = 0;
        LongArrayList blocksToCheck = new LongArrayList(logs.size());
        for (BlockPos log : logs) {
            blocksToCheck.add(log.asLong());
        }
        LongArrayList nextBlocksToCheck = new LongArrayList();
        while (true) {
            if (!blocksToCheck.isEmpty() || !nextBlocksToCheck.isEmpty()) {
                if (blocksToCheck.isEmpty()) {
                    blocksToCheck.addAll(nextBlocksToCheck);
                    nextBlocksToCheck.clear();
                    distance++;
                }
                pos2.set(blocksToCheck.popLong());
                int neighborDistance = distance + 1;
                for (Direction direction : DIRECTIONS) {
                    neighborPos.setWithOffset(pos2, direction);
                    if (bounds.isInside(neighborPos)) {
                        int neighborIndexX = neighborPos.getX() - bounds.minX();
                        int neighborIndexY = neighborPos.getY() - bounds.minY();
                        int neighborIndexZ = neighborPos.getZ() - bounds.minZ();
                        if (!updatedShape.isFull(neighborIndexX, neighborIndexY, neighborIndexZ)) {
                            BlockState neighborState = level.getBlockState(neighborPos);
                            OptionalInt existingNeighborDistance = LeavesBlock.getOptionalDistanceAt(neighborState);
                            if (!existingNeighborDistance.isEmpty() && existingNeighborDistance.getAsInt() >= neighborDistance) {
                                setBlockKnownShape(level, neighborPos, neighborState.setValue(BlockStateProperties.DISTANCE, Integer.valueOf(neighborDistance)));
                                updatedShape.fill(neighborIndexX, neighborIndexY, neighborIndexZ);
                                if (neighborDistance + 1 < 7) {
                                    nextBlocksToCheck.push(neighborPos.asLong());
                                }
                            }
                        }
                    }
                }
            } else {
                return updatedShape;
            }
        }
    }

    public static List<BlockPos> getLowestTrunkOrRootOfTree(final TreeDecorator.Context context) {
        List<BlockPos> blockPositions = new ArrayList<>();
        ObjectArrayList<BlockPos> roots = context.roots();
        ObjectArrayList<BlockPos> logs = context.logs();
        if (roots.isEmpty()) {
            blockPositions.addAll(logs);
        } else if (!logs.isEmpty() && ((BlockPos) roots.get(0)).getY() == ((BlockPos) logs.get(0)).getY()) {
            blockPositions.addAll(logs);
            blockPositions.addAll(roots);
        } else {
            blockPositions.addAll(roots);
        }
        return blockPositions;
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/levelgen/feature/TreeFeature$Builder.class */
    public static class Builder {
        public final Holder<BlockStateProvider> trunkProvider;
        private final TrunkPlacer trunkPlacer;
        public final Holder<BlockStateProvider> foliageProvider;
        private final FoliagePlacer foliagePlacer;
        private final Optional<RootPlacer> rootPlacer;
        private final FeatureSize minimumSize;
        private List<TreeDecorator> decorators;
        private boolean ignoreVines;
        private Holder<BlockStateProvider> belowTrunkProvider;

        public Builder(final Holder<BlockStateProvider> trunkProvider, final TrunkPlacer trunkPlacer, final Holder<BlockStateProvider> foliageProvider, final FoliagePlacer foliagePlacer, final Optional<RootPlacer> rootPlacer, final FeatureSize minimumSize, final Holder<BlockStateProvider> belowTrunkProvider) {
            this.decorators = List.of();
            this.trunkProvider = trunkProvider;
            this.trunkPlacer = trunkPlacer;
            this.foliageProvider = foliageProvider;
            this.foliagePlacer = foliagePlacer;
            this.rootPlacer = rootPlacer;
            this.minimumSize = minimumSize;
            this.belowTrunkProvider = belowTrunkProvider;
        }

        public Builder(final BlockStateProvider trunkProvider, final TrunkPlacer trunkPlacer, final BlockStateProvider foliageProvider, final FoliagePlacer foliagePlacer, final Optional<RootPlacer> rootPlacer, final FeatureSize minimumSize, final Holder<BlockStateProvider> belowTrunkProvider) {
            this(Holder.direct(trunkProvider), trunkPlacer, Holder.direct(foliageProvider), foliagePlacer, rootPlacer, minimumSize, belowTrunkProvider);
        }

        public Builder(final BlockStateProvider trunkProvider, final TrunkPlacer trunkPlacer, final BlockStateProvider foliageProvider, final FoliagePlacer foliagePlacer, final FeatureSize minimumSize, final Holder<BlockStateProvider> belowTrunkProvider) {
            this(trunkProvider, trunkPlacer, foliageProvider, foliagePlacer, Optional.empty(), minimumSize, belowTrunkProvider);
        }

        public Builder belowTrunkProvider(final Holder<BlockStateProvider> belowTrunkProvider) {
            this.belowTrunkProvider = belowTrunkProvider;
            return this;
        }

        public Builder decorators(final List<TreeDecorator> decorators) {
            this.decorators = decorators;
            return this;
        }

        public Builder ignoreVines() {
            this.ignoreVines = true;
            return this;
        }

        public TreeFeature build() {
            return new TreeFeature(this.trunkProvider, this.trunkPlacer, this.foliageProvider, this.foliagePlacer, this.rootPlacer, this.minimumSize, this.decorators, this.ignoreVines, this.belowTrunkProvider);
        }
    }
}
