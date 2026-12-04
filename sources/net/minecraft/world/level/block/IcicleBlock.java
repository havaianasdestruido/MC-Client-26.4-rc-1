package net.minecraft.world.level.block;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.Fluid;

/* loaded from: client (1).jar:net/minecraft/world/level/block/IcicleBlock.class */
public class IcicleBlock extends SpeleothemBlock {
    private static final int MAX_GROWING_LENGTH = 4;
    private static final int BREAKS_IF_ABOVE_LIGHT_LEVEL = 4;
    private static final BooleanProperty ATTACHED = BlockStateProperties.ATTACHED;
    private static final List<Direction> ONLY_GROW_STALACTITES = List.of(Direction.DOWN);
    private static final float DRIP_PROBABILITY_PER_ANIMATE_TICK = 0.02f;

    public IcicleBlock(final BlockState blockToGrowOn, final BlockBehaviour.Properties properties) {
        super(blockToGrowOn, properties);
        registerDefaultState(defaultBlockState().setValue(ATTACHED, false));
    }

    @Override // net.minecraft.world.level.block.Block
    public void fallOn(final Level level, final BlockState state, final BlockPos pos, final Entity entity, final double fallDistance) {
        super.fallOnDamage(level, state, pos, entity, fallDistance);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.SpeleothemBlock, net.minecraft.world.level.block.Block
    public void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(ATTACHED);
    }

    @Override // net.minecraft.world.level.block.SpeleothemBlock, net.minecraft.world.level.block.Block
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        BlockState state = super.getStateForPlacement(context);
        if (state == null) {
            return null;
        }
        boolean attached = isStalactiteStartPos(state, context.getLevel(), context.getClickedPos()) || isStalagmiteStartPos(state, context.getLevel(), context.getClickedPos());
        return state.setValue(ATTACHED, Boolean.valueOf(attached));
    }

    @Override // net.minecraft.world.level.block.SpeleothemBlock
    protected int getStalactiteLandingSound() {
        return LevelEvent.SOUND_ICICLE_LAND;
    }

    @Override // net.minecraft.world.level.block.SpeleothemBlock
    protected int getMaxGrowthLength() {
        return 4;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.SpeleothemBlock
    public boolean canGrow(final LevelReader level, final BlockPos pos) {
        if (!super.canGrow(level, pos) || wouldMelt(level, pos)) {
            return false;
        }
        return isStalactite(level.getBlockState(pos));
    }

    @Override // net.minecraft.world.level.block.SpeleothemBlock
    protected boolean shouldMergeTips() {
        return false;
    }

    @Override // net.minecraft.world.level.block.SpeleothemBlock
    protected List<Direction> getNaturalGrowthDirections() {
        return ONLY_GROW_STALACTITES;
    }

    @Override // net.minecraft.world.level.block.Block
    public void animateTick(final BlockState state, final Level level, final BlockPos pos, final RandomSource random) {
        if (!isFreeHangingStalactite(state)) {
            return;
        }
        float randomValue = random.nextFloat();
        if (randomValue > 0.02f) {
            return;
        }
        spawnDripParticle(level, pos, state, pos.above(), null);
    }

    @Override // net.minecraft.world.level.block.SpeleothemBlock
    protected ParticleOptions getDripParticle(final Level level, final Fluid fluidAbove, final BlockPos posAbove) {
        return new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.SNOW.defaultBlockState());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.SpeleothemBlock, net.minecraft.world.level.block.state.BlockBehaviour
    public void randomTick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        if (!isStartPos(state, level, pos) && wouldMelt(level, pos)) {
            if (isStalagmite(state) || (isTip(state, true) && !level.getBlockState(pos.below()).isAir())) {
                level.destroyBlock(pos, true);
                return;
            } else {
                spawnFallingStalactite(state, level, pos);
                return;
            }
        }
        super.randomTick(state, level, pos, random);
    }

    private boolean isStartPos(final BlockState state, final LevelReader level, final BlockPos pos) {
        return isStalactiteStartPos(state, level, pos) || isStalagmiteStartPos(state, level, pos);
    }

    private boolean wouldMelt(final LevelReader level, final BlockPos pos) {
        return ((Boolean) level.environmentAttributes().getValue(EnvironmentAttributes.WATER_EVAPORATES, pos)).booleanValue() || isTooBright(level, pos) || isAboveMeltingBlock(level, pos);
    }

    private boolean isAboveMeltingBlock(final LevelReader level, final BlockPos pos) {
        return level.getBlockState(pos.below()).is((TagKey) BlockTags.MELTS_ICICLE_ABOVE) || level.getBlockState(pos.below(2)).is((TagKey) BlockTags.MELTS_ICICLE_ABOVE);
    }

    private boolean isTooBright(final LevelReader level, final BlockPos pos) {
        return level.getBrightness(LightLayer.BLOCK, pos) > 4;
    }
}
