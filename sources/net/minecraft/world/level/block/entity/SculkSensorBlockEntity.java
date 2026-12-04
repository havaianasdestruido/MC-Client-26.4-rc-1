package net.minecraft.world.level.block.entity;

import java.util.Objects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SculkSensorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.BlockPositionSource;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.GameEventListener;
import net.minecraft.world.level.gameevent.PositionSource;
import net.minecraft.world.level.gameevent.vibrations.VibrationSystem;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/* loaded from: client (1).jar:net/minecraft/world/level/block/entity/SculkSensorBlockEntity.class */
public class SculkSensorBlockEntity extends BlockEntity implements GameEventListener.Provider<VibrationSystem.Listener>, VibrationSystem {
    private static final int DEFAULT_LAST_VIBRATION_FREQUENCY = 0;
    private VibrationSystem.Data vibrationData;
    private final VibrationSystem.Listener vibrationListener;
    private final VibrationSystem.User vibrationUser;
    private int lastVibrationFrequency;

    /* JADX INFO: Access modifiers changed from: protected */
    public SculkSensorBlockEntity(final BlockEntityType<?> type, final BlockPos worldPosition, final BlockState blockState) {
        super(type, worldPosition, blockState);
        this.lastVibrationFrequency = 0;
        this.vibrationUser = createVibrationUser();
        this.vibrationData = new VibrationSystem.Data();
        this.vibrationListener = new VibrationSystem.Listener(this);
    }

    public SculkSensorBlockEntity(final BlockPos worldPosition, final BlockState blockState) {
        this(BlockEntityTypes.SCULK_SENSOR, worldPosition, blockState);
    }

    public VibrationSystem.User createVibrationUser() {
        return new VibrationUser(this, getBlockPos());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public void loadAdditional(final ValueInput input) {
        super.loadAdditional(input);
        this.lastVibrationFrequency = input.getIntOr("last_vibration_frequency", 0);
        this.vibrationData = (VibrationSystem.Data) input.read(VibrationSystem.Data.NBT_TAG_KEY, VibrationSystem.Data.CODEC).orElseGet(VibrationSystem.Data::new);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public void saveAdditional(final ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("last_vibration_frequency", this.lastVibrationFrequency);
        output.store(VibrationSystem.Data.NBT_TAG_KEY, VibrationSystem.Data.CODEC, this.vibrationData);
    }

    @Override // net.minecraft.world.level.gameevent.vibrations.VibrationSystem
    public VibrationSystem.Data getVibrationData() {
        return this.vibrationData;
    }

    @Override // net.minecraft.world.level.gameevent.vibrations.VibrationSystem
    public VibrationSystem.User getVibrationUser() {
        return this.vibrationUser;
    }

    public int getLastVibrationFrequency() {
        return this.lastVibrationFrequency;
    }

    public void setLastVibrationFrequency(final int lastVibrationFrequency) {
        this.lastVibrationFrequency = lastVibrationFrequency;
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // net.minecraft.world.level.gameevent.GameEventListener.Provider
    public VibrationSystem.Listener getListener() {
        return this.vibrationListener;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* loaded from: client (1).jar:net/minecraft/world/level/block/entity/SculkSensorBlockEntity$VibrationUser.class */
    public class VibrationUser implements VibrationSystem.User {
        public static final int LISTENER_RANGE = 8;
        protected final BlockPos blockPos;
        private final PositionSource positionSource;
        final /* synthetic */ SculkSensorBlockEntity this$0;

        public VibrationUser(final SculkSensorBlockEntity this$0, final BlockPos blockPos) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.blockPos = blockPos;
            this.positionSource = new BlockPositionSource(blockPos);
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
        public boolean canTriggerAvoidVibration() {
            return true;
        }

        @Override // net.minecraft.world.level.gameevent.vibrations.VibrationSystem.User
        public boolean canReceiveVibration(final ServerLevel level, final BlockPos pos, final Holder<GameEvent> event, final GameEvent.Context context) {
            if ((pos.equals(this.blockPos) && (event.is(GameEvent.BLOCK_DESTROY) || event.is(GameEvent.BLOCK_PLACE))) || VibrationSystem.getGameEventFrequency(event) == 0) {
                return false;
            }
            return SculkSensorBlock.canActivate(this.this$0.getBlockState());
        }

        @Override // net.minecraft.world.level.gameevent.vibrations.VibrationSystem.User
        public void onReceiveVibration(final ServerLevel level, final BlockPos pos, final Holder<GameEvent> event, final Entity sourceEntity, final Entity projectileOwner, final float receivingDistance) {
            BlockState state = this.this$0.getBlockState();
            if (SculkSensorBlock.canActivate(state)) {
                int eventFrequency = VibrationSystem.getGameEventFrequency(event);
                this.this$0.setLastVibrationFrequency(eventFrequency);
                int calculatedPower = VibrationSystem.getRedstoneStrengthForDistance(receivingDistance, getListenerRadius());
                Block block = state.getBlock();
                if (block instanceof SculkSensorBlock) {
                    SculkSensorBlock sculkSensorBlock = (SculkSensorBlock) block;
                    sculkSensorBlock.activate(sourceEntity, level, this.blockPos, state, calculatedPower, eventFrequency);
                }
            }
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
