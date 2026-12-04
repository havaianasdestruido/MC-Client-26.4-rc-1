package net.minecraft.world.level.block;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.InsideBlockEffectType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/* loaded from: client (1).jar:net/minecraft/world/level/block/PowderSnowBlock.class */
public class PowderSnowBlock extends Block implements BucketPickup {
    private static final float HORIZONTAL_PARTICLE_MOMENTUM_FACTOR = 0.083333336f;
    private static final float IN_BLOCK_HORIZONTAL_SPEED_MULTIPLIER = 0.9f;
    private static final float IN_BLOCK_VERTICAL_SPEED_MULTIPLIER = 1.5f;
    private static final float NUM_BLOCKS_TO_FALL_INTO_BLOCK = 2.5f;
    private static final VoxelShape FALLING_COLLISION_SHAPE = Shapes.box(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 1.0d, 0.8999999761581421d, 1.0d);
    private static final double MINIMUM_FALL_DISTANCE_FOR_SOUND = 4.0d;
    private static final double MINIMUM_FALL_DISTANCE_FOR_BIG_SOUND = 7.0d;

    public PowderSnowBlock(final BlockBehaviour.Properties properties) {
        super(properties);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public boolean skipRendering(final BlockState state, final BlockState neighborState, final Direction direction) {
        if (neighborState.is((BlockState) this)) {
            return true;
        }
        return super.skipRendering(state, neighborState, direction);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void entityInside(final BlockState state, final Level level, final BlockPos pos, final Entity entity, final InsideBlockEffectApplier effectApplier, final boolean isPrecise) {
        if (!(entity instanceof LivingEntity) || entity.getInBlockState().is((BlockState) this)) {
            entity.makeStuckInBlock(state, new Vec3(0.8999999761581421d, 1.5d, 0.8999999761581421d));
            if (level instanceof ServerLevel) {
                ServerLevel serverLevel = (ServerLevel) level;
                RandomSource random = level.getRandom();
                Vec3 knownMovement = entity.getKnownMovement();
                boolean isMoving = (knownMovement.x() == RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE && knownMovement.z() == RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) ? false : true;
                if (isMoving && random.nextBoolean()) {
                    serverLevel.sendParticles((ServerLevel) ParticleTypes.SNOWFLAKE, entity.getX(), pos.getY() + 1, entity.getZ(), 1, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, Mth.randomBetween(random, -1.0f, 1.0f) * HORIZONTAL_PARTICLE_MOMENTUM_FACTOR, 0.05000000074505806d, Mth.randomBetween(random, -1.0f, 1.0f) * HORIZONTAL_PARTICLE_MOMENTUM_FACTOR, ClientboundLevelParticlesPacket.RandomizationType.ALTERNATIVE);
                }
            }
        }
        BlockPos position = pos.immutable();
        effectApplier.runBefore(InsideBlockEffectType.EXTINGUISH, e -> {
            if (level instanceof ServerLevel) {
                ServerLevel serverLevel2 = (ServerLevel) level;
                if (e.isOnFire()) {
                    if ((((Boolean) serverLevel2.getGameRules().get(GameRules.MOB_GRIEFING)).booleanValue() || (e instanceof Player)) && e.mayInteract(serverLevel2, position)) {
                        level.destroyBlock(position, false);
                    }
                }
            }
        });
        effectApplier.apply(InsideBlockEffectType.FREEZE);
        effectApplier.apply(InsideBlockEffectType.EXTINGUISH);
    }

    @Override // net.minecraft.world.level.block.Block
    public void fallOn(final Level level, final BlockState state, final BlockPos pos, final Entity entity, final double fallDistance) {
        if (fallDistance < 4.0d || !(entity instanceof LivingEntity)) {
            return;
        }
        LivingEntity livingEntity = (LivingEntity) entity;
        LivingEntity.Fallsounds entityFallsounds = livingEntity.getFallSounds();
        SoundEvent fallSound = fallDistance < 7.0d ? entityFallsounds.small() : entityFallsounds.big();
        entity.playSound(fallSound);
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected VoxelShape getEntityInsideCollisionShape(final BlockState state, final BlockGetter level, final BlockPos pos, final Entity entity) {
        VoxelShape collisionShape = getCollisionShape(state, level, pos, CollisionContext.of(entity));
        return collisionShape.isEmpty() ? Shapes.block() : collisionShape;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public VoxelShape getCollisionShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        if (!context.isPlacement() && (context instanceof EntityCollisionContext)) {
            EntityCollisionContext entityCollisionContext = (EntityCollisionContext) context;
            Entity entity = entityCollisionContext.getEntity();
            if (entity != null) {
                if (entity.fallDistance > 2.5d) {
                    return FALLING_COLLISION_SHAPE;
                }
                boolean isFallingBlock = entity instanceof FallingBlockEntity;
                if (isFallingBlock || (canEntityWalkOnPowderSnow(entity) && context.isAbove(Shapes.block(), pos, false) && !context.isDescending())) {
                    return super.getCollisionShape(state, level, pos, context);
                }
            }
        }
        return Shapes.empty();
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected VoxelShape getVisualShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return Shapes.empty();
    }

    public static boolean canEntityWalkOnPowderSnow(final Entity entity) {
        if (entity.is((TagKey) EntityTypeTags.POWDER_SNOW_WALKABLE_MOBS)) {
            return true;
        }
        if (entity instanceof LivingEntity) {
            LivingEntity livingEntity = (LivingEntity) entity;
            return livingEntity.getItemBySlot(EquipmentSlot.FEET).is((ItemStack) Items.LEATHER_BOOTS);
        }
        return false;
    }

    @Override // net.minecraft.world.level.block.BucketPickup
    public ItemStack pickupBlock(final LivingEntity user, final LevelAccessor level, final BlockPos pos, final BlockState state) {
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 11);
        if (!level.isClientSide()) {
            level.levelEvent(LevelEvent.PARTICLES_AND_SOUND_DESTROY_BLOCK, pos, Block.getId(state));
        }
        return new ItemStack(Items.POWDER_SNOW_BUCKET);
    }

    @Override // net.minecraft.world.level.block.BucketPickup
    public Optional<SoundEvent> getPickupSound() {
        return Optional.of(SoundEvents.BUCKET_FILL_POWDER_SNOW);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public boolean isPathfindable(final BlockState state, final PathComputationType type) {
        return true;
    }
}
