package net.minecraft.client.multiplayer;

import com.google.common.hash.HashCode;
import com.mojang.authlib.GameProfile;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import java.lang.ref.WeakReference;
import java.time.Instant;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.client.ClientClockManager;
import net.minecraft.client.ClientRecipeBook;
import net.minecraft.client.DebugQueryHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.components.PopupScreen;
import net.minecraft.client.gui.components.toasts.RecipeToast;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.WinScreen;
import net.minecraft.client.gui.screens.achievement.StatsScreen;
import net.minecraft.client.gui.screens.dialog.DialogConnectionAccess;
import net.minecraft.client.gui.screens.inventory.BookViewScreen;
import net.minecraft.client.gui.screens.inventory.CommandBlockEditScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.HorseInventoryScreen;
import net.minecraft.client.gui.screens.inventory.NautilusInventoryScreen;
import net.minecraft.client.gui.screens.inventory.TestInstanceBlockEditScreen;
import net.minecraft.client.gui.screens.multiplayer.ServerReconfigScreen;
import net.minecraft.client.gui.screens.options.HasDifficultyReaction;
import net.minecraft.client.gui.screens.options.InWorldGameRulesScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeUpdateListener;
import net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ItemPickupParticle;
import net.minecraft.client.player.ItemActivation;
import net.minecraft.client.player.KeyboardInput;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.extract.TransientBlock;
import net.minecraft.client.resources.sounds.BeeAggressiveSoundInstance;
import net.minecraft.client.resources.sounds.BeeFlyingSoundInstance;
import net.minecraft.client.resources.sounds.BeeSoundInstance;
import net.minecraft.client.resources.sounds.GuardianAttackSoundInstance;
import net.minecraft.client.resources.sounds.MinecartSoundInstance;
import net.minecraft.client.resources.sounds.SnifferSoundInstance;
import net.minecraft.client.waypoints.ClientWaypointManager;
import net.minecraft.commands.SuggestionBox;
import net.minecraft.commands.arguments.ArgumentSignatures;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.PositionAndRotation;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.SectionPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.Connection;
import net.minecraft.network.HashedPatchMap;
import net.minecraft.network.TickablePacketListener;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.LastSeenMessagesTracker;
import net.minecraft.network.chat.LocalChatSession;
import net.minecraft.network.chat.MessageSignature;
import net.minecraft.network.chat.MessageSignatureCache;
import net.minecraft.network.chat.PlayerChatMessage;
import net.minecraft.network.chat.RemoteChatSession;
import net.minecraft.network.chat.SignableCommand;
import net.minecraft.network.chat.SignedMessageBody;
import net.minecraft.network.chat.SignedMessageChain;
import net.minecraft.network.chat.SignedMessageLink;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketUtils;
import net.minecraft.network.protocol.common.ClientboundUpdateTagsPacket;
import net.minecraft.network.protocol.common.ServerboundClientInformationPacket;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.configuration.ConfigurationProtocols;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityMotionPacket;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundAddTransientBlockPacket;
import net.minecraft.network.protocol.game.ClientboundAnimatePacket;
import net.minecraft.network.protocol.game.ClientboundAwardStatsPacket;
import net.minecraft.network.protocol.game.ClientboundBlockChangedAckPacket;
import net.minecraft.network.protocol.game.ClientboundBlockDestructionPacket;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.network.protocol.game.ClientboundBlockEventPacket;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundBossEventPacket;
import net.minecraft.network.protocol.game.ClientboundBundlePacket;
import net.minecraft.network.protocol.game.ClientboundChangeDifficultyPacket;
import net.minecraft.network.protocol.game.ClientboundChunkBatchFinishedPacket;
import net.minecraft.network.protocol.game.ClientboundChunkBatchStartPacket;
import net.minecraft.network.protocol.game.ClientboundChunksBiomesPacket;
import net.minecraft.network.protocol.game.ClientboundClearTitlesPacket;
import net.minecraft.network.protocol.game.ClientboundCommandSuggestionsPacket;
import net.minecraft.network.protocol.game.ClientboundContainerClosePacket;
import net.minecraft.network.protocol.game.ClientboundContainerSetContentPacket;
import net.minecraft.network.protocol.game.ClientboundContainerSetDataPacket;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.network.protocol.game.ClientboundCooldownPacket;
import net.minecraft.network.protocol.game.ClientboundCustomChatCompletionsPacket;
import net.minecraft.network.protocol.game.ClientboundDamageEventPacket;
import net.minecraft.network.protocol.game.ClientboundDebugBlockValuePacket;
import net.minecraft.network.protocol.game.ClientboundDebugChunkValuePacket;
import net.minecraft.network.protocol.game.ClientboundDebugEntityValuePacket;
import net.minecraft.network.protocol.game.ClientboundDebugEventPacket;
import net.minecraft.network.protocol.game.ClientboundDebugSamplePacket;
import net.minecraft.network.protocol.game.ClientboundDeleteChatPacket;
import net.minecraft.network.protocol.game.ClientboundDisguisedChatPacket;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import net.minecraft.network.protocol.game.ClientboundEntityPositionSyncPacket;
import net.minecraft.network.protocol.game.ClientboundExplodePacket;
import net.minecraft.network.protocol.game.ClientboundForgetLevelChunkPacket;
import net.minecraft.network.protocol.game.ClientboundGameEventPacket;
import net.minecraft.network.protocol.game.ClientboundGameRuleValuesPacket;
import net.minecraft.network.protocol.game.ClientboundGameTestHighlightPosPacket;
import net.minecraft.network.protocol.game.ClientboundHurtAnimationPacket;
import net.minecraft.network.protocol.game.ClientboundInitializeBorderPacket;
import net.minecraft.network.protocol.game.ClientboundLevelChunkWithLightPacket;
import net.minecraft.network.protocol.game.ClientboundLevelEventPacket;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.network.protocol.game.ClientboundLightUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundLightUpdatePacketData;
import net.minecraft.network.protocol.game.ClientboundLoginPacket;
import net.minecraft.network.protocol.game.ClientboundLowDiskSpaceWarningPacket;
import net.minecraft.network.protocol.game.ClientboundMapItemDataPacket;
import net.minecraft.network.protocol.game.ClientboundMerchantOffersPacket;
import net.minecraft.network.protocol.game.ClientboundMountScreenOpenPacket;
import net.minecraft.network.protocol.game.ClientboundMoveEntityPacket;
import net.minecraft.network.protocol.game.ClientboundMoveMinecartPacket;
import net.minecraft.network.protocol.game.ClientboundMoveVehiclePacket;
import net.minecraft.network.protocol.game.ClientboundOpenBookPacket;
import net.minecraft.network.protocol.game.ClientboundOpenScreenPacket;
import net.minecraft.network.protocol.game.ClientboundOpenSignEditorPacket;
import net.minecraft.network.protocol.game.ClientboundPlaceGhostRecipePacket;
import net.minecraft.network.protocol.game.ClientboundPlayerAbilitiesPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerChatPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerCombatEndPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerCombatEnterPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerCombatKillPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoRemovePacket;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundPlayerLookAtPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerRotationPacket;
import net.minecraft.network.protocol.game.ClientboundProjectilePowerPacket;
import net.minecraft.network.protocol.game.ClientboundRecipeBookAddPacket;
import net.minecraft.network.protocol.game.ClientboundRecipeBookRemovePacket;
import net.minecraft.network.protocol.game.ClientboundRecipeBookSettingsPacket;
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket;
import net.minecraft.network.protocol.game.ClientboundRemoveMobEffectPacket;
import net.minecraft.network.protocol.game.ClientboundResetScorePacket;
import net.minecraft.network.protocol.game.ClientboundRespawnPacket;
import net.minecraft.network.protocol.game.ClientboundRotateHeadPacket;
import net.minecraft.network.protocol.game.ClientboundSectionBlocksUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundSelectAdvancementsTabPacket;
import net.minecraft.network.protocol.game.ClientboundServerDataPacket;
import net.minecraft.network.protocol.game.ClientboundSetActionBarTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetBorderCenterPacket;
import net.minecraft.network.protocol.game.ClientboundSetBorderLerpSizePacket;
import net.minecraft.network.protocol.game.ClientboundSetBorderSizePacket;
import net.minecraft.network.protocol.game.ClientboundSetBorderWarningDelayPacket;
import net.minecraft.network.protocol.game.ClientboundSetBorderWarningDistancePacket;
import net.minecraft.network.protocol.game.ClientboundSetCameraPacket;
import net.minecraft.network.protocol.game.ClientboundSetChunkCacheCenterPacket;
import net.minecraft.network.protocol.game.ClientboundSetChunkCacheRadiusPacket;
import net.minecraft.network.protocol.game.ClientboundSetCursorItemPacket;
import net.minecraft.network.protocol.game.ClientboundSetDefaultSpawnPositionPacket;
import net.minecraft.network.protocol.game.ClientboundSetDisplayObjectivePacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityLinkPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.network.protocol.game.ClientboundSetEquipmentPacket;
import net.minecraft.network.protocol.game.ClientboundSetExperiencePacket;
import net.minecraft.network.protocol.game.ClientboundSetHealthPacket;
import net.minecraft.network.protocol.game.ClientboundSetHeldSlotPacket;
import net.minecraft.network.protocol.game.ClientboundSetObjectivePacket;
import net.minecraft.network.protocol.game.ClientboundSetPassengersPacket;
import net.minecraft.network.protocol.game.ClientboundSetPlayerInventoryPacket;
import net.minecraft.network.protocol.game.ClientboundSetPlayerTeamPacket;
import net.minecraft.network.protocol.game.ClientboundSetScorePacket;
import net.minecraft.network.protocol.game.ClientboundSetSimulationDistancePacket;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTimePacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.network.protocol.game.ClientboundSoundEntityPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.network.protocol.game.ClientboundStartConfigurationPacket;
import net.minecraft.network.protocol.game.ClientboundStopSoundPacket;
import net.minecraft.network.protocol.game.ClientboundSwingAnimationPacket;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.network.protocol.game.ClientboundTabListPacket;
import net.minecraft.network.protocol.game.ClientboundTagQueryPacket;
import net.minecraft.network.protocol.game.ClientboundTakeItemEntityPacket;
import net.minecraft.network.protocol.game.ClientboundTeleportEntityPacket;
import net.minecraft.network.protocol.game.ClientboundTestInstanceBlockStatus;
import net.minecraft.network.protocol.game.ClientboundTickingStatePacket;
import net.minecraft.network.protocol.game.ClientboundTickingStepPacket;
import net.minecraft.network.protocol.game.ClientboundTrackedWaypointPacket;
import net.minecraft.network.protocol.game.ClientboundUpdateAdvancementsPacket;
import net.minecraft.network.protocol.game.ClientboundUpdateAttributesPacket;
import net.minecraft.network.protocol.game.ClientboundUpdateMobEffectPacket;
import net.minecraft.network.protocol.game.ClientboundUpdateRecipesPacket;
import net.minecraft.network.protocol.game.CommonPlayerSpawnInfo;
import net.minecraft.network.protocol.game.ServerboundAcceptTeleportationPacket;
import net.minecraft.network.protocol.game.ServerboundChatAckPacket;
import net.minecraft.network.protocol.game.ServerboundChatCommandPacket;
import net.minecraft.network.protocol.game.ServerboundChatCommandSignedPacket;
import net.minecraft.network.protocol.game.ServerboundChatPacket;
import net.minecraft.network.protocol.game.ServerboundChatSessionUpdatePacket;
import net.minecraft.network.protocol.game.ServerboundChunkBatchReceivedPacket;
import net.minecraft.network.protocol.game.ServerboundClientCommandPacket;
import net.minecraft.network.protocol.game.ServerboundConfigurationAcknowledgedPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.network.protocol.game.ServerboundMoveVehiclePacket;
import net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket;
import net.minecraft.network.protocol.game.VecDeltaCodec;
import net.minecraft.network.protocol.ping.ClientboundPongResponsePacket;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stat;
import net.minecraft.stats.StatsCounter;
import net.minecraft.tags.TagNetworkSerialization;
import net.minecraft.util.CommonLinks;
import net.minecraft.util.HashOps;
import net.minecraft.util.Mth;
import net.minecraft.util.ProblemReporter;
import net.minecraft.util.RandomSource;
import net.minecraft.util.SignatureValidator;
import net.minecraft.util.Util;
import net.minecraft.util.crypto.SigningCryptoUtils;
import net.minecraft.util.debug.DebugValueAccess;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.TickRateManager;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntitySpawnRequest;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PositionMoveRotation;
import net.minecraft.world.entity.PositionPath;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.animal.bee.Bee;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.animal.nautilus.AbstractNautilus;
import net.minecraft.world.entity.animal.sniffer.Sniffer;
import net.minecraft.world.entity.decoration.Cushion;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Guardian;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.ProfileKeyPair;
import net.minecraft.world.entity.player.ProfilePublicKey;
import net.minecraft.world.entity.projectile.hurtingprojectile.AbstractHurtingProjectile;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.entity.vehicle.minecart.MinecartBehavior;
import net.minecraft.world.entity.vehicle.minecart.NewMinecartBehavior;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.AbstractMountInventoryMenu;
import net.minecraft.world.inventory.HorseInventoryMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.inventory.NautilusInventoryMenu;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeAccess;
import net.minecraft.world.item.crafting.SelectableRecipe;
import net.minecraft.world.item.crafting.display.RecipeDisplayId;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.CommandBlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.chunk.DataLayer;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.ScoreAccess;
import net.minecraft.world.scores.ScoreHolder;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/client/multiplayer/ClientPacketListener.class */
public class ClientPacketListener extends ClientCommonPacketListenerImpl implements ClientGamePacketListener, TickablePacketListener {
    private static final int PENDING_OFFSET_THRESHOLD = 64;
    public static final int TELEPORT_INTERPOLATION_THRESHOLD = 64;
    private final GameProfile localGameProfile;
    private ClientLevel level;
    private ClientLevel.ClientLevelData levelData;
    private final Map<UUID, PlayerInfo> playerInfoMap;
    private final Set<PlayerInfo> listedPlayers;
    private final ClientAdvancements advancements;
    private final ClientSuggestionContext suggestionsProvider;
    private final ClientSuggestionContext restrictedSuggestionsProvider;
    private final DebugQueryHandler debugQueryHandler;
    private int serverChunkRadius;
    private int serverSimulationDistance;
    private final RandomSource random;
    private ClientRecipeContainer recipes;
    private Set<ResourceKey<Level>> levels;
    private final RegistryAccess.Frozen registryAccess;
    private final FeatureFlagSet enabledFeatures;
    private final HashedPatchMap.HashGenerator decoratedHashOpsGenerator;
    private OptionalInt removedPlayerVehicleId;
    private LocalChatSession chatSession;
    private SignedMessageChain.Encoder signedMessageEncoder;
    private int nextChatIndex;
    private LastSeenMessagesTracker lastSeenMessages;
    private MessageSignatureCache messageSignatureCache;
    private CompletableFuture<Optional<ProfileKeyPair>> keyPairFuture;
    private ClientInformation remoteClientInformation;
    private final ChunkBatchSizeCalculator chunkBatchSizeCalculator;
    private final PingDebugMonitor pingDebugMonitor;
    private final ClientDebugSubscriber debugSubscriber;
    private LevelLoadTracker levelLoadTracker;
    private boolean serverEnforcesSecureChat;
    private boolean onlineMode;
    private volatile boolean closed;
    private final Scoreboard scoreboard;
    private final ClientWaypointManager waypointManager;
    private final ClientClockManager clockManager;
    private final SessionSearchTrees searchTrees;
    private final List<WeakReference<CacheSlot<?, ?>>> cacheSlots;
    private boolean clientLoaded;
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Component UNSECURE_SERVER_TOAST_TITLE = Component.translatable("multiplayer.unsecureserver.toast.title");
    private static final Component UNSERURE_SERVER_TOAST = Component.translatable("multiplayer.unsecureserver.toast");
    private static final Component INVALID_PACKET = Component.translatable("multiplayer.disconnect.invalid_packet");
    private static final Component RECONFIGURE_SCREEN_MESSAGE = Component.translatable("connect.reconfiguring");
    private static final Component BAD_CHAT_INDEX = Component.translatable("multiplayer.disconnect.bad_chat_index");
    private static final Component COMMAND_SEND_CONFIRM_TITLE = Component.translatable("multiplayer.confirm_command.title");
    private static final Component BUTTON_RUN_COMMAND = Component.translatable("multiplayer.confirm_command.run_command");
    private static final Component BUTTON_SUGGEST_COMMAND = Component.translatable("multiplayer.confirm_command.suggest_command");
    private static final EntitySpawnRequest ENTITY_SPAWN_REQUEST = new EntitySpawnRequest(EntitySpawnReason.LOAD, true);

    public ClientPacketListener(final Minecraft minecraft, final Connection connection, final CommonListenerCookie cookie) {
        super(minecraft, connection, cookie);
        this.playerInfoMap = new HashMap();
        this.listedPlayers = new ReferenceOpenHashSet();
        this.debugQueryHandler = new DebugQueryHandler(this);
        this.serverChunkRadius = 3;
        this.serverSimulationDistance = 3;
        this.random = RandomSource.createThreadSafe();
        this.recipes = new ClientRecipeContainer(Map.of(), SelectableRecipe.SingleInputSet.empty());
        this.removedPlayerVehicleId = OptionalInt.empty();
        this.signedMessageEncoder = SignedMessageChain.Encoder.UNSIGNED;
        this.lastSeenMessages = new LastSeenMessagesTracker(20);
        this.messageSignatureCache = MessageSignatureCache.createDefault();
        this.chunkBatchSizeCalculator = new ChunkBatchSizeCalculator();
        this.scoreboard = new Scoreboard();
        this.waypointManager = new ClientWaypointManager();
        this.searchTrees = new SessionSearchTrees();
        this.cacheSlots = new ArrayList();
        this.localGameProfile = cookie.localGameProfile();
        this.registryAccess = cookie.receivedRegistries();
        RegistryOps<HashCode> hashOps = this.registryAccess.createSerializationContext(HashOps.CRC32C_INSTANCE);
        this.decoratedHashOpsGenerator = component -> {
            return Integer.valueOf(((HashCode) component.encodeValue(hashOps).getOrThrow(msg -> {
                return new IllegalArgumentException("Failed to hash " + String.valueOf(component) + ": " + msg);
            })).asInt());
        };
        this.enabledFeatures = cookie.enabledFeatures();
        this.advancements = new ClientAdvancements(minecraft, this.telemetryManager);
        PermissionSet playerPermissions = permission -> {
            LocalPlayer player = minecraft.player;
            return player != null && player.permissions().hasPermission(permission);
        };
        this.suggestionsProvider = new ClientSuggestionContext(this, minecraft, playerPermissions.union(SuggestionBox.ALLOW_RESTRICTED_COMMANDS));
        this.restrictedSuggestionsProvider = new ClientSuggestionContext(this, minecraft, PermissionSet.NO_PERMISSIONS);
        this.pingDebugMonitor = new PingDebugMonitor(this, minecraft.getDebugOverlay().getPingLogger());
        this.debugSubscriber = new ClientDebugSubscriber(this, minecraft.getDebugOverlay());
        if (cookie.chatState() != null) {
            minecraft.gui.hud.getChat().restoreState(cookie.chatState());
        }
        this.levelLoadTracker = cookie.levelLoadTracker();
        this.clockManager = new ClientClockManager();
    }

    public SuggestionContext getSuggestionsProvider() {
        return this.suggestionsProvider;
    }

    public void close() {
        this.closed = true;
        clearLevel();
        this.telemetryManager.onDisconnect();
    }

    public void clearLevel() {
        clearCacheSlots();
        this.level = null;
        this.levelLoadTracker = null;
    }

    private void clearCacheSlots() {
        for (WeakReference<CacheSlot<?, ?>> cacheSlot : this.cacheSlots) {
            CacheSlot<?, ?> slot = cacheSlot.get();
            if (slot != null) {
                slot.clear();
            }
        }
        this.cacheSlots.clear();
    }

    public RecipeAccess recipes() {
        return this.recipes;
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleLogin(final ClientboundLoginPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        this.minecraft.gameMode = new MultiPlayerGameMode(this.minecraft, this);
        CommonPlayerSpawnInfo spawnInfo = packet.commonPlayerSpawnInfo();
        List<ResourceKey<Level>> levels = new ArrayList<>(packet.levels());
        Collections.shuffle(levels);
        this.levels = new LinkedHashSet(levels);
        ResourceKey<Level> dimension = spawnInfo.dimension();
        Holder<DimensionType> dimensionType = spawnInfo.dimensionType();
        this.serverChunkRadius = packet.chunkRadius();
        this.serverSimulationDistance = packet.simulationDistance();
        boolean isFlat = spawnInfo.isFlat();
        int seaLevel = spawnInfo.seaLevel();
        ClientLevel.ClientLevelData levelData = new ClientLevel.ClientLevelData(Difficulty.NORMAL, packet.hardcore(), isFlat);
        this.levelData = levelData;
        this.level = new ClientLevel(this, levelData, dimension, dimensionType, this.serverChunkRadius, this.serverSimulationDistance, this.minecraft.levelExtractor, seaLevel);
        this.minecraft.setLevel(this.level);
        if (this.minecraft.player == null) {
            this.minecraft.player = this.minecraft.gameMode.createPlayer(this.level, new StatsCounter(), new ClientRecipeBook(), new ItemActivation());
            this.minecraft.player.setYRot(-180.0f);
            if (this.minecraft.getSingleplayerServer() != null) {
                this.minecraft.getSingleplayerServer().setUUID(this.minecraft.player.getUUID());
            }
        }
        setClientLoaded(false);
        this.debugSubscriber.clear();
        this.minecraft.levelExtractor.debugRenderer.refreshRendererList();
        this.minecraft.player.resetPos();
        this.minecraft.player.setId(packet.playerId());
        this.level.addEntity(this.minecraft.player);
        this.minecraft.player.input = new KeyboardInput(this.minecraft.options);
        this.minecraft.gameMode.adjustPlayer(this.minecraft.player);
        this.minecraft.setCameraEntity(this.minecraft.player);
        startWaitingForNewLevel(this.minecraft.player, this.level, LevelLoadingScreen.Reason.OTHER);
        this.minecraft.player.setReducedDebugInfo(packet.reducedDebugInfo());
        this.minecraft.player.setShowDeathScreen(packet.showDeathScreen());
        this.minecraft.player.setDoLimitedCrafting(packet.doLimitedCrafting());
        this.minecraft.player.setLastDeathLocation(spawnInfo.lastDeathLocation());
        this.minecraft.player.setPortalCooldown(spawnInfo.portalCooldown());
        this.minecraft.gameMode.setLocalMode(spawnInfo.gameType(), spawnInfo.previousGameType().orElse(null));
        this.minecraft.options.setServerRenderDistance(packet.chunkRadius());
        this.chatSession = null;
        this.signedMessageEncoder = SignedMessageChain.Encoder.UNSIGNED;
        this.nextChatIndex = 0;
        this.lastSeenMessages = new LastSeenMessagesTracker(20);
        this.messageSignatureCache = MessageSignatureCache.createDefault();
        this.onlineMode = packet.onlineMode();
        if (packet.onlineMode()) {
            prepareKeyPair();
        }
        this.telemetryManager.onPlayerInfoReceived(spawnInfo.gameType(), packet.hardcore());
        this.minecraft.quickPlayLog().log(this.minecraft);
        this.serverEnforcesSecureChat = packet.enforcesSecureChat();
        if (this.serverData != null && !this.seenInsecureChatWarning && !enforcesSecureChat()) {
            SystemToast toast = new SystemToast(SystemToast.SystemToastId.UNSECURE_SERVER_WARNING, UNSECURE_SERVER_TOAST_TITLE, UNSERURE_SERVER_TOAST);
            this.minecraft.gui.toastManager().addToast(toast);
            this.seenInsecureChatWarning = true;
        }
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleAddEntity(final ClientboundAddEntityPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        if (this.removedPlayerVehicleId.isPresent() && this.removedPlayerVehicleId.getAsInt() == packet.getId()) {
            this.removedPlayerVehicleId = OptionalInt.empty();
        }
        Entity entity = createEntityFromPacket(packet);
        if (entity != null) {
            entity.recreateFromPacket(packet);
            this.level.addEntity(entity);
            postAddEntitySoundInstance(entity);
        } else {
            LOGGER.warn("Skipping Entity with id {}", packet.getType());
        }
        if (entity instanceof Player) {
            Player player = (Player) entity;
            UUID uuid = player.getUUID();
            PlayerInfo playerInfo = this.playerInfoMap.get(uuid);
            if (playerInfo != null) {
                this.seenPlayers.put(uuid, playerInfo);
            }
        }
    }

    /* JADX WARN: Type inference failed for: r0v4, types: [net.minecraft.world.entity.Entity] */
    private Entity createEntityFromPacket(final ClientboundAddEntityPacket packet) {
        EntityType<?> type = packet.getType();
        if (type == EntityTypes.PLAYER) {
            PlayerInfo playerInfo = getPlayerInfo(packet.getUUID());
            if (playerInfo == null) {
                LOGGER.warn("Server attempted to add player prior to sending player info (Player id {})", packet.getUUID());
                return null;
            }
            return new RemotePlayer(this.level, playerInfo.getProfile());
        }
        return type.create(this.level, ENTITY_SPAWN_REQUEST);
    }

    private void postAddEntitySoundInstance(final Entity entity) {
        BeeSoundInstance soundInstance;
        if (entity instanceof AbstractMinecart) {
            AbstractMinecart minecart = (AbstractMinecart) entity;
            this.minecraft.getSoundManager().play(new MinecartSoundInstance(minecart));
        } else if (entity instanceof Bee) {
            Bee bee = (Bee) entity;
            boolean angry = bee.isAngry();
            if (angry) {
                soundInstance = new BeeAggressiveSoundInstance(bee);
            } else {
                soundInstance = new BeeFlyingSoundInstance(bee);
            }
            this.minecraft.getSoundManager().queueTickingSound(soundInstance);
        }
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleSetEntityMotion(final ClientboundSetEntityMotionPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        Entity entity = this.level.getEntity(packet.id());
        if (entity == null) {
            return;
        }
        entity.lerpMotion(packet.movement());
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleAddEntityMotion(final ClientboundAddEntityMotionPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        Entity entity = this.level.getEntity(packet.id());
        if (entity == null) {
            return;
        }
        entity.lerpMotion(entity.getDeltaMovement().add(packet.impulse()));
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleSetEntityData(final ClientboundSetEntityDataPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        Entity entity = this.level.getEntity(packet.id());
        if (entity != null) {
            entity.getEntityData().assignValues(packet.packedItems());
        }
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleEntityPositionSync(final ClientboundEntityPositionSyncPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        Entity entity = this.level.getEntity(packet.id());
        if (entity == null) {
            return;
        }
        PositionPath positionPath = packet.position();
        Vec3 pos = positionPath.endPosition();
        entity.getPositionCodec().setBase(pos);
        if (entity.isLocalInstanceAuthoritative()) {
            return;
        }
        entity.lerpHeadTo(packet.yHeadRot());
        float yRot = packet.yRot();
        float xRot = packet.xRot();
        boolean tooBigToInterpolate = entity.position().distanceToSqr(pos) > 4096.0d;
        if (this.level.isTickingEntity(entity) && !tooBigToInterpolate) {
            entity.moveOrInterpolateTo(positionPath, yRot, xRot);
        } else {
            entity.snapTo(pos, yRot, xRot);
        }
        if (!entity.isInterpolating() && entity.hasIndirectPassenger(this.minecraft.player)) {
            entity.positionRider(this.minecraft.player);
            this.minecraft.player.setOldPosAndRot();
        }
        entity.setOnGround(packet.onGround());
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleTeleportEntity(final ClientboundTeleportEntityPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        Entity entity = this.level.getEntity(packet.id());
        if (entity == null) {
            if (this.removedPlayerVehicleId.isPresent() && this.removedPlayerVehicleId.getAsInt() == packet.id()) {
                LOGGER.debug("Trying to teleport entity with id {}, that was formerly player vehicle, applying teleport to player instead", Integer.valueOf(packet.id()));
                setValuesFromPositionPacket(packet.change(), packet.relatives(), this.minecraft.player, false);
                return;
            }
            return;
        }
        boolean hasRelative = packet.relatives().contains(Relative.X) || packet.relatives().contains(Relative.Y) || packet.relatives().contains(Relative.Z);
        boolean interpolate = this.level.isTickingEntity(entity) || !entity.isLocalInstanceAuthoritative() || hasRelative;
        boolean wasInterpolated = setValuesFromPositionPacket(packet.change(), packet.relatives(), entity, interpolate);
        entity.setOnGround(packet.onGround());
        if (!wasInterpolated && entity.hasIndirectPassenger(this.minecraft.player)) {
            entity.positionRider(this.minecraft.player);
            this.minecraft.player.setOldPosAndRot();
            if (entity.isLocalInstanceAuthoritative()) {
                this.connection.send(ServerboundMoveVehiclePacket.fromEntity(entity));
            }
        }
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleTickingState(final ClientboundTickingStatePacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        if (this.minecraft.level == null) {
            return;
        }
        TickRateManager manager = this.minecraft.level.tickRateManager();
        manager.setTickRate(packet.tickRate());
        manager.setFrozen(packet.isFrozen());
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleTickingStep(final ClientboundTickingStepPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        if (this.minecraft.level == null) {
            return;
        }
        TickRateManager manager = this.minecraft.level.tickRateManager();
        manager.setFrozenTicksToRun(packet.tickSteps());
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleSetHeldSlot(final ClientboundSetHeldSlotPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        if (Inventory.isHotbarSlot(packet.slot())) {
            this.minecraft.player.getInventory().setSelectedSlot(packet.slot());
        }
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleMoveEntity(final ClientboundMoveEntityPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        Entity entity = packet.getEntity(this.level);
        if (entity == null) {
            return;
        }
        if (entity.isLocalInstanceAuthoritative()) {
            if (packet.hasPosition()) {
                VecDeltaCodec positionCodec = entity.getPositionCodec();
                positionCodec.setBase(packet.getPositionDelta().decode(positionCodec).endPosition());
                return;
            }
            return;
        }
        if (packet.hasPosition()) {
            VecDeltaCodec positionCodec2 = entity.getPositionCodec();
            PositionPath pos = packet.getPositionDelta().decode(positionCodec2);
            positionCodec2.setBase(pos.endPosition());
            if (packet.hasRotation()) {
                entity.moveOrInterpolateTo(pos, packet.getYRot(), packet.getXRot());
            } else {
                entity.moveOrInterpolateTo(pos);
            }
        } else if (packet.hasRotation()) {
            entity.moveOrInterpolateTo(packet.getYRot(), packet.getXRot());
        }
        entity.setOnGround(packet.isOnGround());
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleMinecartAlongTrack(final ClientboundMoveMinecartPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        Entity entity = packet.getEntity(this.level);
        if (!(entity instanceof AbstractMinecart)) {
            return;
        }
        AbstractMinecart minecart = (AbstractMinecart) entity;
        MinecartBehavior behavior = minecart.getBehavior();
        if (behavior instanceof NewMinecartBehavior) {
            NewMinecartBehavior newMinecartBehavior = (NewMinecartBehavior) behavior;
            newMinecartBehavior.lerpSteps.addAll(packet.lerpSteps());
        }
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleRotateMob(final ClientboundRotateHeadPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        Entity entity = packet.getEntity(this.level);
        if (entity == null) {
            return;
        }
        entity.lerpHeadTo(packet.getYHeadRot());
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleRemoveEntities(final ClientboundRemoveEntitiesPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        packet.entityIds().forEach(entityId -> {
            Entity entity = this.level.getEntity(entityId);
            if (entity == null) {
                return;
            }
            if (entity.hasIndirectPassenger(this.minecraft.player)) {
                LOGGER.debug("Remove entity {}:{} that has player as passenger", entity.typeHolder().getRegisteredName(), Integer.valueOf(entityId));
                this.removedPlayerVehicleId = OptionalInt.of(entityId);
            }
            this.level.removeEntity(entityId, Entity.RemovalReason.DISCARDED);
            this.debugSubscriber.dropEntity(entity);
        });
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleMovePlayer(final ClientboundPlayerPositionPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        Player player = this.minecraft.player;
        if (!player.isPassenger()) {
            setValuesFromPositionPacket(packet.change(), packet.relatives(), player, false);
        }
        this.connection.send(new ServerboundAcceptTeleportationPacket(packet.id(), player.getX(), player.getY(), player.getZ(), player.getYRot(), player.getXRot()));
        this.minecraft.level.getBlockStatePredictionHandler().onTeleport();
        if (this.minecraft.gameMode != null) {
            this.minecraft.gameMode.stopDestroyBlock();
        }
    }

    private static boolean setValuesFromPositionPacket(final PositionMoveRotation change, final Set<Relative> relatives, final Entity entity, final boolean interpolate) {
        PositionMoveRotation currentValues = PositionMoveRotation.of(entity);
        PositionMoveRotation newValues = PositionMoveRotation.calculateAbsolute(currentValues, change, relatives);
        boolean tooBigToInterpolate = currentValues.position().distanceToSqr(newValues.position()) > 4096.0d;
        if (interpolate && !tooBigToInterpolate) {
            entity.moveOrInterpolateTo(newValues.position(), newValues.yRot(), newValues.xRot());
            entity.setDeltaMovement(newValues.deltaMovement());
            return true;
        }
        entity.setPos(newValues.position());
        entity.setDeltaMovement(newValues.deltaMovement());
        entity.setYRot(newValues.yRot());
        entity.setXRot(newValues.xRot());
        PositionMoveRotation currentInterpolationValues = new PositionMoveRotation(entity.oldPosition(), Vec3.ZERO, entity.yRotO, entity.xRotO);
        PositionMoveRotation interpolationValues = PositionMoveRotation.calculateAbsolute(currentInterpolationValues, change, relatives);
        entity.setOldPosAndRot(interpolationValues.position(), interpolationValues.yRot(), interpolationValues.xRot());
        return false;
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleRotatePlayer(final ClientboundPlayerRotationPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        Player player = this.minecraft.player;
        Set<Relative> relatives = Relative.rotation(packet.relativeY(), packet.relativeX());
        PositionMoveRotation currentValues = PositionMoveRotation.of(player);
        PositionMoveRotation newValues = PositionMoveRotation.calculateAbsolute(currentValues, currentValues.withRotation(packet.yRot(), packet.xRot()), relatives);
        player.setYRot(newValues.yRot());
        player.setXRot(newValues.xRot());
        player.setOldRot();
        this.connection.send(new ServerboundMovePlayerPacket.Rot(player.getYRot(), player.getXRot(), false, false));
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleChunkBlocksUpdate(final ClientboundSectionBlocksUpdatePacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        packet.runUpdates(pos, state -> {
            this.level.setServerVerifiedBlockState(pos, state, 19);
        });
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleLevelChunkWithLight(final ClientboundLevelChunkWithLightPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        int x = packet.x();
        int z = packet.z();
        this.level.getChunkSource().replaceWithPacketData(x, z, packet.chunkData());
        ClientboundLightUpdatePacketData lightData = packet.lightData();
        this.level.queueLightUpdate(() -> {
            applyLightData(x, z, lightData, false);
            LevelChunk chunk = this.level.getChunkSource().getChunk(x, z, false);
            if (chunk != null) {
                enableChunkLight(chunk, x, z);
            }
        });
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleChunksBiomes(final ClientboundChunksBiomesPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        for (ClientboundChunksBiomesPacket.ChunkBiomeData data : packet.chunkBiomeData()) {
            this.level.getChunkSource().replaceBiomes(data.pos().x(), data.pos().z(), data.getReadBuffer());
        }
        for (ClientboundChunksBiomesPacket.ChunkBiomeData data2 : packet.chunkBiomeData()) {
            this.level.onChunkLoaded(new ChunkPos(data2.pos().x(), data2.pos().z()));
        }
        for (ClientboundChunksBiomesPacket.ChunkBiomeData data3 : packet.chunkBiomeData()) {
            for (int xOffset = -1; xOffset <= 1; xOffset++) {
                for (int zOffset = -1; zOffset <= 1; zOffset++) {
                    for (int y = this.level.getMinSectionY(); y <= this.level.getMaxSectionY(); y++) {
                        this.minecraft.levelExtractor.setSectionDirty(data3.pos().x() + xOffset, y, data3.pos().z() + zOffset);
                    }
                }
            }
        }
    }

    private void enableChunkLight(final LevelChunk chunk, final int x, final int z) {
        LevelLightEngine lightEngine = this.level.getChunkSource().getLightEngine();
        LevelChunkSection[] sections = chunk.getSections();
        ChunkPos chunkPos = chunk.getPos();
        for (int sectionIndex = 0; sectionIndex < sections.length; sectionIndex++) {
            LevelChunkSection section = sections[sectionIndex];
            int sectionY = this.level.getSectionYFromSectionIndex(sectionIndex);
            lightEngine.updateSectionStatus(SectionPos.of(chunkPos, sectionY), section.hasOnlyAir());
        }
        this.level.setSectionRangeDirty(x - 1, this.level.getMinSectionY(), z - 1, x + 1, this.level.getMaxSectionY(), z + 1);
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleForgetLevelChunk(final ClientboundForgetLevelChunkPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        this.level.getChunkSource().drop(packet.pos());
        this.debugSubscriber.dropChunk(packet.pos());
        queueLightRemoval(packet);
    }

    private void queueLightRemoval(final ClientboundForgetLevelChunkPacket packet) {
        ChunkPos chunkPos = packet.pos();
        this.level.queueLightUpdate(() -> {
            LevelLightEngine lightEngine = this.level.getLightEngine();
            lightEngine.setLightEnabled(chunkPos, false);
            for (int sectionY = lightEngine.getMinLightSection(); sectionY < lightEngine.getMaxLightSection(); sectionY++) {
                SectionPos sectionPos = SectionPos.of(chunkPos, sectionY);
                lightEngine.queueSectionData(LightLayer.BLOCK, sectionPos, null);
                lightEngine.queueSectionData(LightLayer.SKY, sectionPos, null);
            }
            for (int sectionY2 = this.level.getMinSectionY(); sectionY2 <= this.level.getMaxSectionY(); sectionY2++) {
                lightEngine.updateSectionStatus(SectionPos.of(chunkPos, sectionY2), true);
            }
        });
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleBlockUpdate(final ClientboundBlockUpdatePacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        this.level.setServerVerifiedBlockState(packet.getPos(), packet.getBlockState(), 19);
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleConfigurationStart(final ClientboundStartConfigurationPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        this.minecraft.gui.chatListener().flushQueue();
        sendChatAcknowledgement();
        ChatComponent.State chatState = this.minecraft.gui.hud.getChat().storeState();
        this.minecraft.clearClientLevel(new ServerReconfigScreen(RECONFIGURE_SCREEN_MESSAGE, this.connection));
        this.connection.setupInboundProtocol(ConfigurationProtocols.CLIENTBOUND, new ClientConfigurationPacketListenerImpl(this.minecraft, this.connection, new CommonListenerCookie(new LevelLoadTracker(), this.localGameProfile, this.telemetryManager, this.registryAccess, this.enabledFeatures, this.serverBrand, this.serverData, this.postDisconnectScreen, this.serverCookies, chatState, this.customReportDetails, serverLinks(), this.seenPlayers, this.seenInsecureChatWarning, this.commandSuggestions)));
        send(ServerboundConfigurationAcknowledgedPacket.INSTANCE);
        this.connection.setupOutboundProtocol(ConfigurationProtocols.SERVERBOUND);
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleTakeItemEntity(final ClientboundTakeItemEntityPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        Entity from = this.level.getEntity(packet.itemId());
        LivingEntity to = (LivingEntity) this.level.getEntity(packet.playerId());
        if (from != null) {
            if (!from.isSilent() && (to == null || !to.isSilent())) {
                if (from instanceof ExperienceOrb) {
                    this.level.playLocalSound(from.getX(), from.getY(), from.getZ(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.1f, ((this.random.nextFloat() - this.random.nextFloat()) * 0.35f) + 0.9f, false);
                } else {
                    this.level.playLocalSound(from.getX(), from.getY(), from.getZ(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.2f, ((this.random.nextFloat() - this.random.nextFloat()) * 1.4f) + 2.0f, false);
                }
            }
            EntityRenderState itemState = this.minecraft.getEntityRenderDispatcher().extractEntity(from, 1.0f);
            if (to != null) {
                this.minecraft.particleEngine.add(new ItemPickupParticle(this.level, itemState, to, from.getDeltaMovement()));
            }
            if (!(from instanceof ItemEntity)) {
                if (!(from instanceof ExperienceOrb)) {
                    this.level.removeEntity(packet.itemId(), Entity.RemovalReason.DISCARDED);
                    return;
                }
                return;
            }
            ItemEntity itemEntity = (ItemEntity) from;
            ItemStack itemStack = itemEntity.getItem();
            if (!itemStack.isEmpty()) {
                itemStack.shrink(packet.amount());
            }
            if (itemStack.isEmpty()) {
                this.level.removeEntity(packet.itemId(), Entity.RemovalReason.DISCARDED);
            }
        }
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleSystemChat(final ClientboundSystemChatPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        if (packet.overlay()) {
            this.minecraft.gui.chatListener().handleOverlay(packet.content());
        } else {
            this.minecraft.gui.chatListener().handleSystemMessage(packet.content(), true);
        }
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handlePlayerChat(final ClientboundPlayerChatPacket packet) {
        SignedMessageLink link;
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        int expectedChatIndex = this.nextChatIndex;
        this.nextChatIndex = expectedChatIndex + 1;
        if (packet.globalIndex() != expectedChatIndex) {
            LOGGER.error("Missing or out-of-order chat message from server, expected index {} but got {}", Integer.valueOf(expectedChatIndex), Integer.valueOf(packet.globalIndex()));
            this.connection.disconnect(BAD_CHAT_INDEX);
            return;
        }
        Optional<SignedMessageBody> body = packet.body().unpack(this.messageSignatureCache);
        if (body.isEmpty()) {
            LOGGER.error("Message from player with ID {} referenced unrecognized signature id", packet.sender());
            this.connection.disconnect(INVALID_PACKET);
            return;
        }
        MessageSignature signature = packet.signature().orElse(null);
        this.messageSignatureCache.push(body.get(), signature);
        UUID senderId = packet.sender();
        PlayerInfo sender = getPlayerInfo(senderId);
        if (sender == null) {
            LOGGER.error("Received player chat packet for unknown player with ID: {}", senderId);
            this.minecraft.gui.chatListener().handleChatMessageError(senderId, signature, packet.chatType());
            return;
        }
        RemoteChatSession chatSession = sender.getChatSession();
        if (chatSession != null) {
            link = new SignedMessageLink(packet.index(), senderId, chatSession.sessionId());
        } else {
            link = SignedMessageLink.unsigned(senderId);
        }
        PlayerChatMessage message = sender.getMessageValidator().updateAndValidate(new PlayerChatMessage(link, signature, body.get(), packet.unsignedContent().orElse(null), packet.filterMask()));
        if (message != null) {
            this.minecraft.gui.chatListener().handlePlayerChatMessage(message, sender.getProfile(), packet.chatType());
        } else {
            this.minecraft.gui.chatListener().handleChatMessageError(senderId, signature, packet.chatType());
        }
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleDisguisedChat(final ClientboundDisguisedChatPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        this.minecraft.gui.chatListener().handleDisguisedChatMessage(packet.message(), packet.chatType());
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleDeleteChat(final ClientboundDeleteChatPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        Optional<MessageSignature> signature = packet.messageSignature().unpack(this.messageSignatureCache);
        if (signature.isEmpty()) {
            this.connection.disconnect(INVALID_PACKET);
            return;
        }
        this.lastSeenMessages.ignorePending(signature.get());
        if (!this.minecraft.gui.chatListener().removeFromDelayedMessageQueue(signature.get())) {
            this.minecraft.gui.hud.getChat().deleteMessage(signature.get());
        }
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleAnimate(final ClientboundAnimatePacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        Entity entity = this.level.getEntity(packet.getId());
        if (entity == null) {
            return;
        }
        if (packet.getAction() == 0) {
            Player player = (Player) entity;
            player.stopSleepInBed(false, false);
        } else if (packet.getAction() == 1) {
            this.minecraft.particleEngine.createTrackingEmitter(entity, ParticleTypes.CRIT);
        } else if (packet.getAction() == 2) {
            this.minecraft.particleEngine.createTrackingEmitter(entity, ParticleTypes.ENCHANTED_HIT);
        }
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleHurtAnimation(final ClientboundHurtAnimationPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        Entity entity = this.level.getEntity(packet.id());
        if (entity == null) {
            return;
        }
        entity.animateHurt(packet.yaw());
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleSwingAnimation(final ClientboundSwingAnimationPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        Entity entity = this.level.getEntity(packet.entityId());
        if (!(entity instanceof LivingEntity)) {
            return;
        }
        LivingEntity livingEntity = (LivingEntity) entity;
        livingEntity.swing(packet.hand(), packet.animation(), false);
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleSetTime(final ClientboundSetTimePacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        long gameTime = packet.gameTime();
        this.level.setTimeFromServer(gameTime);
        this.telemetryManager.setTime(gameTime);
        this.clockManager.handleUpdates(gameTime, packet.clockUpdates());
        this.level.environmentAttributes().invalidateTickCache();
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleSetSpawn(final ClientboundSetDefaultSpawnPositionPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        this.minecraft.level.setRespawnData(packet.respawnData());
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleSetEntityPassengersPacket(final ClientboundSetPassengersPacket packet) {
        int[] passengers;
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        Entity vehicle = this.level.getEntity(packet.getVehicle());
        if (vehicle == null) {
            LOGGER.warn("Received passengers for unknown entity");
            return;
        }
        boolean wasPlayerMounted = vehicle.hasIndirectPassenger(this.minecraft.player);
        vehicle.ejectPassengers();
        for (int id : packet.getPassengers()) {
            Entity passenger = this.level.getEntity(id);
            if (passenger != null) {
                passenger.startRiding(vehicle, true, false);
                if (passenger == this.minecraft.player) {
                    this.removedPlayerVehicleId = OptionalInt.empty();
                    if (!wasPlayerMounted) {
                        if (vehicle instanceof AbstractBoat) {
                            this.minecraft.player.yRotO = vehicle.getYRot();
                            this.minecraft.player.setYRot(vehicle.getYRot());
                            this.minecraft.player.setYHeadRot(vehicle.getYRot());
                        }
                        Component shiftKey = this.minecraft.options.keyShift.getTranslatedKeyMessage();
                        String messageKey = vehicle instanceof Cushion ? "mount.sit" : "mount.onboard";
                        Component message = Component.translatable(messageKey, shiftKey);
                        this.minecraft.gui.hud.setOverlayMessage(message, false);
                        this.minecraft.getNarrator().saySystemNow(message);
                    }
                }
            }
        }
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleAddTransientBlockPacket(final ClientboundAddTransientBlockPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        this.minecraft.levelExtractor.queueTransientBlock(new TransientBlock(packet.getPos(), packet.getBlockState(), TransientBlock.DEFAULT_TIME_TO_LIVE, Util.getNanos()));
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleEntityLinkPacket(final ClientboundSetEntityLinkPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        Entity sourceEntity = this.level.getEntity(packet.getSourceId());
        if (sourceEntity instanceof Leashable) {
            Leashable leashable = (Leashable) sourceEntity;
            leashable.setDelayedLeashHolderId(packet.getDestId());
        }
    }

    private static ItemStack findTotem(final Player player) {
        InteractionHand[] values;
        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack itemStack = player.getItemInHand(hand);
            if (itemStack.has(DataComponents.DEATH_PROTECTION)) {
                return itemStack;
            }
        }
        return new ItemStack(Items.TOTEM_OF_UNDYING);
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleEntityEvent(final ClientboundEntityEventPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        Entity entity = packet.getEntity(this.level);
        if (entity != null) {
            switch (packet.getEventId()) {
                case 21:
                    this.minecraft.getSoundManager().play(new GuardianAttackSoundInstance((Guardian) entity));
                    return;
                case 35:
                    this.minecraft.particleEngine.createTrackingEmitter(entity, ParticleTypes.TOTEM_OF_UNDYING, 30);
                    if (!entity.isSilent()) {
                        this.level.playLocalSound(entity.getX(), entity.getY(), entity.getZ(), SoundEvents.TOTEM_USE, entity.getSoundSource(), 1.0f, 1.0f, false);
                    }
                    if (entity == this.minecraft.player) {
                        this.minecraft.player.displayItemActivation(findTotem(this.minecraft.player));
                        return;
                    }
                    return;
                case 63:
                    this.minecraft.getSoundManager().play(new SnifferSoundInstance((Sniffer) entity));
                    return;
                default:
                    entity.handleEntityEvent(packet.getEventId());
                    return;
            }
        }
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleDamageEvent(final ClientboundDamageEventPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        Entity entity = this.level.getEntity(packet.entityId());
        if (entity == null) {
            return;
        }
        entity.handleDamageEvent(packet.getSource(this.level));
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleSetHealth(final ClientboundSetHealthPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        this.minecraft.player.hurtTo(packet.getHealth());
        this.minecraft.player.getFoodData().setFoodLevel(packet.getFood());
        this.minecraft.player.getFoodData().setSaturation(packet.getSaturation());
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleSetExperience(final ClientboundSetExperiencePacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        this.minecraft.player.setExperienceValues(packet.getExperienceProgress(), packet.getTotalExperience(), packet.getExperienceLevel());
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleRespawn(final ClientboundRespawnPacket packet) {
        LocalPlayer newPlayer;
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        CommonPlayerSpawnInfo spawnInfo = packet.commonPlayerSpawnInfo();
        ResourceKey<Level> dimensionKey = spawnInfo.dimension();
        Holder<DimensionType> dimensionType = spawnInfo.dimensionType();
        LocalPlayer oldPlayer = this.minecraft.player;
        ResourceKey<Level> oldDimensionKey = oldPlayer.level().dimension();
        boolean dimensionChanged = dimensionKey != oldDimensionKey;
        LevelLoadingScreen.Reason levelLoadingReason = determineLevelLoadingReason(oldPlayer.isDeadOrDying(), dimensionKey, oldDimensionKey);
        if (dimensionChanged) {
            Map<MapId, MapItemSavedData> mapData = this.level.getAllMapData();
            boolean isFlat = spawnInfo.isFlat();
            int seaLevel = spawnInfo.seaLevel();
            ClientLevel.ClientLevelData levelData = new ClientLevel.ClientLevelData(this.levelData.getDifficulty(), this.levelData.isHardcore(), isFlat);
            this.levelData = levelData;
            this.level = new ClientLevel(this, levelData, dimensionKey, dimensionType, this.serverChunkRadius, this.serverSimulationDistance, this.minecraft.levelExtractor, seaLevel);
            this.level.addMapData(mapData);
            this.minecraft.setLevel(this.level);
            this.debugSubscriber.dropLevel();
        }
        this.minecraft.setCameraEntity(null);
        if (oldPlayer.hasContainerOpen()) {
            oldPlayer.closeContainer();
        }
        if (packet.shouldKeep((byte) 2)) {
            newPlayer = this.minecraft.gameMode.createPlayer(this.level, oldPlayer.getStats(), oldPlayer.getRecipeBook(), oldPlayer.getLastSentInput(), oldPlayer.isSprinting(), oldPlayer.itemActivation());
        } else {
            newPlayer = this.minecraft.gameMode.createPlayer(this.level, oldPlayer.getStats(), oldPlayer.getRecipeBook(), oldPlayer.itemActivation());
        }
        setClientLoaded(false);
        startWaitingForNewLevel(newPlayer, this.level, levelLoadingReason);
        newPlayer.setId(oldPlayer.getId());
        this.minecraft.player = newPlayer;
        if (dimensionChanged) {
            this.minecraft.getMusicManager().stopPlaying();
        }
        this.minecraft.setCameraEntity(newPlayer);
        if (packet.shouldKeep((byte) 2)) {
            List<SynchedEntityData.DataValue<?>> data = oldPlayer.getEntityData().getNonDefaultValues();
            if (data != null) {
                newPlayer.getEntityData().assignValues(data);
            }
            newPlayer.setDeltaMovement(oldPlayer.getDeltaMovement());
            newPlayer.setYRot(oldPlayer.getYRot());
            newPlayer.setXRot(oldPlayer.getXRot());
        } else {
            newPlayer.resetPos();
            newPlayer.setYRot(-180.0f);
        }
        if (packet.shouldKeep((byte) 1)) {
            newPlayer.getAttributes().assignAllValues(oldPlayer.getAttributes());
        } else {
            newPlayer.getAttributes().assignBaseValues(oldPlayer.getAttributes());
        }
        this.level.addEntity(newPlayer);
        newPlayer.input = new KeyboardInput(this.minecraft.options);
        this.minecraft.gameMode.adjustPlayer(newPlayer);
        newPlayer.setReducedDebugInfo(oldPlayer.isReducedDebugInfo());
        newPlayer.setShowDeathScreen(oldPlayer.shouldShowDeathScreen());
        newPlayer.setLastDeathLocation(spawnInfo.lastDeathLocation());
        newPlayer.setPortalCooldown(spawnInfo.portalCooldown());
        newPlayer.portalEffectIntensity = oldPlayer.portalEffectIntensity;
        newPlayer.oPortalEffectIntensity = oldPlayer.oPortalEffectIntensity;
        if ((this.minecraft.gui.screen() instanceof DeathScreen) || (this.minecraft.gui.screen() instanceof DeathScreen.TitleConfirmScreen)) {
            this.minecraft.gui.setScreen(null);
        }
        this.minecraft.gameMode.setLocalMode(spawnInfo.gameType(), spawnInfo.previousGameType().orElse(null));
    }

    private LevelLoadingScreen.Reason determineLevelLoadingReason(final boolean playerDied, final ResourceKey<Level> dimensionKey, final ResourceKey<Level> oldDimensionKey) {
        LevelLoadingScreen.Reason levelLoadingReason = LevelLoadingScreen.Reason.OTHER;
        if (!playerDied) {
            if (dimensionKey == Level.NETHER || oldDimensionKey == Level.NETHER) {
                levelLoadingReason = LevelLoadingScreen.Reason.NETHER_PORTAL;
            } else if (dimensionKey == Level.END || oldDimensionKey == Level.END) {
                levelLoadingReason = LevelLoadingScreen.Reason.END_PORTAL;
            }
        }
        return levelLoadingReason;
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleExplosion(final ClientboundExplodePacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        Vec3 center = packet.center();
        packet.explosionSound().ifPresent(explosionSound -> {
            this.minecraft.level.playLocalSound(center.x(), center.y(), center.z(), (SoundEvent) explosionSound.value(), SoundSource.BLOCKS, 4.0f, (1.0f + ((this.minecraft.level.getRandom().nextFloat() - this.minecraft.level.getRandom().nextFloat()) * 0.2f)) * 0.7f, false);
        });
        packet.explosionParticle().ifPresent(explosionParticle -> {
            this.minecraft.level.addParticle(explosionParticle, center.x(), center.y(), center.z(), 1.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
        });
        this.minecraft.level.trackExplosionEffects(center, packet.radius(), packet.blockCount(), packet.blockParticles());
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleMountScreenOpen(final ClientboundMountScreenOpenPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        Entity entity = this.level.getEntity(packet.getEntityId());
        LocalPlayer player = this.minecraft.player;
        int inventoryColumns = packet.getInventoryColumns();
        SimpleContainer container = new SimpleContainer(AbstractMountInventoryMenu.getInventorySize(inventoryColumns));
        if (entity instanceof AbstractHorse) {
            AbstractHorse horse = (AbstractHorse) entity;
            HorseInventoryMenu menu = new HorseInventoryMenu(packet.getContainerId(), player.getInventory(), container, horse, inventoryColumns);
            player.containerMenu = menu;
            this.minecraft.gui.setScreen(new HorseInventoryScreen(menu, player.getInventory(), horse, inventoryColumns));
        } else if (entity instanceof AbstractNautilus) {
            AbstractNautilus nautilus = (AbstractNautilus) entity;
            NautilusInventoryMenu menu2 = new NautilusInventoryMenu(packet.getContainerId(), player.getInventory(), container, nautilus, inventoryColumns);
            player.containerMenu = menu2;
            this.minecraft.gui.setScreen(new NautilusInventoryScreen(menu2, player.getInventory(), nautilus, inventoryColumns));
        }
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleOpenScreen(final ClientboundOpenScreenPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        MenuScreens.create(packet.getType(), this.minecraft, packet.getContainerId(), packet.getTitle());
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleContainerSetSlot(final ClientboundContainerSetSlotPacket packet) {
        boolean creative;
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        Player player = this.minecraft.player;
        ItemStack itemStack = packet.getItem();
        int slot = packet.getSlot();
        this.minecraft.getTutorial().onGetItem(itemStack);
        Screen screen = this.minecraft.gui.screen();
        if (screen instanceof CreativeModeInventoryScreen) {
            CreativeModeInventoryScreen screen2 = (CreativeModeInventoryScreen) screen;
            creative = !screen2.isInventoryOpen();
        } else {
            creative = false;
        }
        if (packet.getContainerId() == 0) {
            if (InventoryMenu.isHotbarSlot(slot) && !itemStack.isEmpty()) {
                ItemStack lastItemStack = player.inventoryMenu.getSlot(slot).getItem();
                if (lastItemStack.isEmpty() || lastItemStack.getCount() < itemStack.getCount()) {
                    itemStack.setPopTime(5);
                }
            }
            player.inventoryMenu.setItem(slot, packet.getStateId(), itemStack);
        } else if (packet.getContainerId() == player.containerMenu.containerId && (packet.getContainerId() != 0 || !creative)) {
            player.containerMenu.setItem(slot, packet.getStateId(), itemStack);
        }
        if (this.minecraft.gui.screen() instanceof CreativeModeInventoryScreen) {
            player.inventoryMenu.setRemoteSlot(slot, itemStack);
            player.inventoryMenu.broadcastChanges();
        }
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleSetCursorItem(final ClientboundSetCursorItemPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        this.minecraft.getTutorial().onGetItem(packet.contents());
        if (!(this.minecraft.gui.screen() instanceof CreativeModeInventoryScreen)) {
            this.minecraft.player.containerMenu.setCarried(packet.contents());
        }
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleSetPlayerInventory(final ClientboundSetPlayerInventoryPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        this.minecraft.getTutorial().onGetItem(packet.contents());
        this.minecraft.player.getInventory().setItem(packet.slot(), packet.contents());
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleContainerContent(final ClientboundContainerSetContentPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        Player player = this.minecraft.player;
        if (packet.containerId() == 0) {
            player.inventoryMenu.initializeContents(packet.stateId(), packet.items(), packet.carriedItem());
        } else if (packet.containerId() == player.containerMenu.containerId) {
            player.containerMenu.initializeContents(packet.stateId(), packet.items(), packet.carriedItem());
        }
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleOpenSignEditor(final ClientboundOpenSignEditorPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        BlockPos pos = packet.pos();
        BlockEntity blockEntity = this.level.getBlockEntity(pos);
        if (blockEntity instanceof SignBlockEntity) {
            SignBlockEntity sign = (SignBlockEntity) blockEntity;
            this.minecraft.player.openTextEdit(sign, packet.slot());
            return;
        }
        LOGGER.warn("Ignoring openTextEdit on an invalid entity: {} at pos {}", this.level.getBlockEntity(pos), pos);
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleBlockEntityData(final ClientboundBlockEntityDataPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        BlockPos pos = packet.getPos();
        this.minecraft.level.getBlockEntity(pos, packet.getType()).ifPresent(blockEntity -> {
            ProblemReporter.ScopedCollector reporter = new ProblemReporter.ScopedCollector(blockEntity.problemPath(), LOGGER);
            try {
                blockEntity.loadWithComponents(TagValueInput.create(reporter, this.registryAccess, packet.getTag()));
                reporter.close();
                if ((blockEntity instanceof CommandBlockEntity) && (this.minecraft.gui.screen() instanceof CommandBlockEditScreen)) {
                    ((CommandBlockEditScreen) this.minecraft.gui.screen()).updateGui();
                }
            } catch (Throwable t$) {
                try {
                    reporter.close();
                } catch (Throwable x2) {
                    t$.addSuppressed(x2);
                }
                throw t$;
            }
        });
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleContainerSetData(final ClientboundContainerSetDataPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        Player player = this.minecraft.player;
        if (player.containerMenu.containerId == packet.getContainerId()) {
            player.containerMenu.setData(packet.getId(), packet.getValue());
        }
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleSetEquipment(final ClientboundSetEquipmentPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        Entity entity = this.level.getEntity(packet.getEntity());
        if (entity instanceof LivingEntity) {
            LivingEntity livingEntity = (LivingEntity) entity;
            packet.getSlots().forEach(e -> {
                livingEntity.setItemSlot((EquipmentSlot) e.getFirst(), (ItemStack) e.getSecond());
            });
        }
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleContainerClose(final ClientboundContainerClosePacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        this.minecraft.player.clientSideCloseContainer();
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleBlockEvent(final ClientboundBlockEventPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        this.minecraft.level.blockEvent(packet.getPos(), packet.getBlock(), packet.getB0(), packet.getB1());
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleBlockDestruction(final ClientboundBlockDestructionPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        this.minecraft.level.destroyBlockProgress(packet.getId(), packet.getPos(), packet.getProgress());
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleGameEvent(final ClientboundGameEventPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        LocalPlayer player = (LocalPlayer) Objects.requireNonNull(this.minecraft.player);
        ClientboundGameEventPacket.Type event = packet.getEvent();
        float paramFloat = packet.getParam();
        int param = Mth.floor(paramFloat + 0.5f);
        if (event == ClientboundGameEventPacket.NO_RESPAWN_BLOCK_AVAILABLE) {
            player.sendSystemMessage(Component.translatable("block.minecraft.spawn.not_valid"));
        } else if (event == ClientboundGameEventPacket.START_RAINING) {
            this.level.setRainLevel(0.0f);
        } else if (event == ClientboundGameEventPacket.STOP_RAINING) {
            this.level.setRainLevel(1.0f);
        } else if (event == ClientboundGameEventPacket.CHANGE_GAME_MODE) {
            this.minecraft.gameMode.setLocalMode(GameType.byId(param));
        } else if (event == ClientboundGameEventPacket.WIN_GAME) {
            this.minecraft.gui.setScreen(new WinScreen(true, () -> {
                player.connection.send(new ServerboundClientCommandPacket(ServerboundClientCommandPacket.Action.PERFORM_RESPAWN));
                this.minecraft.gui.setScreen(null);
            }));
        } else if (event == ClientboundGameEventPacket.DEMO_EVENT) {
            Options options = this.minecraft.options;
            Component message = null;
            if (paramFloat == 0.0f) {
                openDemoIntroScreen(options);
            } else if (paramFloat == 101.0f) {
                message = Component.translatable("demo.help.movement", options.keyUp.getTranslatedKeyMessage(), options.keyLeft.getTranslatedKeyMessage(), options.keyDown.getTranslatedKeyMessage(), options.keyRight.getTranslatedKeyMessage());
            } else if (paramFloat == 102.0f) {
                message = Component.translatable("demo.help.jump", options.keyJump.getTranslatedKeyMessage());
            } else if (paramFloat == 103.0f) {
                message = Component.translatable("demo.help.inventory", options.keyInventory.getTranslatedKeyMessage());
            } else if (paramFloat == 104.0f) {
                message = Component.translatable("demo.day.6", options.keyScreenshot.getTranslatedKeyMessage());
            }
            if (message != null) {
                this.minecraft.gui.hud.getChat().addClientSystemMessage(message);
                this.minecraft.getNarrator().saySystemQueued(message);
            }
        } else if (event == ClientboundGameEventPacket.PLAY_ARROW_HIT_SOUND) {
            this.level.playSound(player, player.getX(), player.getEyeY(), player.getZ(), SoundEvents.ARROW_HIT_PLAYER, SoundSource.PLAYERS, 0.18f, 0.45f);
        } else if (event == ClientboundGameEventPacket.RAIN_LEVEL_CHANGE) {
            this.level.setRainLevel(paramFloat);
        } else if (event == ClientboundGameEventPacket.THUNDER_LEVEL_CHANGE) {
            this.level.setThunderLevel(paramFloat);
        } else if (event == ClientboundGameEventPacket.PUFFER_FISH_STING) {
            this.level.playSound(player, player.getX(), player.getY(), player.getZ(), SoundEvents.PUFFER_FISH_STING, SoundSource.NEUTRAL);
        } else if (event == ClientboundGameEventPacket.GUARDIAN_ELDER_EFFECT) {
            this.level.addParticle(ParticleTypes.ELDER_GUARDIAN, player.getX(), player.getY(), player.getZ(), RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
            if (param == 1) {
                this.level.playSound(player, player.getX(), player.getY(), player.getZ(), SoundEvents.ELDER_GUARDIAN_CURSE, SoundSource.HOSTILE);
            }
        } else if (event == ClientboundGameEventPacket.IMMEDIATE_RESPAWN) {
            player.setShowDeathScreen(paramFloat == 0.0f);
        } else if (event == ClientboundGameEventPacket.LIMITED_CRAFTING) {
            player.setDoLimitedCrafting(paramFloat == 1.0f);
        } else if (event == ClientboundGameEventPacket.LEVEL_CHUNKS_LOAD_START && this.levelLoadTracker != null) {
            this.levelLoadTracker.loadingPacketsReceived();
        }
    }

    private void openDemoIntroScreen(final Options options) {
        this.minecraft.gui.setScreen(new PopupScreen.Builder(null, Component.translatable("demo.help.title")).addMessage(CommonComponents.joinLines(Component.translatable("demo.help.movementShort", options.keyUp.getTranslatedKeyMessage(), options.keyLeft.getTranslatedKeyMessage(), options.keyDown.getTranslatedKeyMessage(), options.keyRight.getTranslatedKeyMessage()), Component.translatable("demo.help.movementMouse"), Component.translatable("demo.help.jump", options.keyJump.getTranslatedKeyMessage()), Component.translatable("demo.help.inventory", options.keyInventory.getTranslatedKeyMessage()))).addMessage(Component.translatable("demo.help.fullWrapped")).addButton(Component.translatable("demo.help.buy"), popupScreen -> {
            ConfirmLinkScreen.confirmLinkNow(null, CommonLinks.BUY_MINECRAFT_JAVA);
        }).addButton(Component.translatable("demo.help.later"), popupScreen2 -> {
            this.minecraft.mouseHandler.grabMouse();
            popupScreen2.onClose();
        }).build());
    }

    private void startWaitingForNewLevel(final LocalPlayer player, final ClientLevel level, final LevelLoadingScreen.Reason reason) {
        if (this.levelLoadTracker == null) {
            this.levelLoadTracker = new LevelLoadTracker();
        }
        this.levelLoadTracker.startClientLoad(player, level);
        Screen screen = this.minecraft.gui.screen();
        if (screen instanceof LevelLoadingScreen) {
            LevelLoadingScreen loadingScreen = (LevelLoadingScreen) screen;
            loadingScreen.update(this.levelLoadTracker, reason);
            return;
        }
        this.minecraft.gui.hud.getChat().preserveCurrentChatScreen();
        this.minecraft.setScreenAndShow(new LevelLoadingScreen(this.levelLoadTracker, reason));
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleMapItemData(final ClientboundMapItemDataPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        MapId id = packet.mapId();
        MapItemSavedData data = this.minecraft.level.getMapData(id);
        if (data == null) {
            data = MapItemSavedData.createForClient(packet.scale(), packet.locked(), this.minecraft.level.dimension());
            this.minecraft.level.overrideMapData(id, data);
        }
        packet.applyToMap(data);
        this.minecraft.getMapTextureManager().update(id, data);
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleLevelEvent(final ClientboundLevelEventPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        if (packet.isGlobalEvent()) {
            this.minecraft.level.globalLevelEvent(packet.getType(), packet.getPos(), packet.getData());
        } else {
            this.minecraft.level.levelEvent(packet.getType(), packet.getPos(), packet.getData());
        }
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleUpdateAdvancementsPacket(final ClientboundUpdateAdvancementsPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        this.advancements.update(packet);
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleSelectAdvancementsTab(final ClientboundSelectAdvancementsTabPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        Identifier id = packet.getTab();
        if (id == null) {
            this.advancements.setSelectedTab(null, false);
            return;
        }
        AdvancementHolder advancement = this.advancements.get(id);
        this.advancements.setSelectedTab(advancement, false);
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleStopSoundEvent(final ClientboundStopSoundPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        this.minecraft.getSoundManager().stop(packet.getName(), packet.getSource());
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleCommandSuggestions(final ClientboundCommandSuggestionsPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        this.suggestionsProvider.completeCustomSuggestions(packet.id(), packet.toSuggestions());
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleUpdateRecipes(final ClientboundUpdateRecipesPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        this.recipes = new ClientRecipeContainer(packet.itemSets(), packet.stonecutterRecipes());
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleLookAt(final ClientboundPlayerLookAtPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        Vec3 pos = packet.getPosition(this.level);
        if (pos != null) {
            this.minecraft.player.lookAt(packet.getFromAnchor(), pos);
        }
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleTagQueryPacket(final ClientboundTagQueryPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        if (!this.debugQueryHandler.handleResponse(packet.getTransactionId(), packet.getTag())) {
            LOGGER.debug("Got unhandled response to tag query {}", Integer.valueOf(packet.getTransactionId()));
        }
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleAwardStats(final ClientboundAwardStatsPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        ObjectIterator it = packet.stats().object2IntEntrySet().iterator();
        while (it.hasNext()) {
            Object2IntMap.Entry<Stat<?>> entry = (Object2IntMap.Entry) it.next();
            Stat<?> stat = (Stat) entry.getKey();
            int amount = entry.getIntValue();
            this.minecraft.player.getStats().setValue(this.minecraft.player, stat, amount);
        }
        Screen screen = this.minecraft.gui.screen();
        if (screen instanceof StatsScreen) {
            StatsScreen statsScreen = (StatsScreen) screen;
            statsScreen.onStatsUpdated();
        }
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleRecipeBookAdd(final ClientboundRecipeBookAddPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        ClientRecipeBook recipeBook = this.minecraft.player.getRecipeBook();
        if (packet.replace()) {
            recipeBook.clear();
        }
        for (ClientboundRecipeBookAddPacket.Entry entry : packet.entries()) {
            recipeBook.add(entry.contents());
            if (entry.highlight()) {
                recipeBook.addHighlight(entry.contents().id());
            }
            if (entry.notification()) {
                RecipeToast.addOrUpdate(this.minecraft.gui.toastManager(), entry.contents().display());
            }
        }
        refreshRecipeBook(recipeBook);
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleRecipeBookRemove(final ClientboundRecipeBookRemovePacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        ClientRecipeBook recipeBook = this.minecraft.player.getRecipeBook();
        for (RecipeDisplayId id : packet.recipes()) {
            recipeBook.remove(id);
        }
        refreshRecipeBook(recipeBook);
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleRecipeBookSettings(final ClientboundRecipeBookSettingsPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        ClientRecipeBook recipeBook = this.minecraft.player.getRecipeBook();
        recipeBook.setBookSettings(packet.bookSettings());
        refreshRecipeBook(recipeBook);
    }

    private void refreshRecipeBook(final ClientRecipeBook recipeBook) {
        recipeBook.rebuildCollections();
        this.searchTrees.updateRecipes(recipeBook, this.level);
        Screen screen = this.minecraft.gui.screen();
        if (screen instanceof RecipeUpdateListener) {
            RecipeUpdateListener updateListener = (RecipeUpdateListener) screen;
            updateListener.recipesUpdated();
        }
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleUpdateMobEffect(final ClientboundUpdateMobEffectPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        Entity entity = this.level.getEntity(packet.getEntityId());
        if (!(entity instanceof LivingEntity)) {
            return;
        }
        LivingEntity livingEntity = (LivingEntity) entity;
        Holder<MobEffect> effect = packet.getEffect();
        MobEffectInstance mobEffectInstance = new MobEffectInstance(effect, packet.getEffectDurationTicks(), packet.getEffectAmplifier(), packet.isEffectAmbient(), packet.isEffectVisible(), packet.effectShowsIcon(), null);
        if (!packet.shouldBlend()) {
            mobEffectInstance.skipBlending();
        }
        livingEntity.forceAddEffect(mobEffectInstance, null);
    }

    private <T> Registry.PendingTags<T> updateTags(final ResourceKey<? extends Registry<? extends T>> registryKey, final TagNetworkSerialization.NetworkPayload payload) {
        Registry<T> registry = this.registryAccess.lookupOrThrow((ResourceKey) registryKey);
        return registry.prepareTagReload(payload.resolve(registry));
    }

    @Override // net.minecraft.network.protocol.common.ClientCommonPacketListener
    public void handleUpdateTags(final ClientboundUpdateTagsPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        List<Registry.PendingTags<?>> pendingTags = new ArrayList<>(packet.tags().size());
        packet.tags().forEach(key, networkPayload -> {
            pendingTags.add(updateTags(key, networkPayload));
        });
        if (!this.connection.isMemoryConnection()) {
            pendingTags.forEach((v0) -> {
                v0.apply();
            });
        }
        List<ItemStack> searchItems = List.copyOf(CreativeModeTabs.searchTab().getDisplayItems());
        this.searchTrees.updateCreativeTags(searchItems);
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handlePlayerCombatEnd(final ClientboundPlayerCombatEndPacket packet) {
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handlePlayerCombatEnter(final ClientboundPlayerCombatEnterPacket packet) {
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handlePlayerCombatKill(final ClientboundPlayerCombatKillPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        Entity player = this.level.getEntity(packet.playerId());
        if (player == this.minecraft.player) {
            if (this.minecraft.player.shouldShowDeathScreen()) {
                this.minecraft.gui.setScreen(new DeathScreen(packet.message(), this.level.getLevelData().isHardcore(), this.minecraft.player));
            } else {
                this.minecraft.player.respawn();
            }
        }
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleChangeDifficulty(final ClientboundChangeDifficultyPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        this.levelData.setDifficulty(packet.difficulty());
        this.levelData.setDifficultyLocked(packet.locked());
        Screen screen = this.minecraft.gui.screen();
        if (screen instanceof HasDifficultyReaction) {
            HasDifficultyReaction screen2 = (HasDifficultyReaction) screen;
            screen2.onDifficultyChanged();
        }
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleSetCamera(final ClientboundSetCameraPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        Entity entity = packet.getEntity(this.level);
        if (entity != null) {
            this.minecraft.setCameraEntity(entity);
        }
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleInitializeBorder(final ClientboundInitializeBorderPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        WorldBorder border = this.level.getWorldBorder();
        border.setCenter(packet.getNewCenterX(), packet.getNewCenterZ());
        long lerpTime = packet.getLerpTime();
        if (lerpTime > 0) {
            border.lerpSizeBetween(packet.getOldSize(), packet.getNewSize(), lerpTime, this.level.getGameTime());
        } else {
            border.setSize(packet.getNewSize());
        }
        border.setAbsoluteMaxSize(packet.getNewAbsoluteMaxSize());
        border.setWarningBlocks(packet.getWarningBlocks());
        border.setWarningTime(packet.getWarningTime());
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleSetBorderCenter(final ClientboundSetBorderCenterPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        this.level.getWorldBorder().setCenter(packet.getNewCenterX(), packet.getNewCenterZ());
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleSetBorderLerpSize(final ClientboundSetBorderLerpSizePacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        this.level.getWorldBorder().lerpSizeBetween(packet.getOldSize(), packet.getNewSize(), packet.getLerpTime(), this.level.getGameTime());
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleSetBorderSize(final ClientboundSetBorderSizePacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        this.level.getWorldBorder().setSize(packet.getSize());
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleSetBorderWarningDistance(final ClientboundSetBorderWarningDistancePacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        this.level.getWorldBorder().setWarningBlocks(packet.getWarningBlocks());
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleSetBorderWarningDelay(final ClientboundSetBorderWarningDelayPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        this.level.getWorldBorder().setWarningTime(packet.getWarningDelay());
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleTitlesClear(final ClientboundClearTitlesPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        this.minecraft.gui.hud.clearTitles();
        if (packet.shouldResetTimes()) {
            this.minecraft.gui.hud.resetTitleTimes();
        }
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleServerData(final ClientboundServerDataPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        if (this.serverData == null) {
            return;
        }
        this.serverData.motd = packet.motd();
        Optional<U> map = packet.iconBytes().map(ServerData::validateIcon);
        ServerData serverData = this.serverData;
        Objects.requireNonNull(serverData);
        map.ifPresent(this::setIconBytes);
        ServerList.saveSingleServer(this.serverData);
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleCustomChatCompletions(final ClientboundCustomChatCompletionsPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        this.suggestionsProvider.modifyCustomCompletions(packet.action(), packet.entries());
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void setActionBarText(final ClientboundSetActionBarTextPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        this.minecraft.gui.hud.setOverlayMessage(packet.text(), false);
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void setTitleText(final ClientboundSetTitleTextPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        this.minecraft.gui.hud.setTitle(packet.text());
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void setSubtitleText(final ClientboundSetSubtitleTextPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        this.minecraft.gui.hud.setSubtitle(packet.text());
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void setTitlesAnimation(final ClientboundSetTitlesAnimationPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        this.minecraft.gui.hud.setTimes(packet.getFadeIn(), packet.getStay(), packet.getFadeOut());
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleTabListCustomisation(final ClientboundTabListPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        this.minecraft.gui.hud.getTabList().setHeader(packet.header().getString().isEmpty() ? null : packet.header());
        this.minecraft.gui.hud.getTabList().setFooter(packet.footer().getString().isEmpty() ? null : packet.footer());
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleRemoveMobEffect(final ClientboundRemoveMobEffectPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        Entity entity = packet.getEntity(this.level);
        if (entity instanceof LivingEntity) {
            LivingEntity entity2 = (LivingEntity) entity;
            entity2.removeEffectNoUpdate(packet.effect());
        }
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handlePlayerInfoRemove(final ClientboundPlayerInfoRemovePacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        for (UUID profileId : packet.profileIds()) {
            this.minecraft.getPlayerSocialManager().removePlayer(profileId);
            PlayerInfo info = this.playerInfoMap.remove(profileId);
            if (info != null) {
                this.listedPlayers.remove(info);
            }
        }
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handlePlayerInfoUpdate(final ClientboundPlayerInfoUpdatePacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        for (ClientboundPlayerInfoUpdatePacket.Entry entry : packet.newEntries()) {
            PlayerInfo playerInfo = new PlayerInfo((GameProfile) Objects.requireNonNull(entry.profile()), enforcesSecureChat());
            if (this.playerInfoMap.putIfAbsent(entry.profileId(), playerInfo) == null) {
                this.minecraft.getPlayerSocialManager().addPlayer(playerInfo);
            }
        }
        for (ClientboundPlayerInfoUpdatePacket.Entry entry2 : packet.entries()) {
            PlayerInfo info = this.playerInfoMap.get(entry2.profileId());
            if (info == null) {
                LOGGER.warn("Ignoring player info update for unknown player {} ({})", entry2.profileId(), packet.actions());
            } else {
                Iterator it = packet.actions().iterator();
                while (it.hasNext()) {
                    ClientboundPlayerInfoUpdatePacket.Action action = (ClientboundPlayerInfoUpdatePacket.Action) it.next();
                    applyPlayerInfoUpdate(action, entry2, info);
                }
            }
        }
    }

    private void applyPlayerInfoUpdate(final ClientboundPlayerInfoUpdatePacket.Action action, final ClientboundPlayerInfoUpdatePacket.Entry entry, final PlayerInfo info) {
        switch (action) {
            case INITIALIZE_CHAT:
                initializeChatSession(entry, info);
                return;
            case UPDATE_GAME_MODE:
                if (info.getGameMode() != entry.gameMode() && this.minecraft.player != null && this.minecraft.player.getUUID().equals(entry.profileId())) {
                    this.minecraft.player.onGameModeChanged(entry.gameMode());
                }
                info.setGameMode(entry.gameMode());
                return;
            case UPDATE_LISTED:
                if (entry.listed()) {
                    this.listedPlayers.add(info);
                    return;
                } else {
                    this.listedPlayers.remove(info);
                    return;
                }
            case UPDATE_LATENCY:
                info.setLatency(entry.latency());
                return;
            case UPDATE_DISPLAY_NAME:
                info.setTabListDisplayName(entry.displayName());
                return;
            case UPDATE_HAT:
                info.setShowHat(entry.showHat());
                return;
            case UPDATE_LIST_ORDER:
                info.setTabListOrder(entry.listOrder());
                return;
            default:
                return;
        }
    }

    private void initializeChatSession(final ClientboundPlayerInfoUpdatePacket.Entry entry, final PlayerInfo info) {
        GameProfile profile = info.getProfile();
        SignatureValidator signatureValidator = this.minecraft.services().profileKeySignatureValidator();
        if (signatureValidator == null) {
            LOGGER.warn("Ignoring chat session from {} due to missing Services public key", profile.name());
            info.clearChatSession(enforcesSecureChat());
            return;
        }
        RemoteChatSession.Data chatSessionData = entry.chatSession();
        if (chatSessionData != null) {
            try {
                RemoteChatSession chatSession = chatSessionData.validate(profile, signatureValidator);
                info.setChatSession(chatSession);
                return;
            } catch (ProfilePublicKey.ValidationException e) {
                LOGGER.error("Failed to validate profile key for player: '{}'", profile.name(), e);
                info.clearChatSession(enforcesSecureChat());
                return;
            }
        }
        info.clearChatSession(enforcesSecureChat());
    }

    private boolean enforcesSecureChat() {
        return this.minecraft.services().canValidateProfileKeys() && this.serverEnforcesSecureChat;
    }

    public boolean onlineMode() {
        return this.onlineMode;
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handlePlayerAbilities(final ClientboundPlayerAbilitiesPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        Player player = this.minecraft.player;
        player.getAbilities().flying = packet.isFlying();
        player.getAbilities().instabuild = packet.canInstabuild();
        player.getAbilities().invulnerable = packet.isInvulnerable();
        player.getAbilities().mayfly = packet.canFly();
        player.getAbilities().setFlyingSpeed(packet.getFlyingSpeed());
        player.getAbilities().setWalkingSpeed(packet.getWalkingSpeed());
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleGameRuleValues(final ClientboundGameRuleValuesPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        Screen screen = this.minecraft.gui.screen();
        if (screen instanceof InWorldGameRulesScreen) {
            InWorldGameRulesScreen inWorldGameRulesScreen = (InWorldGameRulesScreen) screen;
            inWorldGameRulesScreen.onGameRuleValuesUpdated(packet.values());
        }
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleSoundEvent(final ClientboundSoundPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        this.minecraft.level.playSeededSound(this.minecraft.player, packet.getX(), packet.getY(), packet.getZ(), packet.getSound(), packet.getSource(), packet.getVolume(), packet.getPitch(), packet.getSeed());
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleSoundEntityEvent(final ClientboundSoundEntityPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        Entity entity = this.level.getEntity(packet.getId());
        if (entity == null) {
            return;
        }
        this.minecraft.level.playSeededSound(this.minecraft.player, entity, packet.getSound(), packet.getSource(), packet.getVolume(), packet.getPitch(), packet.getSeed());
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleBossUpdate(final ClientboundBossEventPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        this.minecraft.gui.hud.getBossOverlay().update(packet);
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleItemCooldown(final ClientboundCooldownPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        if (packet.duration() == 0) {
            this.minecraft.player.getCooldowns().removeCooldown(packet.cooldownGroup());
        } else {
            this.minecraft.player.getCooldowns().addCooldown(packet.cooldownGroup(), packet.duration());
        }
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleMoveVehicle(final ClientboundMoveVehiclePacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        Entity vehicle = this.minecraft.player.getRootVehicle();
        if (vehicle != this.minecraft.player && vehicle.isLocalInstanceAuthoritative()) {
            PositionAndRotation target = packet.movingTo();
            Vec3 currentTarget = vehicle.getClientPosition();
            Vec3 targetPos = target.position();
            if (targetPos.distanceTo(currentTarget) > 9.999999747378752E-6d) {
                if (vehicle.isInterpolating()) {
                    vehicle.getInterpolation().cancel();
                }
                vehicle.absSnapTo(targetPos.x(), targetPos.y(), targetPos.z(), target.yRot(), target.xRot());
            }
            this.connection.send(ServerboundMoveVehiclePacket.fromEntity(vehicle));
        }
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleOpenBook(final ClientboundOpenBookPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        ItemStack held = this.minecraft.player.getItemInHand(packet.hand());
        BookViewScreen.BookAccess bookAccess = BookViewScreen.BookAccess.fromItem(held);
        if (bookAccess != null) {
            this.minecraft.gui.setScreen(new BookViewScreen(bookAccess));
        }
    }

    @Override // net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl
    public void handleCustomPayload(final CustomPacketPayload payload) {
        handleUnknownCustomPayload(payload);
    }

    private void handleUnknownCustomPayload(final CustomPacketPayload payload) {
        LOGGER.warn("Unknown custom packet payload: {}", payload.type().id());
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleAddObjective(final ClientboundSetObjectivePacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        String objectiveName = packet.getObjectiveName();
        if (packet.getMethod() == 0) {
            this.scoreboard.addObjective(objectiveName, ObjectiveCriteria.DUMMY, packet.getDisplayName(), packet.getRenderType(), false, packet.getNumberFormat().orElse(null));
            return;
        }
        Objective objective = this.scoreboard.getObjective(objectiveName);
        if (objective != null) {
            if (packet.getMethod() == 1) {
                this.scoreboard.removeObjective(objective);
            } else if (packet.getMethod() == 2) {
                objective.setRenderType(packet.getRenderType());
                objective.setDisplayName(packet.getDisplayName());
                objective.setNumberFormat(packet.getNumberFormat().orElse(null));
            }
        }
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleSetScore(final ClientboundSetScorePacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        String objectiveName = packet.objectiveName();
        ScoreHolder scoreHolder = ScoreHolder.forNameOnly(packet.owner());
        Objective objective = this.scoreboard.getObjective(objectiveName);
        if (objective != null) {
            ScoreAccess score = this.scoreboard.getOrCreatePlayerScore(scoreHolder, objective, true);
            score.set(packet.score());
            score.display(packet.display().orElse(null));
            score.numberFormatOverride(packet.numberFormat().orElse(null));
            return;
        }
        LOGGER.warn("Received packet for unknown scoreboard objective: {}", objectiveName);
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleResetScore(final ClientboundResetScorePacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        String objectiveName = packet.objectiveName();
        ScoreHolder scoreHolder = ScoreHolder.forNameOnly(packet.owner());
        if (objectiveName == null) {
            this.scoreboard.resetAllPlayerScores(scoreHolder);
            return;
        }
        Objective objective = this.scoreboard.getObjective(objectiveName);
        if (objective != null) {
            this.scoreboard.resetSinglePlayerScore(scoreHolder, objective);
        } else {
            LOGGER.warn("Received packet for unknown scoreboard objective: {}", objectiveName);
        }
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleSetDisplayObjective(final ClientboundSetDisplayObjectivePacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        String objectiveName = packet.getObjectiveName();
        Objective objective = objectiveName == null ? null : this.scoreboard.getObjective(objectiveName);
        this.scoreboard.setDisplayObjective(packet.getSlot(), objective);
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleSetPlayerTeamPacket(final ClientboundSetPlayerTeamPacket packet) {
        PlayerTeam team;
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        ClientboundSetPlayerTeamPacket.Action teamAction = packet.getTeamAction();
        if (teamAction == ClientboundSetPlayerTeamPacket.Action.ADD) {
            team = this.scoreboard.addPlayerTeam(packet.getName());
        } else {
            team = this.scoreboard.getPlayerTeam(packet.getName());
            if (team == null) {
                LOGGER.warn("Received packet for unknown team {}: team action: {}, player action: {}", new Object[]{packet.getName(), packet.getTeamAction(), packet.getPlayerAction()});
                return;
            }
        }
        Optional<ClientboundSetPlayerTeamPacket.Parameters> parameters = packet.getParameters();
        PlayerTeam playerTeam = team;
        parameters.ifPresent(p -> {
            playerTeam.setDisplayName(p.displayName());
            playerTeam.setColor(p.color());
            playerTeam.unpackOptions(p.options());
            playerTeam.setNameTagVisibility(p.nameTagVisibility());
            playerTeam.setCollisionRule(p.collisionRule());
            playerTeam.setPlayerPrefix(p.playerPrefix());
            playerTeam.setPlayerSuffix(p.playerSuffix());
        });
        ClientboundSetPlayerTeamPacket.Action playerAction = packet.getPlayerAction();
        if (playerAction == ClientboundSetPlayerTeamPacket.Action.ADD) {
            for (String player : packet.getPlayers()) {
                this.scoreboard.addPlayerToTeam(player, team);
            }
        } else if (playerAction == ClientboundSetPlayerTeamPacket.Action.REMOVE) {
            for (String player2 : packet.getPlayers()) {
                this.scoreboard.removePlayerFromTeam(player2, team);
            }
        }
        if (teamAction == ClientboundSetPlayerTeamPacket.Action.REMOVE) {
            this.scoreboard.removePlayerTeam(team);
        }
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleParticleEvent(final ClientboundLevelParticlesPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        if (packet.count() == 0) {
            tryAddParticle(packet, packet.x(), packet.y(), packet.z(), packet.xMaxSpeed() * packet.xDist(), packet.yMaxSpeed() * packet.yDist(), packet.zMaxSpeed() * packet.zDist());
            return;
        }
        ClientboundLevelParticlesPacket.RandomizationType randomizationType = packet.randomizationType();
        if (randomizationType.isAlternative()) {
            for (int i = 0; i < packet.count(); i++) {
                double xVariance = this.random.nextDouble() * packet.xDist();
                double yVariance = this.random.nextDouble() * packet.yDist();
                double zVariance = this.random.nextDouble() * packet.zDist();
                double xa = packet.xMaxSpeed();
                double ya = packet.yMaxSpeed();
                double za = packet.zMaxSpeed();
                if (randomizationType == ClientboundLevelParticlesPacket.RandomizationType.ALTERNATIVE_WITH_SPEED) {
                    xa *= this.random.nextDouble();
                    ya *= this.random.nextDouble();
                    za *= this.random.nextDouble();
                }
                if (!tryAddParticle(packet, packet.x() + xVariance, packet.y() + yVariance, packet.z() + zVariance, xa, ya, za)) {
                    return;
                }
            }
            return;
        }
        for (int i2 = 0; i2 < packet.count(); i2++) {
            double xVariance2 = this.random.nextGaussian() * packet.xDist();
            double yVariance2 = this.random.nextGaussian() * packet.yDist();
            double zVariance2 = this.random.nextGaussian() * packet.zDist();
            if (!tryAddParticle(packet, packet.x() + xVariance2, packet.y() + yVariance2, packet.z() + zVariance2, this.random.nextGaussian() * packet.xMaxSpeed(), this.random.nextGaussian() * packet.yMaxSpeed(), this.random.nextGaussian() * packet.zMaxSpeed())) {
                return;
            }
        }
    }

    private boolean tryAddParticle(final ClientboundLevelParticlesPacket packet, final double x, final double y, final double z, final double xa, final double ya, final double za) {
        try {
            this.level.addParticle(packet.particle(), packet.overrideLimiter(), packet.alwaysShow(), x, y, z, xa, ya, za);
            return true;
        } catch (Throwable th) {
            LOGGER.warn("Could not spawn particle effect {}", packet.particle());
            return false;
        }
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleUpdateAttributes(final ClientboundUpdateAttributesPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        Entity entity = this.level.getEntity(packet.getEntityId());
        if (entity == null) {
            return;
        }
        if (!(entity instanceof LivingEntity)) {
            throw new IllegalStateException("Server tried to update attributes of a non-living entity (actually: " + String.valueOf(entity) + ")");
        }
        LivingEntity livingEntity = (LivingEntity) entity;
        AttributeMap attributes = livingEntity.getAttributes();
        for (ClientboundUpdateAttributesPacket.AttributeSnapshot attribute : packet.getValues()) {
            AttributeInstance instance = attributes.getInstance(attribute.attribute());
            if (instance == null) {
                LOGGER.warn("Entity {} does not have attribute {}", entity, attribute.attribute().getRegisteredName());
            } else {
                instance.setBaseValue(attribute.base());
                instance.removeModifiers();
                for (AttributeModifier modifier : attribute.modifiers()) {
                    instance.addTransientModifier(modifier);
                }
            }
        }
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handlePlaceRecipe(final ClientboundPlaceGhostRecipePacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        AbstractContainerMenu containerMenu = this.minecraft.player.containerMenu;
        if (containerMenu.containerId != packet.containerId()) {
            return;
        }
        Screen screen = this.minecraft.gui.screen();
        if (screen instanceof RecipeUpdateListener) {
            RecipeUpdateListener listener = (RecipeUpdateListener) screen;
            listener.fillGhostRecipe(packet.recipeDisplay());
        }
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleLightUpdatePacket(final ClientboundLightUpdatePacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        int x = packet.x();
        int z = packet.z();
        ClientboundLightUpdatePacketData lightData = packet.lightData();
        this.level.queueLightUpdate(() -> {
            applyLightData(x, z, lightData, true);
        });
    }

    private void applyLightData(final int x, final int z, final ClientboundLightUpdatePacketData lightData, final boolean scheduleRebuild) {
        LevelLightEngine lightEngine = this.level.getChunkSource().getLightEngine();
        BitSet skyYMask = lightData.skyYMask();
        BitSet emptySkyYMask = lightData.emptySkyYMask();
        Iterator<byte[]> skyUpdates = lightData.skyUpdates().iterator();
        readSectionList(x, z, lightEngine, LightLayer.SKY, skyYMask, emptySkyYMask, skyUpdates, scheduleRebuild);
        BitSet blockYMask = lightData.blockYMask();
        BitSet emptyBlockYMask = lightData.emptyBlockYMask();
        Iterator<byte[]> blockUpdates = lightData.blockUpdates().iterator();
        readSectionList(x, z, lightEngine, LightLayer.BLOCK, blockYMask, emptyBlockYMask, blockUpdates, scheduleRebuild);
        lightEngine.setLightEnabled(new ChunkPos(x, z), true);
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleMerchantOffers(final ClientboundMerchantOffersPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        AbstractContainerMenu menu = this.minecraft.player.containerMenu;
        if (packet.getContainerId() == menu.containerId && (menu instanceof MerchantMenu)) {
            MerchantMenu merchantMenu = (MerchantMenu) menu;
            merchantMenu.setOffers(packet.getOffers());
            merchantMenu.setXp(packet.getVillagerXp());
            merchantMenu.setMerchantLevel(packet.getVillagerLevel());
            merchantMenu.setShowProgressBar(packet.showProgress());
            merchantMenu.setCanRestock(packet.canRestock());
        }
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleSetChunkCacheRadius(final ClientboundSetChunkCacheRadiusPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        this.serverChunkRadius = packet.getRadius();
        this.minecraft.options.setServerRenderDistance(this.serverChunkRadius);
        this.level.getChunkSource().updateViewRadius(packet.getRadius());
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleSetSimulationDistance(final ClientboundSetSimulationDistancePacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        this.serverSimulationDistance = packet.simulationDistance();
        this.level.setServerSimulationDistance(this.serverSimulationDistance);
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleSetChunkCacheCenter(final ClientboundSetChunkCacheCenterPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        this.level.getChunkSource().updateViewCenter(packet.getX(), packet.getZ());
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleBlockChangedAck(final ClientboundBlockChangedAckPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        this.level.handleBlockChangedAck(packet.sequence());
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleBundlePacket(final ClientboundBundlePacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        for (Packet<? super ClientGamePacketListener> subPacket : packet.subPackets()) {
            subPacket.handle(this);
        }
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleProjectilePowerPacket(final ClientboundProjectilePowerPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        Entity entity = this.level.getEntity(packet.getId());
        if (entity instanceof AbstractHurtingProjectile) {
            AbstractHurtingProjectile projectile = (AbstractHurtingProjectile) entity;
            projectile.accelerationPower = packet.getAccelerationPower();
        }
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleChunkBatchStart(final ClientboundChunkBatchStartPacket packet) {
        this.chunkBatchSizeCalculator.onBatchStart();
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleChunkBatchFinished(final ClientboundChunkBatchFinishedPacket packet) {
        this.chunkBatchSizeCalculator.onBatchFinished(packet.batchSize());
        send(new ServerboundChunkBatchReceivedPacket(this.chunkBatchSizeCalculator.getDesiredChunksPerTick()));
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleDebugSample(final ClientboundDebugSamplePacket packet) {
        this.minecraft.getDebugOverlay().logRemoteSample(packet.sample(), packet.debugSampleType());
    }

    @Override // net.minecraft.network.protocol.ping.ClientPongPacketListener
    public void handlePongResponse(final ClientboundPongResponsePacket packet) {
        this.pingDebugMonitor.onPongReceived(packet);
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleTestInstanceBlockStatus(final ClientboundTestInstanceBlockStatus packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        Screen screen = this.minecraft.gui.screen();
        if (screen instanceof TestInstanceBlockEditScreen) {
            TestInstanceBlockEditScreen editScreen = (TestInstanceBlockEditScreen) screen;
            editScreen.setStatus(packet.status(), packet.size());
        }
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleWaypoint(final ClientboundTrackedWaypointPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        packet.apply(this.waypointManager);
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleDebugChunkValue(final ClientboundDebugChunkValuePacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        this.debugSubscriber.updateChunk(this.level.getGameTime(), packet.chunkPos(), packet.update());
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleDebugBlockValue(final ClientboundDebugBlockValuePacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        this.debugSubscriber.updateBlock(this.level.getGameTime(), packet.blockPos(), packet.update());
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleDebugEntityValue(final ClientboundDebugEntityValuePacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        Entity entity = this.level.getEntity(packet.entityId());
        if (entity != null) {
            this.debugSubscriber.updateEntity(this.level.getGameTime(), entity, packet.update());
        }
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleDebugEvent(final ClientboundDebugEventPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        this.debugSubscriber.pushEvent(this.level.getGameTime(), packet.event());
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleGameTestHighlightPos(final ClientboundGameTestHighlightPosPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        this.minecraft.levelExtractor.gameTestBlockHighlightRenderer.highlightPos(packet.absolutePos(), packet.relativePos());
    }

    @Override // net.minecraft.network.protocol.game.ClientGamePacketListener
    public void handleLowDiskSpaceWarning(final ClientboundLowDiskSpaceWarningPacket packet) {
        this.minecraft.sendLowDiskSpaceWarning();
    }

    private void readSectionList(final int chunkX, final int chunkZ, final LevelLightEngine lightEngine, final LightLayer layer, final BitSet yMask, final BitSet emptyYMask, final Iterator<byte[]> updates, final boolean scheduleRebuild) {
        for (int sectionIndex = 0; sectionIndex < lightEngine.getLightSectionCount(); sectionIndex++) {
            int sectionY = lightEngine.getMinLightSection() + sectionIndex;
            boolean haveData = yMask.get(sectionIndex);
            boolean haveEmpty = emptyYMask.get(sectionIndex);
            if (haveData || haveEmpty) {
                lightEngine.queueSectionData(layer, SectionPos.of(chunkX, sectionY, chunkZ), haveData ? new DataLayer((byte[]) updates.next().clone()) : new DataLayer());
                if (scheduleRebuild) {
                    this.level.setSectionDirtyWithNeighbors(chunkX, sectionY, chunkZ);
                }
            }
        }
    }

    public Connection getConnection() {
        return this.connection;
    }

    @Override // net.minecraft.network.PacketListener
    public boolean isAcceptingMessages() {
        return this.connection.isConnected() && !this.closed;
    }

    public Collection<PlayerInfo> getListedOnlinePlayers() {
        return this.listedPlayers;
    }

    public Collection<PlayerInfo> getOnlinePlayers() {
        return this.playerInfoMap.values();
    }

    public Collection<UUID> getOnlinePlayerIds() {
        return this.playerInfoMap.keySet();
    }

    public PlayerInfo getPlayerInfo(final UUID player) {
        return this.playerInfoMap.get(player);
    }

    public PlayerInfo getPlayerInfo(final String player) {
        for (PlayerInfo playerInfo : this.playerInfoMap.values()) {
            if (playerInfo.getProfile().name().equals(player)) {
                return playerInfo;
            }
        }
        return null;
    }

    public Map<UUID, PlayerInfo> getSeenPlayers() {
        return this.seenPlayers;
    }

    public PlayerInfo getPlayerInfoIgnoreCase(final String player) {
        for (PlayerInfo playerInfo : this.playerInfoMap.values()) {
            if (playerInfo.getProfile().name().equalsIgnoreCase(player)) {
                return playerInfo;
            }
        }
        return null;
    }

    public GameProfile getLocalGameProfile() {
        return this.localGameProfile;
    }

    public ClientAdvancements getAdvancements() {
        return this.advancements;
    }

    public ClientLevel getLevel() {
        return this.level;
    }

    public DebugQueryHandler getDebugQueryHandler() {
        return this.debugQueryHandler;
    }

    public Set<ResourceKey<Level>> levels() {
        return this.levels;
    }

    public RegistryAccess.Frozen registryAccess() {
        return this.registryAccess;
    }

    public void markMessageAsProcessed(final MessageSignature signature, final boolean wasShown) {
        if (this.lastSeenMessages.addPending(signature, wasShown) && this.lastSeenMessages.offset() > 64) {
            sendChatAcknowledgement();
        }
    }

    private void sendChatAcknowledgement() {
        int offset = this.lastSeenMessages.getAndClearOffset();
        if (offset > 0) {
            send(new ServerboundChatAckPacket(offset));
        }
    }

    public void sendChat(final String content) {
        Instant timeStamp = Instant.now();
        long salt = SigningCryptoUtils.SaltSupplier.getLong();
        LastSeenMessagesTracker.Update lastSeenUpdate = this.lastSeenMessages.generateAndApplyUpdate();
        MessageSignature signature = this.signedMessageEncoder.pack(new SignedMessageBody(content, timeStamp, salt, lastSeenUpdate.lastSeen()));
        send(new ServerboundChatPacket(content, timeStamp, salt, Optional.ofNullable(signature), lastSeenUpdate.update()));
    }

    public void sendCommand(final String command) {
        SignableCommand<?> signableCommand = this.commandSuggestions.parse(command, this.suggestionsProvider).signables();
        if (signableCommand.arguments().isEmpty()) {
            send(new ServerboundChatCommandPacket(command));
            return;
        }
        Instant timeStamp = Instant.now();
        long salt = SigningCryptoUtils.SaltSupplier.getLong();
        LastSeenMessagesTracker.Update lastSeenUpdate = this.lastSeenMessages.generateAndApplyUpdate();
        ArgumentSignatures argumentSignatures = ArgumentSignatures.signCommand(signableCommand, argument -> {
            SignedMessageBody signedBody = new SignedMessageBody(argument, timeStamp, salt, lastSeenUpdate.lastSeen());
            return this.signedMessageEncoder.pack(signedBody);
        });
        send(new ServerboundChatCommandSignedPacket(command, timeStamp, salt, argumentSignatures, lastSeenUpdate.update()));
    }

    public void sendUnattendedCommand(final String command, final Screen screenAfterCommand) {
        switch (this.commandSuggestions.verifyCommand(command, this.suggestionsProvider, this.restrictedSuggestionsProvider)) {
            case NO_ISSUES:
                send(new ServerboundChatCommandPacket(command));
                this.minecraft.gui.setScreen(screenAfterCommand);
                return;
            case PARSE_ERRORS:
                openCommandSendConfirmationWindow(command, "multiplayer.confirm_command.parse_errors", screenAfterCommand);
                return;
            case PERMISSIONS_REQUIRED:
                openCommandSendConfirmationWindow(command, "multiplayer.confirm_command.permissions_required", screenAfterCommand);
                return;
            case SIGNATURE_REQUIRED:
                openSignedCommandSendConfirmationWindow(command, "multiplayer.confirm_command.signature_required", screenAfterCommand);
                return;
            default:
                return;
        }
    }

    private void openSendConfirmationWindow(final String command, final String messageKey, final Component acceptButton, final Runnable onAccept) {
        Screen currentScreen = this.minecraft.gui.screen();
        this.minecraft.gui.setScreen(new ConfirmScreen(result -> {
            if (result) {
                onAccept.run();
            } else {
                this.minecraft.gui.setScreen(currentScreen);
            }
        }, COMMAND_SEND_CONFIRM_TITLE, Component.translatable(messageKey, Component.literal(command).withStyle(ChatFormatting.YELLOW)), acceptButton, currentScreen != null ? CommonComponents.GUI_BACK : CommonComponents.GUI_CANCEL));
    }

    private void openCommandSendConfirmationWindow(final String command, final String messageKey, final Screen screenAfterCommand) {
        openSendConfirmationWindow(command, messageKey, BUTTON_RUN_COMMAND, () -> {
            send(new ServerboundChatCommandPacket(command));
            this.minecraft.gui.setScreen(screenAfterCommand);
        });
    }

    private void openSignedCommandSendConfirmationWindow(final String command, final String messageKey, final Screen screenAfterCommand) {
        boolean canOpenChatScreen = screenAfterCommand == null && this.minecraft.player != null && this.minecraft.player.chatAbilities().canSendCommands();
        if (canOpenChatScreen) {
            openSendConfirmationWindow(command, messageKey, BUTTON_SUGGEST_COMMAND, () -> {
                this.minecraft.gui.openChatAndAddText(ChatComponent.ChatMethod.COMMAND, command);
            });
        } else {
            openSendConfirmationWindow(command, messageKey, CommonComponents.GUI_COPY_TO_CLIPBOARD, () -> {
                this.minecraft.keyboardHandler.setClipboard("/" + command);
                this.minecraft.gui.setScreen(screenAfterCommand);
            });
        }
    }

    public void broadcastClientInformation(final ClientInformation information) {
        if (!information.equals(this.remoteClientInformation)) {
            send(new ServerboundClientInformationPacket(information));
            this.remoteClientInformation = information;
        }
    }

    @Override // net.minecraft.network.TickablePacketListener
    public void tick() {
        if (this.chatSession != null && this.minecraft.getProfileKeyPairManager().shouldRefreshKeyPair()) {
            prepareKeyPair();
        }
        if (this.keyPairFuture != null && this.keyPairFuture.isDone()) {
            this.keyPairFuture.join().ifPresent(this::setKeyPair);
            this.keyPairFuture = null;
        }
        sendDeferredPackets();
        if (this.minecraft.getDebugOverlay().showNetworkCharts()) {
            this.pingDebugMonitor.tick();
        }
        if (this.level != null) {
            this.debugSubscriber.tick(this.level.getGameTime());
        }
        this.telemetryManager.tick();
        if (this.levelLoadTracker != null) {
            this.levelLoadTracker.tickClientLoad();
            if (this.levelLoadTracker.isLevelReady()) {
                notifyPlayerLoaded();
                this.levelLoadTracker = null;
            }
        }
    }

    private void notifyPlayerLoaded() {
        if (!hasClientLoaded()) {
            this.connection.send(new ServerboundPlayerLoadedPacket());
            setClientLoaded(true);
        }
    }

    public Runnable getPlayerCompiledSectionCallback() {
        if (this.levelLoadTracker != null) {
            return this.levelLoadTracker.getPlayerCompiledSectionCallback();
        }
        return null;
    }

    public void prepareKeyPair() {
        this.keyPairFuture = this.minecraft.getProfileKeyPairManager().prepareKeyPair();
    }

    private void setKeyPair(final ProfileKeyPair keyPair) {
        if (!this.minecraft.isLocalPlayer(this.localGameProfile.id())) {
            return;
        }
        if (this.chatSession != null && this.chatSession.keyPair().equals(keyPair)) {
            return;
        }
        this.chatSession = LocalChatSession.create(keyPair);
        this.signedMessageEncoder = this.chatSession.createMessageEncoder(this.localGameProfile.id());
        send(new ServerboundChatSessionUpdatePacket(this.chatSession.asRemote().asData()));
    }

    @Override // net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl
    protected DialogConnectionAccess createDialogAccess() {
        return new ClientCommonPacketListenerImpl.CommonDialogAccess(this) { // from class: net.minecraft.client.multiplayer.ClientPacketListener.1
            final /* synthetic */ ClientPacketListener this$0;

            {
                Objects.requireNonNull(this);
                this.this$0 = this;
            }

            @Override // net.minecraft.client.gui.screens.dialog.DialogConnectionAccess
            public void runCommand(final String command, final Screen activeScreen) {
                this.this$0.sendUnattendedCommand(command, activeScreen);
            }
        };
    }

    public ServerData getServerData() {
        return this.serverData;
    }

    public FeatureFlagSet enabledFeatures() {
        return this.enabledFeatures;
    }

    public boolean isFeatureEnabled(final FeatureFlagSet requiredFlags) {
        return requiredFlags.isSubsetOf(enabledFeatures());
    }

    public Scoreboard scoreboard() {
        return this.scoreboard;
    }

    public void updateSearchTrees() {
        this.searchTrees.rebuildAfterLanguageChange();
    }

    public SessionSearchTrees searchTrees() {
        return this.searchTrees;
    }

    public void registerForCleaning(final CacheSlot<?, ?> slot) {
        this.cacheSlots.add(new WeakReference<>(slot));
    }

    public HashedPatchMap.HashGenerator decoratedHashOpsGenenerator() {
        return this.decoratedHashOpsGenerator;
    }

    public ClientWaypointManager getWaypointManager() {
        return this.waypointManager;
    }

    public DebugValueAccess createDebugValueAccess() {
        return this.debugSubscriber.createDebugValueAccess(this.level);
    }

    public boolean hasClientLoaded() {
        return this.clientLoaded;
    }

    private void setClientLoaded(final boolean loaded) {
        this.clientLoaded = loaded;
    }

    public ClientClockManager clockManager() {
        return this.clockManager;
    }
}
