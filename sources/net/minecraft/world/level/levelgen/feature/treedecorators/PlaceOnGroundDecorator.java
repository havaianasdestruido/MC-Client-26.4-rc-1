package net.minecraft.world.level.levelgen.feature.treedecorators;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Display;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/feature/treedecorators/PlaceOnGroundDecorator.class */
public class PlaceOnGroundDecorator extends TreeDecorator {
    public static final MapCodec<PlaceOnGroundDecorator> CODEC = RecordCodecBuilder.mapCodec(i -> {
        return i.group(ExtraCodecs.POSITIVE_INT.optionalFieldOf("tries", 128).forGetter(p -> {
            return Integer.valueOf(p.tries);
        }), ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("radius", 2).forGetter(p2 -> {
            return Integer.valueOf(p2.radius);
        }), ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf(Display.TAG_HEIGHT, 1).forGetter(p3 -> {
            return Integer.valueOf(p3.height);
        }), BlockStateProvider.CODEC.fieldOf("block_state_provider").forGetter(p4 -> {
            return p4.blockStateProvider;
        })).apply(i, (v1, v2, v3, v4) -> {
            return new PlaceOnGroundDecorator(v1, v2, v3, v4);
        });
    });
    private final int tries;
    private final int radius;
    private final int height;
    private final Holder<BlockStateProvider> blockStateProvider;

    public PlaceOnGroundDecorator(final int tries, final int radius, final int height, final Holder<BlockStateProvider> blockStateProvider) {
        this.tries = tries;
        this.radius = radius;
        this.height = height;
        this.blockStateProvider = blockStateProvider;
    }

    @Override // net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator
    protected TreeDecoratorType<?> type() {
        return TreeDecoratorType.PLACE_ON_GROUND;
    }

    @Override // net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator
    public void place(final TreeDecorator.Context context) {
        List<BlockPos> blockPositions = TreeFeature.getLowestTrunkOrRootOfTree(context);
        if (blockPositions.isEmpty()) {
            return;
        }
        BlockPos origin = (BlockPos) blockPositions.getFirst();
        int minY = origin.getY();
        int minX = origin.getX();
        int maxX = origin.getX();
        int minZ = origin.getZ();
        int maxZ = origin.getZ();
        for (BlockPos position : blockPositions) {
            if (position.getY() == minY) {
                minX = Math.min(minX, position.getX());
                maxX = Math.max(maxX, position.getX());
                minZ = Math.min(minZ, position.getZ());
                maxZ = Math.max(maxZ, position.getZ());
            }
        }
        RandomSource random = context.random();
        BoundingBox bb = new BoundingBox(minX, minY, minZ, maxX, minY, maxZ).inflatedBy(this.radius, this.height, this.radius);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int i = 0; i < this.tries; i++) {
            pos.set(random.nextIntBetweenInclusive(bb.minX(), bb.maxX()), random.nextIntBetweenInclusive(bb.minY(), bb.maxY()), random.nextIntBetweenInclusive(bb.minZ(), bb.maxZ()));
            attemptToPlaceBlockAbove(context, pos);
        }
    }

    private void attemptToPlaceBlockAbove(final TreeDecorator.Context context, final BlockPos pos) {
        BlockPos abovePos = pos.above();
        if (context.level().isStateAtPosition(abovePos, state -> {
            return state.isAir() || state.is((BlockState) Blocks.VINE);
        }) && context.checkBlock(pos, (v0) -> {
            return v0.isSolidRender();
        }) && context.level().getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, pos).getY() <= abovePos.getY()) {
            context.setBlock(abovePos, this.blockStateProvider.value().getState(context.level(), context.random(), abovePos));
        }
    }
}
