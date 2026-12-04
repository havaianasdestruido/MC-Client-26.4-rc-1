package net.minecraft.world.level.block;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Map;
import java.util.OptionalDouble;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.Util;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.attribute.BedRule;
import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/* loaded from: client (1).jar:net/minecraft/world/level/block/StrawBedBlock.class */
public class StrawBedBlock extends AbstractBedBlock {
    private static final VoxelShape BASE_SHAPE = Block.column(16.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 4.0d);
    private static final VoxelShape PILLOW_SHAPE = Block.box(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 16.0d, 5.0d, 8.0d);
    private static final Map<Direction, VoxelShape> FOOT_SHAPES = (Map) Util.make(() -> {
        return Shapes.rotateHorizontal(BASE_SHAPE);
    });
    private static final Map<Direction, VoxelShape> HEAD_SHAPES = (Map) Util.make(() -> {
        return Shapes.rotateHorizontal(Shapes.or(BASE_SHAPE, PILLOW_SHAPE));
    });

    public StrawBedBlock(final BlockBehaviour.Properties properties) {
        super(properties);
    }

    private void destroyBed(final Level level, final BlockPos pos) {
        level.playSound((Entity) null, pos, SoundEvents.STRAW_BED_BREAK_LEAVE, SoundSource.BLOCKS);
        level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        Map<Direction, VoxelShape> shapes = state.getValue(PART) == BedPart.HEAD ? HEAD_SHAPES : FOOT_SHAPES;
        return shapes.get(getConnectedDirection(state).getOpposite());
    }

    @Override // net.minecraft.world.level.block.AbstractBedBlock
    protected EnvironmentAttribute<BedRule> getBedEnvironmentAttribute() {
        return EnvironmentAttributes.STRAW_BED_RULE;
    }

    @Override // net.minecraft.world.level.block.Block
    public void spawnDestroyParticles(final Level level, final BlockPos pos, final BlockState state) {
        level.levelEvent(LevelEvent.PARTICLES_DESTROY_BLOCK, pos, getId(state));
    }

    @Override // net.minecraft.world.level.block.AbstractBedBlock
    public Identifier getSleptInBedStatType() {
        return Stats.SLEEP_IN_STRAW_BED;
    }

    @Override // net.minecraft.world.level.block.AbstractBedBlock
    public OptionalDouble getSleepHeight(final BlockState state, final Level level, final BlockPos pos) {
        BlockPos layingOnPos;
        BlockState layingOnState;
        if (state.getValue(BedBlock.PART) == BedPart.HEAD) {
            layingOnPos = pos.relative(getConnectedDirection(state));
            layingOnState = level.getBlockState(layingOnPos);
            if (!layingOnState.is((BlockState) this) || layingOnState.getValue(BedBlock.PART) != BedPart.FOOT) {
                return OptionalDouble.empty();
            }
        } else {
            layingOnPos = pos;
            layingOnState = state;
        }
        return super.getSleepHeight(layingOnState, level, layingOnPos);
    }

    @Override // net.minecraft.world.level.block.AbstractBedBlock
    protected InteractionResult destroyOnUse(final BlockState state, final Level level, final BlockPos pos, final Player player) {
        destroyBed(level, pos);
        return InteractionResult.SUCCESS_SERVER;
    }

    @Override // net.minecraft.world.level.block.AbstractBedBlock
    protected void destroyOnLeave(final Level level, final BlockPos pos) {
        destroyBed(level, pos);
    }
}
