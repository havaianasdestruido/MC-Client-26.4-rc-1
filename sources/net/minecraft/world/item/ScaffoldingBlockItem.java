package net.minecraft.world.item;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ScaffoldingBlock;
import net.minecraft.world.level.block.state.BlockState;

/* loaded from: client (1).jar:net/minecraft/world/item/ScaffoldingBlockItem.class */
public class ScaffoldingBlockItem extends BlockItem {
    public ScaffoldingBlockItem(final Block block, final Item.Properties properties) {
        super(block, properties);
    }

    @Override // net.minecraft.world.item.BlockItem
    public BlockPlaceContext updatePlacementContext(final BlockPlaceContext context) {
        Direction direction;
        BlockPos pos = context.getClickedPos();
        Level level = context.getLevel();
        BlockState replacedState = level.getBlockState(pos);
        Block block = getBlock();
        if (replacedState.is((BlockState) block)) {
            if (context.isSecondaryUseActive()) {
                direction = context.isInside() ? context.getClickedFace().getOpposite() : context.getClickedFace();
            } else {
                direction = context.getClickedFace() == Direction.UP ? context.getHorizontalDirection() : Direction.UP;
            }
            int horizontalDistance = 0;
            BlockPos.MutableBlockPos placementPos = pos.mutable().move(direction);
            while (horizontalDistance < 7) {
                if (!level.isClientSide() && !level.isInWorldBounds(placementPos)) {
                    Player player = context.getPlayer();
                    int maxY = level.getMaxY();
                    if (player instanceof ServerPlayer) {
                        ServerPlayer serverPlayer = (ServerPlayer) player;
                        if (placementPos.getY() > maxY) {
                            serverPlayer.sendBuildLimitMessage(true, maxY);
                            return null;
                        }
                        return null;
                    }
                    return null;
                }
                BlockState replacedState2 = level.getBlockState(placementPos);
                if (!replacedState2.is((BlockState) getBlock())) {
                    if (replacedState2.canBeReplaced(context)) {
                        return BlockPlaceContext.at(context, placementPos, direction);
                    }
                    return null;
                }
                placementPos.move(direction);
                if (direction.getAxis().isHorizontal()) {
                    horizontalDistance++;
                }
            }
            return null;
        } else if (ScaffoldingBlock.getDistance(level, pos) == 7) {
            return null;
        } else {
            return context;
        }
    }

    @Override // net.minecraft.world.item.BlockItem
    protected boolean mustSurvive() {
        return false;
    }
}
