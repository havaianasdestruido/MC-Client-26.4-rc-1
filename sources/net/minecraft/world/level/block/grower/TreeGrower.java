package net.minecraft.world.level.block.grower;

import com.mojang.datafixers.util.Pair;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.features.TreeFeatures;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.util.random.Weighted;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.TreeFeature;

/* loaded from: client (1).jar:net/minecraft/world/level/block/grower/TreeGrower.class */
public final class TreeGrower {
    public static final TreeGrower OAK = new TreeGrower(WeightedList.of(new Weighted(TreeFeatures.OAK, 9), new Weighted(TreeFeatures.FANCY_OAK, 1)), WeightedList.of(), WeightedList.of(new Weighted(TreeFeatures.OAK_BEES_005, 9), new Weighted(TreeFeatures.FANCY_OAK_BEES_005, 1)), TreeFeatures.OAK);
    public static final TreeGrower SPRUCE = new TreeGrower(WeightedList.of(TreeFeatures.SPRUCE), WeightedList.of(new Weighted(TreeFeatures.MEGA_SPRUCE, 1), new Weighted(TreeFeatures.MEGA_PINE, 1)), WeightedList.of(), TreeFeatures.SPRUCE);
    public static final TreeGrower MANGROVE = new TreeGrower(WeightedList.of(new Weighted(TreeFeatures.MANGROVE, 15), new Weighted(TreeFeatures.TALL_MANGROVE, 85)), WeightedList.of(), WeightedList.of(), TreeFeatures.MANGROVE);
    public static final TreeGrower AZALEA = new TreeGrower(WeightedList.of(TreeFeatures.AZALEA_TREE), WeightedList.of(), WeightedList.of(), TreeFeatures.AZALEA_TREE);
    public static final TreeGrower BIRCH = new TreeGrower(WeightedList.of(TreeFeatures.BIRCH), WeightedList.of(), WeightedList.of(TreeFeatures.BIRCH_BEES_005), TreeFeatures.BIRCH);
    public static final TreeGrower JUNGLE = new TreeGrower(WeightedList.of(TreeFeatures.JUNGLE_TREE_NO_VINE), WeightedList.of(TreeFeatures.MEGA_JUNGLE_TREE), WeightedList.of(), TreeFeatures.JUNGLE_TREE_NO_VINE);
    public static final TreeGrower ACACIA = new TreeGrower(WeightedList.of(TreeFeatures.ACACIA), WeightedList.of(), WeightedList.of(), TreeFeatures.ACACIA);
    public static final TreeGrower CHERRY = new TreeGrower(WeightedList.of(TreeFeatures.CHERRY), WeightedList.of(), WeightedList.of(TreeFeatures.CHERRY_BEES_005), TreeFeatures.CHERRY);
    public static final TreeGrower DARK_OAK = new TreeGrower(WeightedList.of(), WeightedList.of(TreeFeatures.DARK_OAK), WeightedList.of(), null);
    public static final TreeGrower PALE_OAK = new TreeGrower(WeightedList.of(), WeightedList.of(TreeFeatures.PALE_OAK_BONEMEAL), WeightedList.of(), null);
    public static final TreeGrower POPLAR = new TreeGrower(WeightedList.of(new Weighted(TreeFeatures.RED_POPLAR, 1), new Weighted(TreeFeatures.ORANGE_POPLAR, 1), new Weighted(TreeFeatures.YELLOW_POPLAR, 1)), WeightedList.of(), WeightedList.of(), TreeFeatures.RED_POPLAR);
    private final WeightedList<ResourceKey<Feature>> trees;
    private final WeightedList<ResourceKey<Feature>> megaTrees;
    private final WeightedList<ResourceKey<Feature>> flowerTrees;
    private final ResourceKey<Feature> shortestTreeType;

    public TreeGrower(final WeightedList<ResourceKey<Feature>> trees, final WeightedList<ResourceKey<Feature>> megaTrees, final WeightedList<ResourceKey<Feature>> flowerTrees, final ResourceKey<Feature> shortestTreeType) {
        this.trees = trees;
        this.megaTrees = megaTrees;
        this.flowerTrees = flowerTrees;
        this.shortestTreeType = shortestTreeType;
    }

    private ResourceKey<Feature> getConfiguredFeature(final RandomSource random, final boolean hasFlowers) {
        if (hasFlowers && !this.flowerTrees.isEmpty()) {
            return this.flowerTrees.getRandom(random).orElse(null);
        }
        return this.trees.getRandom(random).orElse(null);
    }

    private ResourceKey<Feature> getConfiguredMegaFeature(final RandomSource random) {
        return this.megaTrees.getRandom(random).orElse(null);
    }

    public boolean growTree(final ServerLevel level, final ChunkGenerator generator, final BlockPos pos, final BlockState state, final RandomSource random) {
        Holder<Feature> featureHolder;
        Holder<Feature> featureHolder2;
        ResourceKey<Feature> megaFeatureKey = getConfiguredMegaFeature(random);
        if (megaFeatureKey != null && (featureHolder2 = level.registryAccess().lookupOrThrow((ResourceKey) Registries.FEATURE).get(megaFeatureKey).orElse(null)) != null) {
            Optional<TwoByTwoSaplingPos> twoByTwoSaplingPos = findTwoByTwoSaplingPos(level, state, pos);
            if (twoByTwoSaplingPos.isPresent()) {
                int dx = twoByTwoSaplingPos.get().offsetX();
                int dz = twoByTwoSaplingPos.get().offsetZ();
                List<Pair<BlockState, BlockPos>> groundLevelSurroundingBlocks = twoByTwoSaplingPos.get().groundLevelSurroundingBlocks();
                Feature feature = featureHolder2.value();
                removeSaplings(level, groundLevelSurroundingBlocks);
                if (feature.place(level, generator, random, pos.offset(dx, 0, dz))) {
                    return true;
                }
                resetSaplings(level, groundLevelSurroundingBlocks);
                return false;
            }
        }
        ResourceKey<Feature> featureKey = getConfiguredFeature(random, hasFlowers(level, pos));
        if (featureKey == null || (featureHolder = level.registryAccess().lookupOrThrow((ResourceKey) Registries.FEATURE).get(featureKey).orElse(null)) == null) {
            return false;
        }
        Feature feature2 = featureHolder.value();
        removeSapling(level, pos);
        if (feature2.place(level, generator, random, pos)) {
            return true;
        }
        resetSaplings(level, List.of(Pair.of(state, pos)));
        return false;
    }

    private static List<Pair<BlockState, BlockPos>> getSurroundingBlockStates(final ServerLevel level, final BlockPos pos, final int dx, final int dz) {
        return List.of(Pair.of(level.getBlockState(pos.offset(dx, 0, dz)), pos.offset(dx, 0, dz)), Pair.of(level.getBlockState(pos.offset(dx + 1, 0, dz)), pos.offset(dx + 1, 0, dz)), Pair.of(level.getBlockState(pos.offset(dx, 0, dz + 1)), pos.offset(dx, 0, dz + 1)), Pair.of(level.getBlockState(pos.offset(dx + 1, 0, dz + 1)), pos.offset(dx + 1, 0, dz + 1)));
    }

    private static void removeSaplings(final ServerLevel level, final List<Pair<BlockState, BlockPos>> saplingBlocks) {
        for (Pair<BlockState, BlockPos> saplingBlock : saplingBlocks) {
            BlockPos saplingPosition = (BlockPos) saplingBlock.getSecond();
            removeSapling(level, saplingPosition);
        }
    }

    private static void removeSapling(final ServerLevel level, final BlockPos saplingPosition) {
        BlockState emptyBlock = level.getFluidState(saplingPosition).createLegacyBlock();
        level.setBlock(saplingPosition, emptyBlock, 818);
    }

    private static void resetSaplings(final ServerLevel level, final List<Pair<BlockState, BlockPos>> saplingBlocks) {
        for (Pair<BlockState, BlockPos> saplingBlock : saplingBlocks) {
            level.setBlock((BlockPos) saplingBlock.getSecond(), (BlockState) saplingBlock.getFirst(), 260);
        }
    }

    private static boolean isTwoByTwoSapling(final BlockState state, final List<Pair<BlockState, BlockPos>> surroundingBlocks) {
        Block block = state.getBlock();
        for (Pair<BlockState, BlockPos> surroundingBlock : surroundingBlocks) {
            BlockState surroundingBlockState = (BlockState) surroundingBlock.getFirst();
            if (!surroundingBlockState.is((BlockState) block)) {
                return false;
            }
        }
        return true;
    }

    private boolean hasFlowers(final LevelAccessor level, final BlockPos pos) {
        return level.findBlocksIn(pos.offset(-2, -1, -2), pos.offset(2, 1, 2)).filterState(state -> {
            return state.is((TagKey) BlockTags.FLOWERS);
        }).anyMatched();
    }

    public OptionalInt getMinimumHeight(final ServerLevel level) {
        ResourceKey<Feature> featureKey = this.shortestTreeType;
        if (featureKey == null) {
            return OptionalInt.empty();
        }
        Holder<Feature> featureHolder = level.registryAccess().lookupOrThrow((ResourceKey) Registries.FEATURE).get(featureKey).orElse(null);
        if (featureHolder != null) {
            Feature value = featureHolder.value();
            if (value instanceof TreeFeature) {
                TreeFeature treeFeature = (TreeFeature) value;
                return OptionalInt.of(treeFeature.trunkPlacer().getBaseHeight());
            }
        }
        return OptionalInt.empty();
    }

    public boolean canGrow(final ServerLevel level, final BlockPos pos, final BlockState state) {
        ResourceKey<Feature> featureKey = getConfiguredFeature(level.getRandom(), hasFlowers(level, pos));
        ResourceKey<Feature> megaFeatureKey = getConfiguredMegaFeature(level.getRandom());
        if (featureKey == null && megaFeatureKey != null) {
            return findTwoByTwoSaplingPos(level, state, pos).isPresent();
        }
        return true;
    }

    private static Optional<TwoByTwoSaplingPos> findTwoByTwoSaplingPos(final ServerLevel level, final BlockState state, final BlockPos pos) {
        for (int dx = 0; dx >= -1; dx--) {
            for (int dz = 0; dz >= -1; dz--) {
                List<Pair<BlockState, BlockPos>> groundLevelSurroundingBlocks = getSurroundingBlockStates(level, pos, dx, dz);
                if (isTwoByTwoSapling(state, groundLevelSurroundingBlocks)) {
                    return Optional.of(new TwoByTwoSaplingPos(dx, dz, groundLevelSurroundingBlocks));
                }
            }
        }
        return Optional.empty();
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/world/level/block/grower/TreeGrower$TwoByTwoSaplingPos.class */
    public static final class TwoByTwoSaplingPos extends Record {
        private final int offsetX;
        private final int offsetZ;
        private final List<Pair<BlockState, BlockPos>> groundLevelSurroundingBlocks;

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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.block.grower.TreeGrower.TwoByTwoSaplingPos.toString():java.lang.String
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.block.grower.TreeGrower.TwoByTwoSaplingPos.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.block.grower.TreeGrower.TwoByTwoSaplingPos.hashCode():int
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.block.grower.TreeGrower.TwoByTwoSaplingPos.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.world.level.block.grower.TreeGrower.TwoByTwoSaplingPos.equals(java.lang.Object):boolean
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.block.grower.TreeGrower.TwoByTwoSaplingPos.equals(java.lang.Object):boolean");
        }

        private TwoByTwoSaplingPos(int offsetX, int offsetZ, List<Pair<BlockState, BlockPos>> groundLevelSurroundingBlocks) {
            this.offsetX = offsetX;
            this.offsetZ = offsetZ;
            this.groundLevelSurroundingBlocks = groundLevelSurroundingBlocks;
        }

        public int offsetX() {
            return this.offsetX;
        }

        public int offsetZ() {
            return this.offsetZ;
        }

        public List<Pair<BlockState, BlockPos>> groundLevelSurroundingBlocks() {
            return this.groundLevelSurroundingBlocks;
        }
    }
}
