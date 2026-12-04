package net.minecraft.core.dispenser;

import com.mojang.serialization.MapCodec;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.cubemob.SulfurCube;
import net.minecraft.world.item.FlintAndSteelItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.CandleCakeBlock;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.TntBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;

/* loaded from: client (1).jar:net/minecraft/core/dispenser/IgniteDispenseBehavior.class */
public class IgniteDispenseBehavior implements DispenseBehavior {
    public static final IgniteDispenseBehavior INSTANCE = new IgniteDispenseBehavior();
    public static final MapCodec<IgniteDispenseBehavior> MAP_CODEC = MapCodec.unit(INSTANCE);

    private IgniteDispenseBehavior() {
    }

    @Override // net.minecraft.core.dispenser.DispenseBehavior
    public DispenseBehavior.DispenseResult execute(final BlockSource source, final ItemStack dispensed) {
        ServerLevel level = source.level();
        Direction facing = (Direction) source.state().getValue(DispenserBlock.FACING);
        BlockPos targetPos = source.pos().relative(facing);
        BlockState target = level.getBlockState(targetPos);
        if (tryIgnite(dispensed, level, targetPos, facing, target)) {
            dispensed.hurtAndBreak(1, level, null, itemStack -> {
            });
            return DispenseBehavior.DispenseResult.success(dispensed);
        }
        return DispenseBehavior.DispenseResult.failure();
    }

    @Override // net.minecraft.core.dispenser.DispenseBehavior
    public void playSuccessSound(final BlockSource source) {
        FlintAndSteelItem.playSound(source.level(), source.pos().relative((Direction) source.state().getValue(DispenserBlock.FACING)), SoundSource.BLOCKS);
    }

    private static boolean tryIgnite(final ItemStack dispensed, final ServerLevel level, final BlockPos targetPos, final Direction facing, final BlockState target) {
        if (tryIgniteExplosiveEntities(level, targetPos)) {
            return true;
        }
        if (BaseFireBlock.canBePlacedAt(level, targetPos, facing)) {
            level.setBlockAndUpdate(targetPos, BaseFireBlock.getState(level, targetPos));
            level.gameEvent((Entity) null, GameEvent.BLOCK_PLACE, targetPos);
            return true;
        } else if (CampfireBlock.canLight(target) || CandleBlock.canLight(target) || CandleCakeBlock.canLight(target)) {
            level.setBlockAndUpdate(targetPos, target.setValue(BlockStateProperties.LIT, true));
            level.gameEvent((Entity) null, GameEvent.BLOCK_CHANGE, targetPos);
            return true;
        } else if ((target.getBlock() instanceof TntBlock) && TntBlock.prime(level, targetPos, null, dispensed)) {
            level.removeBlock(targetPos, false);
            return true;
        } else {
            return false;
        }
    }

    private static boolean tryIgniteExplosiveEntities(final ServerLevel level, final BlockPos pos) {
        List<SulfurCube> entities = level.getEntitiesOfClass(SulfurCube.class, new AABB(pos), (v0) -> {
            return v0.canExplode();
        });
        if (entities.isEmpty()) {
            return false;
        }
        return ((SulfurCube) entities.getFirst()).primeTime(false);
    }

    @Override // net.minecraft.core.dispenser.DispenseBehavior
    public MapCodec<IgniteDispenseBehavior> codec() {
        return MAP_CODEC;
    }
}
