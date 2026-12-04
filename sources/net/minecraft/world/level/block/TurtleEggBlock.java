package net.minecraft.world.level.block;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.animal.turtle.Turtle;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/* loaded from: client (1).jar:net/minecraft/world/level/block/TurtleEggBlock.class */
public class TurtleEggBlock extends Block {
    public static final int MAX_HATCH_LEVEL = 2;
    public static final int MIN_EGGS = 1;
    public static final int MAX_EGGS = 4;
    public static final IntegerProperty HATCH = BlockStateProperties.HATCH;
    public static final IntegerProperty EGGS = BlockStateProperties.EGGS;
    private static final VoxelShape SHAPE_SINGLE = Block.box(3.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 3.0d, 12.0d, 7.0d, 12.0d);
    private static final VoxelShape SHAPE_MULTIPLE = Block.column(14.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 7.0d);

    public TurtleEggBlock(final BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(this.stateDefinition.any().setValue(HATCH, 0).setValue(EGGS, 1));
    }

    @Override // net.minecraft.world.level.block.Block
    public void stepOn(final Level level, final BlockPos pos, final BlockState onState, final Entity entity) {
        if (!entity.isSteppingCarefully()) {
            destroyEgg(level, onState, pos, entity, 100);
        }
        super.stepOn(level, pos, onState, entity);
    }

    @Override // net.minecraft.world.level.block.Block
    public void fallOn(final Level level, final BlockState state, final BlockPos pos, final Entity entity, final double fallDistance) {
        if (!(entity instanceof Zombie)) {
            destroyEgg(level, state, pos, entity, 3);
        }
        super.fallOn(level, state, pos, entity, fallDistance);
    }

    private void destroyEgg(final Level level, final BlockState state, final BlockPos pos, final Entity entity, final int randomness) {
        if (state.is((BlockState) Blocks.TURTLE_EGG) && (level instanceof ServerLevel)) {
            ServerLevel serverLevel = (ServerLevel) level;
            if (canDestroyEgg(serverLevel, pos, entity) && level.getRandom().nextInt(randomness) == 0) {
                decreaseEggs(serverLevel, pos, state);
            }
        }
    }

    private void decreaseEggs(final Level level, final BlockPos pos, final BlockState state) {
        level.playSound((Entity) null, pos, SoundEvents.TURTLE_EGG_BREAK, SoundSource.BLOCKS, 0.7f, 0.9f + (level.getRandom().nextFloat() * 0.2f));
        int numberOfEggs = ((Integer) state.getValue(EGGS)).intValue();
        if (numberOfEggs <= 1) {
            level.destroyBlock(pos, false);
            return;
        }
        level.setBlock(pos, state.setValue(EGGS, Integer.valueOf(numberOfEggs - 1)), 2);
        level.gameEvent(GameEvent.BLOCK_DESTROY, pos, GameEvent.Context.of(state));
        level.levelEvent(LevelEvent.PARTICLES_AND_SOUND_DESTROY_BLOCK, pos, Block.getId(state));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void randomTick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        if (shouldUpdateHatchLevel(level, pos) && onSand(level, pos)) {
            int hatch = ((Integer) state.getValue(HATCH)).intValue();
            if (hatch < 2) {
                level.playSound((Entity) null, pos, SoundEvents.TURTLE_EGG_CRACK, SoundSource.BLOCKS, 0.7f, 0.9f + (random.nextFloat() * 0.2f));
                level.setBlock(pos, state.setValue(HATCH, Integer.valueOf(hatch + 1)), 2);
                level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(state));
                return;
            }
            level.playSound((Entity) null, pos, SoundEvents.TURTLE_EGG_HATCH, SoundSource.BLOCKS, 0.7f, 0.9f + (random.nextFloat() * 0.2f));
            level.removeBlock(pos, false);
            level.gameEvent(GameEvent.BLOCK_DESTROY, pos, GameEvent.Context.of(state));
            for (int i = 0; i < ((Integer) state.getValue(EGGS)).intValue(); i++) {
                level.levelEvent(LevelEvent.PARTICLES_AND_SOUND_DESTROY_BLOCK, pos, Block.getId(state));
                Turtle turtle = EntityTypes.TURTLE.create(level, EntitySpawnReason.BREEDING);
                if (turtle != null) {
                    turtle.setAge(AgeableMob.BABY_START_AGE);
                    turtle.setHomePos(pos);
                    turtle.snapTo(pos.getX() + 0.3d + (i * 0.2d), pos.getY(), pos.getZ() + 0.3d, 0.0f, 0.0f);
                    level.addFreshEntity(turtle);
                }
            }
        }
    }

    public static boolean onSand(final BlockGetter level, final BlockPos pos) {
        return isSand(level, pos.below());
    }

    public static boolean isSand(final BlockGetter level, final BlockPos pos) {
        return level.getBlockState(pos).is((TagKey) BlockTags.SAND);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void onPlace(final BlockState state, final Level level, final BlockPos pos, final BlockState oldState, final boolean movedByPiston) {
        if (onSand(level, pos) && !level.isClientSide()) {
            level.levelEvent(LevelEvent.PARTICLES_TURTLE_EGG_PLACEMENT, pos, 15);
        }
    }

    private boolean shouldUpdateHatchLevel(final Level level, final BlockPos pos) {
        float chance = ((Float) level.environmentAttributes().getValue(EnvironmentAttributes.TURTLE_EGG_HATCH_CHANCE, pos)).floatValue();
        return chance > 0.0f && level.getRandom().nextFloat() < chance;
    }

    @Override // net.minecraft.world.level.block.Block
    public void playerDestroy(final ServerLevel level, final ServerPlayer player, final BlockPos pos, final BlockState state, final BlockEntity blockEntity, final ItemStack destroyedWith) {
        super.playerDestroy(level, player, pos, state, blockEntity, destroyedWith);
        decreaseEggs(level, pos, state);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public boolean canBeReplaced(final BlockState state, final BlockPlaceContext context) {
        if (!context.isSecondaryUseActive() && context.getItemInHand().is((ItemStack) asItem()) && ((Integer) state.getValue(EGGS)).intValue() < 4) {
            return true;
        }
        return super.canBeReplaced(state, context);
    }

    @Override // net.minecraft.world.level.block.Block
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        BlockState state = context.getClickedBlockState();
        if (state.is((BlockState) this)) {
            return state.setValue(EGGS, Integer.valueOf(Math.min(4, ((Integer) state.getValue(EGGS)).intValue() + 1)));
        }
        return super.getStateForPlacement(context);
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return ((Integer) state.getValue(EGGS)).intValue() == 1 ? SHAPE_SINGLE : SHAPE_MULTIPLE;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.Block
    public void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HATCH, EGGS);
    }

    private boolean canDestroyEgg(final ServerLevel level, final BlockPos pos, final Entity entity) {
        if ((entity instanceof Turtle) || (entity instanceof Bat)) {
            return false;
        }
        if (entity instanceof Player) {
            Player player = (Player) entity;
            return !level.getServer().isUnderSpawnProtection(level, pos, player);
        } else if (entity instanceof LivingEntity) {
            return ((Boolean) level.getGameRules().get(GameRules.MOB_GRIEFING)).booleanValue();
        } else {
            return false;
        }
    }
}
