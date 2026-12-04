package net.minecraft.server.network;

import com.google.common.primitives.Floats;
import com.mojang.authlib.GameProfile;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMaps;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.net.SocketAddress;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.commands.CommandSigningContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.ParseBox;
import net.minecraft.commands.ParseContext;
import net.minecraft.commands.arguments.ArgumentSignatures;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.PositionAndRotation;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestInstance;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.DisconnectionDetails;
import net.minecraft.network.HashedStack;
import net.minecraft.network.TickablePacketListener;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.LastSeenMessages;
import net.minecraft.network.chat.LastSeenMessagesValidator;
import net.minecraft.network.chat.MessageSignature;
import net.minecraft.network.chat.MessageSignatureCache;
import net.minecraft.network.chat.PlayerChatMessage;
import net.minecraft.network.chat.RemoteChatSession;
import net.minecraft.network.chat.SignableCommand;
import net.minecraft.network.chat.SignedMessageBody;
import net.minecraft.network.chat.SignedMessageChain;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketUtils;
import net.minecraft.network.protocol.common.ServerboundClientInformationPacket;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import net.minecraft.network.protocol.configuration.ConfigurationProtocols;
import net.minecraft.network.protocol.game.ClientboundBlockChangedAckPacket;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundCommandSuggestionsPacket;
import net.minecraft.network.protocol.game.ClientboundDisguisedChatPacket;
import net.minecraft.network.protocol.game.ClientboundGameRuleValuesPacket;
import net.minecraft.network.protocol.game.ClientboundMoveVehiclePacket;
import net.minecraft.network.protocol.game.ClientboundPlaceGhostRecipePacket;
import net.minecraft.network.protocol.game.ClientboundPlayerChatPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ClientboundSetHeldSlotPacket;
import net.minecraft.network.protocol.game.ClientboundStartConfigurationPacket;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.network.protocol.game.ClientboundTagQueryPacket;
import net.minecraft.network.protocol.game.ClientboundTestInstanceBlockStatus;
import net.minecraft.network.protocol.game.GameProtocols;
import net.minecraft.network.protocol.game.ServerGamePacketListener;
import net.minecraft.network.protocol.game.ServerboundAcceptTeleportationPacket;
import net.minecraft.network.protocol.game.ServerboundBlockEntityTagQueryPacket;
import net.minecraft.network.protocol.game.ServerboundChangeDifficultyPacket;
import net.minecraft.network.protocol.game.ServerboundChangeGameModePacket;
import net.minecraft.network.protocol.game.ServerboundChatAckPacket;
import net.minecraft.network.protocol.game.ServerboundChatCommandPacket;
import net.minecraft.network.protocol.game.ServerboundChatCommandSignedPacket;
import net.minecraft.network.protocol.game.ServerboundChatPacket;
import net.minecraft.network.protocol.game.ServerboundChatSessionUpdatePacket;
import net.minecraft.network.protocol.game.ServerboundChunkBatchReceivedPacket;
import net.minecraft.network.protocol.game.ServerboundClientCommandPacket;
import net.minecraft.network.protocol.game.ServerboundClientTickEndPacket;
import net.minecraft.network.protocol.game.ServerboundCommandSuggestionPacket;
import net.minecraft.network.protocol.game.ServerboundConfigurationAcknowledgedPacket;
import net.minecraft.network.protocol.game.ServerboundContainerButtonClickPacket;
import net.minecraft.network.protocol.game.ServerboundContainerClickPacket;
import net.minecraft.network.protocol.game.ServerboundContainerClosePacket;
import net.minecraft.network.protocol.game.ServerboundContainerSlotStateChangedPacket;
import net.minecraft.network.protocol.game.ServerboundDebugSubscriptionRequestPacket;
import net.minecraft.network.protocol.game.ServerboundEditBookPacket;
import net.minecraft.network.protocol.game.ServerboundEntityTagQueryPacket;
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.network.protocol.game.ServerboundJigsawGeneratePacket;
import net.minecraft.network.protocol.game.ServerboundLockDifficultyPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.network.protocol.game.ServerboundMoveVehiclePacket;
import net.minecraft.network.protocol.game.ServerboundPaddleBoatPacket;
import net.minecraft.network.protocol.game.ServerboundPickItemFromBlockPacket;
import net.minecraft.network.protocol.game.ServerboundPickItemFromEntityPacket;
import net.minecraft.network.protocol.game.ServerboundPlaceRecipePacket;
import net.minecraft.network.protocol.game.ServerboundPlayerAbilitiesPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerInputPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket;
import net.minecraft.network.protocol.game.ServerboundPunchPacket;
import net.minecraft.network.protocol.game.ServerboundRecipeBookChangeSettingsPacket;
import net.minecraft.network.protocol.game.ServerboundRecipeBookSeenRecipePacket;
import net.minecraft.network.protocol.game.ServerboundRenameItemPacket;
import net.minecraft.network.protocol.game.ServerboundSeenAdvancementsPacket;
import net.minecraft.network.protocol.game.ServerboundSelectBundleItemPacket;
import net.minecraft.network.protocol.game.ServerboundSelectTradePacket;
import net.minecraft.network.protocol.game.ServerboundSetBeaconPacket;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.network.protocol.game.ServerboundSetCommandBlockPacket;
import net.minecraft.network.protocol.game.ServerboundSetCommandMinecartPacket;
import net.minecraft.network.protocol.game.ServerboundSetCreativeModeSlotPacket;
import net.minecraft.network.protocol.game.ServerboundSetGameRulePacket;
import net.minecraft.network.protocol.game.ServerboundSetJigsawBlockPacket;
import net.minecraft.network.protocol.game.ServerboundSetStructureBlockPacket;
import net.minecraft.network.protocol.game.ServerboundSetTestBlockPacket;
import net.minecraft.network.protocol.game.ServerboundSignUpdatePacket;
import net.minecraft.network.protocol.game.ServerboundSpectatorActionPacket;
import net.minecraft.network.protocol.game.ServerboundTeleportToEntityPacket;
import net.minecraft.network.protocol.game.ServerboundTestInstanceBlockActionPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.network.protocol.ping.ClientboundPongResponsePacket;
import net.minecraft.network.protocol.ping.ServerboundPingRequestPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.commands.FetchProfileCommand;
import net.minecraft.server.commands.GameModeCommand;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.server.players.PlayerList;
import net.minecraft.util.FutureChain;
import net.minecraft.util.Mth;
import net.minecraft.util.Prediction;
import net.minecraft.util.ProblemReporter;
import net.minecraft.util.SignatureValidator;
import net.minecraft.util.StringUtil;
import net.minecraft.util.TickThrottler;
import net.minecraft.util.Util;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HasCustomInventoryScreen;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.PlayerRideableJumping;
import net.minecraft.world.entity.PositionMoveRotation;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.entity.player.ChatVisiblity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.world.entity.player.ProfilePublicKey;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.BeaconMenu;
import net.minecraft.world.inventory.CrafterMenu;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.inventory.RecipeBookMenu;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.PiercingWeapon;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.item.component.WritableBookContent;
import net.minecraft.world.item.component.WrittenBookContent;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.BaseCommandBlock;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CommandBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.CommandBlockEntity;
import net.minecraft.world.level.block.entity.CrafterBlockEntity;
import net.minecraft.world.level.block.entity.JigsawBlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.StructureBlockEntity;
import net.minecraft.world.level.block.entity.TestBlockEntity;
import net.minecraft.world.level.block.entity.TestInstanceBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/server/network/ServerGamePacketListenerImpl.class */
public class ServerGamePacketListenerImpl extends ServerCommonPacketListenerImpl implements ServerGamePacketListener, ServerPlayerConnection, TickablePacketListener, GameProtocols.Context {
    private static final int NO_BLOCK_UPDATES_TO_ACK = -1;
    private static final int TRACKED_MESSAGE_DISCONNECT_THRESHOLD = 4096;
    private static final int MAXIMUM_FLYING_TICKS = 80;
    private static final int ATTACK_INDICATOR_TOLERANCE_TICKS = 5;
    public static final int CLIENT_LOADED_TIMEOUT_TIME = 60;
    private static final int MIN_SUPPORTED_BLOCKS_RESEND_TICKS = 200;
    private static final int MAX_DISTANCE_TO_VALID_POSITION = 1;
    private static final int INVALID_POSITION_CORRECTION_MAX_INTERVAL_TICKS = 20;
    public ServerPlayer player;
    public final PlayerChunkSender chunkSender;
    private int tickCount;
    private int ackBlockChangesUpTo;
    private final TickThrottler dropSpamThrottler;
    private final TickThrottler chatSpamThrottler;
    private final TickThrottler commandSpamThrottler;
    private double firstGoodX;
    private double firstGoodY;
    private double firstGoodZ;
    private double lastGoodX;
    private double lastGoodY;
    private double lastGoodZ;
    private Entity lastVehicle;
    private double vehicleFirstGoodX;
    private double vehicleFirstGoodY;
    private double vehicleFirstGoodZ;
    private double vehicleLastGoodX;
    private double vehicleLastGoodY;
    private double vehicleLastGoodZ;
    private Vec3 awaitingPositionFromClient;
    private int awaitingTeleport;
    private int awaitingTeleportTime;
    private boolean clientIsFloating;
    private int aboveGroundTickCount;
    private boolean clientVehicleIsFloating;
    private int aboveGroundVehicleTickCount;
    private int receivedMovePacketCount;
    private int knownMovePacketCount;
    private boolean receivedMovementThisTick;
    private boolean receivedPositionThisTick;
    private RemoteChatSession chatSession;
    private SignedMessageChain.Decoder signedMessageDecoder;
    private final LastSeenMessagesValidator lastSeenMessages;
    private int nextChatIndex;
    private final MessageSignatureCache messageSignatureCache;
    private final FutureChain chatMessageChain;
    private boolean waitingForSwitchToConfig;
    private boolean waitingForRespawn;
    private int clientLoadedTimeoutTimer;
    private int lastSupportedBlocksSend;
    private final ServerCommandSuggestionsProvider commandSuggestionsProvider;
    private int vehiclePositionLastResetAt;
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Component CHAT_VALIDATION_FAILED = Component.translatable("multiplayer.disconnect.chat_validation_failed");
    private static final Component INVALID_COMMAND_SIGNATURE = Component.translatable("chat.disabled.invalid_command_signature").withStyle(ChatFormatting.RED);

    public ServerGamePacketListenerImpl(final MinecraftServer server, final Connection connection, final ServerPlayer player, final CommonListenerCookie cookie) {
        super(server, connection, cookie);
        this.ackBlockChangesUpTo = -1;
        this.dropSpamThrottler = new TickThrottler(20, 1480);
        this.lastSeenMessages = new LastSeenMessagesValidator(20);
        this.messageSignatureCache = MessageSignatureCache.createDefault();
        this.commandSpamThrottler = new TickThrottler(20, 20 * server.getCommandSpamThresholdSeconds());
        this.chatSpamThrottler = new TickThrottler(20, 20 * server.getChatSpamThresholdSeconds());
        restartClientLoadTimerAfterRespawn();
        this.chunkSender = new PlayerChunkSender(connection.isMemoryConnection());
        this.player = player;
        player.connection = this;
        player.getTextFilter().join();
        UUID uuid = player.getUUID();
        Objects.requireNonNull(server);
        this.signedMessageDecoder = SignedMessageChain.Decoder.unsigned(uuid, this::enforceSecureProfile);
        this.chatMessageChain = new FutureChain(server);
        this.commandSuggestionsProvider = new ServerCommandSuggestionsProvider(player);
    }

    @Override // net.minecraft.network.TickablePacketListener
    public void tick() {
        if (this.ackBlockChangesUpTo > -1) {
            send(new ClientboundBlockChangedAckPacket(this.ackBlockChangesUpTo));
            this.ackBlockChangesUpTo = -1;
        }
        if (!this.server.isPaused() && tickPlayer()) {
            return;
        }
        keepConnectionAlive();
        this.chatSpamThrottler.tick();
        this.commandSpamThrottler.tick();
        this.dropSpamThrottler.tick();
        this.commandSuggestionsProvider.tick();
        if (this.player.getLastActionTime() > 0 && this.server.playerIdleTimeout() > 0 && Util.getMillis() - this.player.getLastActionTime() > TimeUnit.MINUTES.toMillis(this.server.playerIdleTimeout()) && !this.player.wonGame) {
            disconnect(Component.translatable("multiplayer.disconnect.idling"));
        }
    }

    private boolean tickPlayer() {
        resetPosition();
        this.player.xo = this.player.getX();
        this.player.yo = this.player.getY();
        this.player.zo = this.player.getZ();
        this.player.doTick();
        this.player.absSnapTo(this.firstGoodX, this.firstGoodY, this.firstGoodZ, this.player.getYRot(), this.player.getXRot());
        this.tickCount++;
        this.knownMovePacketCount = this.receivedMovePacketCount;
        if (this.clientIsFloating && !this.player.isSleeping() && !this.player.isPassenger() && !this.player.isDeadOrDying()) {
            int i = this.aboveGroundTickCount + 1;
            this.aboveGroundTickCount = i;
            if (i > getMaximumFlyingTicks(this.player)) {
                LOGGER.warn("{} was kicked for floating too long!", this.player.getPlainTextName());
                disconnect(Component.translatable("multiplayer.disconnect.flying"));
                return true;
            }
        } else {
            this.clientIsFloating = false;
            this.aboveGroundTickCount = 0;
        }
        this.lastVehicle = this.player.getRootVehicle();
        if (this.lastVehicle == this.player || this.lastVehicle.getControllingPassenger() != this.player) {
            this.lastVehicle = null;
            this.clientVehicleIsFloating = false;
            this.aboveGroundVehicleTickCount = 0;
            return false;
        }
        this.vehicleFirstGoodX = this.lastVehicle.getX();
        this.vehicleFirstGoodY = this.lastVehicle.getY();
        this.vehicleFirstGoodZ = this.lastVehicle.getZ();
        this.vehicleLastGoodX = this.lastVehicle.getX();
        this.vehicleLastGoodY = this.lastVehicle.getY();
        this.vehicleLastGoodZ = this.lastVehicle.getZ();
        if (this.clientVehicleIsFloating && this.lastVehicle.getControllingPassenger() == this.player) {
            int i2 = this.aboveGroundVehicleTickCount + 1;
            this.aboveGroundVehicleTickCount = i2;
            if (i2 > getMaximumFlyingTicks(this.lastVehicle)) {
                LOGGER.warn("{} was kicked for floating a vehicle too long!", this.player.getPlainTextName());
                disconnect(Component.translatable("multiplayer.disconnect.flying"));
                return true;
            }
            return false;
        }
        this.clientVehicleIsFloating = false;
        this.aboveGroundVehicleTickCount = 0;
        return false;
    }

    private int getMaximumFlyingTicks(final Entity entity) {
        double gravity = entity.getGravity();
        if (gravity < 9.999999747378752E-6d) {
            return Integer.MAX_VALUE;
        }
        double gravityModifier = 0.08d / gravity;
        return Mth.ceil(80.0d * Math.max(gravityModifier, 1.0d));
    }

    public void resetFlyingTicks() {
        this.aboveGroundTickCount = 0;
        this.aboveGroundVehicleTickCount = 0;
    }

    public void resetPosition() {
        this.firstGoodX = this.player.getX();
        this.firstGoodY = this.player.getY();
        this.firstGoodZ = this.player.getZ();
        this.lastGoodX = this.player.getX();
        this.lastGoodY = this.player.getY();
        this.lastGoodZ = this.player.getZ();
    }

    @Override // net.minecraft.network.PacketListener
    public boolean isAcceptingMessages() {
        return this.connection.isConnected() && !this.waitingForSwitchToConfig;
    }

    @Override // net.minecraft.network.PacketListener
    public boolean shouldHandleMessage(final Packet<?> packet) {
        if (super.shouldHandleMessage(packet)) {
            return true;
        }
        return this.waitingForSwitchToConfig && this.connection.isConnected() && (packet instanceof ServerboundConfigurationAcknowledgedPacket);
    }

    @Override // net.minecraft.server.network.ServerCommonPacketListenerImpl
    protected GameProfile playerProfile() {
        return this.player.getGameProfile();
    }

    private <T, R> CompletableFuture<R> filterTextPacket(final T message, final BiFunction<TextFilter, T, CompletableFuture<R>> action) {
        return (CompletableFuture<R>) action.apply(this.player.getTextFilter(), message).thenApply(result -> {
            if (!isAcceptingMessages()) {
                LOGGER.debug("Ignoring packet due to disconnection");
                throw new CancellationException("disconnected");
            }
            return result;
        });
    }

    private CompletableFuture<FilteredText> filterTextPacket(final String message) {
        return filterTextPacket(message, (v0, v1) -> {
            return v0.processStreamMessage(v1);
        });
    }

    private CompletableFuture<List<FilteredText>> filterTextPacket(final List<String> message) {
        return filterTextPacket(message, (v0, v1) -> {
            return v0.processMessageBundle(v1);
        });
    }

    @Override // net.minecraft.network.protocol.game.ServerGamePacketListener
    public void handlePlayerInput(final ServerboundPlayerInputPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.player.level());
        this.player.setLastClientInput(packet.input());
        if (hasClientLoaded()) {
            this.player.resetLastActionTime();
            this.player.setShiftKeyDown(packet.input().shift());
        }
    }

    private static boolean containsInvalidValues(final double x, final double y, final double z, final float yRot, final float xRot) {
        return Double.isNaN(x) || Double.isNaN(y) || Double.isNaN(z) || !Floats.isFinite(xRot) || !Floats.isFinite(yRot);
    }

    private static double clampHorizontal(final double value) {
        return Math.clamp(value, -3.0E7d, 3.0E7d);
    }

    private static double clampVertical(final double value) {
        return Math.clamp(value, -2.0E7d, 2.0E7d);
    }

    @Override // net.minecraft.network.protocol.game.ServerGamePacketListener
    public void handleMoveVehicle(final ServerboundMoveVehiclePacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.player.level());
        PositionAndRotation movingTo = packet.movingTo();
        Vec3 movingToPos = movingTo.position();
        if (containsInvalidValues(movingToPos.x(), movingToPos.y(), movingToPos.z(), movingTo.yRot(), movingTo.xRot())) {
            disconnect(Component.translatable("multiplayer.disconnect.invalid_vehicle_movement"));
        } else if (updateAwaitingTeleport() || !hasClientLoaded()) {
        } else {
            Entity vehicle = this.player.getRootVehicle();
            if (vehicle == this.player || vehicle.getControllingPassenger() != this.player || vehicle != this.lastVehicle) {
                if (vehicle != this.player && vehicle.getControllingPassenger() != this.player) {
                    if (this.tickCount - this.vehiclePositionLastResetAt > 20 || vehicle.distanceToSqr(movingToPos) > Mth.square(1)) {
                        LOGGER.warn("{} was expected to be controlling vehicle {} but was not. Resetting vehicle position.", this.player.getPlainTextName(), vehicle.getName());
                        send(ClientboundMoveVehiclePacket.fromEntity(vehicle));
                        this.vehiclePositionLastResetAt = this.tickCount;
                        return;
                    }
                    return;
                }
                return;
            }
            ServerLevel level = this.player.level();
            double oldX = vehicle.getX();
            double oldY = vehicle.getY();
            double oldZ = vehicle.getZ();
            double targetX = clampHorizontal(movingToPos.x());
            double targetY = clampVertical(movingToPos.y());
            double targetZ = clampHorizontal(movingToPos.z());
            float targetYRot = Mth.wrapDegrees(movingTo.yRot());
            float targetXRot = Mth.wrapDegrees(movingTo.xRot());
            double xDist = targetX - this.vehicleFirstGoodX;
            double yDist = targetY - this.vehicleFirstGoodY;
            double zDist = targetZ - this.vehicleFirstGoodZ;
            double expectedDist = vehicle.getDeltaMovement().lengthSqr();
            if ((((xDist * xDist) + (yDist * yDist)) + (zDist * zDist)) - expectedDist > 100.0d && !isSingleplayerOwner()) {
                LOGGER.warn("{} (vehicle of {}) moved too quickly! {},{},{}", new Object[]{vehicle.getPlainTextName(), this.player.getPlainTextName(), Double.valueOf(xDist), Double.valueOf(yDist), Double.valueOf(zDist)});
                send(ClientboundMoveVehiclePacket.fromEntity(vehicle));
                return;
            }
            AABB oldAABB = vehicle.getBoundingBox();
            double xDist2 = targetX - this.vehicleLastGoodX;
            double yDist2 = targetY - this.vehicleLastGoodY;
            double zDist2 = targetZ - this.vehicleLastGoodZ;
            boolean vehicleRestsOnSomething = vehicle.verticalCollisionBelow;
            if (vehicle instanceof LivingEntity) {
                LivingEntity livingVehicle = (LivingEntity) vehicle;
                if (livingVehicle.onClimbable()) {
                    livingVehicle.resetFallDistance();
                }
            }
            vehicle.move(MoverType.PLAYER, new Vec3(xDist2, yDist2, zDist2));
            double xDist3 = targetX - vehicle.getX();
            double yDist3 = targetY - vehicle.getY();
            if (yDist3 > -0.5d || yDist3 < 0.5d) {
                yDist3 = 0.0d;
            }
            double zDist3 = targetZ - vehicle.getZ();
            double movedDist = (xDist3 * xDist3) + (yDist3 * yDist3) + (zDist3 * zDist3);
            boolean fail = false;
            if (movedDist > 0.0625d) {
                fail = true;
                LOGGER.warn("{} (vehicle of {}) moved wrongly! {}", new Object[]{vehicle.getPlainTextName(), this.player.getPlainTextName(), Double.valueOf(Math.sqrt(movedDist))});
            }
            if ((fail && level.noCollision(vehicle, oldAABB)) || isEntityCollidingWithAnythingNew(level, vehicle, oldAABB, targetX, targetY, targetZ)) {
                vehicle.absSnapTo(oldX, oldY, oldZ, targetYRot, targetXRot);
                send(ClientboundMoveVehiclePacket.fromEntity(vehicle));
                vehicle.removeLatestMovementRecording();
                return;
            }
            vehicle.absSnapTo(targetX, targetY, targetZ, targetYRot, targetXRot);
            this.player.level().getChunkSource().move(this.player);
            Vec3 clientDeltaMovement = new Vec3(vehicle.getX() - oldX, vehicle.getY() - oldY, vehicle.getZ() - oldZ);
            handlePlayerKnownMovement(clientDeltaMovement);
            vehicle.setOnGroundWithMovement(packet.onGround(), clientDeltaMovement);
            vehicle.updateFallDistanceAndCheckFallDamageForClientControlledEntity(clientDeltaMovement, packet.onGround());
            this.player.checkMovementStatistics(clientDeltaMovement.x, clientDeltaMovement.y, clientDeltaMovement.z);
            this.clientVehicleIsFloating = (yDist2 < -0.03125d || vehicleRestsOnSomething || this.server.allowFlight() || vehicle.isFlyingVehicle() || vehicle.isNoGravity() || !noBlocksAround(vehicle)) ? false : true;
            this.vehicleLastGoodX = vehicle.getX();
            this.vehicleLastGoodY = vehicle.getY();
            this.vehicleLastGoodZ = vehicle.getZ();
        }
    }

    private boolean noBlocksAround(final Entity entity) {
        AABB box = entity.getBoundingBox().inflate(0.0625d).expandTowards(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, -0.55d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
        return entity.level().findBlocksIn(box).filterState((v0) -> {
            return v0.isAir();
        }).allMatched();
    }

    @Override // net.minecraft.network.protocol.game.ServerGamePacketListener
    public void handleAcceptTeleportPacket(final ServerboundAcceptTeleportationPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.player.level());
        if (packet.id() == this.awaitingTeleport) {
            if (this.awaitingPositionFromClient == null || containsInvalidValues(packet.x(), packet.y(), packet.z(), packet.yRot(), packet.xRot())) {
                disconnect(Component.translatable("multiplayer.disconnect.invalid_player_movement"));
                return;
            }
            this.player.absSnapTo(this.awaitingPositionFromClient.x, this.awaitingPositionFromClient.y, this.awaitingPositionFromClient.z, this.player.getYRot(), this.player.getXRot());
            this.lastGoodX = this.awaitingPositionFromClient.x;
            this.lastGoodY = this.awaitingPositionFromClient.y;
            this.lastGoodZ = this.awaitingPositionFromClient.z;
            this.player.hasChangedDimension();
            this.awaitingPositionFromClient = null;
            handlePlayerPositionChange(packet.x(), packet.y(), packet.z(), packet.yRot(), packet.xRot(), false, false);
        }
    }

    @Override // net.minecraft.network.protocol.game.ServerGamePacketListener
    public void handleAcceptPlayerLoad(final ServerboundPlayerLoadedPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.player.level());
        markClientLoaded();
    }

    @Override // net.minecraft.network.protocol.game.ServerGamePacketListener
    public void handleRecipeBookSeenRecipePacket(final ServerboundRecipeBookSeenRecipePacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.player.level());
        RecipeManager.ServerDisplayInfo entry = this.server.getRecipeManager().getRecipeFromDisplay(packet.recipe());
        if (entry != null) {
            this.player.getRecipeBook().removeHighlight(entry.parent().id());
        }
    }

    @Override // net.minecraft.network.protocol.game.ServerGamePacketListener
    public void handleBundleItemSelectedPacket(final ServerboundSelectBundleItemPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.player.level());
        this.player.containerMenu.setSelectedBundleItemIndex(packet.slotId(), packet.selectedItemIndex());
    }

    @Override // net.minecraft.network.protocol.game.ServerGamePacketListener
    public void handleRecipeBookChangeSettingsPacket(final ServerboundRecipeBookChangeSettingsPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.player.level());
        this.player.getRecipeBook().setBookSetting(packet.getBookType(), packet.isOpen(), packet.isFiltering());
    }

    @Override // net.minecraft.network.protocol.game.ServerGamePacketListener
    public void handleSeenAdvancements(final ServerboundSeenAdvancementsPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.player.level());
        if (packet.getAction() == ServerboundSeenAdvancementsPacket.Action.OPENED_TAB) {
            Identifier id = (Identifier) Objects.requireNonNull(packet.getTab());
            AdvancementHolder advancement = this.server.getAdvancements().get(id);
            if (advancement != null) {
                this.player.getAdvancements().setSelectedTab(advancement);
            }
        }
    }

    @Override // net.minecraft.network.protocol.game.ServerGamePacketListener
    public void handleCustomCommandSuggestions(final ServerboundCommandSuggestionPacket packet) {
        int clientId = packet.id();
        this.commandSuggestionsProvider.request(packet.command()).thenAccept(suggestions -> {
            send(new ClientboundCommandSuggestionsPacket(clientId, suggestions));
        });
    }

    @Override // net.minecraft.network.protocol.game.ServerGamePacketListener
    public void handleSetCommandBlock(final ServerboundSetCommandBlockPacket packet) {
        BlockState defaultBlockState;
        PacketUtils.ensureRunningOnSameThread(packet, this, this.player.level());
        if (!this.player.canUseGameMasterBlocks()) {
            this.player.sendSystemMessage(Component.translatable("advMode.notAllowed"));
            return;
        }
        BaseCommandBlock commandBlock = null;
        CommandBlockEntity autoCommandBlock = null;
        BlockPos blockPos = packet.getPos();
        BlockEntity blockEntity = this.player.level().getBlockEntity(blockPos);
        if (blockEntity instanceof CommandBlockEntity) {
            CommandBlockEntity commandBlockEntity = (CommandBlockEntity) blockEntity;
            autoCommandBlock = commandBlockEntity;
            commandBlock = autoCommandBlock.getCommandBlock();
        }
        String command = packet.getCommand();
        boolean trackOutput = packet.isTrackOutput();
        if (commandBlock != null) {
            CommandBlockEntity.Mode oldMode = autoCommandBlock.getMode();
            BlockState currentBlockState = this.player.level().getBlockState(blockPos);
            Direction direction = (Direction) currentBlockState.getValue(CommandBlock.FACING);
            switch (packet.getMode()) {
                case SEQUENCE:
                    defaultBlockState = Blocks.CHAIN_COMMAND_BLOCK.defaultBlockState();
                    break;
                case AUTO:
                    defaultBlockState = Blocks.REPEATING_COMMAND_BLOCK.defaultBlockState();
                    break;
                default:
                    defaultBlockState = Blocks.COMMAND_BLOCK.defaultBlockState();
                    break;
            }
            BlockState baseBlockState = defaultBlockState;
            BlockState blockState = baseBlockState.setValue(CommandBlock.FACING, direction).setValue(CommandBlock.CONDITIONAL, Boolean.valueOf(packet.isConditional()));
            if (blockState != currentBlockState) {
                this.player.level().setBlock(blockPos, blockState, 2);
                blockEntity.setBlockState(blockState);
                this.player.level().getChunkAt(blockPos).setBlockEntity(blockEntity);
            }
            commandBlock.setCommand(command);
            commandBlock.setTrackOutput(trackOutput);
            if (!trackOutput) {
                commandBlock.setLastOutput(null);
            }
            autoCommandBlock.setAutomatic(packet.isAutomatic());
            if (oldMode != packet.getMode()) {
                autoCommandBlock.onModeSwitch();
            }
            if (this.player.level().isCommandBlockEnabled()) {
                commandBlock.onUpdated(this.player.level());
            }
            if (!StringUtil.isNullOrEmpty(command)) {
                this.player.sendSystemMessage(Component.translatable(this.player.level().isCommandBlockEnabled() ? "advMode.setCommand.success" : "advMode.setCommand.disabled", command));
            }
        }
    }

    @Override // net.minecraft.network.protocol.game.ServerGamePacketListener
    public void handleSetCommandMinecart(final ServerboundSetCommandMinecartPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.player.level());
        if (!this.player.canUseGameMasterBlocks()) {
            this.player.sendSystemMessage(Component.translatable("advMode.notAllowed"));
            return;
        }
        BaseCommandBlock commandBlock = packet.getCommandBlock(this.player.level());
        if (commandBlock != null) {
            String command = packet.getCommand();
            commandBlock.setCommand(command);
            commandBlock.setTrackOutput(packet.isTrackOutput());
            if (!packet.isTrackOutput()) {
                commandBlock.setLastOutput(null);
            }
            boolean commandBlockEnabled = this.player.level().isCommandBlockEnabled();
            if (commandBlockEnabled) {
                commandBlock.onUpdated(this.player.level());
            }
            if (!StringUtil.isNullOrEmpty(command)) {
                this.player.sendSystemMessage(Component.translatable(commandBlockEnabled ? "advMode.setCommand.success" : "advMode.setCommand.disabled", command));
            }
        }
    }

    @Override // net.minecraft.network.protocol.game.ServerGamePacketListener
    public void handlePickItemFromBlock(final ServerboundPickItemFromBlockPacket packet) {
        ServerLevel level = this.player.level();
        PacketUtils.ensureRunningOnSameThread(packet, this, level);
        BlockPos pos = packet.pos();
        if (!this.player.isWithinBlockInteractionRange(pos, 1.0d) || !level.isLoaded(pos)) {
            return;
        }
        BlockState blockState = level.getBlockState(pos);
        boolean includeData = this.player.hasInfiniteMaterials() && packet.includeData();
        ItemStack itemStack = blockState.getCloneItemStack(level, pos, includeData);
        if (itemStack.isEmpty()) {
            return;
        }
        if (includeData) {
            addBlockDataToItem(blockState, level, pos, itemStack);
        }
        tryPickItem(itemStack);
    }

    private static void addBlockDataToItem(final BlockState blockState, final ServerLevel level, final BlockPos pos, final ItemStack itemStack) {
        BlockEntity blockEntity = blockState.hasBlockEntity() ? level.getBlockEntity(pos) : null;
        if (blockEntity != null) {
            ProblemReporter.ScopedCollector reporter = new ProblemReporter.ScopedCollector(blockEntity.problemPath(), LOGGER);
            try {
                TagValueOutput output = TagValueOutput.createWithContext(reporter, level.registryAccess());
                blockEntity.saveCustomOnly(output);
                blockEntity.removeComponentsFromTag(output);
                BlockItem.setBlockEntityData(itemStack, blockEntity.getType(), output);
                itemStack.applyComponents(blockEntity.collectComponents());
                reporter.close();
            } catch (Throwable th) {
                try {
                    reporter.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
                throw th;
            }
        }
    }

    @Override // net.minecraft.network.protocol.game.ServerGamePacketListener
    public void handlePickItemFromEntity(final ServerboundPickItemFromEntityPacket packet) {
        ServerLevel level = this.player.level();
        PacketUtils.ensureRunningOnSameThread(packet, this, level);
        Entity entity = level.getEntityOrPart(packet.id());
        if (entity == null || !this.player.isWithinEntityInteractionRange(entity, 3.0d)) {
            return;
        }
        ItemStack itemStack = entity.getPickResult();
        if (itemStack != null && !itemStack.isEmpty()) {
            tryPickItem(itemStack);
        }
        if (packet.includeData() && this.player.canUseGameMasterBlocks() && (entity instanceof Avatar)) {
            Avatar avatar = (Avatar) entity;
            FetchProfileCommand.printForAvatar(this.player.createCommandSourceStack(), avatar);
        }
    }

    private void tryPickItem(final ItemStack itemStack) {
        if (!itemStack.isItemEnabled(this.player.level().enabledFeatures())) {
            return;
        }
        Inventory inventory = this.player.getInventory();
        int slotWithExistingItem = inventory.findSlotMatchingItem(itemStack);
        if (slotWithExistingItem != -1) {
            if (Inventory.isHotbarSlot(slotWithExistingItem)) {
                inventory.setSelectedSlot(slotWithExistingItem);
            } else {
                inventory.pickSlot(slotWithExistingItem);
            }
        } else if (this.player.hasInfiniteMaterials()) {
            inventory.addAndPickItem(itemStack);
        }
        send(new ClientboundSetHeldSlotPacket(inventory.getSelectedSlot()));
        this.player.inventoryMenu.broadcastChanges();
    }

    @Override // net.minecraft.network.protocol.game.ServerGamePacketListener
    public void handleRenameItem(final ServerboundRenameItemPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.player.level());
        AbstractContainerMenu abstractContainerMenu = this.player.containerMenu;
        if (abstractContainerMenu instanceof AnvilMenu) {
            AnvilMenu menu = (AnvilMenu) abstractContainerMenu;
            if (!menu.stillValid(this.player)) {
                LOGGER.debug("Player {} interacted with invalid menu {}", this.player, menu);
            } else {
                menu.setItemName(packet.getName());
            }
        }
    }

    @Override // net.minecraft.network.protocol.game.ServerGamePacketListener
    public void handleSetBeaconPacket(final ServerboundSetBeaconPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.player.level());
        AbstractContainerMenu abstractContainerMenu = this.player.containerMenu;
        if (abstractContainerMenu instanceof BeaconMenu) {
            BeaconMenu menu = (BeaconMenu) abstractContainerMenu;
            if (!this.player.containerMenu.stillValid(this.player)) {
                LOGGER.debug("Player {} interacted with invalid menu {}", this.player, this.player.containerMenu);
            } else if (!menu.updateEffects(packet.primary(), packet.secondary())) {
                disconnect(Component.translatable("multiplayer.disconnect.generic"));
                LOGGER.warn("Player {} tried to set invalid beacon effects", this.player);
            }
        }
    }

    @Override // net.minecraft.network.protocol.game.ServerGamePacketListener
    public void handleSetGameRule(final ServerboundSetGameRulePacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.player.level());
        if (!this.player.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER)) {
            LOGGER.warn("Player {} tried to set game rule values without required permissions", this.player.getGameProfile().name());
            return;
        }
        GameRules gameRules = this.player.level().getGameRules();
        for (ServerboundSetGameRulePacket.Entry entry : packet.entries()) {
            GameRule<?> rule = BuiltInRegistries.GAME_RULE.getValue(entry.gameRuleKey());
            if (rule != null) {
                setGameRuleValue(gameRules, rule, entry.value());
            } else {
                LOGGER.warn("Received request to set unknown game rule: {}", entry.gameRuleKey());
            }
        }
    }

    private <T> void setGameRuleValue(final GameRules gameRules, final GameRule<T> rule, final String value) {
        rule.deserialize(value).result().ifPresent(parsedValue -> {
            gameRules.set(rule, parsedValue, this.server);
            broadcastGameRuleChangeToOperators(rule, parsedValue);
        });
    }

    private <T> void broadcastGameRuleChangeToOperators(final GameRule<T> rule, final T value) {
        Component message = Component.translatable("commands.gamerule.set", rule.id(), rule.serialize(value));
        PlayerList playerList = this.server.getPlayerList();
        playerList.getPlayers().stream().filter(op -> {
            return playerList.isOp(op.nameAndId());
        }).forEach(op2 -> {
            op2.sendSystemMessage(message);
        });
    }

    @Override // net.minecraft.network.protocol.game.ServerGamePacketListener
    public void handleSetStructureBlock(final ServerboundSetStructureBlockPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.player.level());
        if (!this.player.canUseGameMasterBlocks()) {
            return;
        }
        BlockPos blockPos = packet.getPos();
        BlockState state = this.player.level().getBlockState(blockPos);
        BlockEntity blockEntity = this.player.level().getBlockEntity(blockPos);
        if (blockEntity instanceof StructureBlockEntity) {
            StructureBlockEntity structure = (StructureBlockEntity) blockEntity;
            structure.setMode(packet.getMode());
            structure.setStructureName(packet.getName());
            structure.setStructurePos(packet.getOffset());
            structure.setStructureSize(packet.getSize());
            structure.setMirror(packet.getMirror());
            structure.setRotation(packet.getRotation());
            structure.setMetaData(packet.getData());
            structure.setIgnoreEntities(packet.isIgnoreEntities());
            structure.setStrict(packet.isStrict());
            structure.setShowAir(packet.isShowAir());
            structure.setShowBoundingBox(packet.isShowBoundingBox());
            structure.setIntegrity(packet.getIntegrity());
            structure.setSeed(packet.getSeed());
            if (structure.hasStructureName()) {
                String actualStructureName = structure.getStructureName();
                if (packet.getUpdateType() == StructureBlockEntity.UpdateType.SAVE_AREA) {
                    if (structure.saveStructure()) {
                        this.player.sendSystemMessage(Component.translatable("structure_block.save_success", actualStructureName));
                    } else {
                        this.player.sendSystemMessage(Component.translatable("structure_block.save_failure", actualStructureName));
                    }
                } else if (packet.getUpdateType() == StructureBlockEntity.UpdateType.LOAD_AREA) {
                    if (!structure.isStructureLoadable()) {
                        this.player.sendSystemMessage(Component.translatable("structure_block.load_not_found", actualStructureName));
                    } else if (structure.placeStructureIfSameSize(this.player.level())) {
                        this.player.sendSystemMessage(Component.translatable("structure_block.load_success", actualStructureName));
                    } else {
                        this.player.sendSystemMessage(Component.translatable("structure_block.load_prepare", actualStructureName));
                    }
                } else if (packet.getUpdateType() == StructureBlockEntity.UpdateType.SCAN_AREA) {
                    if (structure.detectSize()) {
                        this.player.sendSystemMessage(Component.translatable("structure_block.size_success", actualStructureName));
                    } else {
                        this.player.sendSystemMessage(Component.translatable("structure_block.size_failure"));
                    }
                }
            } else {
                this.player.sendSystemMessage(Component.translatable("structure_block.invalid_structure_name", packet.getName()));
            }
            structure.setChanged();
            this.player.level().sendBlockUpdated(blockPos, state, state, 3);
        }
    }

    @Override // net.minecraft.network.protocol.game.ServerGamePacketListener
    public void handleSetTestBlock(final ServerboundSetTestBlockPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.player.level());
        if (!this.player.canUseGameMasterBlocks()) {
            return;
        }
        BlockPos blockPos = packet.position();
        BlockState initialState = this.player.level().getBlockState(blockPos);
        BlockEntity blockEntity = this.player.level().getBlockEntity(blockPos);
        if (blockEntity instanceof TestBlockEntity) {
            TestBlockEntity testBlock = (TestBlockEntity) blockEntity;
            testBlock.setMode(packet.mode());
            testBlock.setMessage(packet.message());
            testBlock.setChanged();
            this.player.level().sendBlockUpdated(blockPos, initialState, testBlock.getBlockState(), 3);
        }
    }

    @Override // net.minecraft.network.protocol.game.ServerGamePacketListener
    public void handleTestInstanceBlockAction(final ServerboundTestInstanceBlockActionPacket packet) {
        Component status;
        Optional empty;
        PacketUtils.ensureRunningOnSameThread(packet, this, this.player.level());
        BlockPos pos = packet.pos();
        if (this.player.canUseGameMasterBlocks()) {
            BlockEntity blockEntity = this.player.level().getBlockEntity(pos);
            if (!(blockEntity instanceof TestInstanceBlockEntity)) {
                return;
            }
            TestInstanceBlockEntity blockEntity2 = (TestInstanceBlockEntity) blockEntity;
            if (packet.action() == ServerboundTestInstanceBlockActionPacket.Action.QUERY || packet.action() == ServerboundTestInstanceBlockActionPacket.Action.INIT) {
                Registry<GameTestInstance> registry = this.player.registryAccess().lookupOrThrow((ResourceKey) Registries.TEST_INSTANCE);
                Optional<ResourceKey<GameTestInstance>> test = packet.data().test();
                Objects.requireNonNull(registry);
                Optional<U> flatMap = test.flatMap(this::get);
                if (flatMap.isPresent()) {
                    status = ((GameTestInstance) ((Holder.Reference) flatMap.get()).value()).describe();
                } else {
                    status = Component.translatable("test_instance.description.no_test").withStyle(ChatFormatting.RED);
                }
                if (packet.action() == ServerboundTestInstanceBlockActionPacket.Action.QUERY) {
                    empty = packet.data().test().flatMap(testKey -> {
                        return TestInstanceBlockEntity.getStructureSize(this.player.level(), testKey);
                    });
                } else {
                    empty = Optional.empty();
                }
                this.connection.send(new ClientboundTestInstanceBlockStatus(status, empty));
                return;
            }
            blockEntity2.set(packet.data());
            if (packet.action() == ServerboundTestInstanceBlockActionPacket.Action.RESET) {
                ServerPlayer serverPlayer = this.player;
                Objects.requireNonNull(serverPlayer);
                blockEntity2.resetTest(this::sendSystemMessage);
            } else if (packet.action() == ServerboundTestInstanceBlockActionPacket.Action.SAVE) {
                ServerPlayer serverPlayer2 = this.player;
                Objects.requireNonNull(serverPlayer2);
                blockEntity2.saveTest(this::sendSystemMessage);
            } else if (packet.action() == ServerboundTestInstanceBlockActionPacket.Action.EXPORT) {
                ServerPlayer serverPlayer3 = this.player;
                Objects.requireNonNull(serverPlayer3);
                blockEntity2.exportTest(this::sendSystemMessage);
            } else if (packet.action() == ServerboundTestInstanceBlockActionPacket.Action.RUN) {
                ServerPlayer serverPlayer4 = this.player;
                Objects.requireNonNull(serverPlayer4);
                blockEntity2.runTest(this::sendSystemMessage);
            }
            BlockState state = this.player.level().getBlockState(pos);
            this.player.level().sendBlockUpdated(pos, Blocks.AIR.defaultBlockState(), state, 3);
        }
    }

    @Override // net.minecraft.network.protocol.game.ServerGamePacketListener
    public void handleSetJigsawBlock(final ServerboundSetJigsawBlockPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.player.level());
        if (!this.player.canUseGameMasterBlocks()) {
            return;
        }
        BlockPos blockPos = packet.getPos();
        BlockState state = this.player.level().getBlockState(blockPos);
        BlockEntity blockEntity = this.player.level().getBlockEntity(blockPos);
        if (blockEntity instanceof JigsawBlockEntity) {
            JigsawBlockEntity jigsaw = (JigsawBlockEntity) blockEntity;
            jigsaw.setName(packet.getName());
            jigsaw.setTarget(packet.getTarget());
            jigsaw.setPool(ResourceKey.create(Registries.TEMPLATE_POOL, packet.getPool()));
            jigsaw.setFinalState(packet.getFinalState());
            jigsaw.setJoint(packet.getJoint());
            jigsaw.setPlacementPriority(packet.getPlacementPriority());
            jigsaw.setSelectionPriority(packet.getSelectionPriority());
            jigsaw.setChanged();
            this.player.level().sendBlockUpdated(blockPos, state, state, 3);
        }
    }

    @Override // net.minecraft.network.protocol.game.ServerGamePacketListener
    public void handleJigsawGenerate(final ServerboundJigsawGeneratePacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.player.level());
        if (!this.player.canUseGameMasterBlocks()) {
            return;
        }
        BlockPos blockPos = packet.getPos();
        BlockEntity blockEntity = this.player.level().getBlockEntity(blockPos);
        if (blockEntity instanceof JigsawBlockEntity) {
            JigsawBlockEntity jigsaw = (JigsawBlockEntity) blockEntity;
            jigsaw.generate(this.player.level(), packet.levels(), packet.keepJigsaws());
        }
    }

    @Override // net.minecraft.network.protocol.game.ServerGamePacketListener
    public void handleSelectTrade(final ServerboundSelectTradePacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.player.level());
        int selection = packet.getItem();
        AbstractContainerMenu abstractContainerMenu = this.player.containerMenu;
        if (abstractContainerMenu instanceof MerchantMenu) {
            MerchantMenu menu = (MerchantMenu) abstractContainerMenu;
            if (!menu.stillValid(this.player)) {
                LOGGER.debug("Player {} interacted with invalid menu {}", this.player, menu);
                return;
            }
            menu.setSelectionHint(selection);
            menu.tryMoveItems(selection);
        }
    }

    @Override // net.minecraft.network.protocol.game.ServerGamePacketListener
    public void handleEditBook(final ServerboundEditBookPacket packet) {
        Consumer<List<FilteredText>> consumer;
        int slot = packet.slot();
        if (!Inventory.isHotbarSlot(slot) && slot != 40) {
            return;
        }
        List<String> contents = new ArrayList<>();
        Optional<String> title = packet.title();
        Objects.requireNonNull(contents);
        title.ifPresent((v1) -> {
            r1.add(v1);
        });
        contents.addAll(packet.pages());
        if (title.isPresent()) {
            consumer = filteredContents -> {
                signBook((FilteredText) filteredContents.get(0), filteredContents.subList(1, filteredContents.size()), slot);
            };
        } else {
            consumer = filteredContents2 -> {
                updateBookContents(filteredContents2, slot);
            };
        }
        Consumer<List<FilteredText>> handler = consumer;
        filterTextPacket(contents).thenAcceptAsync((Consumer<? super List<FilteredText>>) handler, (Executor) this.server);
    }

    private void updateBookContents(final List<FilteredText> contents, final int slot) {
        ItemStack carried = this.player.getInventory().getItem(slot);
        if (!carried.has(DataComponents.WRITABLE_BOOK_CONTENT)) {
            return;
        }
        List<Filterable<String>> pages = contents.stream().map(this::filterableFromOutgoing).toList();
        carried.set(DataComponents.WRITABLE_BOOK_CONTENT, new WritableBookContent(pages));
    }

    private void signBook(final FilteredText title, final List<FilteredText> contents, final int slot) {
        ItemStack carried = this.player.getInventory().getItem(slot);
        if (!carried.has(DataComponents.WRITABLE_BOOK_CONTENT)) {
            return;
        }
        ItemStack writtenBook = carried.transmuteCopy(Items.WRITTEN_BOOK);
        writtenBook.remove(DataComponents.WRITABLE_BOOK_CONTENT);
        List<Filterable<Component>> pages = contents.stream().map(page -> {
            return filterableFromOutgoing(page).map(Component::literal);
        }).toList();
        writtenBook.set(DataComponents.WRITTEN_BOOK_CONTENT, new WrittenBookContent(filterableFromOutgoing(title), this.player.getPlainTextName(), 0, pages, true));
        this.player.getInventory().setItem(slot, writtenBook);
    }

    private Filterable<String> filterableFromOutgoing(final FilteredText text) {
        if (this.player.isTextFilteringEnabled()) {
            return Filterable.passThrough(text.filteredOrEmpty());
        }
        return Filterable.from(text);
    }

    @Override // net.minecraft.network.protocol.game.ServerGamePacketListener
    public void handleEntityTagQuery(final ServerboundEntityTagQueryPacket packet) {
        Entity entity;
        PacketUtils.ensureRunningOnSameThread(packet, this, this.player.level());
        if (this.player.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER) && (entity = this.player.level().getEntity(packet.getEntityId())) != null) {
            ProblemReporter.ScopedCollector reporter = new ProblemReporter.ScopedCollector(entity.problemPath(), LOGGER);
            try {
                TagValueOutput output = TagValueOutput.createWithContext(reporter, entity.registryAccess());
                entity.saveWithoutId(output);
                CompoundTag result = output.buildResult();
                send(new ClientboundTagQueryPacket(packet.getTransactionId(), result));
                reporter.close();
            } catch (Throwable th) {
                try {
                    reporter.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
                throw th;
            }
        }
    }

    @Override // net.minecraft.network.protocol.game.ServerGamePacketListener
    public void handleContainerSlotStateChanged(final ServerboundContainerSlotStateChangedPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.player.level());
        if (this.player.isSpectator() || packet.containerId() != this.player.containerMenu.containerId) {
            return;
        }
        AbstractContainerMenu abstractContainerMenu = this.player.containerMenu;
        if (abstractContainerMenu instanceof CrafterMenu) {
            CrafterMenu crafterMenu = (CrafterMenu) abstractContainerMenu;
            Container container = crafterMenu.getContainer();
            if (container instanceof CrafterBlockEntity) {
                CrafterBlockEntity crafterBlockEntity = (CrafterBlockEntity) container;
                crafterBlockEntity.setSlotState(packet.slotId(), packet.newState());
            }
        }
    }

    @Override // net.minecraft.network.protocol.game.ServerGamePacketListener
    public void handleBlockEntityTagQuery(final ServerboundBlockEntityTagQueryPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.player.level());
        if (!this.player.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER)) {
            return;
        }
        BlockEntity blockEntity = this.player.level().getBlockEntity(packet.getPos());
        CompoundTag tag = blockEntity != null ? blockEntity.saveWithoutMetadata(this.player.registryAccess()) : null;
        send(new ClientboundTagQueryPacket(packet.getTransactionId(), tag));
    }

    @Override // net.minecraft.network.protocol.game.ServerGamePacketListener
    public void handleMovePlayer(final ServerboundMovePlayerPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.player.level());
        if (containsInvalidValues(packet.getX(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE), packet.getY(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE), packet.getZ(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE), packet.getYRot(0.0f), packet.getXRot(0.0f))) {
            disconnect(Component.translatable("multiplayer.disconnect.invalid_player_movement"));
            return;
        }
        if (packet.hasPosition()) {
            if (this.receivedPositionThisTick) {
                disconnect(Component.translatable("multiplayer.disconnect.invalid_player_movement"));
                return;
            }
            this.receivedPositionThisTick = true;
        }
        if (this.player.wonGame) {
            return;
        }
        if (this.tickCount == 0) {
            resetPosition();
        }
        if (!hasClientLoaded()) {
            return;
        }
        float requestedYRot = packet.getYRot(this.player.getYRot());
        float requestedXRot = packet.getXRot(this.player.getXRot());
        if (updateAwaitingTeleport()) {
            this.player.absSnapRotationTo(Mth.wrapDegrees(requestedYRot), Mth.wrapDegrees(requestedXRot));
        } else {
            handlePlayerPositionChange(packet.getX(this.player.getX()), packet.getY(this.player.getY()), packet.getZ(this.player.getZ()), requestedYRot, requestedXRot, packet.isOnGround(), packet.horizontalCollision());
        }
    }

    private void handlePlayerPositionChange(final double requestedX, final double requestedY, final double requestedZ, final float requestedYRot, final float requestedXRot, final boolean isOnGround, final boolean horizontalCollision) {
        double targetX = clampHorizontal(requestedX);
        double targetY = clampVertical(requestedY);
        double targetZ = clampHorizontal(requestedZ);
        float targetYRot = Mth.wrapDegrees(requestedYRot);
        float targetXRot = Mth.wrapDegrees(requestedXRot);
        if (this.player.isPassenger()) {
            this.player.absSnapTo(this.player.getX(), this.player.getY(), this.player.getZ(), targetYRot, targetXRot);
            this.player.level().getChunkSource().move(this.player);
            return;
        }
        Vec3 start = this.player.position();
        double xDist = targetX - this.firstGoodX;
        double yDist = targetY - this.firstGoodY;
        double zDist = targetZ - this.firstGoodZ;
        double expectedDist = this.player.getDeltaMovement().lengthSqr();
        double movedDist = (xDist * xDist) + (yDist * yDist) + (zDist * zDist);
        if (this.player.isSleeping()) {
            if (movedDist > 1.0d) {
                teleport(this.player.getX(), this.player.getY(), this.player.getZ(), targetYRot, targetXRot);
                return;
            }
            return;
        }
        boolean isFallFlying = this.player.isFallFlying();
        ServerLevel level = this.player.level();
        if (level.tickRateManager().runsNormally()) {
            this.receivedMovePacketCount++;
            int deltaPackets = this.receivedMovePacketCount - this.knownMovePacketCount;
            if (deltaPackets > 5) {
                LOGGER.debug("{} is sending move packets too frequently ({} packets since last tick)", this.player.getPlainTextName(), Integer.valueOf(deltaPackets));
                deltaPackets = 1;
            }
            if (shouldCheckPlayerMovement(isFallFlying)) {
                float metersPerTick = isFallFlying ? 300.0f : 100.0f;
                if (movedDist - expectedDist > metersPerTick * deltaPackets) {
                    LOGGER.warn("{} moved too quickly! {},{},{}", new Object[]{this.player.getPlainTextName(), Double.valueOf(xDist), Double.valueOf(yDist), Double.valueOf(zDist)});
                    teleport(this.player.getX(), this.player.getY(), this.player.getZ(), this.player.getYRot(), this.player.getXRot());
                    return;
                }
            }
        }
        AABB oldAABB = this.player.getBoundingBox();
        double xDist2 = targetX - this.lastGoodX;
        double yDist2 = targetY - this.lastGoodY;
        double zDist2 = targetZ - this.lastGoodZ;
        boolean movedUpwards = yDist2 > RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
        if (this.player.onGround() && !isOnGround && movedUpwards) {
            this.player.jumpFromGround();
        }
        boolean playerStandsOnSomething = this.player.verticalCollisionBelow;
        this.player.move(MoverType.PLAYER, new Vec3(xDist2, yDist2, zDist2));
        if (isOnGround && !playerStandsOnSomething) {
            forceSendPlayerSupportBlocks();
        }
        double xDist3 = targetX - this.player.getX();
        double yDist3 = targetY - this.player.getY();
        if (yDist3 > -0.5d || yDist3 < 0.5d) {
            yDist3 = 0.0d;
        }
        double zDist3 = targetZ - this.player.getZ();
        double movedDist2 = (xDist3 * xDist3) + (yDist3 * yDist3) + (zDist3 * zDist3);
        boolean fail = false;
        if (!this.player.isChangingDimension() && movedDist2 > 0.0625d && !this.player.isSleeping() && !this.player.isCreative() && !this.player.isSpectator() && !this.player.isInPostImpulseGraceTime()) {
            fail = true;
            LOGGER.warn("{} moved wrongly!", this.player.getPlainTextName());
        }
        if (!this.player.noPhysics && !this.player.isSleeping() && ((fail && level.noCollision(this.player, oldAABB)) || isEntityCollidingWithAnythingNew(level, this.player, oldAABB, targetX, targetY, targetZ))) {
            teleport(start.x, start.y, start.z, targetYRot, targetXRot);
            this.player.updateFallDistanceAndCheckFallDamageForClientControlledEntity(this.player.position().subtract(start), isOnGround);
            this.player.removeLatestMovementRecording();
            return;
        }
        this.player.absSnapTo(targetX, targetY, targetZ, targetYRot, targetXRot);
        boolean isAutoSpinAttack = this.player.isAutoSpinAttack();
        this.clientIsFloating = (yDist2 < -0.03125d || playerStandsOnSomething || this.player.isSpectator() || this.server.allowFlight() || this.player.getAbilities().mayfly || this.player.hasEffect(MobEffects.LEVITATION) || isFallFlying || isAutoSpinAttack || !noBlocksAround(this.player)) ? false : true;
        this.player.level().getChunkSource().move(this.player);
        Vec3 clientDeltaMovement = this.player.position().subtract(start);
        this.player.setOnGroundWithMovement(isOnGround, horizontalCollision, clientDeltaMovement);
        this.player.updateFallDistanceAndCheckFallDamageForClientControlledEntity(clientDeltaMovement, isOnGround);
        handlePlayerKnownMovement(clientDeltaMovement);
        if (movedUpwards) {
            this.player.resetFallDistance();
        }
        if (isOnGround || this.player.hasLandedInLiquid() || this.player.onClimbable() || this.player.isSpectator() || isFallFlying || isAutoSpinAttack) {
            this.player.tryResetCurrentImpulseContext();
        }
        this.player.checkMovementStatistics(clientDeltaMovement.x, clientDeltaMovement.y, clientDeltaMovement.z);
        this.lastGoodX = this.player.getX();
        this.lastGoodY = this.player.getY();
        this.lastGoodZ = this.player.getZ();
    }

    private boolean shouldCheckPlayerMovement(final boolean isFallFlying) {
        if (isSingleplayerOwner() || this.player.isChangingDimension()) {
            return false;
        }
        GameRules gameRules = this.player.level().getGameRules();
        if (!((Boolean) gameRules.get(GameRules.PLAYER_MOVEMENT_CHECK)).booleanValue()) {
            return false;
        }
        if (isFallFlying && !((Boolean) gameRules.get(GameRules.ELYTRA_MOVEMENT_CHECK)).booleanValue()) {
            return false;
        }
        return true;
    }

    private void forceSendPlayerSupportBlocks() {
        if (this.tickCount < this.lastSupportedBlocksSend + 200) {
            return;
        }
        this.lastSupportedBlocksSend = this.tickCount;
        LOGGER.info("Player {} standing on air - force-sending blocks below", this.player.getPlainTextName());
        AABB box = this.player.getBoundingBox();
        double justBelow = box.minY - 9.999999747378752E-6d;
        Stream.of((Object[]) new Vec3[]{new Vec3(box.minX, justBelow, box.minZ), new Vec3(box.maxX, justBelow, box.minZ), new Vec3(box.minX, justBelow, box.maxZ), new Vec3(box.maxX, justBelow, box.maxZ)}).map((v0) -> {
            return BlockPos.containing(v0);
        }).distinct().forEach(blockPos -> {
            Packet<?> packet;
            ServerLevel level = this.player.level();
            send(new ClientboundBlockUpdatePacket(level, blockPos));
            BlockEntity blockEntity = level.getBlockEntity(blockPos);
            if (blockEntity != null && (packet = blockEntity.getUpdatePacket()) != null) {
                send(packet);
            }
        });
    }

    private boolean updateAwaitingTeleport() {
        if (this.awaitingPositionFromClient != null) {
            if (this.tickCount - this.awaitingTeleportTime > 20) {
                this.awaitingTeleportTime = this.tickCount;
                teleport(this.awaitingPositionFromClient.x, this.awaitingPositionFromClient.y, this.awaitingPositionFromClient.z, this.player.getYRot(), this.player.getXRot());
                return true;
            }
            return true;
        }
        this.awaitingTeleportTime = this.tickCount;
        return false;
    }

    private boolean isEntityCollidingWithAnythingNew(final LevelReader level, final Entity entity, final AABB oldAABB, final double newX, final double newY, final double newZ) {
        AABB newAABB = entity.getBoundingBox().move(newX - entity.getX(), newY - entity.getY(), newZ - entity.getZ());
        Iterable<VoxelShape> newCollisions = level.getPreMoveCollisions(entity, newAABB.deflate(9.999999747378752E-6d), oldAABB.getBottomCenter());
        VoxelShape oldShape = Shapes.create(oldAABB.deflate(9.999999747378752E-6d));
        for (VoxelShape shape : newCollisions) {
            if (!Shapes.joinIsNotEmpty(shape, oldShape, BooleanOp.AND)) {
                return true;
            }
        }
        return false;
    }

    public void teleport(final double x, final double y, final double z, final float yRot, final float xRot) {
        teleport(new PositionMoveRotation(new Vec3(x, y, z), Vec3.ZERO, yRot, xRot), Collections.emptySet());
    }

    public void teleport(final PositionMoveRotation destination, final Set<Relative> relatives) {
        this.awaitingTeleportTime = this.tickCount;
        int i = this.awaitingTeleport + 1;
        this.awaitingTeleport = i;
        if (i == Integer.MAX_VALUE) {
            this.awaitingTeleport = 0;
        }
        this.player.teleportSetPosition(destination, relatives);
        this.awaitingPositionFromClient = this.player.position();
        send(ClientboundPlayerPositionPacket.of(this.awaitingTeleport, destination, relatives));
    }

    @Override // net.minecraft.network.protocol.game.ServerGamePacketListener
    public void handlePlayerAction(final ServerboundPlayerActionPacket packet) {
        PiercingWeapon piercingWeapon;
        PacketUtils.ensureRunningOnSameThread(packet, this, this.player.level());
        if (!hasClientLoaded()) {
            return;
        }
        BlockPos pos = packet.getPos();
        this.player.resetLastActionTime();
        ServerboundPlayerActionPacket.Action action = packet.getAction();
        switch (action) {
            case STAB:
                if (this.player.isSpectator()) {
                    return;
                }
                ItemStack itemInHand = this.player.getItemInHand(InteractionHand.MAIN_HAND);
                if (!this.player.cannotAttackWithItem(itemInHand, 5) && (piercingWeapon = (PiercingWeapon) itemInHand.get(DataComponents.PIERCING_WEAPON)) != null) {
                    piercingWeapon.attack(this.player, EquipmentSlot.MAINHAND);
                    return;
                }
                return;
            case SWAP_ITEM_WITH_OFFHAND:
                if (!this.player.isSpectator()) {
                    ItemStack swap = this.player.getItemInHand(InteractionHand.OFF_HAND);
                    this.player.setItemInHand(InteractionHand.OFF_HAND, this.player.getItemInHand(InteractionHand.MAIN_HAND));
                    this.player.setItemInHand(InteractionHand.MAIN_HAND, swap);
                    this.player.stopUsingItem();
                    return;
                }
                return;
            case DROP_ITEM:
                if (!this.player.isSpectator()) {
                    this.player.drop(false);
                    return;
                }
                return;
            case DROP_ALL_ITEMS:
                if (!this.player.isSpectator()) {
                    this.player.drop(true);
                    return;
                }
                return;
            case RELEASE_USE_ITEM:
                this.player.releaseUsingItem();
                return;
            case CANCEL_USE_ITEM:
                this.player.cancelUsingItem();
                return;
            case START_DESTROY_BLOCK:
            case CHANGE_DESTROY_DIRECTION:
            case ABORT_DESTROY_BLOCK:
            case STOP_DESTROY_BLOCK:
                this.player.gameMode.handleBlockBreakAction(pos, action, packet.getDirection(), this.player.level().getMaxY(), packet.getSequence());
                ackBlockChangesUpTo(packet.getSequence());
                return;
            default:
                throw new IllegalArgumentException("Invalid player action");
        }
    }

    /* JADX WARN: Code restructure failed: missing block: B:11:0x0028, code lost:
        if (r0.getContent() == net.minecraft.world.level.material.Fluids.EMPTY) goto L11;
     */
    /* JADX WARN: Code restructure failed: missing block: B:15:0x0036, code lost:
        if ((r0 instanceof net.minecraft.world.item.FireChargeItem) == false) goto L15;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    private static boolean wasBlockPlacementAttempt(final net.minecraft.server.level.ServerPlayer r3, final net.minecraft.world.item.ItemStack r4) {
        /*
            r0 = r4
            boolean r0 = r0.isEmpty()
            if (r0 == 0) goto L9
            r0 = 0
            return r0
        L9:
            r0 = r4
            net.minecraft.world.item.Item r0 = r0.getItem()
            r5 = r0
            r0 = r5
            boolean r0 = r0 instanceof net.minecraft.world.item.BlockItem
            if (r0 != 0) goto L39
            r0 = r5
            boolean r0 = r0 instanceof net.minecraft.world.item.BucketItem
            if (r0 == 0) goto L2b
            r0 = r5
            net.minecraft.world.item.BucketItem r0 = (net.minecraft.world.item.BucketItem) r0
            r6 = r0
            r0 = r6
            net.minecraft.world.level.material.Fluid r0 = r0.getContent()
            net.minecraft.world.level.material.Fluid r1 = net.minecraft.world.level.material.Fluids.EMPTY
            if (r0 != r1) goto L39
        L2b:
            r0 = r5
            boolean r0 = r0 instanceof net.minecraft.world.item.FlintAndSteelItem
            if (r0 != 0) goto L39
            r0 = r5
            boolean r0 = r0 instanceof net.minecraft.world.item.FireChargeItem
            if (r0 == 0) goto L48
        L39:
            r0 = r3
            net.minecraft.world.item.ItemCooldowns r0 = r0.getCooldowns()
            r1 = r4
            boolean r0 = r0.isOnCooldown(r1)
            if (r0 != 0) goto L48
            r0 = 1
            goto L49
        L48:
            r0 = 0
        L49:
            return r0
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.server.network.ServerGamePacketListenerImpl.wasBlockPlacementAttempt(net.minecraft.server.level.ServerPlayer, net.minecraft.world.item.ItemStack):boolean");
    }

    @Override // net.minecraft.network.protocol.game.ServerGamePacketListener
    public void handleUseItemOn(final ServerboundUseItemOnPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.player.level());
        if (!hasClientLoaded()) {
            return;
        }
        ackBlockChangesUpTo(packet.sequence());
        ServerLevel level = this.player.level();
        InteractionHand hand = packet.hand();
        ItemStack itemStack = this.player.getItemInHand(hand);
        if (!itemStack.isItemEnabled(level.enabledFeatures())) {
            return;
        }
        BlockHitResult blockHit = packet.hitResult();
        Vec3 location = blockHit.getLocation();
        BlockPos pos = blockHit.getBlockPos();
        if (!this.player.isWithinBlockInteractionRange(pos, 1.0d)) {
            return;
        }
        Vec3 distance = location.subtract(Vec3.atCenterOf(pos));
        if (Math.abs(distance.x()) >= 1.0000001d || Math.abs(distance.y()) >= 1.0000001d || Math.abs(distance.z()) >= 1.0000001d) {
            LOGGER.warn("Rejecting UseItemOnPacket from {}: Location {} too far away from hit block {}.", new Object[]{this.player.getGameProfile().name(), location, pos});
            return;
        }
        Direction direction = blockHit.getDirection();
        this.player.resetLastActionTime();
        int maxY = level.getMaxY();
        int minY = level.getMinY();
        if (pos.getY() > maxY) {
            this.player.sendBuildLimitMessage(true, maxY);
        } else if (pos.getY() < minY) {
            this.player.sendBuildLimitMessage(false, minY);
        } else {
            SwingAnimation swingAnimation = itemStack.getInteractAnimation();
            if (this.server.isUnderSpawnProtection(level, pos, this.player)) {
                this.player.sendSpawnProtectionMessage(pos);
            } else if (this.awaitingPositionFromClient == null && level.mayInteract(this.player, pos)) {
                InteractionResult interactionResult = this.player.gameMode.useItemOn(this.player, level, itemStack, hand, blockHit);
                if (interactionResult.consumesAction()) {
                    CriteriaTriggers.ANY_BLOCK_USE.trigger(this.player, blockHit.getBlockPos(), itemStack);
                }
                if (direction == Direction.UP && !interactionResult.consumesAction() && pos.getY() >= maxY && wasBlockPlacementAttempt(this.player, itemStack)) {
                    this.player.sendBuildLimitMessage(true, maxY);
                } else if (interactionResult instanceof InteractionResult.Success) {
                    InteractionResult.Success success = (InteractionResult.Success) interactionResult;
                    if (success.shouldSwing()) {
                        this.player.swingAndResetAttackStrength(hand, swingAnimation, success.swingSource() != InteractionResult.SwingSource.PREDICTED);
                    }
                }
                if (!interactionResult.consumesAction() && wasBlockPlacementAttempt(this.player, itemStack)) {
                    if (direction == Direction.UP && pos.getY() >= maxY) {
                        this.player.sendBuildLimitMessage(true, maxY);
                    } else if (direction == Direction.DOWN && pos.getY() <= minY) {
                        this.player.sendBuildLimitMessage(false, minY);
                    }
                } else if (interactionResult instanceof InteractionResult.Success) {
                    InteractionResult.Success success2 = (InteractionResult.Success) interactionResult;
                    if (success2.shouldSwing()) {
                        this.player.swingAndResetAttackStrength(hand, swingAnimation, success2.swingSource() != InteractionResult.SwingSource.PREDICTED);
                    }
                }
            } else {
                this.player.sendBuildLimitMessage(true, maxY);
            }
            send(new ClientboundBlockUpdatePacket(level, pos));
            send(new ClientboundBlockUpdatePacket(level, pos.relative(direction)));
        }
    }

    @Override // net.minecraft.network.protocol.game.ServerGamePacketListener
    public void handleUseItem(final ServerboundUseItemPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.player.level());
        if (!hasClientLoaded()) {
            return;
        }
        ackBlockChangesUpTo(packet.sequence());
        ServerLevel level = this.player.level();
        InteractionHand hand = packet.hand();
        ItemStack itemStack = this.player.getItemInHand(hand);
        this.player.resetLastActionTime();
        if (itemStack.isEmpty() || !itemStack.isItemEnabled(level.enabledFeatures())) {
            return;
        }
        SwingAnimation swingAnimation = itemStack.getInteractAnimation();
        float targetYRot = Mth.wrapDegrees(packet.yRot());
        float targetXRot = Mth.wrapDegrees(packet.xRot());
        if (targetXRot != this.player.getXRot() || targetYRot != this.player.getYRot()) {
            this.player.absSnapRotationTo(targetYRot, targetXRot);
        }
        InteractionResult useResult = this.player.gameMode.useItem(this.player, level, itemStack, hand);
        if (useResult instanceof InteractionResult.Success) {
            InteractionResult.Success success = (InteractionResult.Success) useResult;
            if (success.shouldSwing()) {
                this.player.swingAndResetAttackStrength(hand, swingAnimation, success.swingSource() != InteractionResult.SwingSource.PREDICTED);
            }
        }
    }

    @Override // net.minecraft.network.protocol.game.ServerGamePacketListener
    public void handleTeleportToEntityPacket(final ServerboundTeleportToEntityPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.player.level());
        if (this.player.isSpectator()) {
            for (ServerLevel level : this.server.getAllLevels()) {
                Entity entity = packet.getEntity(level);
                if (entity != null) {
                    this.player.teleportTo(level, entity.getX(), entity.getY(), entity.getZ(), Set.of(), entity.getYRot(), entity.getXRot(), true);
                    return;
                }
            }
        }
    }

    @Override // net.minecraft.network.protocol.game.ServerGamePacketListener
    public void handlePaddleBoat(final ServerboundPaddleBoatPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.player.level());
        Entity vehicle = this.player.getControlledVehicle();
        if (vehicle instanceof AbstractBoat) {
            AbstractBoat boat = (AbstractBoat) vehicle;
            boat.setPaddleState(packet.getLeft(), packet.getRight());
        }
    }

    @Override // net.minecraft.server.network.ServerCommonPacketListenerImpl, net.minecraft.network.PacketListener
    public void onDisconnect(final DisconnectionDetails details) {
        LOGGER.info("{} lost connection: {}", this.player.getPlainTextName(), details.reason().getString());
        removePlayerFromWorld();
        super.onDisconnect(details);
    }

    private void removePlayerFromWorld() {
        this.chatMessageChain.close();
        this.server.invalidateStatus();
        this.server.getPlayerList().broadcastSystemMessage(Component.translatable("multiplayer.player.left", this.player.getDisplayName()).withStyle(ChatFormatting.YELLOW), false);
        this.player.disconnect();
        this.server.getPlayerList().remove(this.player);
        this.player.getTextFilter().leave();
    }

    public void ackBlockChangesUpTo(final int packetSequenceNr) {
        if (packetSequenceNr < 0) {
            throw new IllegalArgumentException("Expected packet sequence nr >= 0");
        }
        this.ackBlockChangesUpTo = Math.max(packetSequenceNr, this.ackBlockChangesUpTo);
    }

    @Override // net.minecraft.network.protocol.game.ServerGamePacketListener
    public void handleSetCarriedItem(final ServerboundSetCarriedItemPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.player.level());
        if (packet.getSlot() < 0 || packet.getSlot() >= Inventory.getSelectionSize()) {
            LOGGER.warn("{} tried to set an invalid carried item", this.player.getPlainTextName());
            return;
        }
        if (this.player.getInventory().getSelectedSlot() != packet.getSlot() && this.player.getUsedItemHand() == InteractionHand.MAIN_HAND) {
            this.player.stopUsingItem();
        }
        this.player.getInventory().setSelectedSlot(packet.getSlot());
        this.player.resetLastActionTime();
    }

    @Override // net.minecraft.network.protocol.game.ServerGamePacketListener
    public void handleChat(final ServerboundChatPacket packet) {
        Optional<LastSeenMessages> unpackedLastSeen = unpackAndApplyLastSeen(packet.lastSeenMessages());
        if (unpackedLastSeen.isEmpty()) {
            return;
        }
        tryHandleChat(packet.message(), false, () -> {
            try {
                PlayerChatMessage signedMessage = getSignedMessage(packet, (LastSeenMessages) unpackedLastSeen.get());
                CompletableFuture<FilteredText> filteredFuture = filterTextPacket(signedMessage.signedContent());
                Component decorated = this.server.getChatDecorator().decorate(this.player, signedMessage.decoratedContent());
                this.chatMessageChain.append(filteredFuture, filtered -> {
                    PlayerChatMessage filteredMessage = signedMessage.withUnsignedContent(decorated).filter(filtered.mask());
                    broadcastChatMessage(filteredMessage);
                });
            } catch (SignedMessageChain.DecodeException e) {
                handleMessageDecodeFailure(e);
            }
        });
    }

    @Override // net.minecraft.network.protocol.game.ServerGamePacketListener
    public void handleChatCommand(final ServerboundChatCommandPacket packet) {
        tryHandleChat(packet.command(), true, () -> {
            performUnsignedChatCommand(packet.command());
            detectCommandRateSpam();
        });
    }

    private void performUnsignedChatCommand(final String command) {
        ParseBox.Result parsed = parseCommand(command);
        if (this.server.enforceSecureProfile() && parsed.signables().requiresSignature()) {
            LOGGER.error("Received unsigned command packet from {}, but the command requires signable arguments: {}", this.player.getGameProfile().name(), command);
            this.player.sendSystemMessage(INVALID_COMMAND_SIGNATURE);
            return;
        }
        Commands.performCommand(this.player.createCommandSourceStack(), parsed, command);
    }

    @Override // net.minecraft.network.protocol.game.ServerGamePacketListener
    public void handleSignedChatCommand(final ServerboundChatCommandSignedPacket packet) {
        Optional<LastSeenMessages> unpackedLastSeen = unpackAndApplyLastSeen(packet.lastSeenMessages());
        if (unpackedLastSeen.isEmpty()) {
            return;
        }
        tryHandleChat(packet.command(), true, () -> {
            performSignedChatCommand(packet, (LastSeenMessages) unpackedLastSeen.get());
            detectCommandRateSpam();
        });
    }

    private void performSignedChatCommand(final ServerboundChatCommandSignedPacket packet, final LastSeenMessages lastSeenMessages) {
        ParseBox.Result command = parseCommand(packet.command());
        try {
            Map<String, PlayerChatMessage> signedArguments = collectSignedArguments(packet, command.signables(), lastSeenMessages);
            CommandSigningContext signingContext = new CommandSigningContext.SignedArguments(signedArguments);
            CommandSourceStack executionContext = this.player.createCommandSourceStack().withSigningContext(signingContext, this.chatMessageChain);
            Commands.performCommand(executionContext, command, packet.command());
        } catch (SignedMessageChain.DecodeException e) {
            handleMessageDecodeFailure(e);
        }
    }

    private void handleMessageDecodeFailure(final SignedMessageChain.DecodeException e) {
        LOGGER.warn("Failed to update secure chat state for {}: '{}'", this.player.getGameProfile().name(), e.getComponent().getString());
        this.player.sendSystemMessage(e.getComponent().copy().withStyle(ChatFormatting.RED));
    }

    private Map<String, PlayerChatMessage> collectSignedArguments(final ServerboundChatCommandSignedPacket packet, final SignableCommand<?> command, final LastSeenMessages lastSeenMessages) throws SignedMessageChain.DecodeException {
        List<ArgumentSignatures.Entry> argumentSignatures = packet.argumentSignatures().entries();
        List<SignableCommand.Argument<?>> arguments = command.arguments();
        if (argumentSignatures.isEmpty()) {
            return collectUnsignedArguments(arguments);
        }
        Object2ObjectOpenHashMap object2ObjectOpenHashMap = new Object2ObjectOpenHashMap();
        for (ArgumentSignatures.Entry clientArgument : argumentSignatures) {
            SignableCommand.Argument<?> expectedArgument = command.getArgument(clientArgument.name());
            if (expectedArgument == null) {
                this.signedMessageDecoder.setChainBroken();
                throw createSignedArgumentMismatchException(packet.command(), argumentSignatures, arguments);
            }
            SignedMessageBody body = new SignedMessageBody(expectedArgument.value(), packet.timeStamp(), packet.salt(), lastSeenMessages);
            object2ObjectOpenHashMap.put(expectedArgument.name(), this.signedMessageDecoder.unpack(clientArgument.signature(), body));
        }
        for (SignableCommand.Argument<?> expectedArgument2 : arguments) {
            if (!object2ObjectOpenHashMap.containsKey(expectedArgument2.name())) {
                throw createSignedArgumentMismatchException(packet.command(), argumentSignatures, arguments);
            }
        }
        return object2ObjectOpenHashMap;
    }

    private Map<String, PlayerChatMessage> collectUnsignedArguments(final List<? extends SignableCommand.Argument<?>> parsedArguments) throws SignedMessageChain.DecodeException {
        Map<String, PlayerChatMessage> arguments = new HashMap<>();
        for (SignableCommand.Argument<?> parsedArgument : parsedArguments) {
            SignedMessageBody body = SignedMessageBody.unsigned(parsedArgument.value());
            arguments.put(parsedArgument.name(), this.signedMessageDecoder.unpack(null, body));
        }
        return arguments;
    }

    private static SignedMessageChain.DecodeException createSignedArgumentMismatchException(final String command, final List<ArgumentSignatures.Entry> clientArguments, final List<? extends SignableCommand.Argument<?>> expectedArguments) {
        String clientNames = (String) clientArguments.stream().map((v0) -> {
            return v0.name();
        }).collect(Collectors.joining(ComponentUtils.DEFAULT_SEPARATOR_TEXT));
        String expectedNames = (String) expectedArguments.stream().map((v0) -> {
            return v0.name();
        }).collect(Collectors.joining(ComponentUtils.DEFAULT_SEPARATOR_TEXT));
        LOGGER.error("Signed command mismatch between server and client ('{}'): got [{}] from client, but expected [{}]", new Object[]{command, clientNames, expectedNames});
        return new SignedMessageChain.DecodeException(INVALID_COMMAND_SIGNATURE);
    }

    private ParseBox.Result parseCommand(final String command) {
        return this.server.getCommands().parseBox().parse(command, ParseContext.of(this.player));
    }

    private void tryHandleChat(final String message, final boolean isCommand, final Runnable chatHandler) {
        if (isChatMessageIllegal(message)) {
            disconnect(Component.translatable("multiplayer.disconnect.illegal_characters"));
        } else if (!isCommand && this.player.getChatVisibility() == ChatVisiblity.HIDDEN) {
            send(new ClientboundSystemChatPacket(Component.translatable("chat.disabled.options").withStyle(ChatFormatting.RED), false));
        } else {
            this.player.resetLastActionTime();
            this.server.execute(chatHandler);
        }
    }

    private Optional<LastSeenMessages> unpackAndApplyLastSeen(final LastSeenMessages.Update update) {
        Optional<LastSeenMessages> of;
        synchronized (this.lastSeenMessages) {
            try {
                LastSeenMessages result = this.lastSeenMessages.applyUpdate(update);
                of = Optional.of(result);
            } catch (LastSeenMessagesValidator.ValidationException e) {
                LOGGER.error("Failed to validate message acknowledgements from {}", this.player.getPlainTextName(), e);
                disconnect(CHAT_VALIDATION_FAILED);
                return Optional.empty();
            }
        }
        return of;
    }

    private static boolean isChatMessageIllegal(final String message) {
        for (int i = 0; i < message.length(); i++) {
            if (!StringUtil.isAllowedChatCharacter(message.charAt(i))) {
                return true;
            }
        }
        return false;
    }

    private PlayerChatMessage getSignedMessage(final ServerboundChatPacket packet, final LastSeenMessages lastSeenMessages) throws SignedMessageChain.DecodeException {
        SignedMessageBody body = new SignedMessageBody(packet.message(), packet.timeStamp(), packet.salt(), lastSeenMessages);
        return this.signedMessageDecoder.unpack(packet.signature().orElse(null), body);
    }

    private void broadcastChatMessage(final PlayerChatMessage message) {
        this.server.getPlayerList().broadcastChatMessage(message, this.player, ChatType.bind(ChatType.CHAT, this.player));
        detectChatRateSpam();
    }

    private void detectRateSpam(final TickThrottler throttler) {
        throttler.increment();
        if (!throttler.isUnderThreshold() && !this.server.getPlayerList().isOp(this.player.nameAndId()) && !this.server.isSingleplayerOwner(this.player.nameAndId())) {
            disconnect(Component.translatable("disconnect.spam"));
        }
    }

    private void detectCommandRateSpam() {
        detectRateSpam(this.commandSpamThrottler);
    }

    private void detectChatRateSpam() {
        detectRateSpam(this.chatSpamThrottler);
    }

    @Override // net.minecraft.network.protocol.game.ServerGamePacketListener
    public void handleChatAck(final ServerboundChatAckPacket packet) {
        synchronized (this.lastSeenMessages) {
            try {
                this.lastSeenMessages.applyOffset(packet.offset());
            } catch (LastSeenMessagesValidator.ValidationException e) {
                LOGGER.error("Failed to validate message acknowledgement offset from {}", this.player.getPlainTextName(), e);
                disconnect(CHAT_VALIDATION_FAILED);
            }
        }
    }

    @Override // net.minecraft.network.protocol.game.ServerGamePacketListener
    public void handlePunch(final ServerboundPunchPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.player.level());
        this.player.resetLastActionTime();
        SwingAnimation swingAnimation = this.player.getItemInHand(InteractionHand.MAIN_HAND).getAttackAnimation();
        this.player.swing(InteractionHand.MAIN_HAND, swingAnimation, false);
        this.player.resetAttackStrengthTicker();
    }

    @Override // net.minecraft.network.protocol.game.ServerGamePacketListener
    public void handlePlayerCommand(final ServerboundPlayerCommandPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.player.level());
        if (!hasClientLoaded()) {
            return;
        }
        this.player.resetLastActionTime();
        switch (packet.getAction()) {
            case START_SPRINTING:
                this.player.setSprinting(true);
                return;
            case STOP_SPRINTING:
                this.player.setSprinting(false);
                return;
            case STOP_SLEEPING:
                if (this.player.isSleeping()) {
                    this.player.stopSleepInBed(false, true);
                    this.awaitingPositionFromClient = this.player.position();
                    return;
                }
                return;
            case START_RIDING_JUMP:
                Entity controlledVehicle = this.player.getControlledVehicle();
                if (controlledVehicle instanceof PlayerRideableJumping) {
                    PlayerRideableJumping vehicle = (PlayerRideableJumping) controlledVehicle;
                    int data = packet.getData();
                    if (vehicle.canJump() && data > 0) {
                        vehicle.handleStartJump(data);
                        return;
                    }
                    return;
                }
                return;
            case STOP_RIDING_JUMP:
                Entity controlledVehicle2 = this.player.getControlledVehicle();
                if (controlledVehicle2 instanceof PlayerRideableJumping) {
                    ((PlayerRideableJumping) controlledVehicle2).handleStopJump();
                    return;
                }
                return;
            case OPEN_INVENTORY:
                Entity vehicle2 = this.player.getVehicle();
                if (vehicle2 instanceof HasCustomInventoryScreen) {
                    HasCustomInventoryScreen vehicleWithInventory = (HasCustomInventoryScreen) vehicle2;
                    vehicleWithInventory.openCustomInventoryScreen(this.player);
                    return;
                }
                return;
            case START_FALL_FLYING:
                if (!this.player.tryToStartFallFlying()) {
                    this.player.stopFallFlying();
                    return;
                }
                return;
            default:
                throw new IllegalArgumentException("Invalid client command!");
        }
    }

    public void sendPlayerChatMessage(final PlayerChatMessage message, final ChatType.Bound chatType) {
        int trackedCount;
        int i = this.nextChatIndex;
        this.nextChatIndex = i + 1;
        send(new ClientboundPlayerChatPacket(i, message.link().sender(), message.link().index(), Optional.ofNullable(message.signature()), message.signedBody().pack(this.messageSignatureCache), Optional.ofNullable(message.unsignedContent()), message.filterMask(), chatType));
        MessageSignature signature = message.signature();
        if (signature == null) {
            return;
        }
        this.messageSignatureCache.push(message.signedBody(), message.signature());
        synchronized (this.lastSeenMessages) {
            this.lastSeenMessages.addPending(signature);
            trackedCount = this.lastSeenMessages.trackedMessagesCount();
        }
        if (trackedCount > 4096) {
            disconnect(Component.translatable("multiplayer.disconnect.too_many_pending_chats"));
        }
    }

    public void sendDisguisedChatMessage(final Component content, final ChatType.Bound chatType) {
        send(new ClientboundDisguisedChatPacket(content, chatType));
    }

    public SocketAddress getRemoteAddress() {
        return this.connection.getRemoteAddress();
    }

    public void switchToConfig() {
        this.waitingForSwitchToConfig = true;
        removePlayerFromWorld();
        send(ClientboundStartConfigurationPacket.INSTANCE);
        this.connection.setupOutboundProtocol(ConfigurationProtocols.CLIENTBOUND);
    }

    @Override // net.minecraft.network.protocol.ping.ServerPingPacketListener
    public void handlePingRequest(final ServerboundPingRequestPacket packet) {
        this.connection.send(new ClientboundPongResponsePacket(packet.getTime()));
    }

    /* JADX WARN: Code restructure failed: missing block: B:27:0x009e, code lost:
        if (r0.isAttackable() == false) goto L34;
     */
    @Override // net.minecraft.network.protocol.game.ServerGamePacketListener
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public void handleAttack(final net.minecraft.network.protocol.game.ServerboundAttackPacket r7) {
        /*
            Method dump skipped, instructions count: 226
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.server.network.ServerGamePacketListenerImpl.handleAttack(net.minecraft.network.protocol.game.ServerboundAttackPacket):void");
    }

    @Override // net.minecraft.network.protocol.game.ServerGamePacketListener
    public void handleInteract(final ServerboundInteractPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.player.level());
        if (!hasClientLoaded()) {
            return;
        }
        ServerLevel level = this.player.level();
        Entity target = level.getEntityOrPart(packet.entityId());
        this.player.resetLastActionTime();
        this.player.setShiftKeyDown(packet.usingSecondaryAction());
        if (target == null || !level.getWorldBorder().isWithinBounds(target.blockPosition())) {
            return;
        }
        AABB targetBounds = target.getBoundingBox();
        if (!this.player.isWithinEntityInteractionRange(targetBounds, 3.0d)) {
            return;
        }
        InteractionHand hand = packet.hand();
        Vec3 location = packet.location();
        ItemStack tool = this.player.getItemInHand(hand);
        if (!tool.isItemEnabled(level.enabledFeatures())) {
            return;
        }
        ItemStack usedItemStack = tool.copy();
        InteractionResult result = this.player.interactOn(target, hand, location);
        if (result instanceof InteractionResult.Success) {
            InteractionResult.Success success = (InteractionResult.Success) result;
            ItemStack awardedForStack = success.wasItemInteraction() ? usedItemStack : ItemStack.EMPTY;
            CriteriaTriggers.PLAYER_INTERACTED_WITH_ENTITY.trigger(this.player, awardedForStack, target);
            if (success.shouldSwing()) {
                SwingAnimation swingAnimation = usedItemStack.getInteractAnimation();
                this.player.swingAndResetAttackStrength(hand, swingAnimation, success.swingSource() != InteractionResult.SwingSource.PREDICTED);
            }
        }
    }

    @Override // net.minecraft.network.protocol.game.ServerGamePacketListener
    public void handleSpectatorAction(final ServerboundSpectatorActionPacket packet) {
        ServerLevel level;
        Entity target;
        PacketUtils.ensureRunningOnSameThread(packet, this, this.player.level());
        if (!hasClientLoaded() || !this.player.isSpectator()) {
            return;
        }
        this.player.resetLastActionTime();
        if (!packet.spectateEntityId().isPresent() || (target = (level = this.player.level()).getEntityOrPart(packet.spectateEntityId().getAsInt())) == null || !level.getWorldBorder().isWithinBounds(target.blockPosition()) || !this.player.isWithinEntityInteractionRange(target.getBoundingBox(), 3.0d) || !target.isPickable()) {
            return;
        }
        this.player.setCamera(target);
    }

    @Override // net.minecraft.network.protocol.game.ServerGamePacketListener
    public void handleClientCommand(final ServerboundClientCommandPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.player.level());
        this.player.resetLastActionTime();
        ServerboundClientCommandPacket.Action action = packet.getAction();
        switch (action) {
            case PERFORM_RESPAWN:
                if (this.player.wonGame) {
                    this.player.wonGame = false;
                    this.player = this.server.getPlayerList().respawn(this.player, true, Entity.RemovalReason.CHANGED_DIMENSION);
                    resetPosition();
                    restartClientLoadTimerAfterRespawn();
                    CriteriaTriggers.CHANGED_DIMENSION.trigger(this.player, Level.END, Level.OVERWORLD);
                    return;
                } else if (this.player.getHealth() > 0.0f) {
                    return;
                } else {
                    this.player = this.server.getPlayerList().respawn(this.player, false, Entity.RemovalReason.KILLED);
                    resetPosition();
                    restartClientLoadTimerAfterRespawn();
                    if (this.server.isHardcore()) {
                        this.player.setGameMode(GameType.SPECTATOR);
                        return;
                    }
                    return;
                }
            case REQUEST_STATS:
                this.player.getStats().sendStats(this.player);
                return;
            case REQUEST_GAMERULE_VALUES:
                sendGameRuleValues();
                return;
            default:
                return;
        }
    }

    private void sendGameRuleValues() {
        if (!this.player.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER)) {
            LOGGER.warn("Player {} tried to request game rule values without required permissions", this.player.getGameProfile().name());
            return;
        }
        GameRules gameRules = this.player.level().getGameRules();
        Map<ResourceKey<GameRule<?>>, String> values = new HashMap<>();
        gameRules.availableRules().forEach(rule -> {
            addGameRuleValue(gameRules, values, rule);
        });
        send(new ClientboundGameRuleValuesPacket(values));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static <T> void addGameRuleValue(final GameRules gameRules, final Map<ResourceKey<GameRule<?>>, String> values, final GameRule<T> rule) {
        BuiltInRegistries.GAME_RULE.getResourceKey(rule).ifPresent(key -> {
            values.put(key, rule.serialize(gameRules.get(rule)));
        });
    }

    @Override // net.minecraft.network.protocol.game.ServerGamePacketListener
    public void handleContainerClose(final ServerboundContainerClosePacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.player.level());
        this.player.doCloseContainer();
    }

    @Override // net.minecraft.network.protocol.game.ServerGamePacketListener
    public void handleContainerClick(final ServerboundContainerClickPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.player.level());
        this.player.resetLastActionTime();
        if (this.player.containerMenu.containerId != packet.containerId()) {
            return;
        }
        if (this.player.isSpectator() || this.player.isDeadOrDying()) {
            this.player.containerMenu.sendAllDataToRemote();
        } else if (!this.player.containerMenu.stillValid(this.player)) {
            LOGGER.debug("Player {} interacted with invalid menu {}", this.player, this.player.containerMenu);
        } else {
            int slotIndex = packet.slotNum();
            if (!this.player.containerMenu.isValidSlotIndex(slotIndex)) {
                LOGGER.debug("Player {} clicked invalid slot index: {}, available slots: {}", new Object[]{this.player.getPlainTextName(), Integer.valueOf(slotIndex), Integer.valueOf(this.player.containerMenu.slots.size())});
                return;
            }
            boolean fullResyncNeeded = packet.stateId() != this.player.containerMenu.getStateId();
            this.player.containerMenu.suppressRemoteUpdates();
            this.player.containerMenu.clicked(slotIndex, packet.buttonNum(), packet.containerInput(), this.player);
            ObjectIterator it = Int2ObjectMaps.fastIterable(packet.changedSlots()).iterator();
            while (it.hasNext()) {
                Int2ObjectMap.Entry<HashedStack> e = (Int2ObjectMap.Entry) it.next();
                this.player.containerMenu.setRemoteSlotUnsafe(e.getIntKey(), (HashedStack) e.getValue());
            }
            this.player.containerMenu.setRemoteCarried(packet.carriedItem());
            this.player.containerMenu.resumeRemoteUpdates();
            if (fullResyncNeeded) {
                this.player.containerMenu.broadcastFullState();
            } else {
                this.player.containerMenu.broadcastChanges();
            }
        }
    }

    /* JADX WARN: Type inference failed for: r0v33, types: [net.minecraft.world.item.crafting.Recipe] */
    @Override // net.minecraft.network.protocol.game.ServerGamePacketListener
    public void handlePlaceRecipe(final ServerboundPlaceRecipePacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.player.level());
        this.player.resetLastActionTime();
        if (this.player.isSpectator() || this.player.containerMenu.containerId != packet.containerId()) {
            return;
        }
        if (!this.player.containerMenu.stillValid(this.player)) {
            LOGGER.debug("Player {} interacted with invalid menu {}", this.player, this.player.containerMenu);
            return;
        }
        RecipeManager.ServerDisplayInfo displayInfo = this.server.getRecipeManager().getRecipeFromDisplay(packet.recipe());
        if (displayInfo == null) {
            return;
        }
        RecipeHolder<?> recipe = displayInfo.parent();
        if (!this.player.getRecipeBook().contains(recipe.id())) {
            return;
        }
        AbstractContainerMenu abstractContainerMenu = this.player.containerMenu;
        if (abstractContainerMenu instanceof RecipeBookMenu) {
            RecipeBookMenu recipeBookMenu = (RecipeBookMenu) abstractContainerMenu;
            if (recipe.value().placementInfo().isImpossibleToPlace()) {
                LOGGER.debug("Player {} tried to place impossible recipe {}", this.player, recipe.id().identifier());
                return;
            }
            RecipeBookMenu.PostPlaceAction postPlaceAction = recipeBookMenu.handlePlacement(packet.useMaxItems(), this.player.isCreative(), recipe, this.player.level(), this.player.getInventory());
            if (postPlaceAction == RecipeBookMenu.PostPlaceAction.PLACE_GHOST_RECIPE) {
                send(new ClientboundPlaceGhostRecipePacket(this.player.containerMenu.containerId, displayInfo.display().display()));
            }
        }
    }

    @Override // net.minecraft.network.protocol.game.ServerGamePacketListener
    public void handleContainerButtonClick(final ServerboundContainerButtonClickPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.player.level());
        this.player.resetLastActionTime();
        if (this.player.containerMenu.containerId != packet.containerId() || this.player.isSpectator()) {
            return;
        }
        if (!this.player.containerMenu.stillValid(this.player)) {
            LOGGER.debug("Player {} interacted with invalid menu {}", this.player, this.player.containerMenu);
            return;
        }
        boolean clickAccepted = this.player.containerMenu.clickMenuButton(this.player, packet.buttonId());
        if (clickAccepted) {
            this.player.containerMenu.broadcastChanges();
        }
    }

    @Override // net.minecraft.network.protocol.game.ServerGamePacketListener
    public void handleSetCreativeModeSlot(final ServerboundSetCreativeModeSlotPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.player.level());
        if (this.player.hasInfiniteMaterials()) {
            boolean drop = packet.slotNum() < 0;
            ItemStack itemStack = packet.itemStack();
            if (!itemStack.isItemEnabled(this.player.level().enabledFeatures())) {
                return;
            }
            boolean validSlot = packet.slotNum() >= 1 && packet.slotNum() <= 45;
            boolean validData = itemStack.isEmpty() || itemStack.getCount() <= itemStack.getMaxStackSize();
            if (validSlot && validData) {
                this.player.inventoryMenu.getSlot(packet.slotNum()).setByPlayer(itemStack);
                this.player.inventoryMenu.setRemoteSlot(packet.slotNum(), itemStack);
                this.player.inventoryMenu.broadcastChanges();
            } else if (drop && validData) {
                if (this.dropSpamThrottler.isUnderThreshold()) {
                    this.dropSpamThrottler.increment();
                    this.player.drop(itemStack, true, Prediction.PREDICTED);
                    return;
                }
                LOGGER.warn("Player {} was dropping items too fast in creative mode, ignoring.", this.player.getPlainTextName());
            }
        }
    }

    @Override // net.minecraft.network.protocol.game.ServerGamePacketListener
    public void handleSignUpdate(final ServerboundSignUpdatePacket packet) {
        List<String> lines = (List) packet.lines().stream().map(ChatFormatting::stripFormatting).collect(Collectors.toList());
        filterTextPacket(lines).thenAcceptAsync(filteredLines -> {
            updateSignText(packet, filteredLines);
        }, (Executor) this.server);
    }

    private void updateSignText(final ServerboundSignUpdatePacket packet, final List<FilteredText> lines) {
        this.player.resetLastActionTime();
        ServerLevel level = this.player.level();
        BlockPos pos = packet.pos();
        if (level.hasChunkAt(pos)) {
            BlockEntity blockEntity = level.getBlockEntity(pos);
            if (!(blockEntity instanceof SignBlockEntity)) {
                return;
            }
            SignBlockEntity sign = (SignBlockEntity) blockEntity;
            sign.updateSignText(this.player, packet.slot(), lines);
        }
    }

    @Override // net.minecraft.network.protocol.game.ServerGamePacketListener
    public void handlePlayerAbilities(final ServerboundPlayerAbilitiesPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.player.level());
        this.player.getAbilities().flying = packet.isFlying() && this.player.getAbilities().mayfly;
    }

    @Override // net.minecraft.network.protocol.common.ServerCommonPacketListener
    public void handleClientInformation(final ServerboundClientInformationPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.player.level());
        boolean wasHatShown = this.player.isModelPartShown(PlayerModelPart.HAT);
        this.player.updateOptions(packet.information());
        if (this.player.isModelPartShown(PlayerModelPart.HAT) != wasHatShown) {
            this.server.getPlayerList().broadcastAll(new ClientboundPlayerInfoUpdatePacket(ClientboundPlayerInfoUpdatePacket.Action.UPDATE_HAT, this.player));
        }
    }

    @Override // net.minecraft.network.protocol.game.ServerGamePacketListener
    public void handleChangeDifficulty(final ServerboundChangeDifficultyPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.player.level());
        if (!this.player.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER) && !isSingleplayerOwner()) {
            LOGGER.warn("Player {} tried to change difficulty to {} without required permissions", this.player.getGameProfile().name(), packet.difficulty().getDisplayName());
        } else {
            this.server.setDifficulty(packet.difficulty(), false);
        }
    }

    @Override // net.minecraft.network.protocol.game.ServerGamePacketListener
    public void handleChangeGameMode(final ServerboundChangeGameModePacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.player.level());
        if (!GameModeCommand.PERMISSION_CHECK.check(this.player.permissions())) {
            LOGGER.warn("Player {} tried to change game mode to {} without required permissions", this.player.getGameProfile().name(), packet.mode().getShortDisplayName().getString());
        } else {
            GameModeCommand.setGameMode(this.player, packet.mode());
        }
    }

    @Override // net.minecraft.network.protocol.game.ServerGamePacketListener
    public void handleLockDifficulty(final ServerboundLockDifficultyPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.player.level());
        if (!this.player.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER) && !isSingleplayerOwner()) {
            return;
        }
        this.server.setDifficultyLocked(packet.isLocked());
    }

    @Override // net.minecraft.network.protocol.game.ServerGamePacketListener
    public void handleChatSessionUpdate(final ServerboundChatSessionUpdatePacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.player.level());
        RemoteChatSession.Data newChatSession = packet.chatSession();
        ProfilePublicKey.Data oldProfileKey = this.chatSession != null ? this.chatSession.profilePublicKey().data() : null;
        ProfilePublicKey.Data newProfileKey = newChatSession.profilePublicKey();
        if (Objects.equals(oldProfileKey, newProfileKey)) {
            return;
        }
        if (oldProfileKey != null && newProfileKey.expiresAt().isBefore(oldProfileKey.expiresAt())) {
            disconnect(ProfilePublicKey.EXPIRED_PROFILE_PUBLIC_KEY);
            return;
        }
        try {
            SignatureValidator profileKeySignatureValidator = this.server.services().profileKeySignatureValidator();
            if (profileKeySignatureValidator == null) {
                LOGGER.warn("Ignoring chat session from {} due to missing Services public key", this.player.getGameProfile().name());
            } else {
                resetPlayerChatState(newChatSession.validate(this.player.getGameProfile(), profileKeySignatureValidator));
            }
        } catch (ProfilePublicKey.ValidationException e) {
            LOGGER.error("Failed to validate profile key", e);
            disconnect(e.getComponent());
        }
    }

    @Override // net.minecraft.network.protocol.game.ServerGamePacketListener
    public void handleConfigurationAcknowledged(final ServerboundConfigurationAcknowledgedPacket packet) {
        if (!this.waitingForSwitchToConfig) {
            throw new IllegalStateException("Client acknowledged config, but none was requested");
        }
        this.connection.setupInboundProtocol(ConfigurationProtocols.SERVERBOUND, new ServerConfigurationPacketListenerImpl(this.server, this.connection, createCookie(this.player.clientInformation())));
    }

    @Override // net.minecraft.network.protocol.game.ServerGamePacketListener
    public void handleChunkBatchReceived(final ServerboundChunkBatchReceivedPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.player.level());
        this.chunkSender.onChunkBatchReceivedByClient(packet.desiredChunksPerTick());
    }

    @Override // net.minecraft.network.protocol.game.ServerGamePacketListener
    public void handleDebugSubscriptionRequest(final ServerboundDebugSubscriptionRequestPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.player.level());
        this.player.requestDebugSubscriptions(packet.subscriptions());
    }

    private void resetPlayerChatState(final RemoteChatSession chatSession) {
        this.chatSession = chatSession;
        this.signedMessageDecoder = chatSession.createMessageDecoder(this.player.getUUID());
        this.chatMessageChain.append(() -> {
            this.player.setChatSession(chatSession);
            this.server.getPlayerList().broadcastAll(new ClientboundPlayerInfoUpdatePacket(EnumSet.of(ClientboundPlayerInfoUpdatePacket.Action.INITIALIZE_CHAT), List.of(this.player)));
        });
    }

    @Override // net.minecraft.server.network.ServerCommonPacketListenerImpl, net.minecraft.network.protocol.common.ServerCommonPacketListener
    public void handleCustomPayload(final ServerboundCustomPayloadPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.server.packetProcessor());
        super.handleCustomPayload(packet);
    }

    @Override // net.minecraft.network.protocol.game.ServerGamePacketListener
    public void handleClientTickEnd(final ServerboundClientTickEndPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.player.level());
        if (!this.receivedMovementThisTick) {
            this.player.setKnownMovement(Vec3.ZERO);
        }
        this.receivedMovementThisTick = false;
        this.receivedPositionThisTick = false;
    }

    private void handlePlayerKnownMovement(final Vec3 movement) {
        if (movement.lengthSqr() > 9.999999747378752E-6d) {
            this.player.resetLastActionTime();
        }
        this.player.setKnownMovement(movement);
        this.receivedMovementThisTick = true;
    }

    @Override // net.minecraft.network.protocol.game.GameProtocols.Context
    public boolean hasInfiniteMaterials() {
        return this.player.hasInfiniteMaterials();
    }

    @Override // net.minecraft.network.protocol.game.GameProtocols.Context
    public boolean canUseCommandBlocks() {
        return this.player.canUseGameMasterBlocks();
    }

    @Override // net.minecraft.server.network.ServerPlayerConnection
    public ServerPlayer getPlayer() {
        return this.player;
    }

    public boolean hasClientLoaded() {
        return !this.waitingForRespawn && this.clientLoadedTimeoutTimer <= 0;
    }

    public void tickClientLoadTimeout() {
        if (this.clientLoadedTimeoutTimer > 0) {
            this.clientLoadedTimeoutTimer--;
        }
    }

    private void markClientLoaded() {
        this.clientLoadedTimeoutTimer = 0;
    }

    public void markClientUnloadedAfterDeath() {
        this.waitingForRespawn = true;
    }

    private void restartClientLoadTimerAfterRespawn() {
        this.waitingForRespawn = false;
        this.clientLoadedTimeoutTimer = 60;
    }
}
