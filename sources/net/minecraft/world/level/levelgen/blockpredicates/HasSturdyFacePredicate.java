package net.minecraft.world.level.levelgen.blockpredicates;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.LevelAccessor;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/blockpredicates/HasSturdyFacePredicate.class */
public class HasSturdyFacePredicate implements BlockPredicate {
    private final Vec3i offset;
    private final Direction direction;
    public static final MapCodec<HasSturdyFacePredicate> CODEC = RecordCodecBuilder.mapCodec(i -> {
        return i.group(Vec3i.offsetCodec(16).optionalFieldOf("offset", Vec3i.ZERO).forGetter(c -> {
            return c.offset;
        }), Direction.CODEC.fieldOf("direction").forGetter(c2 -> {
            return c2.direction;
        })).apply(i, HasSturdyFacePredicate::new);
    });

    public HasSturdyFacePredicate(final Vec3i offset, final Direction direction) {
        this.offset = offset;
        this.direction = direction;
    }

    @Override // java.util.function.BiPredicate
    public boolean test(final LevelAccessor level, final BlockPos origin) {
        BlockPos testPosition = origin.offset(this.offset);
        return level.getBlockState(testPosition).isFaceSturdy(level, testPosition, this.direction);
    }

    @Override // net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate
    public BlockPredicateType<?> type() {
        return BlockPredicateType.HAS_STURDY_FACE;
    }
}
