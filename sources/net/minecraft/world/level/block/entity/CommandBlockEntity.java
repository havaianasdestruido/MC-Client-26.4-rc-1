package net.minecraft.world.level.block.entity;

import java.util.Objects;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BaseCommandBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CommandBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/level/block/entity/CommandBlockEntity.class */
public class CommandBlockEntity extends BlockEntity {
    private static final boolean DEFAULT_POWERED = false;
    private static final boolean DEFAULT_CONDITION_MET = false;
    private static final boolean DEFAULT_AUTOMATIC = false;
    private boolean powered;
    private boolean auto;
    private boolean conditionMet;
    private final BaseCommandBlock commandBlock;

    /* loaded from: client (1).jar:net/minecraft/world/level/block/entity/CommandBlockEntity$Mode.class */
    public enum Mode {
        SEQUENCE,
        AUTO,
        REDSTONE
    }

    public CommandBlockEntity(final BlockPos worldPosition, final BlockState blockState) {
        super(BlockEntityTypes.COMMAND_BLOCK, worldPosition, blockState);
        this.powered = false;
        this.auto = false;
        this.conditionMet = false;
        this.commandBlock = new BaseCommandBlock(this) { // from class: net.minecraft.world.level.block.entity.CommandBlockEntity.1
            final /* synthetic */ CommandBlockEntity this$0;

            {
                Objects.requireNonNull(this);
                this.this$0 = this;
            }

            @Override // net.minecraft.world.level.BaseCommandBlock
            public void setCommand(final String command) {
                super.setCommand(command);
                this.this$0.setChanged();
            }

            @Override // net.minecraft.world.level.BaseCommandBlock
            public void onUpdated(final ServerLevel level) {
                BlockState state = level.getBlockState(this.this$0.worldPosition);
                level.sendBlockUpdated(this.this$0.worldPosition, state, state, 3);
            }

            @Override // net.minecraft.world.level.BaseCommandBlock
            public CommandSourceStack createCommandSourceStack(final ServerLevel level, final CommandSource source) {
                Direction facing = (Direction) this.this$0.getBlockState().getValue(CommandBlock.FACING);
                return new CommandSourceStack(source, Vec3.atCenterOf(this.this$0.worldPosition), new Vec2(0.0f, facing.toYRot()), level, LevelBasedPermissionSet.GAMEMASTER, getName(), level.getServer());
            }

            @Override // net.minecraft.world.level.BaseCommandBlock
            public boolean isValid() {
                return !this.this$0.isRemoved();
            }
        };
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public void saveAdditional(final ValueOutput output) {
        super.saveAdditional(output);
        this.commandBlock.save(output);
        output.putBoolean("powered", isPowered());
        output.putBoolean("conditionMet", wasConditionMet());
        output.putBoolean("auto", isAutomatic());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public void loadAdditional(final ValueInput input) {
        super.loadAdditional(input);
        this.commandBlock.load(input);
        this.powered = input.getBooleanOr("powered", false);
        this.conditionMet = input.getBooleanOr("conditionMet", false);
        setAutomatic(input.getBooleanOr("auto", false));
    }

    public BaseCommandBlock getCommandBlock() {
        return this.commandBlock;
    }

    public void setPowered(final boolean powered) {
        this.powered = powered;
    }

    public boolean isPowered() {
        return this.powered;
    }

    public boolean isAutomatic() {
        return this.auto;
    }

    public void setAutomatic(final boolean auto) {
        boolean previousAuto = this.auto;
        this.auto = auto;
        if (!previousAuto && auto && !this.powered && this.level != null && getMode() != Mode.SEQUENCE) {
            scheduleTick();
        }
    }

    public void onModeSwitch() {
        Mode newMode = getMode();
        if (newMode == Mode.AUTO) {
            if ((this.powered || this.auto) && this.level != null) {
                scheduleTick();
            }
        }
    }

    private void scheduleTick() {
        Block commandBlock = getBlockState().getBlock();
        if (commandBlock instanceof CommandBlock) {
            markConditionMet();
            this.level.scheduleTick(this.worldPosition, commandBlock, 1);
        }
    }

    public boolean wasConditionMet() {
        return this.conditionMet;
    }

    public boolean markConditionMet() {
        boolean z;
        this.conditionMet = true;
        if (isConditional()) {
            BlockPos relative = this.worldPosition.relative(((Direction) this.level.getBlockState(this.worldPosition).getValue(CommandBlock.FACING)).getOpposite());
            if (this.level.getBlockState(relative).getBlock() instanceof CommandBlock) {
                BlockEntity backsideCommandBlock = this.level.getBlockEntity(relative);
                if (backsideCommandBlock instanceof CommandBlockEntity) {
                    CommandBlockEntity commandBlockEntity = (CommandBlockEntity) backsideCommandBlock;
                    if (commandBlockEntity.getCommandBlock().getSuccessCount() > 0) {
                        z = true;
                        this.conditionMet = z;
                    }
                }
                z = false;
                this.conditionMet = z;
            } else {
                this.conditionMet = false;
            }
        }
        return this.conditionMet;
    }

    public Mode getMode() {
        BlockState state = getBlockState();
        if (state.is((BlockState) Blocks.COMMAND_BLOCK)) {
            return Mode.REDSTONE;
        }
        if (state.is((BlockState) Blocks.REPEATING_COMMAND_BLOCK)) {
            return Mode.AUTO;
        }
        if (state.is((BlockState) Blocks.CHAIN_COMMAND_BLOCK)) {
            return Mode.SEQUENCE;
        }
        return Mode.REDSTONE;
    }

    public boolean isConditional() {
        BlockState blockState = this.level.getBlockState(getBlockPos());
        if (blockState.getBlock() instanceof CommandBlock) {
            return ((Boolean) blockState.getValue(CommandBlock.CONDITIONAL)).booleanValue();
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public void applyImplicitComponents(final DataComponentGetter components) {
        super.applyImplicitComponents(components);
        this.commandBlock.setCustomName((Component) components.get(DataComponents.CUSTOM_NAME));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public void collectImplicitComponents(final DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        components.set(DataComponents.CUSTOM_NAME, this.commandBlock.getCustomName());
    }

    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public void removeComponentsFromTag(final ValueOutput output) {
        super.removeComponentsFromTag(output);
        output.discard(Entity.TAG_CUSTOM_NAME);
        output.discard("conditionMet");
        output.discard("powered");
    }
}
