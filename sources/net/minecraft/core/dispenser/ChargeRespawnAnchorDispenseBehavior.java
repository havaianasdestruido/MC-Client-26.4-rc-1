package net.minecraft.core.dispenser;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.RespawnAnchorBlock;
import net.minecraft.world.level.block.state.BlockState;

/* loaded from: client (1).jar:net/minecraft/core/dispenser/ChargeRespawnAnchorDispenseBehavior.class */
public class ChargeRespawnAnchorDispenseBehavior implements DispenseBehavior {
    public static final ChargeRespawnAnchorDispenseBehavior INSTANCE = new ChargeRespawnAnchorDispenseBehavior();
    public static final MapCodec<ChargeRespawnAnchorDispenseBehavior> MAP_CODEC = MapCodec.unit(INSTANCE);

    private ChargeRespawnAnchorDispenseBehavior() {
    }

    @Override // net.minecraft.core.dispenser.DispenseBehavior
    public DispenseBehavior.DispenseResult execute(final BlockSource source, final ItemStack dispensed) {
        Direction direction = (Direction) source.state().getValue(DispenserBlock.FACING);
        BlockPos pos = source.pos().relative(direction);
        Level level = source.level();
        BlockState blockState = level.getBlockState(pos);
        if (blockState.is((BlockState) Blocks.RESPAWN_ANCHOR)) {
            if (((Integer) blockState.getValue(RespawnAnchorBlock.CHARGE)).intValue() != 4) {
                RespawnAnchorBlock.charge(null, level, pos, blockState);
                dispensed.shrink(1);
                return DispenseBehavior.DispenseResult.success(dispensed);
            }
            return DispenseBehavior.DispenseResult.stoppingFailure();
        }
        return DispenseBehavior.DispenseResult.failure();
    }

    @Override // net.minecraft.core.dispenser.DispenseBehavior
    public MapCodec<ChargeRespawnAnchorDispenseBehavior> codec() {
        return MAP_CODEC;
    }
}
