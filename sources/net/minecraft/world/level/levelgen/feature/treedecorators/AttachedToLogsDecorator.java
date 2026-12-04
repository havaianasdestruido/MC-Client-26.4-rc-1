package net.minecraft.world.level.levelgen.feature.treedecorators;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/feature/treedecorators/AttachedToLogsDecorator.class */
public class AttachedToLogsDecorator extends TreeDecorator {
    public static final MapCodec<AttachedToLogsDecorator> CODEC = RecordCodecBuilder.mapCodec(i -> {
        return i.group(Codec.floatRange(0.0f, 1.0f).fieldOf("probability").forGetter(p -> {
            return Float.valueOf(p.probability);
        }), BlockStateProvider.CODEC.fieldOf("block_provider").forGetter(p2 -> {
            return p2.blockProvider;
        }), ExtraCodecs.nonEmptyList(Direction.CODEC.listOf()).fieldOf("directions").forGetter(p3 -> {
            return p3.directions;
        })).apply(i, (v1, v2, v3) -> {
            return new AttachedToLogsDecorator(v1, v2, v3);
        });
    });
    private final float probability;
    private final Holder<BlockStateProvider> blockProvider;
    private final List<Direction> directions;

    public AttachedToLogsDecorator(final float probability, final Holder<BlockStateProvider> blockProvider, final List<Direction> directions) {
        this.probability = probability;
        this.blockProvider = blockProvider;
        this.directions = directions;
    }

    @Override // net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator
    public void place(final TreeDecorator.Context context) {
        RandomSource random = context.random();
        for (BlockPos logsPos : Util.shuffledCopy(context.logs(), random)) {
            Direction direction = (Direction) Util.getRandom(this.directions, random);
            BlockPos placementPos = logsPos.relative(direction);
            if (random.nextFloat() <= this.probability && context.isAir(placementPos)) {
                context.setBlock(placementPos, this.blockProvider.value().getState(context.level(), random, placementPos));
            }
        }
    }

    @Override // net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator
    protected TreeDecoratorType<?> type() {
        return TreeDecoratorType.ATTACHED_TO_LOGS;
    }
}
