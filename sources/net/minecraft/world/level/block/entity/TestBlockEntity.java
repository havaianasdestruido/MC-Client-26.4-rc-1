package net.minecraft.world.level.block.entity;

import com.mojang.logging.LogUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.TestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.TestBlockMode;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/world/level/block/entity/TestBlockEntity.class */
public class TestBlockEntity extends BlockEntity {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String DEFAULT_MESSAGE = "";
    private static final boolean DEFAULT_POWERED = false;
    private TestBlockMode mode;
    private String message;
    private boolean powered;
    private boolean triggered;

    public TestBlockEntity(final BlockPos worldPosition, final BlockState blockState) {
        super(BlockEntityTypes.TEST_BLOCK, worldPosition, blockState);
        this.message = "";
        this.powered = false;
        this.mode = (TestBlockMode) blockState.getValue(TestBlock.MODE);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public void saveAdditional(final ValueOutput output) {
        output.store("mode", TestBlockMode.CODEC, this.mode);
        output.putString("message", this.message);
        output.putBoolean("powered", this.powered);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public void loadAdditional(final ValueInput input) {
        this.mode = (TestBlockMode) input.read("mode", TestBlockMode.CODEC).orElse(TestBlockMode.FAIL);
        this.message = input.getStringOr("message", "");
        this.powered = input.getBooleanOr("powered", false);
    }

    private void updateBlockState() {
        if (this.level == null) {
            return;
        }
        BlockPos pos = getBlockPos();
        BlockState blockState = this.level.getBlockState(pos);
        if (blockState.is((BlockState) Blocks.TEST_BLOCK)) {
            this.level.setBlock(pos, blockState.setValue(TestBlock.MODE, this.mode), 2);
        }
    }

    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public CompoundTag getUpdateTag(final HolderGetter.Provider registries) {
        return saveCustomOnly(registries);
    }

    public boolean isPowered() {
        return this.powered;
    }

    public void setPowered(final boolean powered) {
        this.powered = powered;
    }

    public TestBlockMode getMode() {
        return this.mode;
    }

    public void setMode(final TestBlockMode mode) {
        this.mode = mode;
        updateBlockState();
    }

    private Block getBlockType() {
        return getBlockState().getBlock();
    }

    public void reset() {
        this.triggered = false;
        if (this.mode == TestBlockMode.START && this.level != null) {
            setPowered(false);
            this.level.updateNeighborsAt(getBlockPos(), getBlockType());
        }
    }

    public void trigger() {
        if (this.mode == TestBlockMode.START && this.level != null) {
            setPowered(true);
            BlockPos pos = getBlockPos();
            this.level.updateNeighborsAt(pos, getBlockType());
            this.level.getBlockTicks().willTickThisTick(pos, getBlockType());
            log();
            return;
        }
        if (this.mode == TestBlockMode.LOG) {
            log();
        }
        this.triggered = true;
    }

    public void log() {
        if (!this.message.isBlank()) {
            LOGGER.info("Test {} (at {}): {}", new Object[]{this.mode.getSerializedName(), getBlockPos(), this.message});
        }
    }

    public boolean hasTriggered() {
        return this.triggered;
    }

    public String getMessage() {
        return this.message;
    }

    public void setMessage(final String message) {
        this.message = message;
    }
}
