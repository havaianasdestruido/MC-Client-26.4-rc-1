package net.minecraft.world.level.block.entity;

import java.util.Objects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CalibratedSculkSensorBlock;
import net.minecraft.world.level.block.entity.SculkSensorBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.vibrations.VibrationSystem;

/* loaded from: client (1).jar:net/minecraft/world/level/block/entity/CalibratedSculkSensorBlockEntity.class */
public class CalibratedSculkSensorBlockEntity extends SculkSensorBlockEntity {
    public CalibratedSculkSensorBlockEntity(final BlockPos worldPosition, final BlockState blockState) {
        super(BlockEntityTypes.CALIBRATED_SCULK_SENSOR, worldPosition, blockState);
    }

    @Override // net.minecraft.world.level.block.entity.SculkSensorBlockEntity
    public VibrationSystem.User createVibrationUser() {
        return new VibrationUser(this, getBlockPos());
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/block/entity/CalibratedSculkSensorBlockEntity$VibrationUser.class */
    protected class VibrationUser extends SculkSensorBlockEntity.VibrationUser {
        final /* synthetic */ CalibratedSculkSensorBlockEntity this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public VibrationUser(final CalibratedSculkSensorBlockEntity this$0, final BlockPos blockPos) {
            super(this$0, blockPos);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
        }

        @Override // net.minecraft.world.level.block.entity.SculkSensorBlockEntity.VibrationUser, net.minecraft.world.level.gameevent.vibrations.VibrationSystem.User
        public int getListenerRadius() {
            return 16;
        }

        @Override // net.minecraft.world.level.block.entity.SculkSensorBlockEntity.VibrationUser, net.minecraft.world.level.gameevent.vibrations.VibrationSystem.User
        public boolean canReceiveVibration(final ServerLevel level, final BlockPos pos, final Holder<GameEvent> event, final GameEvent.Context context) {
            int comparisonType = getBackSignal(level, this.blockPos, this.this$0.getBlockState());
            if (comparisonType != 0 && VibrationSystem.getGameEventFrequency(event) != comparisonType) {
                return false;
            }
            return super.canReceiveVibration(level, pos, event, context);
        }

        private int getBackSignal(final Level level, final BlockPos pos, final BlockState state) {
            Direction direction = ((Direction) state.getValue(CalibratedSculkSensorBlock.FACING)).getOpposite();
            return level.getSignal(pos.relative(direction), direction);
        }
    }
}
