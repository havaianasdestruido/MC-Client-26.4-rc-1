package net.minecraft.client.renderer.blockentity;

import it.unimi.dsi.fastutil.ints.Int2IntFunction;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.level.block.DoubleBlockCombiner;
import net.minecraft.world.level.block.entity.BlockEntity;

/* loaded from: client (1).jar:net/minecraft/client/renderer/blockentity/BrightnessCombiner.class */
public class BrightnessCombiner<S extends BlockEntity> implements DoubleBlockCombiner.Combiner<S, Int2IntFunction> {
    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.world.level.block.DoubleBlockCombiner.Combiner
    public /* bridge */ /* synthetic */ Int2IntFunction acceptSingle(final Object single) {
        return acceptSingle((BrightnessCombiner<S>) ((BlockEntity) single));
    }

    @Override // net.minecraft.world.level.block.DoubleBlockCombiner.Combiner
    public Int2IntFunction acceptDouble(final S first, final S second) {
        return i -> {
            return LightCoordsUtil.max(LightCoordsUtil.getLightCoords(first.getLevel(), first.getBlockPos()), LightCoordsUtil.getLightCoords(second.getLevel(), second.getBlockPos()));
        };
    }

    public Int2IntFunction acceptSingle(final S single) {
        return i -> {
            return i;
        };
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // net.minecraft.world.level.block.DoubleBlockCombiner.Combiner
    public Int2IntFunction acceptNone() {
        return i -> {
            return i;
        };
    }
}
