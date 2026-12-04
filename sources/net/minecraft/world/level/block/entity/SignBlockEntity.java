package net.minecraft.world.level.block.entity;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.logging.LogUtils;
import java.util.List;
import java.util.UUID;
import java.util.function.UnaryOperator;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.ResolutionContext;
import net.minecraft.network.chat.Style;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.network.FilteredText;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SignBlock;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/world/level/block/entity/SignBlockEntity.class */
public class SignBlockEntity extends BlockEntity {
    private static final int MAX_TEXT_LINE_WIDTH = 90;
    private static final int TEXT_LINE_HEIGHT = 10;
    private static final boolean DEFAULT_IS_WAXED = false;
    private static final boolean DEFAULT_ALLOW_OP_FEATURES = false;
    private UUID playerWhoMayEdit;
    private SignText frontText;
    private SignText backText;
    private boolean isWaxed;
    private boolean allowOpFeatures;
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Component CLICK_ACTIONS_DISABLED = Component.translatable("sign.click_actions_disabled").withStyle(ChatFormatting.RED);

    /*  JADX ERROR: Method load error
        jadx.core.utils.exceptions.DecodeException: Load method exception: ArrayIndexOutOfBoundsException: null in method: net.minecraft.world.level.block.entity.SignBlockEntity.executeClickCommandsIfPresent(net.minecraft.server.level.ServerLevel, net.minecraft.world.entity.player.Player, net.minecraft.core.BlockPos, net.minecraft.world.level.block.entity.SignTextSlot):boolean, file: client (1).jar:net/minecraft/world/level/block/entity/SignBlockEntity.class
        	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:158)
        	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
        	at jadx.core.ProcessClass.process(ProcessClass.java:67)
        	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
        	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
        	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
        Caused by: java.lang.ArrayIndexOutOfBoundsException
        */
    public boolean executeClickCommandsIfPresent(net.minecraft.server.level.ServerLevel r1, net.minecraft.world.entity.player.Player r2, net.minecraft.core.BlockPos r3, net.minecraft.world.level.block.entity.SignTextSlot r4) {
        /*
        // Can't load method instructions: Load method exception: ArrayIndexOutOfBoundsException: null in method: net.minecraft.world.level.block.entity.SignBlockEntity.executeClickCommandsIfPresent(net.minecraft.server.level.ServerLevel, net.minecraft.world.entity.player.Player, net.minecraft.core.BlockPos, net.minecraft.world.level.block.entity.SignTextSlot):boolean, file: client (1).jar:net/minecraft/world/level/block/entity/SignBlockEntity.class
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.block.entity.SignBlockEntity.executeClickCommandsIfPresent(net.minecraft.server.level.ServerLevel, net.minecraft.world.entity.player.Player, net.minecraft.core.BlockPos, net.minecraft.world.level.block.entity.SignTextSlot):boolean");
    }

    public SignBlockEntity(final BlockPos worldPosition, final BlockState blockState) {
        this(BlockEntityTypes.SIGN, worldPosition, blockState);
    }

    public SignBlockEntity(final BlockEntityType<? extends SignBlockEntity> type, final BlockPos worldPosition, final BlockState blockState) {
        super(type, worldPosition, blockState);
        this.frontText = SignText.EMPTY;
        this.backText = SignText.EMPTY;
        this.isWaxed = false;
        this.allowOpFeatures = false;
    }

    public SignTextSlot getSlotPlayerIsFacing(final Player player) {
        Block block = getBlockState().getBlock();
        if (block instanceof SignBlock) {
            SignBlock sign = (SignBlock) block;
            Vec3 signPositionOffset = sign.getSignHitboxCenterPosition(getBlockState());
            double xd = player.getX() - (getBlockPos().getX() + signPositionOffset.x);
            double zd = player.getZ() - (getBlockPos().getZ() + signPositionOffset.z);
            float signYRot = sign.getYRotationDegrees(getBlockState());
            float playerYRot = ((float) (Mth.atan2(zd, xd) * 57.2957763671875d)) - 90.0f;
            return Mth.degreesDifferenceAbs(signYRot, playerYRot) <= 90.0f ? SignTextSlot.FRONT : SignTextSlot.BACK;
        }
        return SignTextSlot.FRONT;
    }

    public SignText getText(final SignTextSlot slot) {
        switch (slot) {
            case FRONT:
                return this.frontText;
            case BACK:
                return this.backText;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }

    public int getTextLineHeight() {
        return 10;
    }

    public int getMaxTextLineWidth() {
        return 90;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public void saveAdditional(final ValueOutput output) {
        super.saveAdditional(output);
        if (this.allowOpFeatures) {
            output.putBoolean("allow_op_features", this.allowOpFeatures);
        }
        output.store("front_text", SignText.CODEC, this.frontText);
        output.store("back_text", SignText.CODEC, this.backText);
        output.putBoolean("is_waxed", this.isWaxed);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public void loadAdditional(final ValueInput input) {
        super.loadAdditional(input);
        this.allowOpFeatures = input.getBooleanOr("allow_op_features", false);
        this.frontText = (SignText) input.read("front_text", SignText.CODEC).map(this::resolveLines).orElse(SignText.EMPTY);
        this.backText = (SignText) input.read("back_text", SignText.CODEC).map(this::resolveLines).orElse(SignText.EMPTY);
        this.isWaxed = input.getBooleanOr("is_waxed", false);
    }

    private SignText resolveLines(final SignText data) {
        if (!this.allowOpFeatures) {
            return data;
        }
        return data.asMutable().modifyLines(this::resolveLine).asImmutable();
    }

    private Component resolveLine(final Component component) {
        Level level = this.level;
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) level;
            try {
                return ComponentUtils.resolve(ResolutionContext.create(createCommandSourceStack(null, serverLevel, this.worldPosition)), component);
            } catch (CommandSyntaxException e) {
            }
        }
        return component;
    }

    public void updateSignText(final Player player, final SignTextSlot slot, final List<FilteredText> lines) {
        if (isWaxed() || !player.getUUID().equals(getPlayerWhoMayEdit()) || this.level == null) {
            LOGGER.warn("Player {} just tried to change non-editable sign", player.getPlainTextName());
            return;
        }
        updateText(text -> {
            return updateMessages(lines, text, player.isTextFilteringEnabled());
        }, slot);
        setAllowedPlayerEditor(null);
        this.level.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), 3);
    }

    public boolean updateText(final UnaryOperator<SignText> function, final SignTextSlot slot) {
        SignText currentText = getText(slot);
        SignText newText = (SignText) function.apply(currentText);
        if (currentText != newText) {
            setText(newText, slot);
            return true;
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static SignText updateMessages(final List<FilteredText> newLines, final SignText originalText, final boolean shouldFilter) {
        SignText.Mutable result = originalText.asMutable();
        List<Component> originalLines = originalText.getMessages(shouldFilter);
        for (int i = 0; i < newLines.size(); i++) {
            FilteredText line = newLines.get(i);
            Style currentTextStyle = originalLines.get(i).getStyle();
            if (shouldFilter) {
                result.setLine(i, Component.literal(line.filteredOrEmpty()).setStyle(currentTextStyle));
            } else {
                result.setLine(i, Component.literal(line.raw()).setStyle(currentTextStyle), Component.literal(line.filteredOrEmpty()).setStyle(currentTextStyle));
            }
        }
        return result.asImmutable();
    }

    public void setText(final SignText text, final SignTextSlot slot) {
        switch (slot) {
            case FRONT:
                this.frontText = text;
                break;
            case BACK:
                this.backText = text;
                break;
        }
        markUpdated();
    }

    public boolean canExecuteClickCommands(final SignTextSlot slot, final Player player) {
        return isWaxed() && getText(slot).hasAnyClickCommands(player.isTextFilteringEnabled());
    }

    private static CommandSourceStack createCommandSourceStack(final Player player, final ServerLevel level, final BlockPos pos) {
        if (player != null) {
            return new CommandSourceStack(CommandSource.NULL, Vec3.atCenterOf(pos), Vec2.ZERO, level, LevelBasedPermissionSet.GAMEMASTER, level.getServer(), player);
        }
        return new CommandSourceStack(CommandSource.NULL, Vec3.atCenterOf(pos), Vec2.ZERO, level, LevelBasedPermissionSet.GAMEMASTER, Component.literal("Sign"), level.getServer());
    }

    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public CompoundTag getUpdateTag(final HolderGetter.Provider registries) {
        return saveCustomOnly(registries);
    }

    public void setAllowedPlayerEditor(final UUID playerUUID) {
        this.playerWhoMayEdit = playerUUID;
    }

    public UUID getPlayerWhoMayEdit() {
        return this.playerWhoMayEdit;
    }

    private void markUpdated() {
        setChanged();
        this.level.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), 3);
    }

    public boolean isWaxed() {
        return this.isWaxed;
    }

    public boolean setWaxed(final boolean isWaxed) {
        if (this.isWaxed != isWaxed) {
            this.isWaxed = isWaxed;
            markUpdated();
            return true;
        }
        return false;
    }

    public boolean playerIsTooFarAwayToEdit(final UUID player) {
        Player editingPlayer = this.level.getPlayerByUUID(player);
        return editingPlayer == null || !editingPlayer.isWithinBlockInteractionRange(getBlockPos(), 4.0d);
    }

    public static void tick(final Level level, final BlockPos blockPos, final BlockState blockState, final SignBlockEntity signBlockEntity) {
        UUID playerWhoMayEdit = signBlockEntity.getPlayerWhoMayEdit();
        if (playerWhoMayEdit != null) {
            signBlockEntity.clearInvalidPlayerWhoMayEdit(signBlockEntity, level, playerWhoMayEdit);
        }
    }

    private void clearInvalidPlayerWhoMayEdit(final SignBlockEntity signBlockEntity, final Level level, final UUID playerWhoMayEdit) {
        if (signBlockEntity.playerIsTooFarAwayToEdit(playerWhoMayEdit)) {
            signBlockEntity.setAllowedPlayerEditor(null);
        }
    }

    public SoundEvent getSignInteractionFailedSoundEvent() {
        return SoundEvents.WAXED_SIGN_INTERACT_FAIL;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public void applyImplicitComponents(final DataComponentGetter components) {
        super.applyImplicitComponents(components);
        this.frontText = (SignText) components.getOrDefault(DataComponents.SIGN_TEXT_FRONT, SignText.EMPTY);
        this.backText = (SignText) components.getOrDefault(DataComponents.SIGN_TEXT_BACK, SignText.EMPTY);
        this.isWaxed = components.get(DataComponents.WAXED) != null;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public void collectImplicitComponents(final DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        components.set(DataComponents.SIGN_TEXT_FRONT, this.frontText);
        components.set(DataComponents.SIGN_TEXT_BACK, this.backText);
        if (this.isWaxed) {
            components.set(DataComponents.WAXED, Unit.INSTANCE);
        }
    }

    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public void removeComponentsFromTag(final ValueOutput output) {
        super.removeComponentsFromTag(output);
        output.discard("front_text");
        output.discard("back_text");
        output.discard("is_waxed");
    }
}
