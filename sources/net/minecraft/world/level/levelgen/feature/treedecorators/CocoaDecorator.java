package net.minecraft.world.level.levelgen.feature.treedecorators;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.Iterator;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CocoaBlock;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/feature/treedecorators/CocoaDecorator.class */
public class CocoaDecorator extends TreeDecorator {
    public static final MapCodec<CocoaDecorator> CODEC = Codec.floatRange(0.0f, 1.0f).fieldOf("probability").xmap((v1) -> {
        return new CocoaDecorator(v1);
    }, d -> {
        return Float.valueOf(d.probability);
    });
    private final float probability;

    public CocoaDecorator(final float probability) {
        this.probability = probability;
    }

    @Override // net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator
    protected TreeDecoratorType<?> type() {
        return TreeDecoratorType.COCOA;
    }

    @Override // net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator
    public void place(final TreeDecorator.Context context) {
        RandomSource random = context.random();
        if (random.nextFloat() >= this.probability) {
            return;
        }
        ObjectArrayList<BlockPos> logs = context.logs();
        if (logs.isEmpty()) {
            return;
        }
        int treeY = ((BlockPos) logs.getFirst()).getY();
        logs.stream().filter(pos -> {
            return pos.getY() - treeY <= 2;
        }).forEach(pos2 -> {
            Iterator i$ = Direction.Plane.HORIZONTAL.iterator();
            while (i$.hasNext()) {
                Direction direction = i$.next();
                if (random.nextFloat() <= 0.25f) {
                    Direction opposite = direction.getOpposite();
                    BlockPos cocoaPos = pos2.offset(opposite.getStepX(), 0, opposite.getStepZ());
                    if (context.isAir(cocoaPos)) {
                        context.setBlock(cocoaPos, Blocks.COCOA.defaultBlockState().setValue(CocoaBlock.AGE, Integer.valueOf(random.nextInt(3))).setValue(CocoaBlock.FACING, direction));
                    }
                }
            }
        });
    }
}
