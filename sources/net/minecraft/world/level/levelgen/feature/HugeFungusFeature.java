package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.GrowingPlantHeadBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/feature/HugeFungusFeature.class */
public final class HugeFungusFeature extends Record implements Feature {
    private final BlockState validBaseState;
    private final BlockState stemState;
    private final BlockState hatState;
    private final BlockState decorState;
    private final BlockPredicate replaceableBlocks;
    private final boolean planted;
    private static final float HUGE_PROBABILITY = 0.06f;
    public static final MapCodec<HugeFungusFeature> CODEC = RecordCodecBuilder.mapCodec(i -> {
        return i.group(BlockState.CODEC.fieldOf("valid_base_block").forGetter((v0) -> {
            return v0.validBaseState();
        }), BlockState.CODEC.fieldOf("stem_state").forGetter((v0) -> {
            return v0.stemState();
        }), BlockState.CODEC.fieldOf("hat_state").forGetter((v0) -> {
            return v0.hatState();
        }), BlockState.CODEC.fieldOf("decor_state").forGetter((v0) -> {
            return v0.decorState();
        }), BlockPredicate.CODEC.fieldOf("replaceable_blocks").forGetter((v0) -> {
            return v0.replaceableBlocks();
        }), Codec.BOOL.optionalFieldOf("planted", false).forGetter((v0) -> {
            return v0.planted();
        })).apply(i, (v1, v2, v3, v4, v5, v6) -> {
            return new HugeFungusFeature(v1, v2, v3, v4, v5, v6);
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
    /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.levelgen.feature.HugeFungusFeature.toString():java.lang.String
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
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.levelgen.feature.HugeFungusFeature.toString():java.lang.String");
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
    /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.levelgen.feature.HugeFungusFeature.hashCode():int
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
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.levelgen.feature.HugeFungusFeature.hashCode():int");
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
    /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.world.level.levelgen.feature.HugeFungusFeature.equals(java.lang.Object):boolean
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
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.levelgen.feature.HugeFungusFeature.equals(java.lang.Object):boolean");
    }

    public HugeFungusFeature(BlockState validBaseState, BlockState stemState, BlockState hatState, BlockState decorState, BlockPredicate replaceableBlocks, boolean planted) {
        this.validBaseState = validBaseState;
        this.stemState = stemState;
        this.hatState = hatState;
        this.decorState = decorState;
        this.replaceableBlocks = replaceableBlocks;
        this.planted = planted;
    }

    public BlockState validBaseState() {
        return this.validBaseState;
    }

    public BlockState stemState() {
        return this.stemState;
    }

    public BlockState hatState() {
        return this.hatState;
    }

    public BlockState decorState() {
        return this.decorState;
    }

    public BlockPredicate replaceableBlocks() {
        return this.replaceableBlocks;
    }

    public boolean planted() {
        return this.planted;
    }

    @Override // net.minecraft.world.level.levelgen.feature.Feature
    public MapCodec<HugeFungusFeature> codec() {
        return CODEC;
    }

    @Override // net.minecraft.world.level.levelgen.feature.Feature
    public boolean place(final WorldGenLevel level, final ChunkGenerator chunkGenerator, final RandomSource random, final BlockPos origin) {
        Block allowedBaseBlock = this.validBaseState.getBlock();
        BlockPos newOrigin = null;
        BlockState belowState = level.getBlockState(origin.below());
        if (belowState.is((BlockState) allowedBaseBlock)) {
            newOrigin = origin;
        }
        if (newOrigin == null) {
            return false;
        }
        int totalHeight = Mth.nextInt(random, 4, 13);
        if (random.nextInt(12) == 0) {
            totalHeight *= 2;
        }
        if (!planted()) {
            int maxHeight = chunkGenerator.getGenDepth();
            if (newOrigin.getY() + totalHeight + 1 >= maxHeight) {
                return false;
            }
        }
        boolean isHuge = !planted() && random.nextFloat() < HUGE_PROBABILITY;
        level.setBlock(origin, Blocks.AIR.defaultBlockState(), 260);
        placeStem(level, random, newOrigin, totalHeight, isHuge);
        placeHat(level, random, newOrigin, totalHeight, isHuge);
        return true;
    }

    private boolean isReplaceable(final WorldGenLevel level, final BlockPos pos, final boolean checkNonReplaceablePlants) {
        if (level.isStateAtPosition(pos, (v0) -> {
            return v0.canBeReplaced();
        })) {
            return true;
        }
        if (checkNonReplaceablePlants) {
            return this.replaceableBlocks.test(level, pos);
        }
        return false;
    }

    private void placeStem(final WorldGenLevel level, final RandomSource random, final BlockPos surfaceOrigin, final int totalHeight, final boolean isHuge) {
        BlockPos.MutableBlockPos blockPos = new BlockPos.MutableBlockPos();
        int stemRadius = isHuge ? 1 : 0;
        for (int dx = -stemRadius; dx <= stemRadius; dx++) {
            for (int dz = -stemRadius; dz <= stemRadius; dz++) {
                boolean cornerOfHugeStem = isHuge && Mth.abs(dx) == stemRadius && Mth.abs(dz) == stemRadius;
                for (int dy = 0; dy < totalHeight; dy++) {
                    blockPos.setWithOffset(surfaceOrigin, dx, dy, dz);
                    if (isReplaceable(level, blockPos, true)) {
                        if (this.planted) {
                            if (!level.getBlockState(blockPos.below()).isAir()) {
                                level.destroyBlock(blockPos, true);
                            }
                            level.setBlockAndUpdate(blockPos, this.stemState);
                        } else if (cornerOfHugeStem) {
                            if (random.nextFloat() < 0.1f) {
                                setBlock(level, blockPos, this.stemState);
                            }
                        } else {
                            setBlock(level, blockPos, this.stemState);
                        }
                    }
                }
            }
        }
    }

    private void placeHat(final WorldGenLevel level, final RandomSource random, final BlockPos surfaceOrigin, final int totalHeight, final boolean isHuge) {
        BlockPos.MutableBlockPos blockPos = new BlockPos.MutableBlockPos();
        boolean placeVines = this.hatState.is((BlockState) Blocks.NETHER_WART_BLOCK);
        int hatHeight = Math.min(random.nextInt(1 + (totalHeight / 3)) + 5, totalHeight);
        int hatStartY = totalHeight - hatHeight;
        int dy = hatStartY;
        while (dy <= totalHeight) {
            int radius = dy < totalHeight - random.nextInt(3) ? 2 : 1;
            if (hatHeight > 8 && dy < hatStartY + 4) {
                radius = 3;
            }
            if (isHuge) {
                radius++;
            }
            int dx = -radius;
            while (dx <= radius) {
                int dz = -radius;
                while (dz <= radius) {
                    boolean isEdgeX = dx == (-radius) || dx == radius;
                    boolean isEdgeZ = dz == (-radius) || dz == radius;
                    boolean inside = (isEdgeX || isEdgeZ || dy == totalHeight) ? false : true;
                    boolean corner = isEdgeX && isEdgeZ;
                    boolean isHatBottom = dy < hatStartY + 3;
                    blockPos.setWithOffset(surfaceOrigin, dx, dy, dz);
                    if (isReplaceable(level, blockPos, false)) {
                        if (this.planted && !level.getBlockState(blockPos.below()).isAir()) {
                            level.destroyBlock(blockPos, true);
                        }
                        if (isHatBottom) {
                            if (!inside) {
                                placeHatDropBlock(level, random, blockPos, placeVines);
                            }
                        } else if (inside) {
                            placeHatBlock(level, random, blockPos, 0.1f, 0.2f, placeVines ? 0.1f : 0.0f);
                        } else if (corner) {
                            placeHatBlock(level, random, blockPos, 0.01f, 0.7f, placeVines ? 0.083f : 0.0f);
                        } else {
                            placeHatBlock(level, random, blockPos, 5.0E-4f, 0.98f, placeVines ? 0.07f : 0.0f);
                        }
                    }
                    dz++;
                }
                dx++;
            }
            dy++;
        }
    }

    private void placeHatBlock(final LevelAccessor level, final RandomSource random, final BlockPos.MutableBlockPos blockPos, final float decorBlockProbability, final float hatBlockProbability, final float vinesProbability) {
        if (random.nextFloat() < decorBlockProbability) {
            setBlock(level, blockPos, this.decorState);
        } else if (random.nextFloat() < hatBlockProbability) {
            setBlock(level, blockPos, this.hatState);
            if (random.nextFloat() < vinesProbability) {
                tryPlaceWeepingVines(blockPos, level, random);
            }
        }
    }

    private void placeHatDropBlock(final LevelAccessor level, final RandomSource random, final BlockPos blockPos, final boolean placeVines) {
        if (level.getBlockState(blockPos.below()).is((BlockState) this.hatState.getBlock())) {
            setBlock(level, blockPos, this.hatState);
        } else if (random.nextFloat() < 0.15d) {
            setBlock(level, blockPos, this.hatState);
            if (placeVines && random.nextInt(11) == 0) {
                tryPlaceWeepingVines(blockPos, level, random);
            }
        }
    }

    private static void tryPlaceWeepingVines(final BlockPos hatBlockPos, final LevelAccessor level, final RandomSource random) {
        BlockPos.MutableBlockPos placePos = hatBlockPos.mutable().move(Direction.DOWN);
        if (!level.isEmptyBlock(placePos)) {
            return;
        }
        int goalVineHeight = Mth.nextInt(random, 1, 5);
        if (random.nextInt(7) == 0) {
            goalVineHeight *= 2;
        }
        placeWeepingVinesColumn(level, random, placePos, goalVineHeight, 23, 25);
    }

    private static void placeWeepingVinesColumn(final LevelAccessor level, final RandomSource random, final BlockPos origin, final int totalHeight, final int minAge, final int naxAge) {
        BlockPos.MutableBlockPos placePos = origin.mutable();
        for (int height = 0; height <= totalHeight; height++) {
            if (level.isEmptyBlock(placePos)) {
                if (height == totalHeight || !level.isEmptyBlock(placePos.below())) {
                    level.setBlock(placePos, Blocks.WEEPING_VINES.defaultBlockState().setValue(GrowingPlantHeadBlock.AGE, Integer.valueOf(Mth.nextInt(random, minAge, naxAge))), 2);
                    return;
                }
                level.setBlock(placePos, Blocks.WEEPING_VINES_PLANT.defaultBlockState(), 2);
            }
            placePos.move(Direction.DOWN);
        }
    }
}
