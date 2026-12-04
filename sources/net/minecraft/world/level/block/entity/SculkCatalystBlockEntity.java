package net.minecraft.world.level.block.entity;

import com.google.common.annotations.VisibleForTesting;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.Optionull;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SculkCatalystBlock;
import net.minecraft.world.level.block.SculkSpreader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.BlockPositionSource;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.GameEventListener;
import net.minecraft.world.level.gameevent.PositionSource;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/level/block/entity/SculkCatalystBlockEntity.class */
public class SculkCatalystBlockEntity extends BlockEntity implements GameEventListener.Provider<CatalystListener> {
    private final CatalystListener catalystListener;

    public SculkCatalystBlockEntity(final BlockPos worldPosition, final BlockState blockState) {
        super(BlockEntityTypes.SCULK_CATALYST, worldPosition, blockState);
        this.catalystListener = new CatalystListener(blockState, new BlockPositionSource(worldPosition));
    }

    public static void serverTick(final Level level, final BlockPos pos, final BlockState state, final SculkCatalystBlockEntity entity) {
        entity.catalystListener.getSculkSpreader().updateCursors(level, pos, level.getRandom(), true);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public void loadAdditional(final ValueInput input) {
        super.loadAdditional(input);
        this.catalystListener.sculkSpreader.load(input);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public void saveAdditional(final ValueOutput output) {
        this.catalystListener.sculkSpreader.save(output);
        super.saveAdditional(output);
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // net.minecraft.world.level.gameevent.GameEventListener.Provider
    public CatalystListener getListener() {
        return this.catalystListener;
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/block/entity/SculkCatalystBlockEntity$CatalystListener.class */
    public static class CatalystListener implements GameEventListener {
        public static final int PULSE_TICKS = 8;
        private final SculkSpreader sculkSpreader = SculkSpreader.createLevelSpreader();
        private final BlockState blockState;
        private final PositionSource positionSource;

        public CatalystListener(final BlockState blockState, final PositionSource positionSource) {
            this.blockState = blockState;
            this.positionSource = positionSource;
        }

        @Override // net.minecraft.world.level.gameevent.GameEventListener
        public PositionSource getListenerSource() {
            return this.positionSource;
        }

        @Override // net.minecraft.world.level.gameevent.GameEventListener
        public int getListenerRadius() {
            return 8;
        }

        @Override // net.minecraft.world.level.gameevent.GameEventListener
        public GameEventListener.DeliveryMode getDeliveryMode() {
            return GameEventListener.DeliveryMode.BY_DISTANCE;
        }

        @Override // net.minecraft.world.level.gameevent.GameEventListener
        public boolean handleGameEvent(final ServerLevel level, final Holder<GameEvent> event, final GameEvent.Context context, final Vec3 sourcePosition) {
            if (event.is(GameEvent.ENTITY_DIE)) {
                Entity sourceEntity = context.sourceEntity();
                if (sourceEntity instanceof LivingEntity) {
                    LivingEntity mob = (LivingEntity) sourceEntity;
                    if (!mob.wasExperienceConsumed()) {
                        DamageSource lastDamageSource = mob.getLastDamageSource();
                        int experienceWouldDrop = mob.getExperienceReward(level, (Entity) Optionull.map(lastDamageSource, (v0) -> {
                            return v0.getEntity();
                        }));
                        if (mob.shouldDropExperience() && experienceWouldDrop > 0) {
                            this.sculkSpreader.addCursors(BlockPos.containing(sourcePosition.relative(Direction.UP, 0.5d)), experienceWouldDrop);
                            tryAwardItSpreadsAdvancement(level, mob);
                        }
                        mob.skipDropExperience();
                        this.positionSource.getPosition(level).ifPresent(vec3 -> {
                            bloom(level, BlockPos.containing(vec3), this.blockState, level.getRandom());
                        });
                        return true;
                    }
                    return true;
                }
                return false;
            }
            return false;
        }

        @VisibleForTesting
        public SculkSpreader getSculkSpreader() {
            return this.sculkSpreader;
        }

        private void bloom(final ServerLevel level, final BlockPos pos, final BlockState state, final RandomSource random) {
            level.setBlockAndUpdate(pos, state.setValue(SculkCatalystBlock.PULSE, true));
            level.scheduleTick(pos, state.getBlock(), 8);
            level.sendParticles(ParticleTypes.SCULK_SOUL, pos.getX() + 0.5d, pos.getY() + 1.15d, pos.getZ() + 0.5d, 2, 0.2d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.2d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
            level.playSound((Entity) null, pos, SoundEvents.SCULK_CATALYST_BLOOM, SoundSource.BLOCKS, 2.0f, 0.6f + (random.nextFloat() * 0.4f));
        }

        private void tryAwardItSpreadsAdvancement(final Level level, final LivingEntity mob) {
            LivingEntity lastHurtByMob = mob.getLastHurtByMob();
            if (lastHurtByMob instanceof ServerPlayer) {
                ServerPlayer player = (ServerPlayer) lastHurtByMob;
                DamageSource damageSource = mob.getLastDamageSource() == null ? level.damageSources().playerAttack(player) : mob.getLastDamageSource();
                CriteriaTriggers.KILL_MOB_NEAR_SCULK_CATALYST.trigger(player, mob, damageSource);
            }
        }
    }
}
