package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.List;
import java.util.Objects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.codec.RegistryCodecs;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.MultifaceSpreadeableBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/feature/MultifaceGrowthFeature.class */
public final class MultifaceGrowthFeature extends Record implements Feature {
    private final Block placeBlock;
    private final int searchRange;
    private final boolean canPlaceOnFloor;
    private final boolean canPlaceOnCeiling;
    private final boolean canPlaceOnWall;
    private final float chanceOfSpreading;
    private final HolderSet<Block> canBePlacedOn;
    public static final MapCodec<MultifaceGrowthFeature> CODEC = RecordCodecBuilder.mapCodec(i -> {
        return i.group(BuiltInRegistries.BLOCK.byNameCodec().validate(MultifaceGrowthFeature::validateBlock).fieldOf("block").forGetter((v0) -> {
            return v0.placeBlock();
        }), Codec.intRange(1, 64).optionalFieldOf("search_range", 10).forGetter((v0) -> {
            return v0.searchRange();
        }), Codec.BOOL.optionalFieldOf("can_place_on_floor", false).forGetter((v0) -> {
            return v0.canPlaceOnFloor();
        }), Codec.BOOL.optionalFieldOf("can_place_on_ceiling", false).forGetter((v0) -> {
            return v0.canPlaceOnCeiling();
        }), Codec.BOOL.optionalFieldOf("can_place_on_wall", false).forGetter((v0) -> {
            return v0.canPlaceOnWall();
        }), Codec.floatRange(0.0f, 1.0f).optionalFieldOf("chance_of_spreading", Float.valueOf(0.5f)).forGetter((v0) -> {
            return v0.chanceOfSpreading();
        }), RegistryCodecs.holderSet(Registries.BLOCK).fieldOf("can_be_placed_on").forGetter((v0) -> {
            return v0.canBePlacedOn();
        })).apply(i, (v1, v2, v3, v4, v5, v6, v7) -> {
            return new MultifaceGrowthFeature(v1, v2, v3, v4, v5, v6, v7);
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
    /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.levelgen.feature.MultifaceGrowthFeature.toString():java.lang.String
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
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.levelgen.feature.MultifaceGrowthFeature.toString():java.lang.String");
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
    /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.levelgen.feature.MultifaceGrowthFeature.hashCode():int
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
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.levelgen.feature.MultifaceGrowthFeature.hashCode():int");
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
    /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.world.level.levelgen.feature.MultifaceGrowthFeature.equals(java.lang.Object):boolean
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
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.levelgen.feature.MultifaceGrowthFeature.equals(java.lang.Object):boolean");
    }

    public MultifaceGrowthFeature(Block placeBlock, int searchRange, boolean canPlaceOnFloor, boolean canPlaceOnCeiling, boolean canPlaceOnWall, float chanceOfSpreading, HolderSet<Block> canBePlacedOn) {
        this.placeBlock = placeBlock;
        this.searchRange = searchRange;
        this.canPlaceOnFloor = canPlaceOnFloor;
        this.canPlaceOnCeiling = canPlaceOnCeiling;
        this.canPlaceOnWall = canPlaceOnWall;
        this.chanceOfSpreading = chanceOfSpreading;
        this.canBePlacedOn = canBePlacedOn;
    }

    public Block placeBlock() {
        return this.placeBlock;
    }

    public int searchRange() {
        return this.searchRange;
    }

    public boolean canPlaceOnFloor() {
        return this.canPlaceOnFloor;
    }

    public boolean canPlaceOnCeiling() {
        return this.canPlaceOnCeiling;
    }

    public boolean canPlaceOnWall() {
        return this.canPlaceOnWall;
    }

    public float chanceOfSpreading() {
        return this.chanceOfSpreading;
    }

    public HolderSet<Block> canBePlacedOn() {
        return this.canBePlacedOn;
    }

    private static DataResult<Block> validateBlock(final Block block) {
        if (block instanceof MultifaceSpreadeableBlock) {
            MultifaceSpreadeableBlock multifaceBlock = (MultifaceSpreadeableBlock) block;
            return DataResult.success(multifaceBlock);
        }
        return DataResult.error(() -> {
            return "Growth block should be a multiface spreadeable block";
        });
    }

    @Override // net.minecraft.world.level.levelgen.feature.Feature
    public MapCodec<MultifaceGrowthFeature> codec() {
        return CODEC;
    }

    @Override // net.minecraft.world.level.levelgen.feature.Feature
    public boolean place(final WorldGenLevel level, final ChunkGenerator chunkGenerator, final RandomSource random, final BlockPos origin) {
        if (!isAirOrWater(level.getBlockState(origin))) {
            return false;
        }
        Block block = this.placeBlock;
        if (!(block instanceof MultifaceSpreadeableBlock)) {
            return false;
        }
        MultifaceSpreadeableBlock placerBlock = (MultifaceSpreadeableBlock) block;
        List<Direction> searchDirections = getShuffledDirections(random);
        if (placeGrowthIfPossible(placerBlock, level, origin, level.getBlockState(origin), random, searchDirections)) {
            return true;
        }
        BlockPos.MutableBlockPos pos = origin.mutable();
        for (Direction searchDirection : searchDirections) {
            pos.set(origin);
            List<Direction> placementDirections = getShuffledDirectionsExcept(random, searchDirection.getOpposite());
            for (int i = 0; i < this.searchRange; i++) {
                pos.setWithOffset(origin, searchDirection);
                BlockState state = level.getBlockState(pos);
                if (isAirOrWater(state) || state.is((BlockState) this.placeBlock)) {
                    if (placeGrowthIfPossible(placerBlock, level, pos, state, random, placementDirections)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public boolean placeGrowthIfPossible(final MultifaceSpreadeableBlock placerBlock, final WorldGenLevel level, final BlockPos pos, final BlockState oldState, final RandomSource random, final List<Direction> placementDirections) {
        BlockPos.MutableBlockPos mutable = pos.mutable();
        for (Direction placementDirection : placementDirections) {
            BlockState neighbourState = level.getBlockState(mutable.setWithOffset(pos, placementDirection));
            if (neighbourState.is((HolderSet) this.canBePlacedOn)) {
                BlockState newState = placerBlock.getStateForPlacement(oldState, level, pos, placementDirection);
                if (newState == null) {
                    return false;
                }
                level.setBlockAndUpdate(pos, newState);
                level.getChunk(pos).markPosForPostProcessing(pos);
                if (random.nextFloat() < this.chanceOfSpreading) {
                    placerBlock.getSpreader().spreadFromFaceTowardRandomDirection(newState, level, pos, placementDirection, random, true);
                    return true;
                }
                return true;
            }
        }
        return false;
    }

    private ObjectArrayList<Direction> validDirections() {
        ObjectArrayList<Direction> validDirections = new ObjectArrayList<>(6);
        if (this.canPlaceOnCeiling) {
            validDirections.add(Direction.UP);
        }
        if (this.canPlaceOnFloor) {
            validDirections.add(Direction.DOWN);
        }
        if (this.canPlaceOnWall) {
            Direction.Plane plane = Direction.Plane.HORIZONTAL;
            Objects.requireNonNull(validDirections);
            plane.forEach((v1) -> {
                r1.add(v1);
            });
        }
        return validDirections;
    }

    private List<Direction> getShuffledDirectionsExcept(final RandomSource random, final Direction excludeDirection) {
        return Util.toShuffledList(validDirections().stream().filter(direction -> {
            return direction != excludeDirection;
        }), random);
    }

    private List<Direction> getShuffledDirections(final RandomSource random) {
        return Util.shuffledCopy(validDirections(), random);
    }

    private static boolean isAirOrWater(final BlockState state) {
        return state.isAir() || state.is((BlockState) Blocks.WATER);
    }
}
