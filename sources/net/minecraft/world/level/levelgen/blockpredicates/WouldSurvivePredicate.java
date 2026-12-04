package net.minecraft.world.level.levelgen.blockpredicates;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/blockpredicates/WouldSurvivePredicate.class */
public class WouldSurvivePredicate implements BlockPredicate {
    public static final MapCodec<WouldSurvivePredicate> CODEC = RecordCodecBuilder.mapCodec(i -> {
        return i.group(Vec3i.offsetCodec(16).optionalFieldOf("offset", Vec3i.ZERO).forGetter(c -> {
            return c.offset;
        }), BlockState.CODEC.fieldOf(StructureTemplate.BLOCK_TAG_STATE).forGetter(c2 -> {
            return c2.state;
        })).apply(i, WouldSurvivePredicate::new);
    });
    private final Vec3i offset;
    private final BlockState state;

    public WouldSurvivePredicate(final Vec3i offset, final BlockState state) {
        this.offset = offset;
        this.state = state;
    }

    @Override // java.util.function.BiPredicate
    public boolean test(final LevelAccessor level, final BlockPos origin) {
        return this.state.canSurvive(level, origin.offset(this.offset));
    }

    @Override // net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate
    public BlockPredicateType<?> type() {
        return BlockPredicateType.WOULD_SURVIVE;
    }
}
