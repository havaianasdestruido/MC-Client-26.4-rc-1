package net.minecraft.world.phys.shapes;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.level.CollisionGetter;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RailShape;

/* loaded from: client (1).jar:net/minecraft/world/phys/shapes/MinecartCollisionContext.class */
public class MinecartCollisionContext extends EntityCollisionContext {
    private BlockPos ingoreBelow;
    private BlockPos slopeIgnore;

    /* JADX INFO: Access modifiers changed from: protected */
    public MinecartCollisionContext(final AbstractMinecart entity, final boolean alwaysStandOnFluid) {
        super(entity, alwaysStandOnFluid, false);
        setupContext(entity);
    }

    private void setupContext(final AbstractMinecart entity) {
        BlockPos blockPos;
        BlockPos currentRailPos = entity.getCurrentBlockPosOrRailBelow();
        BlockState currentState = entity.level().getBlockState(currentRailPos);
        boolean onRails = BaseRailBlock.isRail(currentState);
        if (onRails) {
            this.ingoreBelow = currentRailPos.below();
            RailShape shape = (RailShape) currentState.getValue(((BaseRailBlock) currentState.getBlock()).getShapeProperty());
            if (shape.isSlope()) {
                switch (shape) {
                    case ASCENDING_EAST:
                        blockPos = currentRailPos.east();
                        break;
                    case ASCENDING_WEST:
                        blockPos = currentRailPos.west();
                        break;
                    case ASCENDING_NORTH:
                        blockPos = currentRailPos.north();
                        break;
                    case ASCENDING_SOUTH:
                        blockPos = currentRailPos.south();
                        break;
                    default:
                        blockPos = null;
                        break;
                }
                this.slopeIgnore = blockPos;
            }
        }
    }

    @Override // net.minecraft.world.phys.shapes.EntityCollisionContext, net.minecraft.world.phys.shapes.CollisionContext
    public VoxelShape getCollisionShape(final BlockState state, final CollisionGetter collisionGetter, final BlockPos pos) {
        if (pos.equals(this.ingoreBelow) || pos.equals(this.slopeIgnore)) {
            return Shapes.empty();
        }
        return super.getCollisionShape(state, collisionGetter, pos);
    }
}
