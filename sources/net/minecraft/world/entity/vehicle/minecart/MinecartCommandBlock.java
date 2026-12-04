package net.minecraft.world.entity.vehicle.minecart;

import java.util.Objects;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BaseCommandBlock;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/vehicle/minecart/MinecartCommandBlock.class */
public class MinecartCommandBlock extends AbstractMinecart {
    private static final EntityDataAccessor<String> DATA_ID_COMMAND_NAME = SynchedEntityData.defineId(MinecartCommandBlock.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Component> DATA_ID_LAST_OUTPUT = SynchedEntityData.defineId(MinecartCommandBlock.class, EntityDataSerializers.COMPONENT);
    private final BaseCommandBlock commandBlock;
    private static final int ACTIVATION_DELAY = 4;
    private int lastActivated;

    public MinecartCommandBlock(final EntityType<? extends MinecartCommandBlock> type, final Level level) {
        super(type, level);
        this.commandBlock = new MinecartCommandBase(this);
    }

    @Override // net.minecraft.world.entity.vehicle.VehicleEntity
    protected Item getDropItem() {
        return Items.MINECART;
    }

    @Override // net.minecraft.world.entity.vehicle.minecart.AbstractMinecart, net.minecraft.world.entity.Entity
    public ItemStack getPickResult() {
        return new ItemStack(Items.COMMAND_BLOCK_MINECART);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.vehicle.minecart.AbstractMinecart, net.minecraft.world.entity.vehicle.VehicleEntity, net.minecraft.world.entity.Entity
    public void defineSynchedData(final SynchedEntityData.Builder entityData) {
        super.defineSynchedData(entityData);
        entityData.define(DATA_ID_COMMAND_NAME, LocalTime.ROOT_LOCALE);
        entityData.define(DATA_ID_LAST_OUTPUT, CommonComponents.EMPTY);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.vehicle.minecart.AbstractMinecart, net.minecraft.world.entity.Entity
    public void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        this.commandBlock.load(input);
        getEntityData().set(DATA_ID_COMMAND_NAME, getCommandBlock().getCommand());
        getEntityData().set(DATA_ID_LAST_OUTPUT, getCommandBlock().getLastOutput());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.vehicle.minecart.AbstractMinecart, net.minecraft.world.entity.Entity
    public void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        this.commandBlock.save(output);
    }

    @Override // net.minecraft.world.entity.vehicle.minecart.AbstractMinecart
    public BlockState getDefaultDisplayBlockState() {
        return Blocks.COMMAND_BLOCK.defaultBlockState();
    }

    public BaseCommandBlock getCommandBlock() {
        return this.commandBlock;
    }

    @Override // net.minecraft.world.entity.vehicle.minecart.AbstractMinecart
    public void activateMinecart(final ServerLevel level, final int xt, final int yt, final int zt, final boolean state) {
        if (state && this.tickCount - this.lastActivated >= 4) {
            getCommandBlock().performCommand(level);
            this.lastActivated = this.tickCount;
        }
    }

    @Override // net.minecraft.world.entity.Entity
    public InteractionResult interact(final Player player, final InteractionHand hand, final Vec3 location) {
        if (!player.canUseGameMasterBlocks()) {
            return InteractionResult.PASS;
        }
        if (player.level().isClientSide()) {
            player.openMinecartCommandBlock(this);
        }
        return InteractionResult.SUCCESS;
    }

    @Override // net.minecraft.world.entity.Entity, net.minecraft.network.syncher.SyncedDataHolder
    public void onSyncedDataUpdated(final EntityDataAccessor<?> accessor) {
        super.onSyncedDataUpdated(accessor);
        if (DATA_ID_LAST_OUTPUT.equals(accessor)) {
            try {
                this.commandBlock.setLastOutput((Component) getEntityData().get(DATA_ID_LAST_OUTPUT));
            } catch (Throwable th) {
            }
        } else if (DATA_ID_COMMAND_NAME.equals(accessor)) {
            this.commandBlock.setCommand((String) getEntityData().get(DATA_ID_COMMAND_NAME));
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/vehicle/minecart/MinecartCommandBlock$MinecartCommandBase.class */
    private class MinecartCommandBase extends BaseCommandBlock {
        final /* synthetic */ MinecartCommandBlock this$0;

        private MinecartCommandBase(final MinecartCommandBlock this$0) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
        }

        @Override // net.minecraft.world.level.BaseCommandBlock
        public void onUpdated(final ServerLevel level) {
            this.this$0.getEntityData().set(MinecartCommandBlock.DATA_ID_COMMAND_NAME, getCommand());
            this.this$0.getEntityData().set(MinecartCommandBlock.DATA_ID_LAST_OUTPUT, getLastOutput());
        }

        @Override // net.minecraft.world.level.BaseCommandBlock
        public CommandSourceStack createCommandSourceStack(final ServerLevel level, final CommandSource source) {
            return new CommandSourceStack(source, this.this$0.position(), this.this$0.getRotationVector(), level, LevelBasedPermissionSet.GAMEMASTER, level.getServer(), this.this$0);
        }

        @Override // net.minecraft.world.level.BaseCommandBlock
        public boolean isValid() {
            return !this.this$0.isRemoved();
        }
    }
}
