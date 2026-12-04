package net.minecraft.world.level.levelgen.feature;

import com.mojang.datafixers.util.Function3;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/feature/AbstractOreFeature.class */
public abstract class AbstractOreFeature implements Feature {
    protected final List<BlockReplacement> targetStates;
    protected final int size;
    protected final float discardChanceOnAirExposure;

    @Override // net.minecraft.world.level.levelgen.feature.Feature
    public abstract MapCodec<? extends AbstractOreFeature> codec();

    public AbstractOreFeature(final List<BlockReplacement> targetStates, final int size, final float discardChanceOnAirExposure) {
        this.targetStates = targetStates;
        this.size = size;
        this.discardChanceOnAirExposure = discardChanceOnAirExposure;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static <T extends AbstractOreFeature> MapCodec<T> makeCodec(final Function3<List<BlockReplacement>, Integer, Float, T> constructor) {
        return RecordCodecBuilder.mapCodec(i -> {
            return i.group(Codec.list(BlockReplacement.CODEC).fieldOf("targets").forGetter((v0) -> {
                return v0.targetStates();
            }), Codec.intRange(0, 64).fieldOf(StructureTemplate.SIZE_TAG).forGetter((v0) -> {
                return v0.size();
            }), Codec.floatRange(0.0f, 1.0f).fieldOf("discard_chance_on_air_exposure").forGetter((v0) -> {
                return v0.discardChanceOnAirExposure();
            })).apply(i, constructor);
        });
    }

    public final List<BlockReplacement> targetStates() {
        return this.targetStates;
    }

    public final int size() {
        return this.size;
    }

    public final float discardChanceOnAirExposure() {
        return this.discardChanceOnAirExposure;
    }

    public boolean checkAirExposure(final Function<BlockPos, BlockState> blockGetter, final RandomSource random, final BlockPos.MutableBlockPos orePos) {
        return shouldSkipAirCheck(random, this.discardChanceOnAirExposure) || !isAdjacentToAir(blockGetter, orePos);
    }

    private static boolean isAdjacentToAir(final Function<BlockPos, BlockState> blockGetter, final BlockPos pos) {
        return checkNeighbors(blockGetter, pos, (v0) -> {
            return v0.isAir();
        });
    }

    public static boolean checkNeighbors(final Function<BlockPos, BlockState> blockGetter, final BlockPos pos, final Predicate<BlockState> predicate) {
        Direction[] values;
        BlockPos.MutableBlockPos neighborPos = new BlockPos.MutableBlockPos();
        for (Direction direction : Direction.values()) {
            neighborPos.setWithOffset(pos, direction);
            if (predicate.test(blockGetter.apply(neighborPos))) {
                return true;
            }
        }
        return false;
    }

    private static boolean shouldSkipAirCheck(final RandomSource random, final float discardChanceOnAirExposure) {
        if (discardChanceOnAirExposure <= 0.0f) {
            return true;
        }
        return discardChanceOnAirExposure < 1.0f && random.nextFloat() >= discardChanceOnAirExposure;
    }
}
