package net.minecraft.world.level.levelgen.feature.rootplacers;

import com.mojang.datafixers.Products;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.IntProviders;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/feature/rootplacers/RootPlacer.class */
public abstract class RootPlacer {
    public static final Codec<RootPlacer> CODEC = BuiltInRegistries.ROOT_PLACER_TYPE.byNameCodec().dispatch((v0) -> {
        return v0.type();
    }, (v0) -> {
        return v0.codec();
    });
    protected final IntProvider trunkOffsetY;
    protected final Holder<BlockStateProvider> rootProvider;
    protected final Optional<AboveRootPlacement> aboveRootPlacement;

    protected abstract RootPlacerType<?> type();

    public abstract boolean placeRoots(final WorldGenLevel level, final BiConsumer<BlockPos, BlockState> rootSetter, final RandomSource random, final BlockPos origin, final BlockPos trunkOrigin, final TreeFeature tree);

    /* JADX INFO: Access modifiers changed from: protected */
    public static <P extends RootPlacer> Products.P3<RecordCodecBuilder.Mu<P>, IntProvider, Holder<BlockStateProvider>, Optional<AboveRootPlacement>> rootPlacerParts(final RecordCodecBuilder.Instance<P> instance) {
        return instance.group(IntProviders.CODEC.fieldOf("trunk_offset_y").forGetter(c -> {
            return c.trunkOffsetY;
        }), BlockStateProvider.CODEC.fieldOf("root_provider").forGetter(c2 -> {
            return c2.rootProvider;
        }), AboveRootPlacement.CODEC.optionalFieldOf("above_root_placement").forGetter(c3 -> {
            return c3.aboveRootPlacement;
        }));
    }

    public RootPlacer(final IntProvider trunkOffsetY, final Holder<BlockStateProvider> rootProvider, final Optional<AboveRootPlacement> aboveRootPlacement) {
        this.trunkOffsetY = trunkOffsetY;
        this.rootProvider = rootProvider;
        this.aboveRootPlacement = aboveRootPlacement;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean canPlaceRoot(final LevelSimulatedReader level, final BlockPos pos) {
        return TreeFeature.validTreePos(level, pos);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void placeRoot(final WorldGenLevel level, final BiConsumer<BlockPos, BlockState> rootSetter, final RandomSource random, final BlockPos pos, final TreeFeature tree) {
        if (!canPlaceRoot(level, pos)) {
            return;
        }
        rootSetter.accept(pos, getPotentiallyWaterloggedState(level, pos, this.rootProvider.value().getState(level, random, pos)));
        if (this.aboveRootPlacement.isPresent()) {
            AboveRootPlacement abovePlacement = this.aboveRootPlacement.get();
            BlockPos above = pos.above();
            if (random.nextFloat() < abovePlacement.aboveRootPlacementChance() && level.isStateAtPosition(above, (v0) -> {
                return v0.isAir();
            })) {
                rootSetter.accept(above, getPotentiallyWaterloggedState(level, above, abovePlacement.aboveRootProvider().value().getState(level, random, above)));
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public BlockState getPotentiallyWaterloggedState(final LevelSimulatedReader level, final BlockPos pos, final BlockState state) {
        if (state.hasProperty(BlockStateProperties.WATERLOGGED)) {
            boolean waterlogged = level.isFluidAtPosition(pos, s -> {
                return s.is((TagKey) FluidTags.WATER);
            });
            return state.setValue(BlockStateProperties.WATERLOGGED, Boolean.valueOf(waterlogged));
        }
        return state;
    }

    public BlockPos getTrunkOrigin(final BlockPos origin, final RandomSource random) {
        return origin.above(this.trunkOffsetY.sample(random));
    }
}
