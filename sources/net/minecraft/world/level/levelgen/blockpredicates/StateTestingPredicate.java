package net.minecraft.world.level.levelgen.blockpredicates;

import com.mojang.datafixers.Products;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/blockpredicates/StateTestingPredicate.class */
public abstract class StateTestingPredicate implements BlockPredicate {
    protected final Vec3i offset;

    protected abstract boolean test(final BlockState state);

    /* JADX INFO: Access modifiers changed from: protected */
    public static <P extends StateTestingPredicate> Products.P1<RecordCodecBuilder.Mu<P>, Vec3i> stateTestingCodec(final RecordCodecBuilder.Instance<P> instance) {
        return instance.group(Vec3i.offsetCodec(16).optionalFieldOf("offset", Vec3i.ZERO).forGetter(c -> {
            return c.offset;
        }));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public StateTestingPredicate(final Vec3i offset) {
        this.offset = offset;
    }

    @Override // java.util.function.BiPredicate
    public final boolean test(final LevelAccessor level, final BlockPos origin) {
        return test(level.getBlockState(origin.offset(this.offset)));
    }
}
