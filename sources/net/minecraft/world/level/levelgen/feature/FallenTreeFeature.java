package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.IntProviders;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/feature/FallenTreeFeature.class */
public final class FallenTreeFeature extends Record implements Feature {
    private final Holder<BlockStateProvider> trunkProvider;
    private final IntProvider logLength;
    private final List<TreeDecorator> stumpDecorators;
    private final List<TreeDecorator> logDecorators;
    private static final int STUMP_HEIGHT = 1;
    private static final int STUMP_HEIGHT_PLUS_EMPTY_SPACE = 2;
    private static final int FALLEN_LOG_MAX_FALL_HEIGHT_TO_GROUND = 5;
    private static final int FALLEN_LOG_MAX_GROUND_GAP = 2;
    private static final int FALLEN_LOG_MAX_SPACE_FROM_STUMP = 2;
    public static final MapCodec<FallenTreeFeature> CODEC = RecordCodecBuilder.mapCodec(i -> {
        return i.group(BlockStateProvider.CODEC.fieldOf("trunk_provider").forGetter((v0) -> {
            return v0.trunkProvider();
        }), IntProviders.codec(0, 16).fieldOf("log_length").forGetter((v0) -> {
            return v0.logLength();
        }), TreeDecorator.CODEC.listOf().fieldOf("stump_decorators").forGetter((v0) -> {
            return v0.stumpDecorators();
        }), TreeDecorator.CODEC.listOf().fieldOf("log_decorators").forGetter((v0) -> {
            return v0.logDecorators();
        })).apply(i, FallenTreeFeature::new);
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
    /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.levelgen.feature.FallenTreeFeature.toString():java.lang.String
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
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.levelgen.feature.FallenTreeFeature.toString():java.lang.String");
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
    /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.levelgen.feature.FallenTreeFeature.hashCode():int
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
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.levelgen.feature.FallenTreeFeature.hashCode():int");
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
    /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.world.level.levelgen.feature.FallenTreeFeature.equals(java.lang.Object):boolean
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
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.levelgen.feature.FallenTreeFeature.equals(java.lang.Object):boolean");
    }

    public FallenTreeFeature(Holder<BlockStateProvider> trunkProvider, IntProvider logLength, List<TreeDecorator> stumpDecorators, List<TreeDecorator> logDecorators) {
        this.trunkProvider = trunkProvider;
        this.logLength = logLength;
        this.stumpDecorators = stumpDecorators;
        this.logDecorators = logDecorators;
    }

    public Holder<BlockStateProvider> trunkProvider() {
        return this.trunkProvider;
    }

    public IntProvider logLength() {
        return this.logLength;
    }

    public List<TreeDecorator> stumpDecorators() {
        return this.stumpDecorators;
    }

    public List<TreeDecorator> logDecorators() {
        return this.logDecorators;
    }

    @Override // net.minecraft.world.level.levelgen.feature.Feature
    public MapCodec<FallenTreeFeature> codec() {
        return CODEC;
    }

    @Override // net.minecraft.world.level.levelgen.feature.Feature
    public boolean place(final WorldGenLevel level, final ChunkGenerator chunkGenerator, final RandomSource random, final BlockPos origin) {
        placeFallenTree(origin, level, random);
        return true;
    }

    private void placeFallenTree(final BlockPos origin, final WorldGenLevel level, final RandomSource random) {
        placeStump(level, random, origin.mutable());
        Direction direction = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        int logLength = this.logLength.sample(random) - 2;
        BlockPos.MutableBlockPos logStartPos = origin.relative(direction, 2 + random.nextInt(2)).mutable();
        setGroundHeightForFallenLogStartPos(level, logStartPos);
        if (canPlaceEntireFallenLog(level, logLength, logStartPos, direction)) {
            placeFallenLog(level, random, logLength, logStartPos, direction);
        }
    }

    private void setGroundHeightForFallenLogStartPos(final WorldGenLevel level, final BlockPos.MutableBlockPos logStartPos) {
        logStartPos.move(Direction.UP, 1);
        for (int i = 0; i < 6 && !mayPlaceOn(level, logStartPos); i++) {
            logStartPos.move(Direction.DOWN);
        }
    }

    private void placeStump(final WorldGenLevel level, final RandomSource random, final BlockPos.MutableBlockPos stumpPos) {
        BlockPos stump = placeLogBlock(level, random, stumpPos, Function.identity());
        decorateLogs(level, random, Set.of(stump), this.stumpDecorators);
    }

    private boolean canPlaceEntireFallenLog(final WorldGenLevel level, final int logLength, final BlockPos.MutableBlockPos logStartPos, final Direction direction) {
        int gapInGround = 0;
        for (int i = 0; i < logLength; i++) {
            if (!TreeFeature.validTreePos(level, logStartPos)) {
                return false;
            }
            if (!isOverSolidGround(level, logStartPos)) {
                gapInGround++;
                if (gapInGround > 2) {
                    return false;
                }
            } else {
                gapInGround = 0;
            }
            logStartPos.move(direction);
        }
        logStartPos.move(direction.getOpposite(), logLength);
        return true;
    }

    private void placeFallenLog(final WorldGenLevel level, final RandomSource random, final int logLength, final BlockPos.MutableBlockPos logStartPos, final Direction direction) {
        Set<BlockPos> fallenLog = new HashSet<>();
        for (int i = 0; i < logLength; i++) {
            fallenLog.add(placeLogBlock(level, random, logStartPos, getSidewaysStateModifier(direction)));
            logStartPos.move(direction);
        }
        decorateLogs(level, random, fallenLog, this.logDecorators);
    }

    private boolean mayPlaceOn(final LevelAccessor level, final BlockPos blockPos) {
        return TreeFeature.validTreePos(level, blockPos) && isOverSolidGround(level, blockPos);
    }

    private boolean isOverSolidGround(final LevelAccessor level, final BlockPos blockPos) {
        return level.getBlockState(blockPos.below()).isFaceSturdy(level, blockPos, Direction.UP);
    }

    private BlockPos placeLogBlock(final WorldGenLevel level, final RandomSource random, final BlockPos.MutableBlockPos blockPos, final Function<BlockState, BlockState> sidewaysStateModifier) {
        level.setBlockAndUpdate(blockPos, sidewaysStateModifier.apply(this.trunkProvider.value().getState(level, random, blockPos)));
        markAboveForPostProcessing(level, blockPos);
        return blockPos.immutable();
    }

    private void decorateLogs(final WorldGenLevel level, final RandomSource random, final Set<BlockPos> logs, final List<TreeDecorator> decorators) {
        if (!decorators.isEmpty()) {
            TreeDecorator.Context decoratorContext = new TreeDecorator.Context(level, getDecorationSetter(level), random, logs, Set.of(), Set.of());
            decorators.forEach(decorator -> {
                decorator.place(decoratorContext);
            });
        }
    }

    private BiConsumer<BlockPos, BlockState> getDecorationSetter(final WorldGenLevel level) {
        return pos, state -> {
            level.setBlock(pos, state, 19);
        };
    }

    private static Function<BlockState, BlockState> getSidewaysStateModifier(final Direction direction) {
        return state -> {
            return state.trySetValue(RotatedPillarBlock.AXIS, direction.getAxis());
        };
    }

    public static Builder builder(final BlockStateProvider trunkProvider, final IntProvider logLength) {
        return new Builder(trunkProvider, logLength);
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/levelgen/feature/FallenTreeFeature$Builder.class */
    public static class Builder {
        private final BlockStateProvider trunkProvider;
        private final IntProvider logLength;
        private final List<TreeDecorator> stumpDecorators = new ArrayList();
        private final List<TreeDecorator> logDecorators = new ArrayList();

        public Builder(final BlockStateProvider trunkProvider, final IntProvider logLength) {
            this.trunkProvider = trunkProvider;
            this.logLength = logLength;
        }

        public Builder stumpDecorator(final TreeDecorator stumpDecorator) {
            this.stumpDecorators.add(stumpDecorator);
            return this;
        }

        public Builder logDecorator(final TreeDecorator logDecorator) {
            this.logDecorators.add(logDecorator);
            return this;
        }

        public FallenTreeFeature build() {
            return new FallenTreeFeature(Holder.direct(this.trunkProvider), this.logLength, List.copyOf(this.stumpDecorators), List.copyOf(this.logDecorators));
        }
    }
}
