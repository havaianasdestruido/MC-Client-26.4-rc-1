package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.codec.RegistryCodecs;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/feature/RootSystemFeature.class */
public final class RootSystemFeature extends Record implements Feature {
    private final Holder<PlacedFeature> treeFeature;
    private final int requiredVerticalSpaceForTree;
    private final int levelTestDistance;
    private final int maxLevelDeviation;
    private final int rootRadius;
    private final HolderSet<Block> rootReplaceable;
    private final Holder<BlockStateProvider> rootStateProvider;
    private final int rootPlacementAttempts;
    private final int rootColumnMaxHeight;
    private final int hangingRootRadius;
    private final int hangingRootsVerticalSpan;
    private final Holder<BlockStateProvider> hangingRootStateProvider;
    private final int hangingRootPlacementAttempts;
    private final int allowedVerticalWaterForTree;
    private final BlockPredicate allowedTreePosition;
    public static final MapCodec<RootSystemFeature> CODEC = RecordCodecBuilder.mapCodec(i -> {
        return i.group(PlacedFeature.CODEC.fieldOf("feature").forGetter((v0) -> {
            return v0.treeFeature();
        }), Codec.intRange(1, 64).fieldOf("required_vertical_space_for_tree").forGetter((v0) -> {
            return v0.requiredVerticalSpaceForTree();
        }), Codec.intRange(0, 16).fieldOf("level_test_distance").forGetter((v0) -> {
            return v0.levelTestDistance();
        }), Codec.intRange(0, 64).fieldOf("max_level_deviation").forGetter((v0) -> {
            return v0.maxLevelDeviation();
        }), Codec.intRange(1, 64).fieldOf("root_radius").forGetter((v0) -> {
            return v0.rootRadius();
        }), RegistryCodecs.holderSet(Registries.BLOCK).fieldOf("root_replaceable").forGetter((v0) -> {
            return v0.rootReplaceable();
        }), BlockStateProvider.CODEC.fieldOf("root_state_provider").forGetter((v0) -> {
            return v0.rootStateProvider();
        }), Codec.intRange(1, 256).fieldOf("root_placement_attempts").forGetter((v0) -> {
            return v0.rootPlacementAttempts();
        }), Codec.intRange(1, 4096).fieldOf("root_column_max_height").forGetter((v0) -> {
            return v0.rootColumnMaxHeight();
        }), Codec.intRange(1, 64).fieldOf("hanging_root_radius").forGetter((v0) -> {
            return v0.hangingRootRadius();
        }), Codec.intRange(1, 16).fieldOf("hanging_roots_vertical_span").forGetter((v0) -> {
            return v0.hangingRootsVerticalSpan();
        }), BlockStateProvider.CODEC.fieldOf("hanging_root_state_provider").forGetter((v0) -> {
            return v0.hangingRootStateProvider();
        }), Codec.intRange(1, 256).fieldOf("hanging_root_placement_attempts").forGetter((v0) -> {
            return v0.hangingRootPlacementAttempts();
        }), Codec.intRange(1, 64).fieldOf("allowed_vertical_water_for_tree").forGetter((v0) -> {
            return v0.allowedVerticalWaterForTree();
        }), BlockPredicate.CODEC.fieldOf("allowed_tree_position").forGetter((v0) -> {
            return v0.allowedTreePosition();
        })).apply(i, (v1, v2, v3, v4, v5, v6, v7, v8, v9, v10, v11, v12, v13, v14, v15) -> {
            return new RootSystemFeature(v1, v2, v3, v4, v5, v6, v7, v8, v9, v10, v11, v12, v13, v14, v15);
        });
    });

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
    /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.levelgen.feature.RootSystemFeature.toString():java.lang.String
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
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.levelgen.feature.RootSystemFeature.toString():java.lang.String");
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
    /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.levelgen.feature.RootSystemFeature.hashCode():int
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
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.levelgen.feature.RootSystemFeature.hashCode():int");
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
    /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.world.level.levelgen.feature.RootSystemFeature.equals(java.lang.Object):boolean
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
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.levelgen.feature.RootSystemFeature.equals(java.lang.Object):boolean");
    }

    public RootSystemFeature(Holder<PlacedFeature> treeFeature, int requiredVerticalSpaceForTree, int levelTestDistance, int maxLevelDeviation, int rootRadius, HolderSet<Block> rootReplaceable, Holder<BlockStateProvider> rootStateProvider, int rootPlacementAttempts, int rootColumnMaxHeight, int hangingRootRadius, int hangingRootsVerticalSpan, Holder<BlockStateProvider> hangingRootStateProvider, int hangingRootPlacementAttempts, int allowedVerticalWaterForTree, BlockPredicate allowedTreePosition) {
        this.treeFeature = treeFeature;
        this.requiredVerticalSpaceForTree = requiredVerticalSpaceForTree;
        this.levelTestDistance = levelTestDistance;
        this.maxLevelDeviation = maxLevelDeviation;
        this.rootRadius = rootRadius;
        this.rootReplaceable = rootReplaceable;
        this.rootStateProvider = rootStateProvider;
        this.rootPlacementAttempts = rootPlacementAttempts;
        this.rootColumnMaxHeight = rootColumnMaxHeight;
        this.hangingRootRadius = hangingRootRadius;
        this.hangingRootsVerticalSpan = hangingRootsVerticalSpan;
        this.hangingRootStateProvider = hangingRootStateProvider;
        this.hangingRootPlacementAttempts = hangingRootPlacementAttempts;
        this.allowedVerticalWaterForTree = allowedVerticalWaterForTree;
        this.allowedTreePosition = allowedTreePosition;
    }

    public Holder<PlacedFeature> treeFeature() {
        return this.treeFeature;
    }

    public int requiredVerticalSpaceForTree() {
        return this.requiredVerticalSpaceForTree;
    }

    public int levelTestDistance() {
        return this.levelTestDistance;
    }

    public int maxLevelDeviation() {
        return this.maxLevelDeviation;
    }

    public int rootRadius() {
        return this.rootRadius;
    }

    public HolderSet<Block> rootReplaceable() {
        return this.rootReplaceable;
    }

    public Holder<BlockStateProvider> rootStateProvider() {
        return this.rootStateProvider;
    }

    public int rootPlacementAttempts() {
        return this.rootPlacementAttempts;
    }

    public int rootColumnMaxHeight() {
        return this.rootColumnMaxHeight;
    }

    public int hangingRootRadius() {
        return this.hangingRootRadius;
    }

    public int hangingRootsVerticalSpan() {
        return this.hangingRootsVerticalSpan;
    }

    public Holder<BlockStateProvider> hangingRootStateProvider() {
        return this.hangingRootStateProvider;
    }

    public int hangingRootPlacementAttempts() {
        return this.hangingRootPlacementAttempts;
    }

    public int allowedVerticalWaterForTree() {
        return this.allowedVerticalWaterForTree;
    }

    public BlockPredicate allowedTreePosition() {
        return this.allowedTreePosition;
    }

    @Override // net.minecraft.world.level.levelgen.feature.Feature
    public MapCodec<RootSystemFeature> codec() {
        return CODEC;
    }

    @Override // net.minecraft.world.level.levelgen.feature.Feature
    public boolean place(final WorldGenLevel level, final ChunkGenerator chunkGenerator, final RandomSource random, final BlockPos origin) {
        if (!level.getBlockState(origin).isAir()) {
            return false;
        }
        BlockPos.MutableBlockPos workingPos = origin.mutable();
        if (placeDirtAndTree(level, chunkGenerator, random, workingPos, origin)) {
            placeRoots(level, random, origin, workingPos);
            return true;
        }
        return true;
    }

    private boolean spaceForTree(final WorldGenLevel level, final BlockPos pos) {
        BlockPos.MutableBlockPos columnUpPos = pos.mutable();
        for (int i = 1; i <= this.requiredVerticalSpaceForTree; i++) {
            columnUpPos.move(Direction.UP);
            BlockState state = level.getBlockState(columnUpPos);
            if (!isAllowedTreeSpace(state, i, this.allowedVerticalWaterForTree)) {
                return false;
            }
        }
        if (this.levelTestDistance > 0) {
            BlockPos.MutableBlockPos cornerPos = pos.mutable();
            for (int i2 = 0; i2 < 4; i2++) {
                cornerPos.move(Direction.from2DDataValue(i2), this.levelTestDistance);
                BlockState below = level.getBlockState(cornerPos.below(this.maxLevelDeviation));
                BlockState above = level.getBlockState(cornerPos.above(this.maxLevelDeviation));
                if (below.isAir() || !above.isAir()) {
                    return false;
                }
                cornerPos.set(pos);
            }
            return true;
        }
        return true;
    }

    private static boolean isAllowedTreeSpace(final BlockState state, final int blocksAboveOrigin, final int allowedVerticalWaterHeight) {
        if (state.isAir()) {
            return true;
        }
        int blocksAboveGround = blocksAboveOrigin + 1;
        return blocksAboveGround <= allowedVerticalWaterHeight && state.getFluidState().is((TagKey) FluidTags.WATER);
    }

    /* JADX WARN: Multi-variable type inference failed */
    private boolean placeDirtAndTree(final WorldGenLevel level, final ChunkGenerator generator, final RandomSource random, final BlockPos.MutableBlockPos workingPos, final BlockPos pos) {
        for (int y = 0; y < this.rootColumnMaxHeight; y++) {
            workingPos.move(Direction.UP);
            if (level.getHeight(Heightmap.Types.WORLD_SURFACE, workingPos) < workingPos.getY()) {
                return false;
            }
            if (this.allowedTreePosition.test(level, workingPos) && spaceForTree(level, workingPos)) {
                BlockPos belowPos = workingPos.below();
                if (level.getFluidState(belowPos).is((TagKey) FluidTags.LAVA) || !level.getBlockState(belowPos).isSolid()) {
                    return false;
                }
                if (this.treeFeature.value().place(level, generator, random, workingPos)) {
                    placeDirt(pos, pos.getY() + y, level, random);
                    return true;
                }
            }
        }
        return false;
    }

    private void placeDirt(final BlockPos origin, final int targetHeight, final WorldGenLevel level, final RandomSource random) {
        int originX = origin.getX();
        int originZ = origin.getZ();
        BlockPos.MutableBlockPos workingPos = origin.mutable();
        for (int y = origin.getY(); y < targetHeight; y++) {
            placeRootedDirt(level, random, originX, originZ, workingPos.set(originX, y, originZ));
        }
    }

    private void placeRootedDirt(final WorldGenLevel level, final RandomSource random, final int originX, final int originZ, final BlockPos.MutableBlockPos workingPos) {
        for (int i = 0; i < this.rootPlacementAttempts; i++) {
            workingPos.setWithOffset(workingPos, random.nextInt(this.rootRadius) - random.nextInt(this.rootRadius), 0, random.nextInt(this.rootRadius) - random.nextInt(this.rootRadius));
            if (level.getBlockState(workingPos).is((HolderSet) this.rootReplaceable)) {
                level.setBlock(workingPos, this.rootStateProvider.value().getState(level, random, workingPos), 2);
            }
            workingPos.setX(originX);
            workingPos.setZ(originZ);
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    private void placeRoots(final WorldGenLevel level, final RandomSource random, final BlockPos pos, final BlockPos.MutableBlockPos workingPos) {
        for (int i = 0; i < this.hangingRootPlacementAttempts; i++) {
            workingPos.setWithOffset(pos, random.nextInt(this.hangingRootRadius) - random.nextInt(this.hangingRootRadius), random.nextInt(this.hangingRootsVerticalSpan) - random.nextInt(this.hangingRootsVerticalSpan), random.nextInt(this.hangingRootRadius) - random.nextInt(this.hangingRootRadius));
            if (level.isEmptyBlock(workingPos)) {
                BlockState targetState = this.hangingRootStateProvider.value().getState(level, random, workingPos);
                if (targetState.canSurvive(level, workingPos) && level.getBlockState(workingPos.above()).isFaceSturdy(level, workingPos, Direction.DOWN)) {
                    level.setBlock(workingPos, targetState, 2);
                }
            }
        }
    }
}
