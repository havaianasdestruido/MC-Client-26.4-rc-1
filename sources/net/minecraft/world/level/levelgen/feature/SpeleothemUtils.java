package net.minecraft.world.level.levelgen.feature;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.serialization.Codec;
import java.util.function.Consumer;
import java.util.function.UnaryOperator;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderSet;
import net.minecraft.util.Mth;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.PointedDripstoneBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.SpeleothemThickness;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/feature/SpeleothemUtils.class */
public class SpeleothemUtils {
    /* JADX INFO: Access modifiers changed from: protected */
    public static double getSpeleothemHeight(double xzDistanceFromCenter, final double speleothemRadius, final double scale, final double bluntness) {
        if (xzDistanceFromCenter < bluntness) {
            xzDistanceFromCenter = bluntness;
        }
        double r = (xzDistanceFromCenter / speleothemRadius) * 0.384d;
        double part1 = 0.75d * Math.pow(r, 1.3333333333333333d);
        double part2 = Math.pow(r, 0.6666666666666666d);
        double part3 = 0.3333333333333333d * Math.log(r);
        double heightRelativeToMaxRadius = scale * ((part1 - part2) - part3);
        return (Math.max(heightRelativeToMaxRadius, (double) RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) / 0.384d) * speleothemRadius;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static boolean isCircleMostlyEmbeddedInStone(final WorldGenLevel level, final BlockPos center, final int xzRadius) {
        if (isEmptyOrWaterOrLava(level, center)) {
            return false;
        }
        float angleIncrement = 6.0f / xzRadius;
        float f = 0.0f;
        while (true) {
            float angle = f;
            if (angle < 6.2831855f) {
                int dx = (int) (Mth.cos(angle) * xzRadius);
                int dz = (int) (Mth.sin(angle) * xzRadius);
                if (!isEmptyOrWaterOrLava(level, center.offset(dx, 0, dz))) {
                    f = angle + angleIncrement;
                } else {
                    return false;
                }
            } else {
                return true;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static boolean isEmptyOrWater(final LevelAccessor level, final BlockPos pos) {
        return level.isStateAtPosition(pos, SpeleothemUtils::isEmptyOrWater);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static boolean isEmptyOrWaterOrLava(final LevelAccessor level, final BlockPos pos) {
        return level.isStateAtPosition(pos, SpeleothemUtils::isEmptyOrWaterOrLava);
    }

    protected static void buildBaseToTipColumn(final Direction direction, final int totalLength, final boolean mergedTip, final Consumer<BlockState> consumer, final Block pointedBlock) {
        if (totalLength >= 3) {
            consumer.accept(createPointedBlock(direction, SpeleothemThickness.BASE, pointedBlock));
            for (int i = 0; i < totalLength - 3; i++) {
                consumer.accept(createPointedBlock(direction, SpeleothemThickness.MIDDLE, pointedBlock));
            }
        }
        if (totalLength >= 2) {
            consumer.accept(createPointedBlock(direction, SpeleothemThickness.FRUSTUM, pointedBlock));
        }
        if (totalLength >= 1) {
            consumer.accept(createPointedBlock(direction, mergedTip ? SpeleothemThickness.TIP_MERGE : SpeleothemThickness.TIP, pointedBlock));
        }
    }

    protected static void buildBaseToTipColumn(final Direction direction, final int totalLength, final boolean mergedTip, final Consumer<BlockState> consumer, final Block pointedBlock, final BaseBlockTransformer baseBlockTransformer) {
        SpeleothemThickness thickness;
        int remainingLength = totalLength;
        while (remainingLength > 0) {
            boolean isColumnBase = remainingLength == totalLength;
            if (remainingLength == 2) {
                thickness = SpeleothemThickness.FRUSTUM;
            } else if (remainingLength == 1) {
                thickness = mergedTip ? SpeleothemThickness.TIP_MERGE : SpeleothemThickness.TIP;
            } else if (isColumnBase) {
                thickness = SpeleothemThickness.BASE;
            } else {
                thickness = SpeleothemThickness.MIDDLE;
            }
            BlockState state = createPointedBlock(direction, thickness, pointedBlock);
            consumer.accept(isColumnBase ? baseBlockTransformer.transform(state) : state);
            remainingLength--;
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static void growSpeleothem(final LevelAccessor level, final BlockPos startPos, final Direction tipDirection, final int height, final boolean mergedTip, final Block baseBlock, final Block pointedBlock, final HolderSet<Block> replaceableBlocks) {
        growSpeleothem(level, startPos, tipDirection, height, mergedTip, baseBlock, pointedBlock, replaceableBlocks, BaseBlockTransformer.NONE);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static void growSpeleothem(final LevelAccessor level, final BlockPos startPos, final Direction tipDirection, final int height, final boolean mergedTip, final Block baseBlock, final Block pointedBlock, final HolderSet<Block> replaceableBlocks, final BaseBlockTransformer baseBlockTransformer) {
        if (!isBase(level.getBlockState(startPos.relative(tipDirection.getOpposite())), baseBlock, replaceableBlocks)) {
            return;
        }
        BlockPos.MutableBlockPos pos = startPos.mutable();
        buildBaseToTipColumn(tipDirection, height, mergedTip, state -> {
            if (state.is((BlockState) pointedBlock)) {
                state = state.setValue(PointedDripstoneBlock.WATERLOGGED, Boolean.valueOf(level.isWaterAt(pos)));
            }
            level.setBlock(pos, state, 2);
            pos.move(tipDirection);
        }, pointedBlock, baseBlockTransformer);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static boolean placeBaseBlockIfPossible(final LevelAccessor level, final BlockPos pos, final Block baseBlock, final HolderSet<Block> replaceableBlocks) {
        BlockState state = level.getBlockState(pos);
        if (state.is((HolderSet) replaceableBlocks)) {
            level.setBlock(pos, baseBlock.defaultBlockState(), 2);
            return true;
        }
        return false;
    }

    private static BlockState createPointedBlock(final Direction direction, final SpeleothemThickness thickness, final Block pointedBlock) {
        return pointedBlock.defaultBlockState().setValue(PointedDripstoneBlock.TIP_DIRECTION, direction).setValue(PointedDripstoneBlock.THICKNESS, thickness);
    }

    public static boolean isBaseOrLava(final BlockState state, final Block baseBlock, final HolderSet<Block> replaceableBlocks) {
        return isBase(state, baseBlock, replaceableBlocks) || state.is((BlockState) Blocks.LAVA);
    }

    public static boolean isBase(final BlockState state, final Block baseBlock, final HolderSet<Block> replaceableBlocks) {
        return state.is((BlockState) baseBlock) || state.is((HolderSet) replaceableBlocks);
    }

    public static boolean isEmptyOrWater(final BlockState state) {
        return state.isAir() || state.is((BlockState) Blocks.WATER);
    }

    public static boolean isNeitherEmptyNorWater(final BlockState state) {
        return (state.isAir() || state.is((BlockState) Blocks.WATER)) ? false : true;
    }

    public static boolean isEmptyOrWaterOrLava(final BlockState state) {
        return state.isAir() || state.is((BlockState) Blocks.WATER) || state.is((BlockState) Blocks.LAVA);
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/levelgen/feature/SpeleothemUtils$BaseBlockTransformer.class */
    public enum BaseBlockTransformer implements StringRepresentable {
        NONE("none", UnaryOperator.identity()),
        SET_ATTACHED("set_attached", state -> {
            return state.trySetValue(BlockStateProperties.ATTACHED, true);
        });
        
        public static final Codec<BaseBlockTransformer> CODEC = StringRepresentable.fromEnum(BaseBlockTransformer::values);
        private final String name;
        private final UnaryOperator<BlockState> transformer;

        BaseBlockTransformer(final String name, final UnaryOperator transformer) {
            this.name = name;
            this.transformer = transformer;
        }

        public BlockState transform(final BlockState state) {
            return (BlockState) this.transformer.apply(state);
        }

        @Override // net.minecraft.util.StringRepresentable
        public String getSerializedName() {
            return this.name;
        }
    }
}
