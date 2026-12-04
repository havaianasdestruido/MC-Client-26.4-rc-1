package net.minecraft.world.level.block.entity;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.Objects;
import java.util.OptionalInt;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.GameEventTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.SpawnUtil;
import net.minecraft.util.Util;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.decoration.BlockAttachedEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.monster.warden.WardenSpawnTracker;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.SculkShriekerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.BlockPositionSource;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.GameEventListener;
import net.minecraft.world.level.gameevent.PositionSource;
import net.minecraft.world.level.gameevent.vibrations.VibrationSystem;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/level/block/entity/SculkShriekerBlockEntity.class */
public class SculkShriekerBlockEntity extends BlockEntity implements GameEventListener.Provider<VibrationSystem.Listener>, VibrationSystem {
    private static final int WARNING_SOUND_RADIUS = 10;
    private static final int WARDEN_SPAWN_ATTEMPTS = 20;
    private static final int WARDEN_SPAWN_RANGE_XZ = 5;
    private static final int WARDEN_SPAWN_RANGE_Y = 6;
    private static final int DARKNESS_RADIUS = 40;
    private static final int SHRIEKING_TICKS = 90;
    private static final Int2ObjectMap<SoundEvent> SOUND_BY_LEVEL = (Int2ObjectMap) Util.make(new Int2ObjectOpenHashMap(), map -> {
        map.put(1, SoundEvents.WARDEN_NEARBY_CLOSE);
        map.put(2, SoundEvents.WARDEN_NEARBY_CLOSER);
        map.put(3, SoundEvents.WARDEN_NEARBY_CLOSEST);
        map.put(4, SoundEvents.WARDEN_LISTENING_ANGRY);
    });
    private static final int DEFAULT_WARNING_LEVEL = 0;
    private int warningLevel;
    private final VibrationSystem.User vibrationUser;
    private VibrationSystem.Data vibrationData;
    private final VibrationSystem.Listener vibrationListener;

    public SculkShriekerBlockEntity(final BlockPos worldPosition, final BlockState blockState) {
        super(BlockEntityTypes.SCULK_SHRIEKER, worldPosition, blockState);
        this.warningLevel = 0;
        this.vibrationUser = new VibrationUser(this);
        this.vibrationData = new VibrationSystem.Data();
        this.vibrationListener = new VibrationSystem.Listener(this);
    }

    @Override // net.minecraft.world.level.gameevent.vibrations.VibrationSystem
    public VibrationSystem.Data getVibrationData() {
        return this.vibrationData;
    }

    @Override // net.minecraft.world.level.gameevent.vibrations.VibrationSystem
    public VibrationSystem.User getVibrationUser() {
        return this.vibrationUser;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public void loadAdditional(final ValueInput input) {
        super.loadAdditional(input);
        this.warningLevel = input.getIntOr("warning_level", 0);
        this.vibrationData = (VibrationSystem.Data) input.read(VibrationSystem.Data.NBT_TAG_KEY, VibrationSystem.Data.CODEC).orElseGet(VibrationSystem.Data::new);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public void saveAdditional(final ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("warning_level", this.warningLevel);
        output.store(VibrationSystem.Data.NBT_TAG_KEY, VibrationSystem.Data.CODEC, this.vibrationData);
    }

    public static ServerPlayer tryGetPlayer(final Entity sourceEntity) {
        if (sourceEntity instanceof ServerPlayer) {
            ServerPlayer player = (ServerPlayer) sourceEntity;
            return player;
        }
        if (sourceEntity != null) {
            LivingEntity controllingPassenger = sourceEntity.getControllingPassenger();
            if (controllingPassenger instanceof ServerPlayer) {
                ServerPlayer player2 = (ServerPlayer) controllingPassenger;
                return player2;
            }
        }
        if (sourceEntity instanceof Projectile) {
            Projectile projectile = (Projectile) sourceEntity;
            Entity owner = projectile.getOwner();
            if (owner instanceof ServerPlayer) {
                ServerPlayer player3 = (ServerPlayer) owner;
                return player3;
            }
        }
        if (sourceEntity instanceof ItemEntity) {
            ItemEntity item = (ItemEntity) sourceEntity;
            Entity owner2 = item.getOwner();
            if (owner2 instanceof ServerPlayer) {
                ServerPlayer player4 = (ServerPlayer) owner2;
                return player4;
            }
        }
        Entity lastDamagingEntity = getLastDamagingEntity(sourceEntity);
        if (lastDamagingEntity instanceof ServerPlayer) {
            ServerPlayer player5 = (ServerPlayer) lastDamagingEntity;
            return player5;
        }
        return null;
    }

    public static Entity getLastDamagingEntity(final Entity sourceEntity) {
        if (sourceEntity instanceof BlockAttachedEntity) {
            BlockAttachedEntity entity = (BlockAttachedEntity) sourceEntity;
            if (entity.getLastDamageSource() != null) {
                return entity.getLastDamageSource().getEntity();
            }
        }
        if (sourceEntity instanceof ArmorStand) {
            ArmorStand armorStand = (ArmorStand) sourceEntity;
            if (armorStand.getLastDamageSource() != null) {
                return armorStand.getLastDamageSource().getEntity();
            }
        }
        return sourceEntity;
    }

    public void tryShriek(final ServerLevel level, final ServerPlayer player) {
        if (player == null) {
            return;
        }
        BlockState state = getBlockState();
        if (((Boolean) state.getValue(SculkShriekerBlock.SHRIEKING)).booleanValue()) {
            return;
        }
        this.warningLevel = 0;
        if (canRespond(level) && !tryToWarn(level, player)) {
            return;
        }
        shriek(level, player);
    }

    private boolean tryToWarn(final ServerLevel level, final ServerPlayer player) {
        OptionalInt maybeWarningLevel = WardenSpawnTracker.tryWarn(level, getBlockPos(), player);
        maybeWarningLevel.ifPresent(warningLevel -> {
            this.warningLevel = warningLevel;
        });
        return maybeWarningLevel.isPresent();
    }

    private void shriek(final ServerLevel level, final Entity sourceEntity) {
        BlockPos pos = getBlockPos();
        BlockState state = getBlockState();
        level.setBlock(pos, state.setValue(SculkShriekerBlock.SHRIEKING, true), 2);
        level.scheduleTick(pos, state.getBlock(), 90);
        level.levelEvent(LevelEvent.PARTICLES_SCULK_SHRIEK, pos, 0);
        level.gameEvent(GameEvent.SHRIEK, pos, GameEvent.Context.of(sourceEntity));
    }

    private boolean canRespond(final ServerLevel level) {
        return ((Boolean) getBlockState().getValue(SculkShriekerBlock.CAN_SUMMON)).booleanValue() && level.getDifficulty() != Difficulty.PEACEFUL && ((Boolean) level.getGameRules().get(GameRules.SPAWN_WARDENS)).booleanValue();
    }

    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public void preRemoveSideEffects(final BlockPos pos, final BlockState state) {
        if (((Boolean) state.getValue(SculkShriekerBlock.SHRIEKING)).booleanValue()) {
            Level level = this.level;
            if (level instanceof ServerLevel) {
                ServerLevel serverLevel = (ServerLevel) level;
                tryRespond(serverLevel);
            }
        }
    }

    public void tryRespond(final ServerLevel level) {
        if (canRespond(level) && this.warningLevel > 0) {
            if (!trySummonWarden(level)) {
                playWardenReplySound(level);
            }
            Warden.applyDarknessAround(level, Vec3.atCenterOf(getBlockPos()), null, 40);
        }
    }

    private void playWardenReplySound(final Level level) {
        SoundEvent sound = (SoundEvent) SOUND_BY_LEVEL.get(this.warningLevel);
        if (sound != null) {
            BlockPos pos = getBlockPos();
            RandomSource random = level.getRandom();
            int x = pos.getX() + Mth.randomBetweenInclusive(random, -10, 10);
            int y = pos.getY() + Mth.randomBetweenInclusive(random, -10, 10);
            int z = pos.getZ() + Mth.randomBetweenInclusive(random, -10, 10);
            level.playSound((Entity) null, x, y, z, sound, SoundSource.HOSTILE, 5.0f, 1.0f);
        }
    }

    private boolean trySummonWarden(final ServerLevel level) {
        if (this.warningLevel < 4) {
            return false;
        }
        return SpawnUtil.trySpawnMob(EntityTypes.WARDEN, EntitySpawnReason.TRIGGERED, level, getBlockPos(), 20, 5, 6, SpawnUtil.Strategy.ON_TOP_OF_COLLIDER, false).isPresent();
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // net.minecraft.world.level.gameevent.GameEventListener.Provider
    public VibrationSystem.Listener getListener() {
        return this.vibrationListener;
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/block/entity/SculkShriekerBlockEntity$VibrationUser.class */
    private class VibrationUser implements VibrationSystem.User {
        private static final int LISTENER_RADIUS = 8;
        private final PositionSource positionSource;
        final /* synthetic */ SculkShriekerBlockEntity this$0;

        public VibrationUser(final SculkShriekerBlockEntity this$0) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.positionSource = new BlockPositionSource(this$0.worldPosition);
        }

        @Override // net.minecraft.world.level.gameevent.vibrations.VibrationSystem.User
        public int getListenerRadius() {
            return 8;
        }

        @Override // net.minecraft.world.level.gameevent.vibrations.VibrationSystem.User
        public PositionSource getPositionSource() {
            return this.positionSource;
        }

        @Override // net.minecraft.world.level.gameevent.vibrations.VibrationSystem.User
        public TagKey<GameEvent> getListenableEvents() {
            return GameEventTags.SHRIEKER_CAN_LISTEN;
        }

        @Override // net.minecraft.world.level.gameevent.vibrations.VibrationSystem.User
        public boolean canReceiveVibration(final ServerLevel level, final BlockPos pos, final Holder<GameEvent> event, final GameEvent.Context context) {
            return (((Boolean) this.this$0.getBlockState().getValue(SculkShriekerBlock.SHRIEKING)).booleanValue() || SculkShriekerBlockEntity.tryGetPlayer(context.sourceEntity()) == null) ? false : true;
        }

        @Override // net.minecraft.world.level.gameevent.vibrations.VibrationSystem.User
        public void onReceiveVibration(final ServerLevel level, final BlockPos pos, final Holder<GameEvent> event, final Entity sourceEntity, final Entity projectileOwner, final float receivingDistance) {
            this.this$0.tryShriek(level, SculkShriekerBlockEntity.tryGetPlayer(projectileOwner != null ? projectileOwner : sourceEntity));
        }

        @Override // net.minecraft.world.level.gameevent.vibrations.VibrationSystem.User
        public void onDataChanged() {
            this.this$0.setChanged();
        }

        @Override // net.minecraft.world.level.gameevent.vibrations.VibrationSystem.User
        public boolean requiresAdjacentChunksToBeTicking() {
            return true;
        }
    }
}
