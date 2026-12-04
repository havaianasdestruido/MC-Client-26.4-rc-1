package net.minecraft.world.level.levelgen.feature.treedecorators;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BeehiveBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTypes;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/feature/treedecorators/BeehiveDecorator.class */
public class BeehiveDecorator extends TreeDecorator {
    public static final MapCodec<BeehiveDecorator> CODEC = Codec.floatRange(0.0f, 1.0f).fieldOf("probability").xmap((v1) -> {
        return new BeehiveDecorator(v1);
    }, d -> {
        return Float.valueOf(d.probability);
    });
    private static final Direction WORLDGEN_FACING = Direction.SOUTH;
    private static final Direction[] SPAWN_DIRECTIONS = (Direction[]) Direction.Plane.HORIZONTAL.stream().filter(dir -> {
        return dir != WORLDGEN_FACING.getOpposite();
    }).toArray(x$0 -> {
        return new Direction[x$0];
    });
    private final float probability;

    public BeehiveDecorator(final float probability) {
        this.probability = probability;
    }

    @Override // net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator
    protected TreeDecoratorType<?> type() {
        return TreeDecoratorType.BEEHIVE;
    }

    @Override // net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator
    public void place(final TreeDecorator.Context context) {
        ObjectArrayList<BlockPos> leaves = context.leaves();
        ObjectArrayList<BlockPos> logs = context.logs();
        if (logs.isEmpty()) {
            return;
        }
        RandomSource random = context.random();
        if (random.nextFloat() >= this.probability) {
            return;
        }
        int hiveY = !leaves.isEmpty() ? Math.max(((BlockPos) leaves.getFirst()).getY() - 1, ((BlockPos) logs.getFirst()).getY() + 1) : Math.min(((BlockPos) logs.getFirst()).getY() + 1 + random.nextInt(3), ((BlockPos) logs.getLast()).getY());
        List<BlockPos> hivePlacements = (List) logs.stream().filter(pos -> {
            return pos.getY() == hiveY;
        }).flatMap(pos2 -> {
            Stream of = Stream.of((Object[]) SPAWN_DIRECTIONS);
            Objects.requireNonNull(pos2);
            return of.map(this::relative);
        }).collect(Collectors.toList());
        if (hivePlacements.isEmpty()) {
            return;
        }
        Util.shuffle(hivePlacements, random);
        Optional<BlockPos> hivePos = hivePlacements.stream().filter(pos3 -> {
            return context.isAir(pos3) && context.isAir(pos3.relative(WORLDGEN_FACING));
        }).findFirst();
        if (hivePos.isEmpty()) {
            return;
        }
        context.setBlock(hivePos.get(), Blocks.BEE_NEST.defaultBlockState().setValue(BeehiveBlock.FACING, WORLDGEN_FACING));
        context.level().getBlockEntity(hivePos.get(), BlockEntityTypes.BEEHIVE).ifPresent(beehive -> {
            int numBees = 2 + random.nextInt(2);
            for (int count = 0; count < numBees; count++) {
                beehive.storeBee(BeehiveBlockEntity.Occupant.create(random.nextInt(599)));
            }
        });
    }
}
