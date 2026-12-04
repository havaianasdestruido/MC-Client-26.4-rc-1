package net.minecraft.world.level.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SkullBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/* loaded from: client (1).jar:net/minecraft/world/level/block/entity/SkullBlockEntity.class */
public class SkullBlockEntity extends BlockEntity {
    private static final String TAG_PROFILE = "profile";
    private static final String TAG_NOTE_BLOCK_SOUND = "note_block_sound";
    private static final String TAG_CUSTOM_NAME = "custom_name";
    private ResolvableProfile owner;
    private Identifier noteBlockSound;
    private int animationTickCount;
    private boolean isAnimating;
    private Component customName;

    public SkullBlockEntity(final BlockPos worldPosition, final BlockState blockState) {
        super(BlockEntityTypes.SKULL, worldPosition, blockState);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public void saveAdditional(final ValueOutput output) {
        super.saveAdditional(output);
        output.storeNullable(TAG_PROFILE, ResolvableProfile.CODEC, this.owner);
        output.storeNullable(TAG_NOTE_BLOCK_SOUND, Identifier.CODEC, this.noteBlockSound);
        output.storeNullable(TAG_CUSTOM_NAME, ComponentSerialization.CODEC, this.customName);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public void loadAdditional(final ValueInput input) {
        super.loadAdditional(input);
        this.owner = (ResolvableProfile) input.read(TAG_PROFILE, ResolvableProfile.CODEC).orElse(null);
        this.noteBlockSound = (Identifier) input.read(TAG_NOTE_BLOCK_SOUND, Identifier.CODEC).orElse(null);
        this.customName = parseCustomNameSafe(input, TAG_CUSTOM_NAME);
    }

    public static void animation(final Level level, final BlockPos pos, final BlockState state, final SkullBlockEntity entity) {
        if (((Boolean) state.getValueOrElse(SkullBlock.POWERED, false)).booleanValue()) {
            entity.isAnimating = true;
            entity.animationTickCount++;
            return;
        }
        entity.isAnimating = false;
    }

    public float getAnimation(final float a) {
        if (this.isAnimating) {
            return this.animationTickCount + a;
        }
        return this.animationTickCount;
    }

    public ResolvableProfile getOwnerProfile() {
        return this.owner;
    }

    public Identifier getNoteBlockSound() {
        return this.noteBlockSound;
    }

    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public CompoundTag getUpdateTag(final HolderGetter.Provider registries) {
        return saveCustomOnly(registries);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public void applyImplicitComponents(final DataComponentGetter components) {
        super.applyImplicitComponents(components);
        this.owner = (ResolvableProfile) components.get(DataComponents.PROFILE);
        this.noteBlockSound = (Identifier) components.get(DataComponents.NOTE_BLOCK_SOUND);
        this.customName = (Component) components.get(DataComponents.CUSTOM_NAME);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public void collectImplicitComponents(final DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        components.set(DataComponents.PROFILE, this.owner);
        components.set(DataComponents.NOTE_BLOCK_SOUND, this.noteBlockSound);
        components.set(DataComponents.CUSTOM_NAME, this.customName);
    }

    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public void removeComponentsFromTag(final ValueOutput output) {
        super.removeComponentsFromTag(output);
        output.discard(TAG_PROFILE);
        output.discard(TAG_NOTE_BLOCK_SOUND);
        output.discard(TAG_CUSTOM_NAME);
    }
}
