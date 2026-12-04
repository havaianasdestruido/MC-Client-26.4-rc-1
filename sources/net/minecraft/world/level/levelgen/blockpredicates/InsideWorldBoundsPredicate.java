package net.minecraft.world.level.levelgen.blockpredicates;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.LevelAccessor;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/blockpredicates/InsideWorldBoundsPredicate.class */
public class InsideWorldBoundsPredicate implements BlockPredicate {
    public static final MapCodec<InsideWorldBoundsPredicate> CODEC = RecordCodecBuilder.mapCodec(i -> {
        return i.group(Vec3i.offsetCodec(16).optionalFieldOf("offset", BlockPos.ZERO).forGetter(c -> {
            return c.offset;
        })).apply(i, InsideWorldBoundsPredicate::new);
    });
    private final Vec3i offset;

    public InsideWorldBoundsPredicate(final Vec3i offset) {
        this.offset = offset;
    }

    @Override // java.util.function.BiPredicate
    public boolean test(final LevelAccessor worldGenLevel, final BlockPos blockPos) {
        return worldGenLevel.isInsideBuildHeight(blockPos.offset(this.offset));
    }

    @Override // net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate
    public BlockPredicateType<?> type() {
        return BlockPredicateType.INSIDE_WORLD_BOUNDS;
    }
}
