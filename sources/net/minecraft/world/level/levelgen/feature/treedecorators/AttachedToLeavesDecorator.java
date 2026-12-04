package net.minecraft.world.level.levelgen.feature.treedecorators;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/feature/treedecorators/AttachedToLeavesDecorator.class */
public class AttachedToLeavesDecorator extends TreeDecorator {
    public static final MapCodec<AttachedToLeavesDecorator> CODEC = RecordCodecBuilder.mapCodec(i -> {
        return i.group(Codec.floatRange(0.0f, 1.0f).fieldOf("probability").forGetter(p -> {
            return Float.valueOf(p.probability);
        }), Codec.intRange(0, 16).fieldOf("exclusion_radius_xz").forGetter(p2 -> {
            return Integer.valueOf(p2.exclusionRadiusXZ);
        }), Codec.intRange(0, 16).fieldOf("exclusion_radius_y").forGetter(p3 -> {
            return Integer.valueOf(p3.exclusionRadiusY);
        }), BlockStateProvider.CODEC.fieldOf("block_provider").forGetter(p4 -> {
            return p4.blockProvider;
        }), Codec.intRange(1, 16).fieldOf("required_empty_blocks").forGetter(p5 -> {
            return Integer.valueOf(p5.requiredEmptyBlocks);
        }), ExtraCodecs.nonEmptyList(Direction.CODEC.listOf()).fieldOf("directions").forGetter(p6 -> {
            return p6.directions;
        })).apply(i, (v1, v2, v3, v4, v5, v6) -> {
            return new AttachedToLeavesDecorator(v1, v2, v3, v4, v5, v6);
        });
    });
    protected final float probability;
    protected final int exclusionRadiusXZ;
    protected final int exclusionRadiusY;
    protected final Holder<BlockStateProvider> blockProvider;
    protected final int requiredEmptyBlocks;
    protected final List<Direction> directions;

    public AttachedToLeavesDecorator(final float probability, final int exclusionRadiusXZ, final int exclusionRadiusY, final Holder<BlockStateProvider> blockProvider, final int requiredEmptyBlocks, final List<Direction> directions) {
        this.probability = probability;
        this.exclusionRadiusXZ = exclusionRadiusXZ;
        this.exclusionRadiusY = exclusionRadiusY;
        this.blockProvider = blockProvider;
        this.requiredEmptyBlocks = requiredEmptyBlocks;
        this.directions = directions;
    }

    @Override // net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator
    public void place(final TreeDecorator.Context context) {
        Set<BlockPos> propaguleBlacklist = new HashSet<>();
        RandomSource random = context.random();
        for (BlockPos leafPos : Util.shuffledCopy(context.leaves(), random)) {
            Direction direction = (Direction) Util.getRandom(this.directions, random);
            BlockPos placementPos = leafPos.relative(direction);
            if (!propaguleBlacklist.contains(placementPos) && random.nextFloat() < this.probability && hasRequiredEmptyBlocks(context, leafPos, direction)) {
                BlockPos corner1 = placementPos.offset(-this.exclusionRadiusXZ, -this.exclusionRadiusY, -this.exclusionRadiusXZ);
                BlockPos corner2 = placementPos.offset(this.exclusionRadiusXZ, this.exclusionRadiusY, this.exclusionRadiusXZ);
                for (BlockPos inPos : BlockPos.betweenClosed(corner1, corner2)) {
                    propaguleBlacklist.add(inPos.immutable());
                }
                context.setBlock(placementPos, this.blockProvider.value().getState(context.level(), random, placementPos));
            }
        }
    }

    private boolean hasRequiredEmptyBlocks(final TreeDecorator.Context context, final BlockPos leafPos, final Direction direction) {
        for (int i = 1; i <= this.requiredEmptyBlocks; i++) {
            BlockPos offsetPos = leafPos.relative(direction, i);
            if (!context.isAir(offsetPos)) {
                return false;
            }
        }
        return true;
    }

    @Override // net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator
    protected TreeDecoratorType<?> type() {
        return TreeDecoratorType.ATTACHED_TO_LEAVES;
    }
}
