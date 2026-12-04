package net.minecraft.world.level.block.entity;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.Vec3i;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/level/block/entity/ConduitBlockEntity.class */
public class ConduitBlockEntity extends BlockEntity {
    private static final int BLOCK_REFRESH_RATE = 2;
    private static final int EFFECT_DURATION = 13;
    private static final float ROTATION_SPEED = -0.0375f;
    private static final int MIN_ACTIVE_SIZE = 16;
    private static final int MIN_KILL_SIZE = 42;
    private static final int KILL_RANGE = 8;
    public int tickCount;
    private float activeRotation;
    private boolean isActive;
    private boolean isHunting;
    private final List<BlockPos> effectBlocks;
    private EntityReference<LivingEntity> destroyTarget;
    private long nextAmbientSoundActivation;

    public ConduitBlockEntity(final BlockPos worldPosition, final BlockState blockState) {
        super(BlockEntityTypes.CONDUIT, worldPosition, blockState);
        this.effectBlocks = new ArrayList();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public void loadAdditional(final ValueInput input) {
        super.loadAdditional(input);
        this.destroyTarget = EntityReference.read(input, "Target");
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public void saveAdditional(final ValueOutput output) {
        super.saveAdditional(output);
        EntityReference.store(this.destroyTarget, output, "Target");
    }

    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public CompoundTag getUpdateTag(final HolderGetter.Provider registries) {
        return saveCustomOnly(registries);
    }

    public static void clientTick(final Level level, final BlockPos pos, final BlockState state, final ConduitBlockEntity entity) {
        entity.tickCount++;
        long gameTime = level.getGameTime();
        List<BlockPos> effectBlocks = entity.effectBlocks;
        if (gameTime % 40 == 0) {
            entity.isActive = updateShape(level, pos, effectBlocks);
            updateHunting(entity, effectBlocks);
        }
        LivingEntity destroyTarget = EntityReference.getLivingEntity(entity.destroyTarget, level);
        animationTick(level, pos, effectBlocks, destroyTarget, entity.tickCount);
        if (entity.isActive()) {
            entity.activeRotation += 1.0f;
        }
    }

    public static void serverTick(final Level level, final BlockPos pos, final BlockState state, final ConduitBlockEntity entity) {
        entity.tickCount++;
        long gameTime = level.getGameTime();
        List<BlockPos> effectBlocks = entity.effectBlocks;
        if (gameTime % 40 == 0) {
            boolean active = updateShape(level, pos, effectBlocks);
            if (active != entity.isActive) {
                SoundEvent event = active ? SoundEvents.CONDUIT_ACTIVATE : SoundEvents.CONDUIT_DEACTIVATE;
                level.playSound((Entity) null, pos, event, SoundSource.BLOCKS);
            }
            entity.isActive = active;
            updateHunting(entity, effectBlocks);
            if (active) {
                applyEffects(level, pos, effectBlocks);
                updateAndAttackTarget((ServerLevel) level, pos, state, entity, effectBlocks.size() >= 42);
            }
        }
        if (entity.isActive()) {
            if (gameTime % 80 == 0) {
                level.playSound((Entity) null, pos, SoundEvents.CONDUIT_AMBIENT, SoundSource.BLOCKS);
            }
            if (gameTime > entity.nextAmbientSoundActivation) {
                entity.nextAmbientSoundActivation = gameTime + 60 + level.getRandom().nextInt(40);
                level.playSound((Entity) null, pos, SoundEvents.CONDUIT_AMBIENT_SHORT, SoundSource.BLOCKS);
            }
        }
    }

    private static void updateHunting(final ConduitBlockEntity entity, final List<BlockPos> effectBlocks) {
        entity.setHunting(effectBlocks.size() >= 42);
    }

    private static boolean updateShape(final Level level, final BlockPos worldPosition, final List<BlockPos> effectBlocks) {
        effectBlocks.clear();
        for (int ox = -1; ox <= 1; ox++) {
            for (int oy = -1; oy <= 1; oy++) {
                for (int oz = -1; oz <= 1; oz++) {
                    if (!level.isWaterAt(worldPosition.offset(ox, oy, oz))) {
                        return false;
                    }
                }
            }
        }
        for (int ox2 = -2; ox2 <= 2; ox2++) {
            for (int oy2 = -2; oy2 <= 2; oy2++) {
                for (int oz2 = -2; oz2 <= 2; oz2++) {
                    int ax = Math.abs(ox2);
                    int ay = Math.abs(oy2);
                    int az = Math.abs(oz2);
                    if ((ax > 1 || ay > 1 || az > 1) && ((ox2 == 0 && (ay == 2 || az == 2)) || ((oy2 == 0 && (ax == 2 || az == 2)) || (oz2 == 0 && (ax == 2 || ay == 2))))) {
                        BlockPos testPos = worldPosition.offset(ox2, oy2, oz2);
                        BlockState testBlock = level.getBlockState(testPos);
                        if (testBlock.is((TagKey) BlockTags.CONDUIT_EFFECT_BLOCK)) {
                            effectBlocks.add(testPos);
                        }
                    }
                }
            }
        }
        return effectBlocks.size() >= 16;
    }

    private static void applyEffects(final Level level, final BlockPos worldPosition, final List<BlockPos> effectBlocks) {
        int activeSize = effectBlocks.size();
        int effectRange = (activeSize / 7) * 16;
        int x = worldPosition.getX();
        int y = worldPosition.getY();
        int z = worldPosition.getZ();
        AABB bb = new AABB(x, y, z, x + 1, y + 1, z + 1).inflate(effectRange).expandTowards(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, level.getHeight(), RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
        List<Player> players = level.getEntitiesOfClass(Player.class, bb);
        if (players.isEmpty()) {
            return;
        }
        for (Player player : players) {
            if (worldPosition.closerThan(player.blockPosition(), effectRange) && player.isInWaterOrRain()) {
                player.addEffect(new MobEffectInstance(MobEffects.CONDUIT_POWER, 260, 0, true, true));
            }
        }
    }

    private static void updateAndAttackTarget(final ServerLevel level, final BlockPos worldPosition, final BlockState blockState, final ConduitBlockEntity entity, final boolean isActive) {
        EntityReference<LivingEntity> newDestroyTarget = updateDestroyTarget(entity.destroyTarget, level, worldPosition, isActive);
        LivingEntity targetEntity = EntityReference.getLivingEntity(newDestroyTarget, level);
        if (targetEntity != null) {
            level.playSound((Entity) null, targetEntity.getX(), targetEntity.getY(), targetEntity.getZ(), SoundEvents.CONDUIT_ATTACK_TARGET, SoundSource.BLOCKS);
            targetEntity.hurtServer(level, level.damageSources().magic(), 4.0f);
        }
        if (!Objects.equals(newDestroyTarget, entity.destroyTarget)) {
            entity.destroyTarget = newDestroyTarget;
            level.sendBlockUpdated(worldPosition, blockState, blockState, 2);
        }
    }

    private static EntityReference<LivingEntity> updateDestroyTarget(final EntityReference<LivingEntity> target, final ServerLevel level, final BlockPos pos, final boolean isActive) {
        if (!isActive) {
            return null;
        }
        if (target == null) {
            return selectNewTarget(level, pos);
        }
        LivingEntity targetEntity = EntityReference.getLivingEntity(target, level);
        if (targetEntity == null || !targetEntity.isAlive() || !pos.closerThan(targetEntity.blockPosition(), 8.0d)) {
            return null;
        }
        return target;
    }

    private static EntityReference<LivingEntity> selectNewTarget(final ServerLevel level, final BlockPos pos) {
        List<LivingEntity> candidates = level.getEntitiesOfClass(LivingEntity.class, getDestroyRangeAABB(pos), input -> {
            return (input instanceof Enemy) && input.isInWaterOrRain();
        });
        if (candidates.isEmpty()) {
            return null;
        }
        return EntityReference.of((LivingEntity) Util.getRandom(candidates, level.getRandom()));
    }

    private static AABB getDestroyRangeAABB(final BlockPos worldPosition) {
        return new AABB(worldPosition).inflate(8.0d);
    }

    private static void animationTick(final Level level, final BlockPos worldPosition, final List<BlockPos> effectBlocks, final Entity destroyTarget, final int tickCount) {
        RandomSource random = level.getRandom();
        double hh = (Mth.sin((tickCount + 35) * 0.1f) / 2.0f) + 0.5f;
        Vec3 particleEnd = new Vec3(worldPosition.getX() + 0.5d, worldPosition.getY() + 1.5d + (((hh * hh) + hh) * 0.30000001192092896d), worldPosition.getZ() + 0.5d);
        for (BlockPos pos : effectBlocks) {
            if (random.nextInt(50) == 0) {
                BlockPos delta = pos.subtract((Vec3i) worldPosition);
                float dx = (-0.5f) + random.nextFloat() + delta.getX();
                float dy = (-2.0f) + random.nextFloat() + delta.getY();
                float dz = (-0.5f) + random.nextFloat() + delta.getZ();
                level.addParticle(ParticleTypes.NAUTILUS, particleEnd.x, particleEnd.y, particleEnd.z, dx, dy, dz);
            }
        }
        if (destroyTarget != null) {
            Vec3 targetPosition = new Vec3(destroyTarget.getX(), destroyTarget.getEyeY(), destroyTarget.getZ());
            float randx = ((-0.5f) + random.nextFloat()) * (3.0f + destroyTarget.getBbWidth());
            float randy = (-1.0f) + (random.nextFloat() * destroyTarget.getBbHeight());
            float randz = ((-0.5f) + random.nextFloat()) * (3.0f + destroyTarget.getBbWidth());
            Vec3 velocity = new Vec3(randx, randy, randz);
            level.addParticle(ParticleTypes.NAUTILUS, targetPosition.x, targetPosition.y, targetPosition.z, velocity.x, velocity.y, velocity.z);
        }
    }

    public boolean isActive() {
        return this.isActive;
    }

    public boolean isHunting() {
        return this.isHunting;
    }

    private void setHunting(final boolean hunting) {
        this.isHunting = hunting;
    }

    public float getActiveRotation(final float a) {
        return (this.activeRotation + a) * ROTATION_SPEED;
    }
}
