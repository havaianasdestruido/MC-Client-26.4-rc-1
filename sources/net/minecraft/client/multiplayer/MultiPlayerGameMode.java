package net.minecraft.client.multiplayer;

import com.google.common.primitives.Shorts;
import com.google.common.primitives.SignedBytes;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.OptionalInt;
import net.minecraft.SharedConstants;
import net.minecraft.client.ClientRecipeBook;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.WorldOptionsScreen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.multiplayer.prediction.BlockStatePredictionHandler;
import net.minecraft.client.multiplayer.prediction.PredictiveAction;
import net.minecraft.client.player.ItemActivation;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.network.HashedStack;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerGamePacketListener;
import net.minecraft.network.protocol.game.ServerboundAttackPacket;
import net.minecraft.network.protocol.game.ServerboundContainerButtonClickPacket;
import net.minecraft.network.protocol.game.ServerboundContainerClickPacket;
import net.minecraft.network.protocol.game.ServerboundContainerSlotStateChangedPacket;
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.network.protocol.game.ServerboundPickItemFromBlockPacket;
import net.minecraft.network.protocol.game.ServerboundPickItemFromEntityPacket;
import net.minecraft.network.protocol.game.ServerboundPlaceRecipePacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.network.protocol.game.ServerboundSetCreativeModeSlotPacket;
import net.minecraft.network.protocol.game.ServerboundSpectatorActionPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.stats.StatsCounter;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HasCustomInventoryScreen;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.PiercingWeapon;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.display.RecipeDisplayId;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.GameMasterBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.apache.commons.lang3.mutable.MutableObject;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/client/multiplayer/MultiPlayerGameMode.class */
public class MultiPlayerGameMode {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int DEFAULT_DESTROY_COOLDOWN_TICKS = 5;
    private final Minecraft minecraft;
    private final ClientPacketListener connection;
    private float destroyProgress;
    private int destroyDelay;
    private Direction destroyDirection;
    private boolean isDestroying;
    private GameType previousLocalPlayerMode;
    private int carriedIndex;
    private BlockPos destroyBlockPos = new BlockPos(-1, -1, -1);
    private ItemStack destroyingItem = ItemStack.EMPTY;
    private GameType localPlayerMode = GameType.DEFAULT_MODE;

    public MultiPlayerGameMode(final Minecraft minecraft, final ClientPacketListener connection) {
        this.minecraft = minecraft;
        this.connection = connection;
    }

    public void adjustPlayer(final Player player) {
        this.localPlayerMode.updatePlayerAbilities(player.getAbilities());
    }

    public void setLocalMode(final GameType mode, final GameType previousMode) {
        this.localPlayerMode = mode;
        this.previousLocalPlayerMode = previousMode;
        this.localPlayerMode.updatePlayerAbilities(this.minecraft.player.getAbilities());
    }

    public void setLocalMode(final GameType mode) {
        if (mode != this.localPlayerMode) {
            this.previousLocalPlayerMode = this.localPlayerMode;
        }
        this.localPlayerMode = mode;
        Screen screen = this.minecraft.gui.screen();
        if (screen instanceof WorldOptionsScreen) {
            WorldOptionsScreen worldOptionsScreen = (WorldOptionsScreen) screen;
            worldOptionsScreen.updatePersonalGameModeButton(mode);
        }
        this.localPlayerMode.updatePlayerAbilities(this.minecraft.player.getAbilities());
    }

    public boolean canHurtPlayer() {
        return this.localPlayerMode.isSurvival();
    }

    public boolean destroyBlock(final BlockPos pos) {
        if (this.minecraft.player.blockActionRestricted(this.minecraft.level, pos, this.localPlayerMode)) {
            return false;
        }
        Level level = this.minecraft.level;
        BlockState oldState = level.getBlockState(pos);
        if (!this.minecraft.player.getMainHandItem().canDestroyBlock(oldState, level, pos, this.minecraft.player)) {
            return false;
        }
        Block oldBlock = oldState.getBlock();
        if (((oldBlock instanceof GameMasterBlock) && !this.minecraft.player.canUseGameMasterBlocks()) || oldState.isAir()) {
            return false;
        }
        oldBlock.playerWillDestroy(level, pos, oldState, this.minecraft.player);
        FluidState fluidState = level.getFluidState(pos);
        boolean changed = level.setBlock(pos, fluidState.createLegacyBlock(), 11);
        if (changed) {
            oldBlock.destroy(level, pos, oldState);
        }
        if (SharedConstants.DEBUG_BLOCK_BREAK) {
            LOGGER.error("client broke {} {} -> {}", new Object[]{pos, oldState, level.getBlockState(pos)});
        }
        return changed;
    }

    public boolean startDestroyBlock(final BlockPos pos, final Direction direction) {
        if (this.minecraft.player.blockActionRestricted(this.minecraft.level, pos, this.localPlayerMode) || !this.minecraft.level.getWorldBorder().isWithinBounds(pos)) {
            return false;
        }
        if (this.minecraft.player.getAbilities().instabuild) {
            BlockState state = this.minecraft.level.getBlockState(pos);
            this.minecraft.getTutorial().onDestroyBlock(this.minecraft.level, pos, state, 1.0f);
            if (SharedConstants.DEBUG_BLOCK_BREAK) {
                LOGGER.info("Creative start {} {}", pos, state);
            }
            startPrediction(this.minecraft.level, sequence -> {
                destroyBlock(pos);
                return new ServerboundPlayerActionPacket(ServerboundPlayerActionPacket.Action.START_DESTROY_BLOCK, pos, direction, sequence);
            });
            this.destroyDelay = 5;
            return true;
        } else if (!this.isDestroying || !sameDestroyTarget(pos)) {
            this.destroyDelay = 0;
            if (this.isDestroying) {
                if (SharedConstants.DEBUG_BLOCK_BREAK) {
                    LOGGER.info("Abort old break {} {}", pos, this.minecraft.level.getBlockState(pos));
                }
                this.connection.send(new ServerboundPlayerActionPacket(ServerboundPlayerActionPacket.Action.ABORT_DESTROY_BLOCK, this.destroyBlockPos, direction));
            }
            BlockState state2 = this.minecraft.level.getBlockState(pos);
            this.minecraft.getTutorial().onDestroyBlock(this.minecraft.level, pos, state2, 0.0f);
            if (SharedConstants.DEBUG_BLOCK_BREAK) {
                LOGGER.info("Start break {} {}", pos, state2);
            }
            startPrediction(this.minecraft.level, sequence2 -> {
                boolean notAir = !state2.isAir();
                if (notAir && this.destroyProgress == 0.0f) {
                    state2.attack(this.minecraft.level, pos, this.minecraft.player);
                }
                if (notAir && state2.getDestroyProgress(this.minecraft.player, this.minecraft.player.level(), pos) >= 1.0f) {
                    destroyBlock(pos);
                } else {
                    this.isDestroying = true;
                    this.destroyBlockPos = pos;
                    this.destroyDirection = direction;
                    this.destroyingItem = this.minecraft.player.getMainHandItem();
                    this.destroyProgress = 0.0f;
                    this.minecraft.level.destroyBlockProgress(this.minecraft.player.getId(), this.destroyBlockPos, getDestroyStage());
                    this.minecraft.level.addBreakingBlockEffects(this.destroyBlockPos, this.destroyDirection, true);
                }
                return new ServerboundPlayerActionPacket(ServerboundPlayerActionPacket.Action.START_DESTROY_BLOCK, pos, direction, sequence2);
            });
            return true;
        } else {
            return true;
        }
    }

    public void stopDestroyBlock() {
        if (this.isDestroying) {
            BlockState state = this.minecraft.level.getBlockState(this.destroyBlockPos);
            this.minecraft.getTutorial().onDestroyBlock(this.minecraft.level, this.destroyBlockPos, state, -1.0f);
            if (SharedConstants.DEBUG_BLOCK_BREAK) {
                LOGGER.info("Stop dest {} {}", this.destroyBlockPos, state);
            }
            this.connection.send(new ServerboundPlayerActionPacket(ServerboundPlayerActionPacket.Action.ABORT_DESTROY_BLOCK, this.destroyBlockPos, Direction.DOWN));
            this.isDestroying = false;
            this.destroyProgress = 0.0f;
            this.minecraft.level.destroyBlockProgress(this.minecraft.player.getId(), this.destroyBlockPos, -1);
            this.minecraft.player.resetAttackStrengthTicker();
        }
    }

    public boolean continueDestroyBlock(final BlockPos pos, final Direction direction) {
        ensureHasSentCarriedItem();
        if (this.destroyDelay > 0) {
            this.destroyDelay--;
            return true;
        } else if (this.minecraft.player.getAbilities().instabuild && this.minecraft.level.getWorldBorder().isWithinBounds(pos)) {
            this.destroyDelay = 5;
            BlockState state = this.minecraft.level.getBlockState(pos);
            this.minecraft.getTutorial().onDestroyBlock(this.minecraft.level, pos, state, 1.0f);
            if (SharedConstants.DEBUG_BLOCK_BREAK) {
                LOGGER.info("Creative cont {} {}", pos, state);
            }
            startPrediction(this.minecraft.level, sequence -> {
                destroyBlock(pos);
                return new ServerboundPlayerActionPacket(ServerboundPlayerActionPacket.Action.START_DESTROY_BLOCK, pos, direction, sequence);
            });
            return true;
        } else if (sameDestroyTarget(pos)) {
            BlockState state2 = this.minecraft.level.getBlockState(pos);
            if (state2.isAir()) {
                this.isDestroying = false;
                return false;
            }
            this.destroyProgress += state2.getDestroyProgress(this.minecraft.player, this.minecraft.player.level(), pos);
            this.minecraft.getTutorial().onDestroyBlock(this.minecraft.level, pos, state2, Math.clamp(this.destroyProgress, 0.0f, 1.0f));
            if (this.destroyProgress >= 1.0f) {
                this.isDestroying = false;
                if (SharedConstants.DEBUG_BLOCK_BREAK) {
                    LOGGER.info("Finished breaking {} {}", pos, state2);
                }
                startPrediction(this.minecraft.level, sequence2 -> {
                    destroyBlock(pos);
                    return new ServerboundPlayerActionPacket(ServerboundPlayerActionPacket.Action.STOP_DESTROY_BLOCK, pos, direction, sequence2);
                });
                this.destroyDirection = null;
                this.destroyProgress = 0.0f;
                this.destroyDelay = 5;
            } else if (this.destroyDirection != direction) {
                this.destroyDirection = direction;
                this.connection.send(new ServerboundPlayerActionPacket(ServerboundPlayerActionPacket.Action.CHANGE_DESTROY_DIRECTION, pos, direction));
            }
            this.minecraft.level.destroyBlockProgress(this.minecraft.player.getId(), this.destroyBlockPos, getDestroyStage());
            return true;
        } else {
            return startDestroyBlock(pos, direction);
        }
    }

    private void startPrediction(final ClientLevel level, final PredictiveAction predictiveAction) {
        BlockStatePredictionHandler prediction = level.getBlockStatePredictionHandler().startPredicting();
        try {
            int sequence = prediction.currentSequence();
            Packet<ServerGamePacketListener> packetConcludingPrediction = predictiveAction.predict(sequence);
            this.connection.send(packetConcludingPrediction);
            if (prediction != null) {
                prediction.close();
            }
        } catch (Throwable th) {
            if (prediction != null) {
                try {
                    prediction.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
            }
            throw th;
        }
    }

    public void tick() {
        ensureHasSentCarriedItem();
        if (this.connection.getConnection().isConnected()) {
            this.connection.getConnection().tick();
        } else {
            this.connection.getConnection().handleDisconnection();
        }
    }

    private boolean sameDestroyTarget(final BlockPos pos) {
        ItemStack selected = this.minecraft.player.getMainHandItem();
        return pos.equals(this.destroyBlockPos) && ItemStack.isSameItemSameComponents(selected, this.destroyingItem);
    }

    private void ensureHasSentCarriedItem() {
        int index = this.minecraft.player.getInventory().getSelectedSlot();
        if (index != this.carriedIndex) {
            this.carriedIndex = index;
            this.connection.send(new ServerboundSetCarriedItemPacket(this.carriedIndex));
        }
    }

    public InteractionResult useItemOn(final LocalPlayer player, final InteractionHand hand, final BlockHitResult blockHit) {
        ensureHasSentCarriedItem();
        if (!this.minecraft.level.getWorldBorder().isWithinBounds(blockHit.getBlockPos())) {
            return InteractionResult.FAIL;
        }
        MutableObject<InteractionResult> result = new MutableObject<>();
        startPrediction(this.minecraft.level, sequence -> {
            result.setValue(performUseItemOn(player, hand, blockHit));
            return new ServerboundUseItemOnPacket(hand, blockHit, sequence);
        });
        return (InteractionResult) result.get();
    }

    private InteractionResult performUseItemOn(final LocalPlayer player, final InteractionHand hand, final BlockHitResult blockHit) {
        InteractionResult result;
        BlockPos pos = blockHit.getBlockPos();
        ItemStack itemStack = player.getItemInHand(hand);
        if (this.localPlayerMode == GameType.SPECTATOR) {
            return InteractionResult.CONSUME;
        }
        boolean haveSomethingInOurHands = (player.getMainHandItem().isEmpty() && player.getOffhandItem().isEmpty()) ? false : true;
        boolean suppressUsingBlock = player.isSecondaryUseActive() && haveSomethingInOurHands;
        if (!suppressUsingBlock) {
            BlockState blockState = this.minecraft.level.getBlockState(pos);
            if (!this.connection.isFeatureEnabled(blockState.getBlock().requiredFeatures())) {
                return InteractionResult.FAIL;
            }
            InteractionResult itemUse = blockState.useItemOn(player.getItemInHand(hand), this.minecraft.level, player, hand, blockHit);
            if (itemUse.consumesAction()) {
                return itemUse;
            }
            if ((itemUse instanceof InteractionResult.TryEmptyHandInteraction) && hand == InteractionHand.MAIN_HAND) {
                InteractionResult use = blockState.useWithoutItem(this.minecraft.level, player, blockHit);
                if (use.consumesAction()) {
                    return use;
                }
            }
        }
        if (itemStack.isEmpty() || player.getCooldowns().isOnCooldown(itemStack)) {
            return InteractionResult.PASS;
        }
        UseOnContext context = new UseOnContext(player, hand, blockHit);
        if (player.hasInfiniteMaterials()) {
            int count = itemStack.getCount();
            result = itemStack.useOn(context);
            itemStack.setCount(count);
        } else {
            result = itemStack.useOn(context);
            if (result instanceof InteractionResult.Success) {
                InteractionResult.Success success = (InteractionResult.Success) result;
                ItemStack resultItemStack = (ItemStack) Objects.requireNonNullElseGet(success.heldItemTransformedTo(), () -> {
                    return player.getItemInHand(hand);
                });
                if (resultItemStack != itemStack) {
                    player.setItemInHand(hand, resultItemStack);
                }
            }
        }
        return result;
    }

    public InteractionResult useItem(final Player player, final InteractionHand hand) {
        if (this.localPlayerMode == GameType.SPECTATOR) {
            return InteractionResult.PASS;
        }
        ensureHasSentCarriedItem();
        MutableObject<InteractionResult> interactionResult = new MutableObject<>();
        startPrediction(this.minecraft.level, sequence -> {
            ItemStack result;
            ServerboundUseItemPacket packet = new ServerboundUseItemPacket(hand, sequence, player.getYRot(), player.getXRot());
            ItemStack itemStack = player.getItemInHand(hand);
            if (player.getCooldowns().isOnCooldown(itemStack)) {
                interactionResult.setValue(InteractionResult.PASS);
                return packet;
            }
            InteractionResult resultHolder = itemStack.use(this.minecraft.level, player, hand);
            if (resultHolder instanceof InteractionResult.Success) {
                InteractionResult.Success success = (InteractionResult.Success) resultHolder;
                result = (ItemStack) Objects.requireNonNullElseGet(success.heldItemTransformedTo(), () -> {
                    return player.getItemInHand(hand);
                });
            } else {
                result = player.getItemInHand(hand);
            }
            if (result != itemStack) {
                player.setItemInHand(hand, result);
            }
            interactionResult.setValue(resultHolder);
            return packet;
        });
        return (InteractionResult) interactionResult.get();
    }

    public LocalPlayer createPlayer(final ClientLevel level, final StatsCounter stats, final ClientRecipeBook recipeBook, final ItemActivation itemActivation) {
        return createPlayer(level, stats, recipeBook, Input.EMPTY, false, itemActivation);
    }

    public LocalPlayer createPlayer(final ClientLevel level, final StatsCounter stats, final ClientRecipeBook recipeBook, final Input lastSentInput, final boolean wasSprinting, final ItemActivation itemActivation) {
        return new LocalPlayer(this.minecraft, level, this.connection, stats, recipeBook, lastSentInput, wasSprinting, this.minecraft.computeChatAbilities(), itemActivation);
    }

    public void attack(final Player player, final Entity entity) {
        ensureHasSentCarriedItem();
        this.connection.send(new ServerboundAttackPacket(entity.getId()));
        player.attack(entity);
        player.resetAttackStrengthTicker();
        if (player.getAbilities().instabuild) {
            this.destroyDelay = 5;
        }
    }

    public void spectate(final Entity entity) {
        this.connection.send(new ServerboundSpectatorActionPacket(OptionalInt.of(entity.getId())));
    }

    public void spectatorNoAction() {
        this.connection.send(new ServerboundSpectatorActionPacket(OptionalInt.empty()));
    }

    public InteractionResult interact(final Player player, final Entity entity, final EntityHitResult hitResult, final InteractionHand hand) {
        ensureHasSentCarriedItem();
        Vec3 location = hitResult.getLocation().subtract(entity.getX(), entity.getY(), entity.getZ());
        this.connection.send(new ServerboundInteractPacket(entity.getId(), hand, location, player.isShiftKeyDown()));
        if (this.localPlayerMode == GameType.SPECTATOR || player.getCooldowns().isOnCooldown(player.getItemInHand(hand))) {
            return InteractionResult.PASS;
        }
        return player.interactOn(entity, hand, location);
    }

    public void handleContainerInput(final int containerId, final int slotNum, final int buttonNum, final ContainerInput containerInput, final Player player) {
        AbstractContainerMenu containerMenu = player.containerMenu;
        if (containerId != containerMenu.containerId) {
            LOGGER.warn("Ignoring click in mismatching container. Click in {}, player has {}.", Integer.valueOf(containerId), Integer.valueOf(containerMenu.containerId));
            return;
        }
        NonNullList<Slot> slots = containerMenu.slots;
        int slotCount = slots.size();
        List<ItemStack> itemsBeforeClick = new ArrayList<>(slotCount);
        Iterator<Slot> it = slots.iterator();
        while (it.hasNext()) {
            Slot slot = it.next();
            itemsBeforeClick.add(slot.getItem().copy());
        }
        containerMenu.clicked(slotNum, buttonNum, containerInput, player);
        Int2ObjectOpenHashMap int2ObjectOpenHashMap = new Int2ObjectOpenHashMap();
        for (int i = 0; i < slotCount; i++) {
            ItemStack before = itemsBeforeClick.get(i);
            ItemStack after = slots.get(i).getItem();
            if (!ItemStack.matches(before, after)) {
                int2ObjectOpenHashMap.put(i, HashedStack.create(after, this.connection.decoratedHashOpsGenenerator()));
            }
        }
        HashedStack carriedItem = HashedStack.create(containerMenu.getCarried(), this.connection.decoratedHashOpsGenenerator());
        this.connection.send(new ServerboundContainerClickPacket(containerId, containerMenu.getStateId(), Shorts.checkedCast(slotNum), SignedBytes.checkedCast(buttonNum), containerInput, int2ObjectOpenHashMap, carriedItem));
    }

    public void handlePlaceRecipe(final int containerId, final RecipeDisplayId recipe, final boolean useMaxItems) {
        this.connection.send(new ServerboundPlaceRecipePacket(containerId, recipe, useMaxItems));
    }

    public void handleInventoryButtonClick(final int containerId, final int buttonId) {
        this.connection.send(new ServerboundContainerButtonClickPacket(containerId, buttonId));
    }

    public void handleCreativeModeItemAdd(final ItemStack clicked, final int slot) {
        if (this.minecraft.player.hasInfiniteMaterials() && this.connection.isFeatureEnabled(clicked.getItem().requiredFeatures())) {
            this.connection.send(new ServerboundSetCreativeModeSlotPacket(slot, clicked));
        }
    }

    public void handleCreativeModeItemDrop(final ItemStack clicked) {
        boolean hasOtherInventoryOpen = (this.minecraft.gui.screen() instanceof AbstractContainerScreen) && !(this.minecraft.gui.screen() instanceof CreativeModeInventoryScreen);
        if (this.minecraft.player.hasInfiniteMaterials() && !hasOtherInventoryOpen && !clicked.isEmpty() && this.connection.isFeatureEnabled(clicked.getItem().requiredFeatures())) {
            this.connection.send(new ServerboundSetCreativeModeSlotPacket(-1, clicked));
            this.minecraft.player.getDropSpamThrottler().increment();
        }
    }

    public void releaseUsingItem(final Player player) {
        ensureHasSentCarriedItem();
        this.connection.send(new ServerboundPlayerActionPacket(ServerboundPlayerActionPacket.Action.RELEASE_USE_ITEM, BlockPos.ZERO, Direction.DOWN));
        player.releaseUsingItem();
    }

    public void piercingAttack(final SwingAnimation swingAnimation, final PiercingWeapon weapon) {
        ensureHasSentCarriedItem();
        this.connection.send(new ServerboundPlayerActionPacket(ServerboundPlayerActionPacket.Action.STAB, BlockPos.ZERO, Direction.DOWN));
        this.minecraft.player.onAttack();
        this.minecraft.player.postPiercingAttack();
        this.minecraft.player.swing(InteractionHand.MAIN_HAND, swingAnimation, false);
        weapon.makeSound(this.minecraft.player);
    }

    public boolean hasExperience() {
        return this.localPlayerMode.isSurvival();
    }

    public boolean hasMissTime() {
        return !this.localPlayerMode.isCreative();
    }

    public boolean isServerControlledInventory() {
        return this.minecraft.player.isPassenger() && (this.minecraft.player.getVehicle() instanceof HasCustomInventoryScreen);
    }

    public boolean isSpectator() {
        return this.localPlayerMode == GameType.SPECTATOR;
    }

    public GameType getPreviousPlayerMode() {
        return this.previousLocalPlayerMode;
    }

    public GameType getPlayerMode() {
        return this.localPlayerMode;
    }

    public boolean isDestroying() {
        return this.isDestroying;
    }

    public int getDestroyStage() {
        if (this.destroyProgress > 0.0f) {
            return (int) (this.destroyProgress * 10.0f);
        }
        return -1;
    }

    public void handlePickItemFromBlock(final BlockPos pos, final boolean includeData) {
        this.connection.send(new ServerboundPickItemFromBlockPacket(pos, includeData));
    }

    public void handlePickItemFromEntity(final Entity entity, final boolean includeData) {
        this.connection.send(new ServerboundPickItemFromEntityPacket(entity.getId(), includeData));
    }

    public void handleSlotStateChanged(final int slotId, final int containerId, final boolean newState) {
        this.connection.send(new ServerboundContainerSlotStateChangedPacket(slotId, containerId, newState));
    }

    public void dropItem(final LocalPlayer player, final boolean all) {
        ServerboundPlayerActionPacket.Action action = all ? ServerboundPlayerActionPacket.Action.DROP_ALL_ITEMS : ServerboundPlayerActionPacket.Action.DROP_ITEM;
        ItemStack prediction = player.getInventory().removeFromSelected(all);
        ensureHasSentCarriedItem();
        this.connection.send(new ServerboundPlayerActionPacket(action, BlockPos.ZERO, Direction.DOWN));
        if (!prediction.isEmpty()) {
            player.swing(InteractionHand.MAIN_HAND, SwingAnimation.DEFAULT, false);
        }
    }
}
