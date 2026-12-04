package net.minecraft.world.level.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/* loaded from: client (1).jar:net/minecraft/world/level/block/PressurePlateBlock.class */
public class PressurePlateBlock extends BasePressurePlateBlock {
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

    /* JADX INFO: Access modifiers changed from: protected */
    public PressurePlateBlock(final BlockSetType type, final BlockBehaviour.Properties properties) {
        super(properties, type);
        registerDefaultState(this.stateDefinition.any().setValue(POWERED, false));
    }

    @Override // net.minecraft.world.level.block.BasePressurePlateBlock
    protected int getSignalForState(final BlockState state) {
        return ((Boolean) state.getValue(POWERED)).booleanValue() ? 15 : 0;
    }

    @Override // net.minecraft.world.level.block.BasePressurePlateBlock
    protected BlockState setSignalForState(final BlockState state, final int signal) {
        return state.setValue(POWERED, Boolean.valueOf(signal > 0));
    }

    @Override // net.minecraft.world.level.block.BasePressurePlateBlock
    protected int getSignalStrength(final Level level, final BlockPos pos) {
        Class<? extends Entity> cls;
        switch (this.type.pressurePlateSensitivity()) {
            case EVERYTHING:
                cls = Entity.class;
                break;
            case MOBS:
                cls = LivingEntity.class;
                break;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
        Class<? extends Entity> entityClass = cls;
        return getEntityCount(level, TOUCH_AABB.move(pos), entityClass) > 0 ? 15 : 0;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.Block
    public void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(POWERED);
    }
}
