package net.minecraft.world.level.levelgen.feature.treedecorators;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CreakingHeartBlock;
import net.minecraft.world.level.block.state.properties.CreakingHeartState;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/feature/treedecorators/CreakingHeartDecorator.class */
public class CreakingHeartDecorator extends TreeDecorator {
    public static final MapCodec<CreakingHeartDecorator> CODEC = Codec.floatRange(0.0f, 1.0f).fieldOf("probability").xmap((v1) -> {
        return new CreakingHeartDecorator(v1);
    }, d -> {
        return Float.valueOf(d.probability);
    });
    private final float probability;

    public CreakingHeartDecorator(final float probability) {
        this.probability = probability;
    }

    @Override // net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator
    protected TreeDecoratorType<?> type() {
        return TreeDecoratorType.CREAKING_HEART;
    }

    @Override // net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator
    public void place(final TreeDecorator.Context context) {
        RandomSource random = context.random();
        ObjectArrayList<BlockPos> logs = context.logs();
        if (logs.isEmpty() || random.nextFloat() >= this.probability) {
            return;
        }
        List<BlockPos> heartPlacements = new ArrayList<>((Collection<? extends BlockPos>) logs);
        Util.shuffle(heartPlacements, random);
        Optional<BlockPos> targetPos = heartPlacements.stream().filter(pos -> {
            Direction[] arr$ = Direction.values();
            for (Direction dir : arr$) {
                if (!context.checkBlock(pos.relative(dir), state -> {
                    return state.is((TagKey) BlockTags.LOGS);
                })) {
                    return false;
                }
            }
            return true;
        }).findFirst();
        if (targetPos.isEmpty()) {
            return;
        }
        context.setBlock(targetPos.get(), Blocks.CREAKING_HEART.defaultBlockState().setValue(CreakingHeartBlock.STATE, CreakingHeartState.DORMANT).setValue(CreakingHeartBlock.NATURAL, true));
    }
}
