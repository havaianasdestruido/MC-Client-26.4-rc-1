package net.minecraft.world.level.block;

import com.google.common.annotations.VisibleForTesting;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;

/* loaded from: client (1).jar:net/minecraft/world/level/block/MultifaceSpreader.class */
public class MultifaceSpreader {
    public static final SpreadType[] DEFAULT_SPREAD_ORDER = {SpreadType.SAME_POSITION, SpreadType.SAME_PLANE, SpreadType.WRAP_AROUND};
    private final SpreadConfig config;

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/world/level/block/MultifaceSpreader$SpreadPredicate.class */
    public interface SpreadPredicate {
        boolean test(final BlockGetter level, final BlockPos sourcePos, final SpreadPos spreadPos);
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/block/MultifaceSpreader$SpreadType.class */
    public enum SpreadType {
        SAME_POSITION { // from class: net.minecraft.world.level.block.MultifaceSpreader.SpreadType.1
            @Override // net.minecraft.world.level.block.MultifaceSpreader.SpreadType
            public SpreadPos getSpreadPos(final BlockPos pos, final Direction spreadDirection, final Direction fromFace) {
                return new SpreadPos(pos, spreadDirection);
            }
        },
        SAME_PLANE { // from class: net.minecraft.world.level.block.MultifaceSpreader.SpreadType.2
            @Override // net.minecraft.world.level.block.MultifaceSpreader.SpreadType
            public SpreadPos getSpreadPos(final BlockPos pos, final Direction spreadDirection, final Direction fromFace) {
                return new SpreadPos(pos.relative(spreadDirection), fromFace);
            }
        },
        WRAP_AROUND { // from class: net.minecraft.world.level.block.MultifaceSpreader.SpreadType.3
            @Override // net.minecraft.world.level.block.MultifaceSpreader.SpreadType
            public SpreadPos getSpreadPos(final BlockPos pos, final Direction spreadDirection, final Direction fromFace) {
                return new SpreadPos(pos.relative(spreadDirection).relative(fromFace), spreadDirection.getOpposite());
            }
        };

        public abstract SpreadPos getSpreadPos(final BlockPos pos, final Direction spreadDirection, final Direction fromFace);
    }

    public MultifaceSpreader(final MultifaceBlock multifaceBlock) {
        this(new DefaultSpreaderConfig(multifaceBlock));
    }

    public MultifaceSpreader(final SpreadConfig config) {
        this.config = config;
    }

    public boolean canSpreadInAnyDirection(final BlockState state, final BlockGetter level, final BlockPos pos, final Direction startingFace) {
        return Direction.stream().anyMatch(spreadDirection -> {
            SpreadConfig spreadConfig = this.config;
            Objects.requireNonNull(spreadConfig);
            return getSpreadFromFaceTowardDirection(state, level, pos, startingFace, spreadDirection, this::canSpreadInto).isPresent();
        });
    }

    public Optional<SpreadPos> spreadFromRandomFaceTowardRandomDirection(final BlockState state, final LevelAccessor level, final BlockPos pos, final RandomSource random) {
        return (Optional) Direction.allShuffled(random).stream().filter(faceDirection -> {
            return this.config.canSpreadFrom(state, faceDirection);
        }).map(faceDirection2 -> {
            return spreadFromFaceTowardRandomDirection(state, level, pos, faceDirection2, random, false);
        }).filter((v0) -> {
            return v0.isPresent();
        }).findFirst().orElse(Optional.empty());
    }

    public long spreadAll(final BlockState state, final LevelAccessor level, final BlockPos pos, final boolean postProcess) {
        return ((Long) Direction.stream().filter(faceDirection -> {
            return this.config.canSpreadFrom(state, faceDirection);
        }).map(faceDirection2 -> {
            return Long.valueOf(spreadFromFaceTowardAllDirections(state, level, pos, faceDirection2, postProcess));
        }).reduce(0L, (v0, v1) -> {
            return Long.sum(v0, v1);
        })).longValue();
    }

    public Optional<SpreadPos> spreadFromFaceTowardRandomDirection(final BlockState state, final LevelAccessor level, final BlockPos pos, final Direction startingFace, final RandomSource random, final boolean postProcess) {
        return (Optional) Direction.allShuffled(random).stream().map(spreadDirection -> {
            return spreadFromFaceTowardDirection(state, level, pos, startingFace, spreadDirection, postProcess);
        }).filter((v0) -> {
            return v0.isPresent();
        }).findFirst().orElse(Optional.empty());
    }

    private long spreadFromFaceTowardAllDirections(final BlockState state, final LevelAccessor level, final BlockPos pos, final Direction startingFace, final boolean postProcess) {
        return Direction.stream().map(spreadDirection -> {
            return spreadFromFaceTowardDirection(state, level, pos, startingFace, spreadDirection, postProcess);
        }).filter((v0) -> {
            return v0.isPresent();
        }).count();
    }

    @VisibleForTesting
    public Optional<SpreadPos> spreadFromFaceTowardDirection(final BlockState state, final LevelAccessor level, final BlockPos pos, final Direction fromFace, final Direction spreadDirection, final boolean postProcess) {
        SpreadConfig spreadConfig = this.config;
        Objects.requireNonNull(spreadConfig);
        return getSpreadFromFaceTowardDirection(state, level, pos, fromFace, spreadDirection, this::canSpreadInto).flatMap(spreadPos -> {
            return spreadToFace(level, spreadPos, postProcess);
        });
    }

    public Optional<SpreadPos> getSpreadFromFaceTowardDirection(final BlockState state, final BlockGetter level, final BlockPos pos, final Direction startingFace, final Direction spreadDirection, final SpreadPredicate canSpreadInto) {
        SpreadType[] spreadTypes;
        if (spreadDirection.getAxis() == startingFace.getAxis()) {
            return Optional.empty();
        }
        if (!this.config.isOtherBlockValidAsSource(state) && (!this.config.hasFace(state, startingFace) || this.config.hasFace(state, spreadDirection))) {
            return Optional.empty();
        }
        for (SpreadType type : this.config.getSpreadTypes()) {
            SpreadPos spreadPos = type.getSpreadPos(pos, spreadDirection, startingFace);
            if (canSpreadInto.test(level, pos, spreadPos)) {
                return Optional.of(spreadPos);
            }
        }
        return Optional.empty();
    }

    public Optional<SpreadPos> spreadToFace(final LevelAccessor level, final SpreadPos spreadPos, final boolean postProcess) {
        BlockState oldState = level.getBlockState(spreadPos.pos());
        if (this.config.placeBlock(level, spreadPos, oldState, postProcess)) {
            return Optional.of(spreadPos);
        }
        return Optional.empty();
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/block/MultifaceSpreader$SpreadPos.class */
    public static final class SpreadPos extends Record {
        private final BlockPos pos;
        private final Direction face;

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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.block.MultifaceSpreader.SpreadPos.toString():java.lang.String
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.block.MultifaceSpreader.SpreadPos.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.block.MultifaceSpreader.SpreadPos.hashCode():int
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.block.MultifaceSpreader.SpreadPos.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.world.level.block.MultifaceSpreader.SpreadPos.equals(java.lang.Object):boolean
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.block.MultifaceSpreader.SpreadPos.equals(java.lang.Object):boolean");
        }

        public SpreadPos(BlockPos pos, Direction face) {
            this.pos = pos;
            this.face = face;
        }

        public BlockPos pos() {
            return this.pos;
        }

        public Direction face() {
            return this.face;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/block/MultifaceSpreader$SpreadConfig.class */
    public interface SpreadConfig {
        BlockState getStateForPlacement(final BlockState oldState, final BlockGetter level, final BlockPos placementPos, final Direction placementDirection);

        boolean canSpreadInto(final BlockGetter level, final BlockPos sourcePos, final SpreadPos spreadPos);

        default SpreadType[] getSpreadTypes() {
            return MultifaceSpreader.DEFAULT_SPREAD_ORDER;
        }

        default boolean hasFace(final BlockState state, final Direction face) {
            return MultifaceBlock.hasFace(state, face);
        }

        default boolean isOtherBlockValidAsSource(final BlockState state) {
            return false;
        }

        default boolean canSpreadFrom(final BlockState state, final Direction face) {
            return isOtherBlockValidAsSource(state) || hasFace(state, face);
        }

        default boolean placeBlock(final LevelAccessor level, final SpreadPos spreadPos, final BlockState oldState, final boolean postProcess) {
            BlockState spreadState = getStateForPlacement(oldState, level, spreadPos.pos(), spreadPos.face());
            if (spreadState != null) {
                if (postProcess) {
                    level.getChunk(spreadPos.pos()).markPosForPostProcessing(spreadPos.pos());
                }
                return level.setBlock(spreadPos.pos(), spreadState, 2);
            }
            return false;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/block/MultifaceSpreader$DefaultSpreaderConfig.class */
    public static class DefaultSpreaderConfig implements SpreadConfig {
        protected final MultifaceBlock block;

        public DefaultSpreaderConfig(final MultifaceBlock block) {
            this.block = block;
        }

        @Override // net.minecraft.world.level.block.MultifaceSpreader.SpreadConfig
        public BlockState getStateForPlacement(final BlockState oldState, final BlockGetter level, final BlockPos placementPos, final Direction placementDirection) {
            return this.block.getStateForPlacement(oldState, level, placementPos, placementDirection);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        public boolean stateCanBeReplaced(final BlockGetter level, final BlockPos sourcePos, final BlockPos placementPos, final Direction placementDirection, final BlockState existingState) {
            return existingState.isAir() || existingState.is((BlockState) this.block) || (existingState.is((BlockState) Blocks.WATER) && existingState.getFluidState().isSource());
        }

        @Override // net.minecraft.world.level.block.MultifaceSpreader.SpreadConfig
        public boolean canSpreadInto(final BlockGetter level, final BlockPos sourcePos, final SpreadPos spreadPos) {
            BlockState existingState = level.getBlockState(spreadPos.pos());
            return stateCanBeReplaced(level, sourcePos, spreadPos.pos(), spreadPos.face(), existingState) && this.block.isValidStateForPlacement(level, existingState, spreadPos.pos(), spreadPos.face());
        }
    }
}
