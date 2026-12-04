package net.minecraft.world.item;

import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;

/* loaded from: client (1).jar:net/minecraft/world/item/StandingAndWallBlockItem.class */
public class StandingAndWallBlockItem extends BlockItem {
    protected final Block wallBlock;
    private final Direction attachmentDirection;

    public StandingAndWallBlockItem(final Block block, final Block wallBlock, final Direction attachmentDirection, final Item.Properties properties) {
        super(block, properties);
        this.wallBlock = wallBlock;
        this.attachmentDirection = attachmentDirection;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean canPlace(final LevelReader level, final BlockState possibleState, final BlockPos pos) {
        return possibleState.canSurvive(level, pos);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.item.BlockItem
    public BlockState getPlacementState(final BlockPlaceContext context) {
        BlockState wallState = this.wallBlock.getStateForPlacement(context);
        BlockState stateForPlacement = null;
        LevelReader level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Direction[] nearestLookingDirections = context.getNearestLookingDirections();
        int length = nearestLookingDirections.length;
        int i = 0;
        while (true) {
            if (i >= length) {
                break;
            }
            Direction direction = nearestLookingDirections[i];
            if (direction != this.attachmentDirection.getOpposite()) {
                BlockState possibleState = direction == this.attachmentDirection ? getBlock().getStateForPlacement(context) : wallState;
                if (possibleState != null && canPlace(level, possibleState, pos)) {
                    stateForPlacement = possibleState;
                    break;
                }
            }
            i++;
        }
        if (stateForPlacement == null || !level.isUnobstructed(stateForPlacement, pos, CollisionContext.empty())) {
            return null;
        }
        return stateForPlacement;
    }

    @Override // net.minecraft.world.item.BlockItem
    public void registerBlocks(final Map<Block, Item> map, final Item item) {
        super.registerBlocks(map, item);
        map.put(this.wallBlock, item);
    }
}
