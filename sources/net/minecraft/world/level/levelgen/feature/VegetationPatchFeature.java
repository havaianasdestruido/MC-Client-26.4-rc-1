package net.minecraft.world.level.levelgen.feature;

import com.mojang.datafixers.util.Function10;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.codec.RegistryCodecs;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.IntProviders;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.placement.CaveSurface;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/feature/VegetationPatchFeature.class */
public class VegetationPatchFeature implements Feature {
    public static final MapCodec<VegetationPatchFeature> CODEC = makeCodec((v1, v2, v3, v4, v5, v6, v7, v8, v9, v10) -> {
        return new VegetationPatchFeature(v1, v2, v3, v4, v5, v6, v7, v8, v9, v10);
    });
    protected final HolderSet<Block> replaceable;
    protected final Holder<BlockStateProvider> groundState;
    protected final Holder<PlacedFeature> vegetationFeature;
    protected final CaveSurface surface;
    protected final IntProvider depth;
    protected final float extraBottomBlockChance;
    protected final int verticalRange;
    protected final float vegetationChance;
    protected final IntProvider xzRadius;
    protected final float extraEdgeColumnChance;

    /* JADX INFO: Access modifiers changed from: protected */
    public static <T extends VegetationPatchFeature> MapCodec<T> makeCodec(final Function10<HolderSet<Block>, Holder<BlockStateProvider>, Holder<PlacedFeature>, CaveSurface, IntProvider, Float, Integer, Float, IntProvider, Float, T> constructor) {
        return RecordCodecBuilder.mapCodec(i -> {
            return i.group(RegistryCodecs.holderSet(Registries.BLOCK).fieldOf("replaceable").forGetter(f -> {
                return f.replaceable;
            }), BlockStateProvider.CODEC.fieldOf("ground_state").forGetter(f2 -> {
                return f2.groundState;
            }), PlacedFeature.CODEC.fieldOf("vegetation_feature").forGetter(f3 -> {
                return f3.vegetationFeature;
            }), CaveSurface.CODEC.fieldOf("surface").forGetter(f4 -> {
                return f4.surface;
            }), IntProviders.codec(1, 128).fieldOf("depth").forGetter(f5 -> {
                return f5.depth;
            }), Codec.floatRange(0.0f, 1.0f).fieldOf("extra_bottom_block_chance").forGetter(f6 -> {
                return Float.valueOf(f6.extraBottomBlockChance);
            }), Codec.intRange(1, 256).fieldOf("vertical_range").forGetter(f7 -> {
                return Integer.valueOf(f7.verticalRange);
            }), Codec.floatRange(0.0f, 1.0f).fieldOf("vegetation_chance").forGetter(f8 -> {
                return Float.valueOf(f8.vegetationChance);
            }), IntProviders.CODEC.fieldOf("xz_radius").forGetter(f9 -> {
                return f9.xzRadius;
            }), Codec.floatRange(0.0f, 1.0f).fieldOf("extra_edge_column_chance").forGetter(f10 -> {
                return Float.valueOf(f10.extraEdgeColumnChance);
            })).apply(i, constructor);
        });
    }

    public VegetationPatchFeature(final HolderSet<Block> replaceable, final Holder<BlockStateProvider> groundState, final Holder<PlacedFeature> vegetationFeature, final CaveSurface surface, final IntProvider depth, final float extraBottomBlockChance, final int verticalRange, final float vegetationChance, final IntProvider xzRadius, final float extraEdgeColumnChance) {
        this.replaceable = replaceable;
        this.groundState = groundState;
        this.vegetationFeature = vegetationFeature;
        this.surface = surface;
        this.depth = depth;
        this.extraBottomBlockChance = extraBottomBlockChance;
        this.verticalRange = verticalRange;
        this.vegetationChance = vegetationChance;
        this.xzRadius = xzRadius;
        this.extraEdgeColumnChance = extraEdgeColumnChance;
    }

    @Override // net.minecraft.world.level.levelgen.feature.Feature
    public MapCodec<? extends VegetationPatchFeature> codec() {
        return CODEC;
    }

    @Override // net.minecraft.world.level.levelgen.feature.Feature
    public boolean place(final WorldGenLevel level, final ChunkGenerator chunkGenerator, final RandomSource random, final BlockPos origin) {
        int xRadius = this.xzRadius.sample(random) + 1;
        int zRadius = this.xzRadius.sample(random) + 1;
        Set<BlockPos> surface = placeGroundPatch(level, random, origin, s -> {
            return s.is((HolderSet) this.replaceable);
        }, xRadius, zRadius);
        distributeVegetation(level, chunkGenerator, random, surface);
        return !surface.isEmpty();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public Set<BlockPos> placeGroundPatch(final WorldGenLevel level, final RandomSource random, final BlockPos origin, final Predicate<BlockState> replaceable, final int xRadius, final int zRadius) {
        BlockPos.MutableBlockPos pos = origin.mutable();
        BlockPos.MutableBlockPos belowPos = pos.mutable();
        Direction inwards = this.surface.getDirection();
        Direction outwards = inwards.getOpposite();
        Set<BlockPos> surface = new HashSet<>();
        int dx = -xRadius;
        while (dx <= xRadius) {
            boolean isXEdge = dx == (-xRadius) || dx == xRadius;
            int dz = -zRadius;
            while (dz <= zRadius) {
                boolean isZEdge = dz == (-zRadius) || dz == zRadius;
                boolean isEdge = isXEdge || isZEdge;
                boolean isCorner = isXEdge && isZEdge;
                boolean isEdgeButNotCorner = isEdge && !isCorner;
                if (!isCorner && (!isEdgeButNotCorner || (this.extraEdgeColumnChance != 0.0f && random.nextFloat() <= this.extraEdgeColumnChance))) {
                    pos.setWithOffset(origin, dx, 0, dz);
                    for (int offset = 0; level.isStateAtPosition(pos, (v0) -> {
                        return v0.isAir();
                    }) && offset < this.verticalRange; offset++) {
                        pos.move(inwards);
                    }
                    for (int offset2 = 0; level.isStateAtPosition(pos, s -> {
                        return !s.isAir();
                    }) && offset2 < this.verticalRange; offset2++) {
                        pos.move(outwards);
                    }
                    belowPos.setWithOffset(pos, this.surface.getDirection());
                    BlockState belowState = level.getBlockState(belowPos);
                    if (level.isEmptyBlock(pos) && belowState.isFaceSturdy(level, belowPos, this.surface.getDirection().getOpposite())) {
                        int depth = this.depth.sample(random) + ((this.extraBottomBlockChance <= 0.0f || random.nextFloat() >= this.extraBottomBlockChance) ? 0 : 1);
                        BlockPos groundPos = belowPos.immutable();
                        boolean groundPlaced = placeGround(level, replaceable, random, belowPos, depth);
                        if (groundPlaced) {
                            surface.add(groundPos);
                        }
                    }
                }
                dz++;
            }
            dx++;
        }
        return surface;
    }

    private void distributeVegetation(final WorldGenLevel level, final ChunkGenerator generator, final RandomSource random, final Set<BlockPos> surface) {
        for (BlockPos surfacePos : surface) {
            if (this.vegetationChance > 0.0f && random.nextFloat() < this.vegetationChance) {
                placeVegetation(level, generator, random, surfacePos);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean placeVegetation(final WorldGenLevel level, final ChunkGenerator generator, final RandomSource random, final BlockPos vegetationPos) {
        return this.vegetationFeature.value().place(level, generator, random, vegetationPos.relative(this.surface.getDirection().getOpposite()));
    }

    private boolean placeGround(final WorldGenLevel level, final Predicate<BlockState> replaceable, final RandomSource random, final BlockPos.MutableBlockPos belowPos, final int depth) {
        int i = 0;
        while (i < depth) {
            BlockState stateToPlace = this.groundState.value().getState(level, random, belowPos);
            BlockState belowState = level.getBlockState(belowPos);
            if (!stateToPlace.is((BlockState) belowState.getBlock())) {
                if (!replaceable.test(belowState)) {
                    return i != 0;
                }
                level.setBlock(belowPos, stateToPlace, 2);
                belowPos.move(this.surface.getDirection());
            }
            i++;
        }
        return true;
    }
}
