package net.minecraft.world.level.block.entity;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.util.DevUtil;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.Spawner;
import net.minecraft.world.level.block.TrialSpawnerBlock;
import net.minecraft.world.level.block.entity.trialspawner.PlayerDetector;
import net.minecraft.world.level.block.entity.trialspawner.TrialSpawner;
import net.minecraft.world.level.block.entity.trialspawner.TrialSpawnerState;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/* loaded from: client (1).jar:net/minecraft/world/level/block/entity/TrialSpawnerBlockEntity.class */
public class TrialSpawnerBlockEntity extends BlockEntity implements TrialSpawner.StateAccessor, Spawner {
    private final TrialSpawner trialSpawner;

    public TrialSpawnerBlockEntity(final BlockPos worldPosition, final BlockState blockState) {
        super(BlockEntityTypes.TRIAL_SPAWNER, worldPosition, blockState);
        this.trialSpawner = createDefaultSpawner();
    }

    private TrialSpawner createDefaultSpawner() {
        PlayerDetector playerDetector = SharedConstants.DEBUG_TRIAL_SPAWNER_DETECTS_SHEEP_AS_PLAYERS ? PlayerDetector.SHEEP : PlayerDetector.NO_CREATIVE_PLAYERS;
        PlayerDetector.EntitySelector entitySelector = PlayerDetector.EntitySelector.SELECT_FROM_LEVEL;
        return new TrialSpawner(TrialSpawner.FullConfig.DEFAULT, this, playerDetector, entitySelector);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public void loadAdditional(final ValueInput input) {
        super.loadAdditional(input);
        this.trialSpawner.load(input);
        if (this.level != null) {
            markUpdated();
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public void saveAdditional(final ValueOutput output) {
        super.saveAdditional(output);
        this.trialSpawner.store(output);
    }

    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public CompoundTag getUpdateTag(final HolderGetter.Provider registries) {
        return this.trialSpawner.getStateData().getUpdateTag((TrialSpawnerState) getBlockState().getValue(TrialSpawnerBlock.STATE));
    }

    @Override // net.minecraft.world.level.Spawner
    public void setEntityId(final EntityType<?> type, final RandomSource random) {
        if (this.level == null) {
            DevUtil.logAndPauseIfInIde("Expected non-null level");
            return;
        }
        this.trialSpawner.overrideEntityToSpawn(type, this.level);
        setChanged();
    }

    @Override // net.minecraft.world.level.Spawner
    public void setEntityData(final TypedEntityData<EntityType<?>> entityData, final RandomSource random) {
        if (this.level == null) {
            DevUtil.logAndPauseIfInIde("Expected non-null level");
            return;
        }
        this.trialSpawner.overrideEntityToSpawn(entityData, this.level);
        setChanged();
    }

    public TrialSpawner getTrialSpawner() {
        return this.trialSpawner;
    }

    @Override // net.minecraft.world.level.block.entity.trialspawner.TrialSpawner.StateAccessor
    public TrialSpawnerState getState() {
        return (TrialSpawnerState) getBlockState().getValueOrElse(BlockStateProperties.TRIAL_SPAWNER_STATE, TrialSpawnerState.INACTIVE);
    }

    @Override // net.minecraft.world.level.block.entity.trialspawner.TrialSpawner.StateAccessor
    public void setState(final Level level, final TrialSpawnerState state) {
        setChanged();
        level.setBlockAndUpdate(this.worldPosition, getBlockState().setValue(BlockStateProperties.TRIAL_SPAWNER_STATE, state));
    }

    @Override // net.minecraft.world.level.block.entity.trialspawner.TrialSpawner.StateAccessor
    public void markUpdated() {
        setChanged();
        if (this.level != null) {
            this.level.sendBlockUpdated(this.worldPosition, getBlockState(), getBlockState(), 3);
        }
    }
}
