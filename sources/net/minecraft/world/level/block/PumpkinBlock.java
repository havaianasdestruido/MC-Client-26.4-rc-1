package net.minecraft.world.level.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.phys.BlockHitResult;

/* loaded from: client (1).jar:net/minecraft/world/level/block/PumpkinBlock.class */
public class PumpkinBlock extends Block {
    /* JADX INFO: Access modifiers changed from: protected */
    public PumpkinBlock(final BlockBehaviour.Properties properties) {
        super(properties);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public InteractionResult useItemOn(final ItemStack itemStack, final BlockState state, final Level level, final BlockPos pos, final Player player, final InteractionHand hand, final BlockHitResult hitResult) {
        if (!itemStack.is((ItemStack) Items.SHEARS)) {
            return super.useItemOn(itemStack, state, level, pos, player, hand, hitResult);
        }
        if (!(level instanceof ServerLevel)) {
            return InteractionResult.SUCCESS;
        }
        ServerLevel serverLevel = (ServerLevel) level;
        Direction clickedDirection = hitResult.getDirection();
        Direction direction = clickedDirection.getAxis() == Direction.Axis.Y ? player.getDirection().getOpposite() : clickedDirection;
        dropFromBlockInteractLootTable(serverLevel, BuiltInLootTables.CARVE_PUMPKIN, pos, state, level.getBlockEntity(pos), itemStack, player, ignored, pumpkinSeeds -> {
            ItemEntity entity = new ItemEntity(level, pos.getX() + 0.5d + (direction.getStepX() * 0.65d), pos.getY() + 0.1d, pos.getZ() + 0.5d + (direction.getStepZ() * 0.65d), pumpkinSeeds);
            RandomSource random = level.getRandom();
            entity.setDeltaMovement((0.05d * direction.getStepX()) + (random.nextDouble() * 0.02d), 0.05d, (0.05d * direction.getStepZ()) + (random.nextDouble() * 0.02d));
            level.addFreshEntity(entity);
        });
        level.playSound((Entity) null, pos, SoundEvents.PUMPKIN_CARVE, SoundSource.BLOCKS);
        level.setBlock(pos, Blocks.CARVED_PUMPKIN.defaultBlockState().setValue(CarvedPumpkinBlock.FACING, direction), 11);
        itemStack.hurtAndBreak(1, player, hand.asEquipmentSlot());
        level.gameEvent(player, GameEvent.SHEAR, pos);
        player.awardStat(Stats.ITEM_USED.get(Items.SHEARS));
        return InteractionResult.SUCCESS;
    }
}
