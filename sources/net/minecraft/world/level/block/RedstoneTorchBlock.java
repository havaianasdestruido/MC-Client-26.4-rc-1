package net.minecraft.world.level.block;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.redstone.ExperimentalRedstoneUtils;
import net.minecraft.world.level.redstone.Orientation;

/* loaded from: client (1).jar:net/minecraft/world/level/block/RedstoneTorchBlock.class */
public class RedstoneTorchBlock extends BaseTorchBlock {
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    private static final Map<BlockGetter, List<Toggle>> RECENT_TOGGLES = new WeakHashMap();
    public static final int RECENT_TOGGLE_TIMER = 60;
    public static final int MAX_RECENT_TOGGLES = 8;
    public static final int RESTART_DELAY = 160;
    private static final int TOGGLE_DELAY = 2;

    /* JADX INFO: Access modifiers changed from: protected */
    public RedstoneTorchBlock(final BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(this.stateDefinition.any().setValue(LIT, true));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void onPlace(final BlockState state, final Level level, final BlockPos pos, final BlockState oldState, final boolean movedByPiston) {
        notifyNeighbors(level, pos, state);
    }

    private void notifyNeighbors(final Level level, final BlockPos pos, final BlockState state) {
        Direction[] values;
        Orientation orientation = randomOrientation(level, state);
        for (Direction direction : Direction.values()) {
            level.updateNeighborsAt(pos.relative(direction), this, ExperimentalRedstoneUtils.withFront(orientation, direction));
        }
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected void affectNeighborsAfterRemoval(final BlockState state, final ServerLevel level, final BlockPos pos, final boolean movedByPiston) {
        if (!movedByPiston) {
            notifyNeighbors(level, pos, state);
        }
    }

    protected boolean hasNeighborSignal(final Level level, final BlockPos pos, final BlockState state) {
        return level.hasSignal(pos.below(), Direction.DOWN);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void tick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        boolean neighborSignal = hasNeighborSignal(level, pos, state);
        List<Toggle> toggles = RECENT_TOGGLES.get(level);
        while (toggles != null && !toggles.isEmpty() && level.getGameTime() - toggles.get(0).when > 60) {
            toggles.remove(0);
        }
        if (((Boolean) state.getValue(LIT)).booleanValue()) {
            if (neighborSignal) {
                level.setBlockAndUpdate(pos, state.setValue(LIT, false));
                if (isToggledTooFrequently(level, pos, true)) {
                    level.levelEvent(LevelEvent.REDSTONE_TORCH_BURNOUT, pos, 0);
                    level.scheduleTick(pos, level.getBlockState(pos).getBlock(), 160);
                }
            }
        } else if (!neighborSignal && !isToggledTooFrequently(level, pos, false)) {
            level.setBlockAndUpdate(pos, state.setValue(LIT, true));
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void neighborChanged(final BlockState state, final Level level, final BlockPos pos, final Block block, final Orientation orientation, final boolean movedByPiston) {
        if (((Boolean) state.getValue(LIT)).booleanValue() == hasNeighborSignal(level, pos, state) && !level.getBlockTicks().willTickThisTick(pos, this)) {
            level.scheduleTick(pos, this, 2);
        }
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected int getDirectSignal(final BlockState state, final BlockGetter level, final BlockPos pos, final Direction direction) {
        if (direction == Direction.DOWN) {
            return state.getSignal(level, pos, direction);
        }
        return 0;
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected boolean isSignalSource(final BlockState state) {
        return true;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public int ownSignal(final BlockState state, final BlockGetter level, final BlockPos pos) {
        return ((Boolean) state.getValue(LIT)).booleanValue() ? 15 : 0;
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected int getSignal(final BlockState state, final BlockGetter level, final BlockPos pos, final Direction direction) {
        if (Direction.UP != direction) {
            return ownSignal(state, level, pos);
        }
        return 0;
    }

    @Override // net.minecraft.world.level.block.Block
    public void animateTick(final BlockState state, final Level level, final BlockPos pos, final RandomSource random) {
        if (!((Boolean) state.getValue(LIT)).booleanValue()) {
            return;
        }
        double x = pos.getX() + 0.5d + ((random.nextDouble() - 0.5d) * 0.2d);
        double y = pos.getY() + 0.7d + ((random.nextDouble() - 0.5d) * 0.2d);
        double z = pos.getZ() + 0.5d + ((random.nextDouble() - 0.5d) * 0.2d);
        level.addParticle(DustParticleOptions.REDSTONE, x, y, z, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.Block
    public void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LIT);
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/block/RedstoneTorchBlock$Toggle.class */
    public static class Toggle {
        private final BlockPos pos;
        private final long when;

        public Toggle(final BlockPos pos, final long when) {
            this.pos = pos;
            this.when = when;
        }
    }

    private static boolean isToggledTooFrequently(final Level level, final BlockPos pos, final boolean add) {
        List<Toggle> toggles = RECENT_TOGGLES.computeIfAbsent(level, k -> {
            return new ArrayList();
        });
        if (add) {
            toggles.add(new Toggle(pos.immutable(), level.getGameTime()));
        }
        int count = 0;
        for (Toggle toggle : toggles) {
            if (toggle.pos.equals(pos)) {
                count++;
                if (count >= 8) {
                    return true;
                }
            }
        }
        return false;
    }

    protected Orientation randomOrientation(final Level level, final BlockState state) {
        return ExperimentalRedstoneUtils.initialOrientation(level, null, Direction.UP);
    }
}
