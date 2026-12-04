package net.minecraft.server.level;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.common.hash.HashCode;
import com.google.common.net.InetAddresses;
import com.mojang.authlib.GameProfile;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.datafixers.util.Either;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.BooleanSupplier;
import java.util.stream.Collectors;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Holder;
import net.minecraft.core.SectionPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.TypedDataComponent;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.locale.Language;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.PacketSendListener;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.OutgoingChatMessage;
import net.minecraft.network.chat.RemoteChatSession;
import net.minecraft.network.chat.ResolutionContext;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ClientboundPostEffectsPacket;
import net.minecraft.network.protocol.common.ClientboundShowDialogPacket;
import net.minecraft.network.protocol.game.ClientboundAnimatePacket;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundChangeDifficultyPacket;
import net.minecraft.network.protocol.game.ClientboundContainerClosePacket;
import net.minecraft.network.protocol.game.ClientboundContainerSetContentPacket;
import net.minecraft.network.protocol.game.ClientboundContainerSetDataPacket;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import net.minecraft.network.protocol.game.ClientboundGameEventPacket;
import net.minecraft.network.protocol.game.ClientboundHurtAnimationPacket;
import net.minecraft.network.protocol.game.ClientboundMerchantOffersPacket;
import net.minecraft.network.protocol.game.ClientboundMountScreenOpenPacket;
import net.minecraft.network.protocol.game.ClientboundOpenBookPacket;
import net.minecraft.network.protocol.game.ClientboundOpenScreenPacket;
import net.minecraft.network.protocol.game.ClientboundOpenSignEditorPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerAbilitiesPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerCombatEndPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerCombatEnterPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerCombatKillPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerLookAtPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerRotationPacket;
import net.minecraft.network.protocol.game.ClientboundRemoveMobEffectPacket;
import net.minecraft.network.protocol.game.ClientboundRespawnPacket;
import net.minecraft.network.protocol.game.ClientboundServerDataPacket;
import net.minecraft.network.protocol.game.ClientboundSetCameraPacket;
import net.minecraft.network.protocol.game.ClientboundSetCursorItemPacket;
import net.minecraft.network.protocol.game.ClientboundSetPassengersPacket;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.network.protocol.game.ClientboundUpdateMobEffectPacket;
import net.minecraft.network.protocol.game.CommonPlayerSpawnInfo;
import net.minecraft.network.protocol.status.ServerStatus;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.server.dedicated.DedicatedServer;
import net.minecraft.server.dialog.Dialog;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.server.network.TextFilter;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.server.players.PlayerList;
import net.minecraft.server.waypoints.ServerWaypointManager;
import net.minecraft.stats.ServerRecipeBook;
import net.minecraft.stats.ServerStatsCounter;
import net.minecraft.stats.Stat;
import net.minecraft.stats.Stats;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.HashOps;
import net.minecraft.util.Mth;
import net.minecraft.util.Prediction;
import net.minecraft.util.ProblemReporter;
import net.minecraft.util.Unit;
import net.minecraft.util.Util;
import net.minecraft.util.debug.DebugSubscription;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.Container;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.attribute.BedRule;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntitySpawnRequest;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.PositionMoveRotation;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.animal.happyghast.HappyGhast;
import net.minecraft.world.entity.animal.nautilus.AbstractNautilus;
import net.minecraft.world.entity.animal.parrot.Parrot;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Strider;
import net.minecraft.world.entity.monster.warden.WardenSpawnTracker;
import net.minecraft.world.entity.player.ChatVisiblity;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerListener;
import net.minecraft.world.inventory.ContainerSynchronizer;
import net.minecraft.world.inventory.HorseInventoryMenu;
import net.minecraft.world.inventory.NautilusInventoryMenu;
import net.minecraft.world.inventory.RemoteSlot;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemCooldowns;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.item.ServerItemCooldowns;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.item.component.WrittenBookContent;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractBedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RespawnAnchorBlock;
import net.minecraft.world.level.block.entity.CommandBlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignTextSlot;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.lighting.ChunkSkyLightSources;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.ScoreHolder;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.Team;
import net.minecraft.world.scores.TeamColor;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/server/level/ServerPlayer.class */
public class ServerPlayer extends Player {
    private static final int NEUTRAL_MOB_DEATH_NOTIFICATION_RADII_XZ = 32;
    private static final int NEUTRAL_MOB_DEATH_NOTIFICATION_RADII_Y = 10;
    private static final int FLY_STAT_RECORDING_SPEED = 25;
    public static final double BLOCK_INTERACTION_DISTANCE_VERIFICATION_BUFFER = 1.0d;
    public static final double ENTITY_INTERACTION_DISTANCE_VERIFICATION_BUFFER = 3.0d;
    public static final int ENDER_PEARL_TICKET_RADIUS = 2;
    public static final String ENDER_PEARLS_TAG = "ender_pearls";
    public static final String ENDER_PEARL_DIMENSION_TAG = "ender_pearl_dimension";
    public static final String TAG_DIMENSION = "Dimension";
    private static final boolean DEFAULT_SEEN_CREDITS = false;
    private static final boolean DEFAULT_SPAWN_EXTRA_PARTICLES_ON_FALL = false;
    public ServerGamePacketListenerImpl connection;
    private final MinecraftServer server;
    public final ServerPlayerGameMode gameMode;
    private final PlayerAdvancements advancements;
    private final ServerStatsCounter stats;
    private float lastRecordedHealthAndAbsorption;
    private int lastRecordedFoodLevel;
    private int lastRecordedAirLevel;
    private int lastRecordedArmor;
    private int lastRecordedLevel;
    private int lastRecordedExperience;
    private float lastSentHealth;
    private int lastSentFood;
    private boolean lastFoodSaturationZero;
    private int lastSentExp;
    private ChatVisiblity chatVisibility;
    private ParticleStatus particleStatus;
    private boolean canChatColor;
    private long lastActionTime;
    private Entity camera;
    private boolean isChangingDimension;
    public boolean seenCredits;
    private final ServerRecipeBook recipeBook;
    private Vec3 levitationStartPos;
    private int levitationStartTime;
    private boolean disconnected;
    private int requestedViewDistance;
    private String language;
    private Vec3 startingToFallPosition;
    private Vec3 enteredNetherPosition;
    private Vec3 enteredLavaOnVehiclePosition;
    private Vec3 currentExplosionImpactPos;
    private Entity currentExplosionCause;
    private SectionPos lastSectionPos;
    private ChunkTrackingView chunkTrackingView;
    private RespawnConfig respawnConfig;
    private final TextFilter textFilter;
    private boolean textFilteringEnabled;
    private boolean allowsListing;
    private boolean spawnExtraParticlesOnFall;
    private WardenSpawnTracker wardenSpawnTracker;
    private BlockPos raidOmenPosition;
    private Vec3 lastKnownClientMovement;
    private Input lastClientInput;
    private final Set<ThrownEnderpearl> enderPearls;
    private boolean postEffectsDirty;
    private long timeEntitySatOnShoulder;
    private CompoundTag shoulderEntityLeft;
    private CompoundTag shoulderEntityRight;
    private final ContainerSynchronizer containerSynchronizer;
    private final ContainerListener containerListener;
    private RemoteChatSession chatSession;
    public final Object object;
    private final CommandSource commandSource;
    private Set<DebugSubscription<?>> requestedDebugSubscriptions;
    private int containerCounter;
    public boolean wonGame;
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final AttributeModifier CREATIVE_BLOCK_INTERACTION_RANGE_MODIFIER = new AttributeModifier(Identifier.withDefaultNamespace("creative_mode_block_range"), 0.5d, AttributeModifier.Operation.ADD_VALUE);
    private static final AttributeModifier CREATIVE_ENTITY_INTERACTION_RANGE_MODIFIER = new AttributeModifier(Identifier.withDefaultNamespace("creative_mode_entity_range"), 2.0d, AttributeModifier.Operation.ADD_VALUE);
    private static final Component SPAWN_SET_MESSAGE = Component.translatable("block.minecraft.set_spawn");
    private static final AttributeModifier WAYPOINT_TRANSMIT_RANGE_CROUCH_MODIFIER = new AttributeModifier(Identifier.withDefaultNamespace("waypoint_transmit_range_crouch"), -1.0d, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);

    public ServerPlayer(final MinecraftServer server, final ServerLevel level, final GameProfile gameProfile, final ClientInformation clientInformation) {
        super(level, gameProfile);
        this.lastRecordedHealthAndAbsorption = Float.NaN;
        this.lastRecordedFoodLevel = ChunkSkyLightSources.NEGATIVE_INFINITY;
        this.lastRecordedAirLevel = ChunkSkyLightSources.NEGATIVE_INFINITY;
        this.lastRecordedArmor = ChunkSkyLightSources.NEGATIVE_INFINITY;
        this.lastRecordedLevel = ChunkSkyLightSources.NEGATIVE_INFINITY;
        this.lastRecordedExperience = ChunkSkyLightSources.NEGATIVE_INFINITY;
        this.lastSentHealth = -1.0E8f;
        this.lastSentFood = -99999999;
        this.lastFoodSaturationZero = true;
        this.lastSentExp = -99999999;
        this.chatVisibility = ChatVisiblity.FULL;
        this.particleStatus = ParticleStatus.ALL;
        this.canChatColor = true;
        this.lastActionTime = Util.getMillis();
        this.seenCredits = false;
        this.requestedViewDistance = 2;
        this.language = Language.DEFAULT;
        this.lastSectionPos = SectionPos.of(0, 0, 0);
        this.chunkTrackingView = ChunkTrackingView.EMPTY;
        this.spawnExtraParticlesOnFall = false;
        this.wardenSpawnTracker = new WardenSpawnTracker();
        this.lastKnownClientMovement = Vec3.ZERO;
        this.lastClientInput = Input.EMPTY;
        this.enderPearls = new HashSet();
        this.postEffectsDirty = true;
        this.shoulderEntityLeft = new CompoundTag();
        this.shoulderEntityRight = new CompoundTag();
        this.containerSynchronizer = new ContainerSynchronizer(this) { // from class: net.minecraft.server.level.ServerPlayer.1
            private final LoadingCache<TypedDataComponent<?>, Integer> cache;
            final /* synthetic */ ServerPlayer this$0;

            {
                Objects.requireNonNull(this);
                this.this$0 = this;
                this.cache = CacheBuilder.newBuilder().maximumSize(256L).build(new CacheLoader<TypedDataComponent<?>, Integer>(this) { // from class: net.minecraft.server.level.ServerPlayer.1.1
                    private final DynamicOps<HashCode> registryHashOps;
                    final /* synthetic */ AnonymousClass1 this$1;

                    {
                        Objects.requireNonNull(this);
                        this.this$1 = this;
                        this.registryHashOps = this.this$1.this$0.registryAccess().createSerializationContext(HashOps.CRC32C_INSTANCE);
                    }

                    public Integer load(final TypedDataComponent<?> component) {
                        return Integer.valueOf(((HashCode) component.encodeValue(this.registryHashOps).getOrThrow(msg -> {
                            return new IllegalArgumentException("Failed to hash " + String.valueOf(component) + ": " + msg);
                        })).asInt());
                    }
                });
            }

            @Override // net.minecraft.world.inventory.ContainerSynchronizer
            public void sendInitialData(final AbstractContainerMenu container, final List<ItemStack> slotItems, final ItemStack carriedItem, final int[] dataSlots) {
                this.this$0.connection.send(new ClientboundContainerSetContentPacket(container.containerId, container.incrementStateId(), slotItems, carriedItem));
                for (int slot = 0; slot < dataSlots.length; slot++) {
                    broadcastDataValue(container, slot, dataSlots[slot]);
                }
            }

            @Override // net.minecraft.world.inventory.ContainerSynchronizer
            public void sendSlotChange(final AbstractContainerMenu container, final int slotIndex, final ItemStack itemStack) {
                this.this$0.connection.send(new ClientboundContainerSetSlotPacket(container.containerId, container.incrementStateId(), slotIndex, itemStack));
            }

            @Override // net.minecraft.world.inventory.ContainerSynchronizer
            public void sendCarriedChange(final AbstractContainerMenu container, final ItemStack itemStack) {
                this.this$0.connection.send(new ClientboundSetCursorItemPacket(itemStack));
            }

            @Override // net.minecraft.world.inventory.ContainerSynchronizer
            public void sendDataChange(final AbstractContainerMenu container, final int id, final int value) {
                broadcastDataValue(container, id, value);
            }

            private void broadcastDataValue(final AbstractContainerMenu container, final int id, final int value) {
                this.this$0.connection.send(new ClientboundContainerSetDataPacket(container.containerId, id, value));
            }

            @Override // net.minecraft.world.inventory.ContainerSynchronizer
            public RemoteSlot createSlot() {
                LoadingCache<TypedDataComponent<?>, Integer> loadingCache = this.cache;
                Objects.requireNonNull(loadingCache);
                return new RemoteSlot.Synchronized((v1) -> {
                    return r2.getUnchecked(v1);
                });
            }
        };
        this.containerListener = new ContainerListener(this) { // from class: net.minecraft.server.level.ServerPlayer.2
            final /* synthetic */ ServerPlayer this$0;

            {
                Objects.requireNonNull(this);
                this.this$0 = this;
            }

            @Override // net.minecraft.world.inventory.ContainerListener
            public void slotChanged(final AbstractContainerMenu container, final int slotIndex, final ItemStack changedItem) {
                Slot slot = container.getSlot(slotIndex);
                if (!(slot instanceof ResultSlot) && slot.container == this.this$0.getInventory()) {
                    CriteriaTriggers.INVENTORY_CHANGED.trigger(this.this$0, this.this$0.getInventory(), changedItem);
                }
            }

            @Override // net.minecraft.world.inventory.ContainerListener
            public void dataChanged(final AbstractContainerMenu container, final int id, final int value) {
            }
        };
        this.commandSource = new CommandSource(this) { // from class: net.minecraft.server.level.ServerPlayer.3
            final /* synthetic */ ServerPlayer this$0;

            {
                Objects.requireNonNull(this);
                this.this$0 = this;
            }

            @Override // net.minecraft.commands.CommandSource
            public boolean acceptsSuccess() {
                return ((Boolean) this.this$0.level().getGameRules().get(GameRules.SEND_COMMAND_FEEDBACK)).booleanValue();
            }

            @Override // net.minecraft.commands.CommandSource
            public boolean acceptsFailure() {
                return true;
            }

            @Override // net.minecraft.commands.CommandSource
            public boolean shouldInformAdmins() {
                return true;
            }

            @Override // net.minecraft.commands.CommandSource
            public void sendSystemMessage(final Component message) {
                this.this$0.sendSystemMessage(message);
            }
        };
        this.requestedDebugSubscriptions = Set.of();
        this.server = server;
        this.textFilter = server.createTextFilterForPlayer(this);
        this.gameMode = server.createGameModeForPlayer(this);
        this.gameMode.setGameModeForPlayer(calculateGameModeForNewPlayer(null), null);
        this.recipeBook = new ServerRecipeBook(id, output -> {
            server.getRecipeManager().listDisplaysForRecipe(id, output);
        });
        this.stats = server.getPlayerList().getPlayerStats(this);
        this.advancements = server.getPlayerList().getPlayerAdvancements(this);
        updateOptions(clientInformation);
        this.object = null;
    }

    @Override // net.minecraft.world.entity.Entity
    public void updateFallDistanceAndCheckFallDamageForClientControlledEntity(final Vec3 movement, final boolean onGround) {
        if (movement.y < RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
            fallDamageResettingHack(position().subtract(movement));
        }
        super.updateFallDistanceAndCheckFallDamageForClientControlledEntity(movement, onGround);
    }

    public void fallDamageResettingHack(final Vec3 fromPos) {
        Vec3 toPos = position();
        BlockGetter.forEachBlockIntersectedBetween(fromPos, toPos, getBoundingBox(), pos, i -> {
            BlockState state = level().getBlockState(pos);
            if (isFallDamageResettingPortal(state) || (state.is((TagKey) BlockTags.FALL_DAMAGE_RESETTING) && state.getEntityInsideCollisionShape(level(), pos, this).clip(fromPos, toPos, pos) != null)) {
                resetFallDistance();
            }
            FluidState fluidState = state.getFluidState();
            if (collidedWithFluid(fluidState, pos, fromPos, toPos)) {
                this.fluidInteraction.visitedFluidDuringMovement(fluidState.getType());
                return true;
            }
            return true;
        });
    }

    private boolean isFallDamageResettingPortal(final BlockState state) {
        return state.is((BlockState) Blocks.END_PORTAL) || state.is((BlockState) Blocks.END_GATEWAY) || (state.is((BlockState) Blocks.NETHER_PORTAL) && ((Integer) level().getGameRules().get(GameRules.PLAYERS_NETHER_PORTAL_DEFAULT_DELAY)).intValue() == 0);
    }

    @Override // net.minecraft.world.entity.Entity
    public BlockPos adjustSpawnLocation(final ServerLevel level, final BlockPos spawnSuggestion) {
        CompletableFuture<Vec3> future = PlayerSpawnFinder.findSpawn(level, spawnSuggestion);
        MinecraftServer minecraftServer = this.server;
        Objects.requireNonNull(future);
        minecraftServer.managedBlock(this::isDone);
        return BlockPos.containing(future.join());
    }

    @Override // net.minecraft.world.entity.player.Player, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        this.wardenSpawnTracker = (WardenSpawnTracker) input.read("warden_spawn_tracker", WardenSpawnTracker.CODEC).orElseGet(WardenSpawnTracker::new);
        this.enteredNetherPosition = (Vec3) input.read("entered_nether_pos", Vec3.CODEC).orElse(null);
        this.currentExplosionImpactPos = (Vec3) input.read("last_explosion_impact_pos", Vec3.CODEC).orElse(null);
        this.seenCredits = input.getBooleanOr("seenCredits", false);
        input.read(ServerRecipeBook.RECIPE_BOOK_TAG, ServerRecipeBook.Packed.CODEC).ifPresent(p -> {
            this.recipeBook.loadUntrusted(p, id -> {
                return this.server.getRecipeManager().byKey(id).isPresent();
            });
        });
        if (isSleeping()) {
            stopSleeping();
        }
        this.respawnConfig = (RespawnConfig) input.read("respawn", RespawnConfig.CODEC).orElse(null);
        this.spawnExtraParticlesOnFall = input.getBooleanOr("spawn_extra_particles_on_fall", false);
        this.raidOmenPosition = (BlockPos) input.read("raid_omen_position", BlockPos.CODEC).orElse(null);
        this.gameMode.setGameModeForPlayer(calculateGameModeForNewPlayer(readPlayerMode(input, "playerGameType")), readPlayerMode(input, "previousPlayerGameType"));
        Optional read = input.read("post_effects", Codec.list(Identifier.CODEC));
        List<Identifier> list = this.postEffects;
        Objects.requireNonNull(list);
        read.ifPresent((v1) -> {
            r1.addAll(v1);
        });
        setShoulderEntityLeft((CompoundTag) input.read("ShoulderEntityLeft", CompoundTag.CODEC).orElseGet(CompoundTag::new));
        setShoulderEntityRight((CompoundTag) input.read("ShoulderEntityRight", CompoundTag.CODEC).orElseGet(CompoundTag::new));
    }

    @Override // net.minecraft.world.entity.player.Player, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.store("warden_spawn_tracker", WardenSpawnTracker.CODEC, this.wardenSpawnTracker);
        storeGameTypes(output);
        output.putBoolean("seenCredits", this.seenCredits);
        output.storeNullable("entered_nether_pos", Vec3.CODEC, this.enteredNetherPosition);
        output.storeNullable("last_explosion_impact_pos", Vec3.CODEC, this.currentExplosionImpactPos);
        saveParentVehicle(output);
        output.store(ServerRecipeBook.RECIPE_BOOK_TAG, ServerRecipeBook.Packed.CODEC, this.recipeBook.pack());
        output.putString(TAG_DIMENSION, level().dimension().identifier().toString());
        output.storeNullable("respawn", RespawnConfig.CODEC, this.respawnConfig);
        output.putBoolean("spawn_extra_particles_on_fall", this.spawnExtraParticlesOnFall);
        output.storeNullable("raid_omen_position", BlockPos.CODEC, this.raidOmenPosition);
        saveEnderPearls(output);
        output.store("post_effects", Codec.list(Identifier.CODEC), this.postEffects);
        if (!getShoulderEntityLeft().isEmpty()) {
            output.store("ShoulderEntityLeft", CompoundTag.CODEC, getShoulderEntityLeft());
        }
        if (!getShoulderEntityRight().isEmpty()) {
            output.store("ShoulderEntityRight", CompoundTag.CODEC, getShoulderEntityRight());
        }
    }

    private void saveParentVehicle(final ValueOutput playerOutput) {
        Entity rootVehicle = getRootVehicle();
        Entity vehicle = getVehicle();
        if (vehicle != null && rootVehicle != this && rootVehicle.hasExactlyOnePlayerPassenger()) {
            ValueOutput vehicleWrapper = playerOutput.child("RootVehicle");
            vehicleWrapper.store("Attach", UUIDUtil.CODEC, vehicle.getUUID());
            rootVehicle.save(vehicleWrapper.child("Entity"));
        }
    }

    public void loadAndSpawnParentVehicle(final ValueInput playerInput) {
        ServerLevel serverLevel;
        Entity vehicle;
        Optional<ValueInput> rootTag = playerInput.child("RootVehicle");
        if (rootTag.isEmpty() || (vehicle = EntityType.loadEntityRecursive(rootTag.get().childOrEmpty("Entity"), (serverLevel = level()), EntitySpawnReason.LOAD, e -> {
            if (!serverLevel.addWithUUID(e)) {
                return null;
            }
            return e;
        })) == null) {
            return;
        }
        UUID attachTo = (UUID) rootTag.get().read("Attach", UUIDUtil.CODEC).orElse(null);
        if (vehicle.getUUID().equals(attachTo)) {
            startRiding(vehicle, true, false);
        } else {
            Iterator<Entity> it = vehicle.getIndirectPassengers().iterator();
            while (true) {
                if (!it.hasNext()) {
                    break;
                }
                Entity entity = it.next();
                if (entity.getUUID().equals(attachTo)) {
                    startRiding(entity, true, false);
                    break;
                }
            }
        }
        if (!isPassenger()) {
            LOGGER.warn("Couldn't reattach entity to player");
            vehicle.discard();
            for (Entity entity2 : vehicle.getIndirectPassengers()) {
                entity2.discard();
            }
        }
    }

    private void saveEnderPearls(final ValueOutput playerOutput) {
        if (!this.enderPearls.isEmpty()) {
            ValueOutput.ValueOutputList pearlsOutput = playerOutput.childrenList(ENDER_PEARLS_TAG);
            for (ThrownEnderpearl enderPearl : this.enderPearls) {
                if (enderPearl.isRemoved()) {
                    LOGGER.warn("Trying to save removed ender pearl, skipping");
                } else {
                    ValueOutput pearlTag = pearlsOutput.addChild();
                    enderPearl.save(pearlTag);
                    pearlTag.store(ENDER_PEARL_DIMENSION_TAG, Level.RESOURCE_KEY_CODEC, enderPearl.level().dimension());
                }
            }
        }
    }

    public void loadAndSpawnEnderPearls(final ValueInput playerInput) {
        playerInput.childrenListOrEmpty(ENDER_PEARLS_TAG).forEach(this::loadAndSpawnEnderPearl);
    }

    private void loadAndSpawnEnderPearl(final ValueInput pearlInput) {
        Optional<ResourceKey<Level>> pearlLevelKey = pearlInput.read(ENDER_PEARL_DIMENSION_TAG, Level.RESOURCE_KEY_CODEC);
        if (pearlLevelKey.isEmpty()) {
            return;
        }
        ServerLevel pearlLevel = level().getServer().getLevel(pearlLevelKey.get());
        if (pearlLevel != null) {
            Entity pearl = EntityType.loadEntityRecursive(pearlInput, pearlLevel, EntitySpawnReason.LOAD, entity -> {
                if (!pearlLevel.addWithUUID(entity)) {
                    return null;
                }
                return entity;
            });
            if (pearl != null) {
                placeEnderPearlTicket(pearlLevel, pearl.chunkPosition());
                return;
            } else {
                LOGGER.warn("Failed to spawn player ender pearl in level ({}), skipping", pearlLevelKey.get());
                return;
            }
        }
        LOGGER.warn("Trying to load ender pearl without level ({}) being loaded, skipping", pearlLevelKey.get());
    }

    public void setExperiencePoints(final int amount) {
        float limit = getXpNeededForNextLevel();
        float max = (limit - 1.0f) / limit;
        float experiencePointsToSet = Math.clamp(amount / limit, 0.0f, max);
        if (experiencePointsToSet == this.experienceProgress) {
            return;
        }
        this.experienceProgress = experiencePointsToSet;
        this.lastSentExp = -1;
    }

    public void setExperienceLevels(final int amount) {
        if (amount == this.experienceLevel) {
            return;
        }
        this.experienceLevel = amount;
        this.lastSentExp = -1;
    }

    @Override // net.minecraft.world.entity.player.Player
    public void giveExperienceLevels(final int amount) {
        if (amount == 0) {
            return;
        }
        super.giveExperienceLevels(amount);
        this.lastSentExp = -1;
    }

    @Override // net.minecraft.world.entity.player.Player
    public void onEnchantmentPerformed(final ItemStack itemStack, final int enchantmentCost) {
        super.onEnchantmentPerformed(itemStack, enchantmentCost);
        this.lastSentExp = -1;
    }

    private void initMenu(final AbstractContainerMenu container) {
        container.addSlotListener(this.containerListener);
        container.setSynchronizer(this.containerSynchronizer);
    }

    public void initInventoryMenu() {
        initMenu(this.inventoryMenu);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public void onEnterCombat() {
        super.onEnterCombat();
        this.connection.send(ClientboundPlayerCombatEnterPacket.INSTANCE);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public void onLeaveCombat() {
        super.onLeaveCombat();
        this.connection.send(new ClientboundPlayerCombatEndPacket(getCombatTracker()));
    }

    @Override // net.minecraft.world.entity.Entity
    public void onInsideBlock(final BlockState state, final BooleanSupplier centerInsideBlock) {
        super.onInsideBlock(state, centerInsideBlock);
        CriteriaTriggers.ENTER_BLOCK.trigger(this, state);
        if (isFallDamageResettingPortal(state)) {
            resetFallDistance();
        }
    }

    @Override // net.minecraft.world.entity.player.Player
    protected ItemCooldowns createItemCooldowns() {
        return new ServerItemCooldowns(this);
    }

    @Override // net.minecraft.world.entity.player.Player, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void tick() {
        this.connection.tickClientLoadTimeout();
        this.gameMode.tick();
        this.wardenSpawnTracker.tick();
        if (this.damageCooldownTime > 0) {
            this.damageCooldownTime--;
        }
        this.containerMenu.broadcastChanges();
        if (!this.containerMenu.stillValid(this)) {
            closeContainer();
            this.containerMenu = this.inventoryMenu;
        }
        Entity camera = getCamera();
        if (camera != this) {
            if (camera.isAlive()) {
                absSnapTo(camera.getX(), camera.getY(), camera.getZ(), camera.getYRot(), camera.getXRot());
                level().getChunkSource().move(this);
                if (wantsToStopRiding()) {
                    setCamera(this);
                }
            } else {
                setCamera(this);
            }
        }
        CriteriaTriggers.TICK.trigger(this);
        if (this.levitationStartPos != null) {
            CriteriaTriggers.LEVITATION.trigger(this, this.levitationStartPos, this.tickCount - this.levitationStartTime);
        }
        trackStartFallingPosition();
        trackEnteredOrExitedLavaOnVehicle();
        updatePlayerAttributes();
        this.advancements.flushDirty(this, true);
        if (this.postEffectsDirty) {
            sendPostEffects();
        }
    }

    private void updatePlayerAttributes() {
        AttributeInstance blockInteractionRange = getAttribute(Attributes.BLOCK_INTERACTION_RANGE);
        if (blockInteractionRange != null) {
            if (isCreative()) {
                blockInteractionRange.addOrUpdateTransientModifier(CREATIVE_BLOCK_INTERACTION_RANGE_MODIFIER);
            } else {
                blockInteractionRange.removeModifier(CREATIVE_BLOCK_INTERACTION_RANGE_MODIFIER);
            }
        }
        AttributeInstance entityInteractionRange = getAttribute(Attributes.ENTITY_INTERACTION_RANGE);
        if (entityInteractionRange != null) {
            if (isCreative()) {
                entityInteractionRange.addOrUpdateTransientModifier(CREATIVE_ENTITY_INTERACTION_RANGE_MODIFIER);
            } else {
                entityInteractionRange.removeModifier(CREATIVE_ENTITY_INTERACTION_RANGE_MODIFIER);
            }
        }
        AttributeInstance waypointTransmitRange = getAttribute(Attributes.WAYPOINT_TRANSMIT_RANGE);
        if (waypointTransmitRange != null) {
            if (isCrouching()) {
                waypointTransmitRange.addOrUpdateTransientModifier(WAYPOINT_TRANSMIT_RANGE_CROUCH_MODIFIER);
            } else {
                waypointTransmitRange.removeModifier(WAYPOINT_TRANSMIT_RANGE_CROUCH_MODIFIER);
            }
        }
    }

    /* JADX WARN: Code restructure failed: missing block: B:34:0x00c0, code lost:
        if ((r7.foodData.getSaturationLevel() == 0.0f) != r7.lastFoodSaturationZero) goto L54;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public void doTick() {
        /*
            Method dump skipped, instructions count: 584
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.server.level.ServerPlayer.doTick():void");
    }

    private void synchronizeSpecialItemUpdates(final ItemStack itemStack) {
        Packet<?> packet;
        MapId mapId = (MapId) itemStack.get(DataComponents.MAP_ID);
        MapItemSavedData data = MapItem.getSavedData(mapId, level());
        if (data != null && (packet = data.getUpdatePacket(mapId, this)) != null) {
            this.connection.send(packet);
        }
    }

    @Override // net.minecraft.world.entity.player.Player
    protected void tickRegeneration() {
        if (level().getDifficulty() == Difficulty.PEACEFUL && ((Boolean) level().getGameRules().get(GameRules.NATURAL_HEALTH_REGENERATION)).booleanValue()) {
            if (this.tickCount % 20 == 0) {
                if (getHealth() < getMaxHealth()) {
                    heal(1.0f);
                }
                float saturation = this.foodData.getSaturationLevel();
                if (saturation < 20.0f) {
                    this.foodData.setSaturation(saturation + 1.0f);
                }
            }
            if (this.tickCount % 10 == 0 && this.foodData.needsFood()) {
                this.foodData.setFoodLevel(this.foodData.getFoodLevel() + 1);
            }
        }
    }

    @Override // net.minecraft.world.entity.player.Player
    public void handleShoulderEntities() {
        playShoulderEntityAmbientSound(getShoulderEntityLeft());
        playShoulderEntityAmbientSound(getShoulderEntityRight());
        if (this.fallDistance > 0.5d || isInWater() || getAbilities().flying || isSleeping() || this.isInPowderSnow) {
            removeEntitiesOnShoulder();
        }
    }

    private void playShoulderEntityAmbientSound(final CompoundTag shoulderEntityTag) {
        if (!shoulderEntityTag.isEmpty() && !shoulderEntityTag.getBooleanOr(Entity.TAG_SILENT, false) && this.random.nextInt(200) == 0) {
            EntityType<?> entityType = (EntityType) shoulderEntityTag.read("id", EntityType.CODEC).orElse(null);
            if (entityType == EntityTypes.PARROT && !Parrot.imitateNearbyMobs(level(), this)) {
                level().playSound((Entity) null, getX(), getY(), getZ(), Parrot.getAmbient(level(), this.random), getSoundSource(), 1.0f, Parrot.getPitch(this.random));
            }
        }
    }

    public boolean setEntityOnShoulder(final CompoundTag entityTag) {
        if (isPassenger() || !onGround() || isInWater() || this.isInPowderSnow) {
            return false;
        }
        if (getShoulderEntityLeft().isEmpty()) {
            setShoulderEntityLeft(entityTag);
            this.timeEntitySatOnShoulder = level().getGameTime();
            return true;
        } else if (getShoulderEntityRight().isEmpty()) {
            setShoulderEntityRight(entityTag);
            this.timeEntitySatOnShoulder = level().getGameTime();
            return true;
        } else {
            return false;
        }
    }

    @Override // net.minecraft.world.entity.player.Player
    protected void removeEntitiesOnShoulder() {
        if (this.timeEntitySatOnShoulder + 20 < level().getGameTime()) {
            respawnEntityOnShoulder(getShoulderEntityLeft());
            setShoulderEntityLeft(new CompoundTag());
            respawnEntityOnShoulder(getShoulderEntityRight());
            setShoulderEntityRight(new CompoundTag());
        }
    }

    private void respawnEntityOnShoulder(final CompoundTag tag) {
        ServerLevel serverLevel = level();
        if (!tag.isEmpty()) {
            ProblemReporter.ScopedCollector reporter = new ProblemReporter.ScopedCollector(problemPath(), LOGGER);
            try {
                EntityType.create(TagValueInput.create(reporter.forChild(() -> {
                    return ".shoulder";
                }), serverLevel.registryAccess(), tag), serverLevel, new EntitySpawnRequest(EntitySpawnReason.LOAD, false)).ifPresent(entity -> {
                    if (entity instanceof TamableAnimal) {
                        TamableAnimal tamed = (TamableAnimal) entity;
                        tamed.setOwner(this);
                    }
                    entity.setPos(getX(), getY() + 0.699999988079071d, getZ());
                    serverLevel.addWithUUID(entity);
                });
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

    @Override // net.minecraft.world.entity.Entity
    public void resetFallDistance() {
        if (getHealth() > 0.0f && this.startingToFallPosition != null) {
            CriteriaTriggers.FALL_FROM_HEIGHT.trigger(this, this.startingToFallPosition);
        }
        this.startingToFallPosition = null;
        super.resetFallDistance();
    }

    public void trackStartFallingPosition() {
        if (this.fallDistance > RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE && this.startingToFallPosition == null) {
            this.startingToFallPosition = position();
            if (this.currentExplosionImpactPos != null && this.currentExplosionImpactPos.y <= this.startingToFallPosition.y) {
                CriteriaTriggers.FALL_AFTER_EXPLOSION.trigger(this, this.currentExplosionImpactPos, this.currentExplosionCause);
            }
            this.currentExplosionImpactPos = null;
            this.currentExplosionCause = null;
        }
    }

    public void trackEnteredOrExitedLavaOnVehicle() {
        if (getVehicle() != null && getVehicle().isInLava()) {
            if (this.enteredLavaOnVehiclePosition == null) {
                this.enteredLavaOnVehiclePosition = position();
            } else {
                CriteriaTriggers.RIDE_ENTITY_IN_LAVA_TRIGGER.trigger(this, this.enteredLavaOnVehiclePosition);
            }
        }
        if (this.enteredLavaOnVehiclePosition != null) {
            if (getVehicle() == null || !getVehicle().isInLava()) {
                this.enteredLavaOnVehiclePosition = null;
            }
        }
    }

    private void updateScoreForCriteria(final ObjectiveCriteria criteria, final int value) {
        level().getScoreboard().forAllObjectives(criteria, this, score -> {
            score.set(value);
        });
    }

    @Override // net.minecraft.world.entity.player.Player, net.minecraft.world.entity.LivingEntity
    public void die(final DamageSource source) {
        gameEvent(GameEvent.ENTITY_DIE);
        boolean showDeathMessage = ((Boolean) level().getGameRules().get(GameRules.SHOW_DEATH_MESSAGES)).booleanValue();
        if (showDeathMessage) {
            Component deathMessage = getCombatTracker().getDeathMessage();
            this.connection.send(new ClientboundPlayerCombatKillPacket(getId(), deathMessage), PacketSendListener.exceptionallySend(() -> {
                String truncatedDeathMessage = deathMessage.getString(256);
                Component explanation = Component.translatable("death.attack.message_too_long", Component.literal(truncatedDeathMessage).withStyle(ChatFormatting.YELLOW));
                Component fakeDeathMessage = Component.translatable("death.attack.even_more_magic", getDisplayName()).withStyle(style -> {
                    return style.withHoverEvent(new HoverEvent.ShowText(explanation));
                });
                return new ClientboundPlayerCombatKillPacket(getId(), fakeDeathMessage);
            }));
            Team team = getTeam();
            if (team == null || team.getDeathMessageVisibility() == Team.Visibility.ALWAYS) {
                this.server.getPlayerList().broadcastSystemMessage(deathMessage, false);
            } else if (team.getDeathMessageVisibility() == Team.Visibility.HIDE_FOR_OTHER_TEAMS) {
                this.server.getPlayerList().broadcastSystemToTeam(this, deathMessage);
            } else if (team.getDeathMessageVisibility() == Team.Visibility.HIDE_FOR_OWN_TEAM) {
                this.server.getPlayerList().broadcastSystemToAllExceptTeam(this, deathMessage);
            }
        } else {
            this.connection.send(new ClientboundPlayerCombatKillPacket(getId(), CommonComponents.EMPTY));
        }
        removeEntitiesOnShoulder();
        if (((Boolean) level().getGameRules().get(GameRules.FORGIVE_DEAD_PLAYERS)).booleanValue()) {
            tellNeutralMobsThatIDied();
        }
        if (!isSpectator()) {
            dropAllDeathLoot(level(), source);
        }
        level().getScoreboard().forAllObjectives(ObjectiveCriteria.DEATH_COUNT, this, (v0) -> {
            v0.increment();
        });
        LivingEntity killer = getKillCredit();
        if (killer != null) {
            awardStat(Stats.ENTITY_KILLED_BY.get(killer.getType()));
            killer.awardKillScore(this, source);
            createWitherRose(killer);
        }
        level().broadcastEntityEvent(this, (byte) 3);
        awardStat(Stats.DEATHS);
        resetStat(Stats.CUSTOM.get(Stats.TIME_SINCE_DEATH));
        resetStat(Stats.CUSTOM.get(Stats.TIME_SINCE_REST));
        clearFire();
        setTicksFrozen(0);
        setSharedFlagOnFire(false);
        getCombatTracker().recheckStatus();
        setLastDeathLocation(Optional.of(GlobalPos.of(level().dimension(), blockPosition())));
        this.connection.markClientUnloadedAfterDeath();
    }

    private void tellNeutralMobsThatIDied() {
        AABB aabb = new AABB(blockPosition()).inflate(32.0d, 10.0d, 32.0d);
        level().getEntitiesOfClass(Mob.class, aabb, EntitySelector.NO_SPECTATORS).stream().filter(mob -> {
            return mob instanceof NeutralMob;
        }).forEach(mob2 -> {
            ((NeutralMob) mob2).playerDied(level(), this);
        });
    }

    @Override // net.minecraft.world.entity.Entity
    public void awardKillScore(final Entity victim, final DamageSource killingBlow) {
        if (victim == this) {
            return;
        }
        super.awardKillScore(victim, killingBlow);
        Scoreboard scoreboard = level().getScoreboard();
        scoreboard.forAllObjectives(ObjectiveCriteria.KILL_COUNT_ALL, this, (v0) -> {
            v0.increment();
        });
        if (victim instanceof Player) {
            awardStat(Stats.PLAYER_KILLS);
            scoreboard.forAllObjectives(ObjectiveCriteria.KILL_COUNT_PLAYERS, this, (v0) -> {
                v0.increment();
            });
        } else {
            awardStat(Stats.MOB_KILLS);
        }
        handleTeamKill(this, victim, ObjectiveCriteria.TEAM_KILL);
        handleTeamKill(victim, this, ObjectiveCriteria.KILLED_BY_TEAM);
        CriteriaTriggers.PLAYER_KILLED_ENTITY.trigger(this, victim, killingBlow);
    }

    private void handleTeamKill(final ScoreHolder source, final ScoreHolder target, final Map<TeamColor, ObjectiveCriteria> criteriaByTeam) {
        ObjectiveCriteria criteria;
        Scoreboard scoreboard = level().getScoreboard();
        PlayerTeam ownTeam = scoreboard.getPlayersTeam(target.getScoreboardName());
        if (ownTeam != null && ownTeam.getColor().isPresent() && (criteria = criteriaByTeam.get(ownTeam.getColor().get())) != null) {
            scoreboard.forAllObjectives(criteria, source, (v0) -> {
                v0.increment();
            });
        }
    }

    @Override // net.minecraft.world.entity.player.Player, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public boolean hurtServer(final ServerLevel level, final DamageSource source, final float damage) {
        if (isInvulnerableTo(level, source)) {
            return false;
        }
        Entity entity = source.getEntity();
        if (entity instanceof Player) {
            Player player = (Player) entity;
            if (!canHarmPlayer(player)) {
                return false;
            }
        }
        if (entity instanceof AbstractArrow) {
            AbstractArrow arrow = (AbstractArrow) entity;
            Entity currentOwner = arrow.getOwner();
            if (currentOwner instanceof Player) {
                Player player2 = (Player) currentOwner;
                if (!canHarmPlayer(player2)) {
                    return false;
                }
            }
        }
        return super.hurtServer(level, source, damage);
    }

    @Override // net.minecraft.world.entity.player.Player
    public boolean canHarmPlayer(final Player target) {
        if (!isPvpAllowed()) {
            return false;
        }
        return super.canHarmPlayer(target);
    }

    private boolean isPvpAllowed() {
        return level().isPvpAllowed();
    }

    public TeleportTransition findRespawnPositionAndUseSpawnBlock(final boolean consumeSpawnBlock, final TeleportTransition.PostTeleportTransition postTeleportTransition) {
        RespawnConfig respawnConfig = getRespawnConfig();
        ServerLevel respawnLevel = this.server.getLevel(RespawnConfig.getDimensionOrDefault(respawnConfig));
        if (respawnLevel != null && respawnConfig != null) {
            Optional<RespawnPosAngle> respawn = findRespawnAndUseSpawnBlock(respawnLevel, respawnConfig, consumeSpawnBlock);
            if (respawn.isPresent()) {
                RespawnPosAngle respawnPosAngle = respawn.get();
                return new TeleportTransition(respawnLevel, respawnPosAngle.position(), Vec3.ZERO, respawnPosAngle.yaw(), respawnPosAngle.pitch(), postTeleportTransition);
            }
            return TeleportTransition.missingRespawnBlock(this, postTeleportTransition);
        }
        return TeleportTransition.createDefault(this, postTeleportTransition);
    }

    public boolean isReceivingWaypoints() {
        return getAttributeValue(Attributes.WAYPOINT_RECEIVE_RANGE) > RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity
    public void onAttributeUpdated(final Holder<Attribute> attribute) {
        if (attribute.is(Attributes.WAYPOINT_RECEIVE_RANGE)) {
            ServerWaypointManager waypointManager = level().getWaypointManager();
            if (getAttributes().getValue(attribute) > RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
                waypointManager.addPlayer(this);
            } else {
                waypointManager.removePlayer(this);
            }
        }
        super.onAttributeUpdated(attribute);
    }

    public void sendPostEffects() {
        this.postEffectsDirty = false;
        this.connection.send(new ClientboundPostEffectsPacket(List.copyOf(this.postEffects)));
    }

    public boolean addPostEffect(final Identifier postEffect) {
        if (this.postEffects.contains(postEffect)) {
            return false;
        }
        this.postEffects.add(postEffect);
        this.postEffectsDirty = true;
        return true;
    }

    public boolean clearPostEffects() {
        if (this.postEffects.isEmpty()) {
            return false;
        }
        this.postEffects.clear();
        this.postEffectsDirty = true;
        return true;
    }

    public List<Identifier> getPostEffects() {
        return this.postEffects;
    }

    public boolean removePostEffect(final Identifier postEffect) {
        if (this.postEffects.remove(postEffect)) {
            this.postEffectsDirty = true;
            return true;
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/server/level/ServerPlayer$RespawnPosAngle.class */
    public static final class RespawnPosAngle extends Record {
        private final Vec3 position;
        private final float yaw;
        private final float pitch;

        /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.server.level.ServerPlayer.RespawnPosAngle.toString():java.lang.String
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final java.lang.String toString() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.server.level.ServerPlayer.RespawnPosAngle.toString():java.lang.String");
        }

        /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.server.level.ServerPlayer.RespawnPosAngle.hashCode():int
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final int hashCode() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.server.level.ServerPlayer.RespawnPosAngle.hashCode():int");
        }

        /*  JADX ERROR: Dependency scan failed at insn: 0x0002: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.server.level.ServerPlayer.RespawnPosAngle.equals(java.lang.Object):boolean
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final boolean equals(java.lang.Object r4) {
            /*
                r3 = this;
                r0 = r3
                r1 = r4
                // decode failed: Can't encode constant CLASS as encoded value
                r2 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.server.level.ServerPlayer.RespawnPosAngle.equals(java.lang.Object):boolean");
        }

        private RespawnPosAngle(Vec3 position, float yaw, float pitch) {
            this.position = position;
            this.yaw = yaw;
            this.pitch = pitch;
        }

        public Vec3 position() {
            return this.position;
        }

        public float yaw() {
            return this.yaw;
        }

        public float pitch() {
            return this.pitch;
        }

        public static RespawnPosAngle of(final Vec3 position, final BlockPos lookAtBlockPos, final float pitch) {
            return new RespawnPosAngle(position, calculateLookAtYaw(position, lookAtBlockPos), pitch);
        }

        private static float calculateLookAtYaw(final Vec3 position, final BlockPos lookAtBlockPos) {
            Vec3 lookDirection = Vec3.atBottomCenterOf(lookAtBlockPos).subtract(position).normalize();
            return (float) Mth.wrapDegrees((Mth.atan2(lookDirection.z, lookDirection.x) * 57.2957763671875d) - 90.0d);
        }
    }

    private static Optional<RespawnPosAngle> findRespawnAndUseSpawnBlock(final ServerLevel level, final RespawnConfig respawnConfig, final boolean consumeSpawnBlock) {
        LevelData.RespawnData respawnData = respawnConfig.respawnData;
        BlockPos pos = respawnData.pos();
        float yaw = respawnData.yaw();
        float pitch = respawnData.pitch();
        boolean forced = respawnConfig.forced;
        BlockState blockState = level.getBlockState(pos);
        Block block = blockState.getBlock();
        if ((block instanceof RespawnAnchorBlock) && ((forced || ((Integer) blockState.getValue(RespawnAnchorBlock.CHARGE)).intValue() > 0) && RespawnAnchorBlock.canSetSpawn(level, pos))) {
            Optional<Vec3> standUpPosition = RespawnAnchorBlock.findStandUpPosition(EntityTypes.PLAYER, level, pos);
            if (!forced && consumeSpawnBlock && standUpPosition.isPresent()) {
                level.setBlockAndUpdate(pos, blockState.setValue(RespawnAnchorBlock.CHARGE, Integer.valueOf(((Integer) blockState.getValue(RespawnAnchorBlock.CHARGE)).intValue() - 1)));
            }
            return standUpPosition.map(p -> {
                return RespawnPosAngle.of(p, pos, 0.0f);
            });
        }
        if (block instanceof AbstractBedBlock) {
            AbstractBedBlock abstractBedBlock = (AbstractBedBlock) block;
            if (abstractBedBlock.getBedRule(level, pos).canSetSpawn(level)) {
                return AbstractBedBlock.findStandUpPosition(EntityTypes.PLAYER, level, pos, (Direction) blockState.getValue(AbstractBedBlock.FACING), yaw).map(p2 -> {
                    return RespawnPosAngle.of(p2, pos, 0.0f);
                });
            }
        }
        if (!forced) {
            return Optional.empty();
        }
        boolean freeBottom = block.isPossibleToRespawnInThis(blockState);
        BlockState topState = level.getBlockState(pos.above());
        boolean freeTop = topState.getBlock().isPossibleToRespawnInThis(topState);
        if (freeBottom && freeTop) {
            return Optional.of(new RespawnPosAngle(new Vec3(pos.getX() + 0.5d, pos.getY() + 0.1d, pos.getZ() + 0.5d), yaw, pitch));
        }
        return Optional.empty();
    }

    public void showEndCredits() {
        unRide();
        level().removePlayerImmediately(this, Entity.RemovalReason.CHANGED_DIMENSION);
        if (!this.wonGame) {
            this.wonGame = true;
            this.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.WIN_GAME, 0.0f));
            this.seenCredits = true;
        }
    }

    @Override // net.minecraft.world.entity.Entity
    public ServerPlayer teleport(final TeleportTransition transition) {
        if (isRemoved()) {
            return null;
        }
        if (transition.missingRespawnBlock()) {
            this.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.NO_RESPAWN_BLOCK_AVAILABLE, 0.0f));
        }
        ServerLevel newLevel = transition.newLevel();
        ServerLevel oldLevel = level();
        ResourceKey<Level> lastDimension = oldLevel.dimension();
        if (!transition.asPassenger()) {
            removeVehicle();
        }
        if (newLevel.dimension() == lastDimension) {
            this.connection.teleport(PositionMoveRotation.of(transition), transition.relatives());
            this.connection.resetPosition();
            transition.postTeleportTransition().onTransition(this);
            return this;
        }
        this.isChangingDimension = true;
        LevelData levelData = newLevel.getLevelData();
        this.connection.send(new ClientboundRespawnPacket(createCommonSpawnInfo(newLevel), (byte) 3));
        this.connection.send(new ClientboundChangeDifficultyPacket(levelData.getDifficulty(), levelData.isDifficultyLocked()));
        PlayerList playerList = this.server.getPlayerList();
        playerList.sendPlayerPermissionLevel(this);
        oldLevel.removePlayerImmediately(this, Entity.RemovalReason.CHANGED_DIMENSION);
        unsetRemoved();
        ProfilerFiller profiler = Profiler.get();
        profiler.push("moving");
        if (lastDimension == Level.OVERWORLD && newLevel.dimension() == Level.NETHER) {
            this.enteredNetherPosition = position();
        }
        profiler.pop();
        profiler.push("placing");
        setServerLevel(newLevel);
        this.connection.teleport(PositionMoveRotation.of(transition), transition.relatives());
        this.connection.resetPosition();
        newLevel.addDuringTeleport(this);
        profiler.pop();
        triggerDimensionChangeTriggers(oldLevel);
        stopUsingItem();
        this.connection.send(new ClientboundPlayerAbilitiesPacket(getAbilities()));
        playerList.sendLevelInfo(this, newLevel);
        playerList.sendAllPlayerInfo(this);
        playerList.sendActivePlayerEffects(this);
        sendPostEffects();
        transition.postTeleportTransition().onTransition(this);
        this.lastSentExp = -1;
        this.lastSentHealth = -1.0f;
        this.lastSentFood = -1;
        teleportSpectators(transition, oldLevel);
        return this;
    }

    @Override // net.minecraft.world.entity.Entity
    public void forceSetRotation(final float yRot, final boolean relativeY, final float xRot, final boolean relativeX) {
        super.forceSetRotation(yRot, relativeY, xRot, relativeX);
        this.connection.send(new ClientboundPlayerRotationPacket(yRot, relativeY, xRot, relativeX));
    }

    private void triggerDimensionChangeTriggers(final ServerLevel oldLevel) {
        ResourceKey<Level> oldKey = oldLevel.dimension();
        ResourceKey<Level> newKey = level().dimension();
        CriteriaTriggers.CHANGED_DIMENSION.trigger(this, oldKey, newKey);
        if (oldKey == Level.NETHER && newKey == Level.OVERWORLD && this.enteredNetherPosition != null) {
            CriteriaTriggers.NETHER_TRAVEL.trigger(this, this.enteredNetherPosition);
        }
        if (newKey != Level.NETHER) {
            this.enteredNetherPosition = null;
        }
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean broadcastToPlayer(final ServerPlayer player) {
        if (player.isSpectator()) {
            return getCamera() == this;
        } else if (isSpectator()) {
            return false;
        } else {
            return super.broadcastToPlayer(player);
        }
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public void take(final Entity entity, final int orgCount) {
        super.take(entity, orgCount);
        this.containerMenu.broadcastChanges();
    }

    @Override // net.minecraft.world.entity.player.Player
    public Either<Player.BedSleepingProblem, Unit> startSleepInBed(final AbstractBedBlock bedBlock, final BlockState bedBlockState, final BedRule rule, final BlockPos pos) {
        Direction direction = (Direction) bedBlockState.getValue(HorizontalDirectionalBlock.FACING);
        if (isSleeping() || !isAlive()) {
            return Either.left(Player.BedSleepingProblem.OTHER_PROBLEM);
        }
        boolean canSleep = rule.canSleep(level());
        boolean canSetSpawn = rule.canSetSpawn(level());
        if (!bedInRange(pos, direction)) {
            return Either.left(Player.BedSleepingProblem.TOO_FAR_AWAY);
        }
        if (bedBlocked(pos, direction)) {
            return Either.left(Player.BedSleepingProblem.OBSTRUCTED);
        }
        if (canSetSpawn) {
            setRespawnPosition(new RespawnConfig(LevelData.RespawnData.of(level().dimension(), pos, getYRot(), getXRot()), false), true);
        }
        if (!canSleep) {
            return Either.left(rule.asProblem());
        }
        if (!isCreative()) {
            Vec3 bedCenter = Vec3.atBottomCenterOf(pos);
            List<Monster> monsters = level().getEntitiesOfClass(Monster.class, new AABB(bedCenter.x() - 8.0d, bedCenter.y() - 5.0d, bedCenter.z() - 8.0d, bedCenter.x() + 8.0d, bedCenter.y() + 5.0d, bedCenter.z() + 8.0d), monster -> {
                return monster.isPreventingPlayerRest(level(), this);
            });
            if (!monsters.isEmpty()) {
                return Either.left(Player.BedSleepingProblem.NOT_SAFE);
            }
        }
        Either<Player.BedSleepingProblem, Unit> result = super.startSleepInBed(bedBlock, bedBlockState, rule, pos).ifRight(unit -> {
            awardStat(bedBlock.getSleptInBedStatType());
            if (canSetSpawn) {
                CriteriaTriggers.SLEPT_IN_BED.trigger(this);
            }
        });
        if (!level().canSleepThroughNights()) {
            sendOverlayMessage(Component.translatable("sleep.not_possible"));
        }
        level().updateSleepingPlayerList();
        return result;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public boolean startSleeping(final BlockPos bedPosition) {
        if (!super.startSleeping(bedPosition)) {
            return false;
        }
        resetStat(Stats.CUSTOM.get(Stats.TIME_SINCE_REST));
        if (this.connection != null) {
            this.connection.teleport(getX(), getY(), getZ(), getYRot(), getXRot());
            return true;
        }
        return true;
    }

    private boolean bedInRange(final BlockPos pos, final Direction direction) {
        return isReachableBedBlock(pos) || isReachableBedBlock(pos.relative(direction.getOpposite()));
    }

    private boolean isReachableBedBlock(final BlockPos bedBlockPos) {
        Vec3 bedBlockCenter = Vec3.atBottomCenterOf(bedBlockPos);
        return Math.abs(getX() - bedBlockCenter.x()) <= 3.0d && Math.abs(getY() - bedBlockCenter.y()) <= 2.0d && Math.abs(getZ() - bedBlockCenter.z()) <= 3.0d;
    }

    private boolean bedBlocked(final BlockPos pos, final Direction direction) {
        BlockPos above = pos.above();
        return (freeAt(above) && freeAt(above.relative(direction.getOpposite()))) ? false : true;
    }

    @Override // net.minecraft.world.entity.player.Player
    public void stopSleepInBed(final boolean forcefulWakeUp, final boolean updateLevelList) {
        if (isSleeping()) {
            level().getChunkSource().sendToTrackingPlayersAndSelf(this, new ClientboundAnimatePacket(this, 0));
        }
        super.stopSleepInBed(forcefulWakeUp, updateLevelList);
        if (this.connection != null) {
            this.connection.teleport(getX(), getY(), getZ(), getYRot(), getXRot());
        }
    }

    @Override // net.minecraft.world.entity.player.Player, net.minecraft.world.entity.LivingEntity
    public boolean isInvulnerableTo(final ServerLevel level, final DamageSource source) {
        return super.isInvulnerableTo(level, source) || (isChangingDimension() && !source.is(DamageTypes.ENDER_PEARL)) || !this.connection.hasClientLoaded();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity
    public void onChangedBlock(final ServerLevel level, final BlockPos pos) {
        if (!isSpectator()) {
            super.onChangedBlock(level, pos);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void checkFallDamage(final boolean onGround, final BlockState onState, final BlockPos pos) {
        if (this.spawnExtraParticlesOnFall && onGround && this.fallDistance > RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
            Vec3 centered = Vec3.atCenterOf(pos).add(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.5d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
            int particles = (int) Math.clamp(50.0d * this.fallDistance, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 200.0d);
            level().sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, onState), centered.x, centered.y, centered.z, particles, 0.30000001192092896d, 0.30000001192092896d, 0.30000001192092896d, 0.15000000596046448d);
            this.spawnExtraParticlesOnFall = false;
        }
        super.checkFallDamage(onGround, onState, pos);
    }

    @Override // net.minecraft.world.entity.Entity
    public void onExplosionHit(final Entity explosionCausedBy) {
        super.onExplosionHit(explosionCausedBy);
        this.currentExplosionImpactPos = position();
        this.currentExplosionCause = explosionCausedBy;
        setIgnoreFallDamageFromCurrentImpulse(explosionCausedBy != null && explosionCausedBy.is((Entity) EntityTypes.WIND_CHARGE), position());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity
    public void pushEntities() {
        if (level().tickRateManager().runsNormally()) {
            super.pushEntities();
        }
    }

    @Override // net.minecraft.world.entity.player.Player
    public void openTextEdit(final SignBlockEntity sign, final SignTextSlot slot) {
        this.connection.send(new ClientboundBlockUpdatePacket(level(), sign.getBlockPos()));
        this.connection.send(new ClientboundOpenSignEditorPacket(sign.getBlockPos(), slot));
    }

    @Override // net.minecraft.world.entity.player.Player
    public void openDialog(final Holder<Dialog> dialog) {
        this.connection.send(new ClientboundShowDialogPacket(dialog));
    }

    private void nextContainerCounter() {
        this.containerCounter = (this.containerCounter % 100) + 1;
    }

    @Override // net.minecraft.world.entity.player.Player
    public OptionalInt openMenu(final MenuProvider provider) {
        if (provider == null) {
            return OptionalInt.empty();
        }
        if (this.containerMenu != this.inventoryMenu) {
            closeContainer();
        }
        nextContainerCounter();
        AbstractContainerMenu menu = provider.createMenu(this.containerCounter, getInventory(), this);
        if (menu == null) {
            if (isSpectator()) {
                sendOverlayMessage(Component.translatable("container.spectatorCantOpen").withStyle(ChatFormatting.RED));
            }
            return OptionalInt.empty();
        }
        this.connection.send(new ClientboundOpenScreenPacket(menu.containerId, menu.getType(), provider.getDisplayName()));
        initMenu(menu);
        this.containerMenu = menu;
        return OptionalInt.of(this.containerCounter);
    }

    @Override // net.minecraft.world.entity.player.Player
    public void sendMerchantOffers(final int containerId, final MerchantOffers offers, final int merchantLevel, final int merchantXp, final boolean showProgressBar, final boolean canRestock) {
        this.connection.send(new ClientboundMerchantOffersPacket(containerId, offers, merchantLevel, merchantXp, showProgressBar, canRestock));
    }

    @Override // net.minecraft.world.entity.player.Player
    public void openHorseInventory(final AbstractHorse horse, final Container container) {
        if (this.containerMenu != this.inventoryMenu) {
            closeContainer();
        }
        nextContainerCounter();
        int inventoryColumns = horse.getInventoryColumns();
        this.connection.send(new ClientboundMountScreenOpenPacket(this.containerCounter, inventoryColumns, horse.getId()));
        this.containerMenu = new HorseInventoryMenu(this.containerCounter, getInventory(), container, horse, inventoryColumns);
        initMenu(this.containerMenu);
    }

    @Override // net.minecraft.world.entity.player.Player
    public void openNautilusInventory(final AbstractNautilus nautilus, final Container container) {
        if (this.containerMenu != this.inventoryMenu) {
            closeContainer();
        }
        nextContainerCounter();
        int inventoryColumns = nautilus.getInventoryColumns();
        this.connection.send(new ClientboundMountScreenOpenPacket(this.containerCounter, inventoryColumns, nautilus.getId()));
        this.containerMenu = new NautilusInventoryMenu(this.containerCounter, getInventory(), container, nautilus, inventoryColumns);
        initMenu(this.containerMenu);
    }

    @Override // net.minecraft.world.entity.player.Player
    public void openItemGui(final ItemStack itemStack, final InteractionHand hand) {
        if (itemStack.has(DataComponents.WRITTEN_BOOK_CONTENT)) {
            if (WrittenBookContent.resolveForItem(itemStack, ResolutionContext.create(createCommandSourceStack()), registryAccess())) {
                this.containerMenu.broadcastChanges();
            }
            this.connection.send(new ClientboundOpenBookPacket(hand));
        }
    }

    @Override // net.minecraft.world.entity.player.Player
    public void openCommandBlock(final CommandBlockEntity commandBlock) {
        this.connection.send(ClientboundBlockEntityDataPacket.create(commandBlock, (v0, v1) -> {
            return v0.saveCustomOnly(v1);
        }));
    }

    @Override // net.minecraft.world.entity.player.Player
    public void closeContainer() {
        this.connection.send(new ClientboundContainerClosePacket(this.containerMenu.containerId));
        doCloseContainer();
    }

    @Override // net.minecraft.world.entity.player.Player
    public void doCloseContainer() {
        this.containerMenu.removed(this);
        this.inventoryMenu.transferState(this.containerMenu);
        this.containerMenu = this.inventoryMenu;
    }

    @Override // net.minecraft.world.entity.player.Player, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void rideTick() {
        double preX = getX();
        double preY = getY();
        double preZ = getZ();
        super.rideTick();
        checkRidingStatistics(getX() - preX, getY() - preY, getZ() - preZ);
    }

    public void checkMovementStatistics(final double dx, final double dy, final double dz) {
        if (isPassenger() || didNotMove(dx, dy, dz)) {
            return;
        }
        if (isSwimming()) {
            int distance = Math.round(((float) Math.sqrt((dx * dx) + (dy * dy) + (dz * dz))) * 100.0f);
            if (distance > 0) {
                awardStat(Stats.SWIM_ONE_CM, distance);
                causeFoodExhaustion(0.01f * distance * 0.01f);
            }
        } else if (isEyeInFluid(FluidTags.WATER)) {
            int distance2 = Math.round(((float) Math.sqrt((dx * dx) + (dy * dy) + (dz * dz))) * 100.0f);
            if (distance2 > 0) {
                awardStat(Stats.WALK_UNDER_WATER_ONE_CM, distance2);
                causeFoodExhaustion(0.01f * distance2 * 0.01f);
            }
        } else if (isInWater()) {
            int horizontalDistance = Math.round(((float) Math.sqrt((dx * dx) + (dz * dz))) * 100.0f);
            if (horizontalDistance > 0) {
                awardStat(Stats.WALK_ON_WATER_ONE_CM, horizontalDistance);
                causeFoodExhaustion(0.01f * horizontalDistance * 0.01f);
            }
        } else if (onClimbable()) {
            if (dy > RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
                awardStat(Stats.CLIMB_ONE_CM, (int) Math.round(dy * 100.0d));
            }
        } else if (!onGround()) {
            if (isFallFlying()) {
                awardStat(Stats.AVIATE_ONE_CM, Math.round(((float) Math.sqrt((dx * dx) + (dy * dy) + (dz * dz))) * 100.0f));
                return;
            }
            int horizontalDistance2 = Math.round(((float) Math.sqrt((dx * dx) + (dz * dz))) * 100.0f);
            if (horizontalDistance2 > 25) {
                awardStat(Stats.FLY_ONE_CM, horizontalDistance2);
            }
        } else {
            int horizontalDistance3 = Math.round(((float) Math.sqrt((dx * dx) + (dz * dz))) * 100.0f);
            if (horizontalDistance3 > 0) {
                if (isSprinting()) {
                    awardStat(Stats.SPRINT_ONE_CM, horizontalDistance3);
                    causeFoodExhaustion(0.1f * horizontalDistance3 * 0.01f);
                } else if (isCrouching()) {
                    awardStat(Stats.CROUCH_ONE_CM, horizontalDistance3);
                    causeFoodExhaustion(0.0f * horizontalDistance3 * 0.01f);
                } else {
                    awardStat(Stats.WALK_ONE_CM, horizontalDistance3);
                    causeFoodExhaustion(0.0f * horizontalDistance3 * 0.01f);
                }
            }
        }
    }

    private void checkRidingStatistics(final double dx, final double dy, final double dz) {
        if (!isPassenger() || didNotMove(dx, dy, dz)) {
            return;
        }
        int distance = Math.round(((float) Math.sqrt((dx * dx) + (dy * dy) + (dz * dz))) * 100.0f);
        Entity vehicle = getVehicle();
        if (vehicle instanceof AbstractMinecart) {
            awardStat(Stats.MINECART_ONE_CM, distance);
        } else if (vehicle instanceof AbstractBoat) {
            awardStat(Stats.BOAT_ONE_CM, distance);
        } else if (vehicle instanceof Pig) {
            awardStat(Stats.PIG_ONE_CM, distance);
        } else if (vehicle instanceof AbstractHorse) {
            awardStat(Stats.HORSE_ONE_CM, distance);
        } else if (vehicle instanceof Strider) {
            awardStat(Stats.STRIDER_ONE_CM, distance);
        } else if (vehicle instanceof HappyGhast) {
            awardStat(Stats.HAPPY_GHAST_ONE_CM, distance);
        } else if (vehicle instanceof AbstractNautilus) {
            awardStat(Stats.NAUTILUS_ONE_CM, distance);
        }
    }

    private static boolean didNotMove(final double dx, final double dy, final double dz) {
        return dx == RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE && dy == RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE && dz == RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
    }

    @Override // net.minecraft.world.entity.player.Player
    public void awardStat(final Stat<?> stat, final int count) {
        this.stats.increment(this, stat, count);
        level().getScoreboard().forAllObjectives(stat, this, score -> {
            score.add(count);
        });
    }

    @Override // net.minecraft.world.entity.player.Player
    public void resetStat(final Stat<?> stat) {
        this.stats.setValue(this, stat, 0);
        level().getScoreboard().forAllObjectives(stat, this, (v0) -> {
            v0.reset();
        });
    }

    @Override // net.minecraft.world.entity.player.Player
    public int awardRecipes(final Collection<RecipeHolder<?>> recipes) {
        return this.recipeBook.addRecipes(recipes, this);
    }

    @Override // net.minecraft.world.entity.player.Player
    public void triggerRecipeCrafted(final RecipeHolder<?> recipe, final List<ItemStack> itemStacks) {
        CriteriaTriggers.RECIPE_CRAFTED.trigger(this, recipe.id(), itemStacks);
    }

    public void awardRecipesByKey(final List<ResourceKey<Recipe<?>>> recipeIds) {
        List<RecipeHolder<?>> recipes = (List) recipeIds.stream().flatMap(id -> {
            return this.server.getRecipeManager().byKey(id).stream();
        }).collect(Collectors.toList());
        awardRecipes(recipes);
    }

    public int resetRecipes(final Collection<RecipeHolder<?>> recipe) {
        return this.recipeBook.removeRecipes(recipe, this);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public void jumpFromGround() {
        super.jumpFromGround();
        awardStat(Stats.JUMP);
        if (isSprinting()) {
            causeFoodExhaustion(0.2f);
        } else {
            causeFoodExhaustion(0.05f);
        }
    }

    @Override // net.minecraft.world.entity.player.Player
    public void giveExperiencePoints(final int i) {
        if (i == 0) {
            return;
        }
        super.giveExperiencePoints(i);
        this.lastSentExp = -1;
    }

    public void disconnect() {
        this.disconnected = true;
        ejectPassengers();
        if (isSleeping()) {
            stopSleepInBed(true, false);
        }
    }

    public boolean hasDisconnected() {
        return this.disconnected;
    }

    public void resetSentInfo() {
        this.lastSentHealth = -1.0E8f;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity
    public void completeUsingItem() {
        if (!this.useItem.isEmpty() && isUsingItem()) {
            this.connection.send(new ClientboundEntityEventPacket(this, (byte) 9));
            super.completeUsingItem();
        }
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void lookAt(final EntityAnchorArgument.Anchor anchor, final Vec3 pos) {
        super.lookAt(anchor, pos);
        this.connection.send(new ClientboundPlayerLookAtPacket(anchor, pos.x, pos.y, pos.z));
    }

    public void lookAt(final EntityAnchorArgument.Anchor fromAnchor, final Entity entity, final EntityAnchorArgument.Anchor toAnchor) {
        Vec3 pos = toAnchor.apply(entity);
        super.lookAt(fromAnchor, pos);
        this.connection.send(new ClientboundPlayerLookAtPacket(fromAnchor, entity, toAnchor));
    }

    public void restoreFrom(final ServerPlayer oldPlayer, final boolean restoreAll) {
        this.wardenSpawnTracker = oldPlayer.wardenSpawnTracker;
        this.chatSession = oldPlayer.chatSession;
        this.gameMode.setGameModeForPlayer(oldPlayer.gameMode.getGameModeForPlayer(), oldPlayer.gameMode.getPreviousGameModeForPlayer());
        onUpdateAbilities();
        getAttributes().assignBaseValues(oldPlayer.getAttributes());
        if (restoreAll) {
            getAttributes().assignPermanentModifiers(oldPlayer.getAttributes());
            setHealth(oldPlayer.getHealth());
            this.foodData = oldPlayer.foodData;
            for (MobEffectInstance effect : oldPlayer.getActiveEffects()) {
                addEffect(new MobEffectInstance(effect));
            }
            transferInventoryXpAndScore(oldPlayer);
            this.portalProcess = oldPlayer.portalProcess;
        } else {
            setHealth(getMaxHealth());
            if (((Boolean) level().getGameRules().get(GameRules.KEEP_INVENTORY)).booleanValue() || oldPlayer.isSpectator()) {
                transferInventoryXpAndScore(oldPlayer);
            }
        }
        this.enchantmentSeed = oldPlayer.enchantmentSeed;
        this.enderChestInventory = oldPlayer.enderChestInventory;
        getEntityData().set(DATA_PLAYER_MODE_CUSTOMISATION, (Byte) oldPlayer.getEntityData().get(DATA_PLAYER_MODE_CUSTOMISATION));
        this.lastSentExp = -1;
        this.lastSentHealth = -1.0f;
        this.lastSentFood = -1;
        this.recipeBook.copyOverData(oldPlayer.recipeBook);
        this.seenCredits = oldPlayer.seenCredits;
        this.enteredNetherPosition = oldPlayer.enteredNetherPosition;
        this.currentExplosionImpactPos = oldPlayer.currentExplosionImpactPos;
        this.currentExplosionCause = oldPlayer.currentExplosionCause;
        this.chunkTrackingView = oldPlayer.chunkTrackingView;
        this.requestedDebugSubscriptions = oldPlayer.requestedDebugSubscriptions;
        setShoulderEntityLeft(oldPlayer.getShoulderEntityLeft());
        setShoulderEntityRight(oldPlayer.getShoulderEntityRight());
        setLastDeathLocation(oldPlayer.getLastDeathLocation());
        waypointIcon().copyFrom(oldPlayer.waypointIcon());
    }

    private void transferInventoryXpAndScore(final Player oldPlayer) {
        getInventory().replaceWith(oldPlayer.getInventory());
        this.experienceLevel = oldPlayer.experienceLevel;
        this.totalExperience = oldPlayer.totalExperience;
        this.experienceProgress = oldPlayer.experienceProgress;
        setScore(oldPlayer.getScore());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity
    public void onEffectAdded(final MobEffectInstance effect, final Entity source) {
        super.onEffectAdded(effect, source);
        this.connection.send(new ClientboundUpdateMobEffectPacket(getId(), effect, true));
        if (effect.is(MobEffects.LEVITATION)) {
            this.levitationStartTime = this.tickCount;
            this.levitationStartPos = position();
        }
        CriteriaTriggers.EFFECTS_CHANGED.trigger(this, source);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity
    public void onEffectUpdated(final MobEffectInstance effect, final boolean doRefreshAttributes, final Entity source) {
        super.onEffectUpdated(effect, doRefreshAttributes, source);
        this.connection.send(new ClientboundUpdateMobEffectPacket(getId(), effect, false));
        CriteriaTriggers.EFFECTS_CHANGED.trigger(this, source);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity
    public void onEffectsRemoved(final Collection<MobEffectInstance> effects) {
        super.onEffectsRemoved(effects);
        for (MobEffectInstance effect : effects) {
            this.connection.send(new ClientboundRemoveMobEffectPacket(getId(), effect.getEffect()));
            if (effect.is(MobEffects.LEVITATION)) {
                this.levitationStartPos = null;
            }
        }
        CriteriaTriggers.EFFECTS_CHANGED.trigger(this, (Entity) null);
    }

    @Override // net.minecraft.world.entity.Entity
    public void teleportTo(final double x, final double y, final double z) {
        this.connection.teleport(new PositionMoveRotation(new Vec3(x, y, z), Vec3.ZERO, 0.0f, 0.0f), Relative.union(Relative.DELTA, Relative.ROTATION));
    }

    @Override // net.minecraft.world.entity.Entity
    public void teleportRelative(final double dx, final double dy, final double dz) {
        this.connection.teleport(new PositionMoveRotation(new Vec3(dx, dy, dz), Vec3.ZERO, 0.0f, 0.0f), Relative.ALL);
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean teleportTo(final ServerLevel level, final double x, final double y, final double z, final Set<Relative> relatives, final float newYRot, final float newXRot, final boolean resetCamera) {
        if (isSleeping()) {
            stopSleepInBed(true, true);
        }
        if (resetCamera) {
            setCamera(this);
        }
        boolean success = super.teleportTo(level, x, y, z, relatives, newYRot, newXRot, resetCamera);
        if (success) {
            setYHeadRot(relatives.contains(Relative.Y_ROT) ? getYHeadRot() + newYRot : newYRot);
            this.connection.resetFlyingTicks();
        }
        return success;
    }

    @Override // net.minecraft.world.entity.Entity
    public void snapTo(final double x, final double y, final double z) {
        super.snapTo(x, y, z);
        this.connection.resetPosition();
    }

    @Override // net.minecraft.world.entity.player.Player
    public void crit(final Entity entity) {
        level().getChunkSource().sendToTrackingPlayersAndSelf(this, new ClientboundAnimatePacket(entity, 1));
    }

    @Override // net.minecraft.world.entity.player.Player
    public void magicCrit(final Entity entity) {
        level().getChunkSource().sendToTrackingPlayersAndSelf(this, new ClientboundAnimatePacket(entity, 2));
    }

    @Override // net.minecraft.world.entity.player.Player
    public void onUpdateAbilities() {
        if (this.connection == null) {
            return;
        }
        this.connection.send(new ClientboundPlayerAbilitiesPacket(getAbilities()));
        updateInvisibilityStatus();
    }

    @Override // net.minecraft.world.entity.Entity, net.minecraft.world.entity.ItemOwner
    public ServerLevel level() {
        return (ServerLevel) super.level();
    }

    public boolean setGameMode(final GameType mode) {
        boolean wasSpectator = isSpectator();
        if (!this.gameMode.changeGameModeForPlayer(mode)) {
            return false;
        }
        this.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.CHANGE_GAME_MODE, mode.getId()));
        if (mode == GameType.SPECTATOR) {
            removeEntitiesOnShoulder();
            stopRiding();
            stopUsingItem();
            EnchantmentHelper.stopLocationBasedEffects(this);
        } else {
            setCamera(this);
            if (wasSpectator) {
                EnchantmentHelper.runLocationChangedEffects(level(), this);
            }
        }
        onUpdateAbilities();
        updateEffectVisibility();
        return true;
    }

    @Override // net.minecraft.world.entity.player.Player
    public GameType gameMode() {
        return this.gameMode.getGameModeForPlayer();
    }

    public CommandSource commandSource() {
        return this.commandSource;
    }

    public CommandSourceStack createCommandSourceStack() {
        return new CommandSourceStack(commandSource(), position(), getRotationVector(), level(), permissions(), this.server, this);
    }

    @Override // net.minecraft.world.entity.player.Player
    public void sendSystemMessage(final Component message) {
        sendSystemMessage(message, false);
    }

    @Override // net.minecraft.world.entity.player.Player
    public void sendOverlayMessage(final Component message) {
        sendSystemMessage(message, true);
    }

    public void sendBuildLimitMessage(final boolean isTooHigh, final int limit) {
        sendOverlayMessage(Component.translatable(isTooHigh ? "build.tooHigh" : "build.tooLow", Integer.valueOf(limit)).withStyle(ChatFormatting.RED));
    }

    public void sendSpawnProtectionMessage(final BlockPos pos) {
        sendOverlayMessage(Component.translatable("build.spawn_protection", pos.toShortString()).withStyle(ChatFormatting.RED));
    }

    public void sendSystemMessage(final Component message, final boolean overlay) {
        if (!acceptsSystemMessages(overlay)) {
            return;
        }
        this.connection.send(new ClientboundSystemChatPacket(message, overlay), PacketSendListener.exceptionallySend(() -> {
            if (acceptsSystemMessages(false)) {
                String contents = message.getString(256);
                Component contentsMsg = Component.literal(contents).withStyle(ChatFormatting.YELLOW);
                return new ClientboundSystemChatPacket(Component.translatable("multiplayer.message_not_delivered", contentsMsg).withStyle(ChatFormatting.RED), false);
            }
            return null;
        }));
    }

    public void sendChatMessage(final OutgoingChatMessage message, final boolean filtered, final ChatType.Bound chatType) {
        if (acceptsChatMessages()) {
            message.sendToPlayer(this, filtered, chatType);
        }
    }

    public String getIpAddress() {
        SocketAddress remoteAddress = this.connection.getRemoteAddress();
        if (remoteAddress instanceof InetSocketAddress) {
            InetSocketAddress ipSocketAddress = (InetSocketAddress) remoteAddress;
            return InetAddresses.toAddrString(ipSocketAddress.getAddress());
        }
        return "<unknown>";
    }

    public void updateOptions(final ClientInformation information) {
        this.language = information.language();
        this.requestedViewDistance = information.viewDistance();
        this.chatVisibility = information.chatVisibility();
        this.canChatColor = information.chatColors();
        this.textFilteringEnabled = information.textFilteringEnabled();
        this.allowsListing = information.allowsListing();
        this.particleStatus = information.particleStatus();
        getEntityData().set(DATA_PLAYER_MODE_CUSTOMISATION, Byte.valueOf((byte) information.modelCustomisation()));
        getEntityData().set(DATA_PLAYER_MAIN_HAND, information.mainHand());
    }

    public ClientInformation clientInformation() {
        int modelCustomization = ((Byte) getEntityData().get(DATA_PLAYER_MODE_CUSTOMISATION)).byteValue();
        return new ClientInformation(this.language, this.requestedViewDistance, this.chatVisibility, this.canChatColor, modelCustomization, getMainArm(), this.textFilteringEnabled, this.allowsListing, this.particleStatus);
    }

    @Override // net.minecraft.world.entity.player.Player
    public String debugInfo(final boolean includeLevelName) {
        return debugInfoBuilder(includeLevelName).add("debug", this.connection.debugInfo().print()).toString();
    }

    public boolean canChatInColor() {
        return this.canChatColor;
    }

    public ChatVisiblity getChatVisibility() {
        return this.chatVisibility;
    }

    private boolean acceptsSystemMessages(final boolean overlay) {
        if (this.chatVisibility == ChatVisiblity.HIDDEN) {
            return overlay;
        }
        return true;
    }

    private boolean acceptsChatMessages() {
        return this.chatVisibility == ChatVisiblity.FULL;
    }

    public int requestedViewDistance() {
        return this.requestedViewDistance;
    }

    public void sendServerStatus(final ServerStatus status) {
        this.connection.send(new ClientboundServerDataPacket(status.description(), status.favicon().map((v0) -> {
            return v0.iconBytes();
        })));
    }

    @Override // net.minecraft.world.entity.player.Player
    public PermissionSet permissions() {
        return this.server.getProfilePermissions(nameAndId());
    }

    @Override // net.minecraft.world.entity.player.Player
    public void cancelUsingItem() {
        super.cancelUsingItem();
        resetLastActionTime();
    }

    public void resetLastActionTime() {
        this.lastActionTime = Util.getMillis();
    }

    public ServerStatsCounter getStats() {
        return this.stats;
    }

    public ServerRecipeBook getRecipeBook() {
        return this.recipeBook;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity
    public void updateInvisibilityStatus() {
        if (isSpectator()) {
            removeEffectParticles();
            setInvisible(true);
            return;
        }
        super.updateInvisibilityStatus();
    }

    public Entity getCamera() {
        return this.camera == null ? this : this.camera;
    }

    public void setCamera(final Entity newCamera) {
        Entity oldCamera = getCamera();
        this.camera = newCamera == null ? this : newCamera;
        if (oldCamera != this.camera) {
            Level level = this.camera.level();
            if (level instanceof ServerLevel) {
                ServerLevel level2 = (ServerLevel) level;
                teleportTo(level2, this.camera.getX(), this.camera.getY(), this.camera.getZ(), Set.of(), getYRot(), getXRot(), false);
            }
            if (newCamera != null) {
                level().getChunkSource().move(this);
            }
            this.connection.send(new ClientboundSetCameraPacket(this.camera));
            this.connection.resetPosition();
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public void processPortalCooldown() {
        if (!this.isChangingDimension) {
            super.processPortalCooldown();
        }
    }

    public long getLastActionTime() {
        return this.lastActionTime;
    }

    public Component getTabListDisplayName() {
        return null;
    }

    public int getTabListOrder() {
        return 0;
    }

    public boolean isChangingDimension() {
        return this.isChangingDimension;
    }

    public void hasChangedDimension() {
        this.isChangingDimension = false;
    }

    public PlayerAdvancements getAdvancements() {
        return this.advancements;
    }

    public RespawnConfig getRespawnConfig() {
        return this.respawnConfig;
    }

    public void copyRespawnPosition(final ServerPlayer player) {
        setRespawnPosition(player.respawnConfig, false);
    }

    public void setRespawnPosition(final RespawnConfig respawnConfig, final boolean showMessage) {
        if (showMessage && respawnConfig != null && !respawnConfig.isSamePosition(this.respawnConfig)) {
            sendSystemMessage(SPAWN_SET_MESSAGE);
        }
        this.respawnConfig = respawnConfig;
    }

    public SectionPos getLastSectionPos() {
        return this.lastSectionPos;
    }

    public void setLastSectionPos(final SectionPos lastSectionPos) {
        this.lastSectionPos = lastSectionPos;
    }

    public ChunkTrackingView getChunkTrackingView() {
        return this.chunkTrackingView;
    }

    public void setChunkTrackingView(final ChunkTrackingView chunkTrackingView) {
        this.chunkTrackingView = chunkTrackingView;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public ItemEntity drop(final ItemStack itemStack, final boolean thrownFromHand, final Prediction prediction) {
        ItemEntity entity = super.drop(itemStack, thrownFromHand, prediction);
        if (thrownFromHand) {
            ItemStack droppedItemStack = entity != null ? entity.getItem() : ItemStack.EMPTY;
            if (!droppedItemStack.isEmpty()) {
                awardStat(Stats.ITEM_DROPPED.get(droppedItemStack.getItem()), itemStack.getCount());
                awardStat(Stats.DROP);
            }
        }
        return entity;
    }

    public TextFilter getTextFilter() {
        return this.textFilter;
    }

    public void setServerLevel(final ServerLevel level) {
        setLevel(level);
        this.gameMode.setLevel(level);
    }

    private static GameType readPlayerMode(final ValueInput playerInput, final String modeTag) {
        return (GameType) playerInput.read(modeTag, GameType.LEGACY_ID_CODEC).orElse(null);
    }

    private GameType calculateGameModeForNewPlayer(final GameType loadedGameType) {
        GameType forcedGameType = this.server.getForcedGameType();
        if (forcedGameType == null || (!(this.server instanceof DedicatedServer) && this.server.getProfilePermissions(nameAndId()).hasPermission(Permissions.COMMANDS_GAMEMASTER))) {
            return loadedGameType != null ? loadedGameType : this.server.getDefaultGameType();
        }
        return forcedGameType;
    }

    private void storeGameTypes(final ValueOutput playerOutput) {
        playerOutput.store("playerGameType", GameType.LEGACY_ID_CODEC, this.gameMode.getGameModeForPlayer());
        GameType previousGameMode = this.gameMode.getPreviousGameModeForPlayer();
        playerOutput.storeNullable("previousPlayerGameType", GameType.LEGACY_ID_CODEC, previousGameMode);
    }

    @Override // net.minecraft.world.entity.player.Player
    public boolean isTextFilteringEnabled() {
        return this.textFilteringEnabled;
    }

    public boolean shouldFilterMessageTo(final ServerPlayer serverPlayer) {
        if (serverPlayer == this) {
            return false;
        }
        return this.textFilteringEnabled || serverPlayer.textFilteringEnabled;
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean mayInteract(final ServerLevel level, final BlockPos pos) {
        return super.mayInteract(level, pos) && level.mayInteract(this, pos);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity
    public void updateUsingItem(final ItemStack useItem) {
        CriteriaTriggers.USING_ITEM.trigger(this, useItem);
        super.updateUsingItem(useItem);
    }

    public void drop(final boolean all) {
        Inventory inventory = getInventory();
        ItemStack removed = inventory.removeFromSelected(all);
        this.containerMenu.findSlot(inventory, inventory.getSelectedSlot()).ifPresent(slotIndex -> {
            this.containerMenu.setRemoteSlot(slotIndex, inventory.getSelectedItem());
        });
        if (this.useItem.isEmpty()) {
            stopUsingItem();
        }
        drop(removed, true, Prediction.PREDICTED);
        resetAttackStrengthTicker();
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public void handleExtraItemsCreatedOnUse(final ItemStack extraItems) {
        if (!getInventory().add(extraItems)) {
            drop(extraItems, false, Prediction.PREDICTED);
        }
    }

    public boolean allowsListing() {
        return this.allowsListing;
    }

    public WardenSpawnTracker getWardenSpawnTracker() {
        return this.wardenSpawnTracker;
    }

    public void setSpawnExtraParticlesOnFall(final boolean toggle) {
        this.spawnExtraParticlesOnFall = toggle;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public void onItemPickup(final ItemEntity entity) {
        super.onItemPickup(entity);
        Entity thrower = entity.getOwner();
        if (thrower != null) {
            CriteriaTriggers.THROWN_ITEM_PICKED_UP_BY_PLAYER.trigger(this, entity.getItem(), thrower);
        }
    }

    public void setChatSession(final RemoteChatSession chatSession) {
        this.chatSession = chatSession;
    }

    public RemoteChatSession getChatSession() {
        if (this.chatSession != null && this.chatSession.hasExpired()) {
            return null;
        }
        return this.chatSession;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public void indicateDamage(final double xd, final double zd) {
        this.hurtDir = (float) ((Mth.atan2(zd, xd) * 57.2957763671875d) - getYRot());
        this.connection.send(new ClientboundHurtAnimationPacket(this));
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean startRiding(final Entity entityToRide, final boolean force, final boolean sendEventAndTriggers) {
        if (super.startRiding(entityToRide, force, sendEventAndTriggers)) {
            entityToRide.positionRider(this);
            this.connection.teleport(new PositionMoveRotation(position(), Vec3.ZERO, 0.0f, 0.0f), Relative.ROTATION);
            if (entityToRide instanceof LivingEntity) {
                LivingEntity livingEntity = (LivingEntity) entityToRide;
                this.server.getPlayerList().sendActiveEffects(livingEntity, this.connection);
            }
            this.connection.send(new ClientboundSetPassengersPacket(entityToRide));
            return true;
        }
        return false;
    }

    @Override // net.minecraft.world.entity.player.Player, net.minecraft.world.entity.Entity
    public void removeVehicle() {
        Entity oldVehicle = getVehicle();
        super.removeVehicle();
        if (oldVehicle instanceof LivingEntity) {
            LivingEntity livingEntity = (LivingEntity) oldVehicle;
            for (MobEffectInstance effect : livingEntity.getActiveEffects()) {
                this.connection.send(new ClientboundRemoveMobEffectPacket(oldVehicle.getId(), effect.getEffect()));
            }
        }
        if (oldVehicle != null) {
            this.connection.send(new ClientboundSetPassengersPacket(oldVehicle));
        }
    }

    public CommonPlayerSpawnInfo createCommonSpawnInfo(final ServerLevel level) {
        return new CommonPlayerSpawnInfo(level.dimensionTypeRegistration(), level.dimension(), this.gameMode.getGameModeForPlayer(), Optional.ofNullable(this.gameMode.getPreviousGameModeForPlayer()), level.isFlat(), getLastDeathLocation(), getPortalCooldown(), level.getSeaLevel());
    }

    public void setRaidOmenPosition(final BlockPos raidOmenPosition) {
        this.raidOmenPosition = raidOmenPosition;
    }

    public void clearRaidOmenPosition() {
        this.raidOmenPosition = null;
    }

    public BlockPos getRaidOmenPosition() {
        return this.raidOmenPosition;
    }

    @Override // net.minecraft.world.entity.Entity
    public Vec3 getKnownMovement() {
        Entity vehicle = getVehicle();
        if (vehicle != null && vehicle.getControllingPassenger() != this) {
            return vehicle.getKnownMovement();
        }
        return this.lastKnownClientMovement;
    }

    @Override // net.minecraft.world.entity.Entity
    public Vec3 getKnownSpeed() {
        Entity vehicle = getVehicle();
        if (vehicle != null && vehicle.getControllingPassenger() != this) {
            return vehicle.getKnownSpeed();
        }
        return this.lastKnownClientMovement;
    }

    public void setKnownMovement(final Vec3 lastKnownClientMovement) {
        this.lastKnownClientMovement = lastKnownClientMovement;
    }

    @Override // net.minecraft.world.entity.player.Player
    protected float getEnchantedDamage(final Entity entity, final float dmg, final DamageSource damageSource) {
        return EnchantmentHelper.modifyDamage(level(), getWeaponItem(), entity, damageSource, dmg);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public void onEquippedItemBroken(final ItemStack brokenItem, final EquipmentSlot inSlot) {
        super.onEquippedItemBroken(brokenItem, inSlot);
        awardStat(Stats.ITEM_BROKEN.get(brokenItem.getItem()));
    }

    public Input getLastClientInput() {
        return this.lastClientInput;
    }

    public void setLastClientInput(final Input lastClientInput) {
        this.lastClientInput = lastClientInput;
    }

    public Vec3 getLastClientMoveIntent() {
        float leftIntent = this.lastClientInput.left() == this.lastClientInput.right() ? 0.0f : this.lastClientInput.left() ? 1.0f : -1.0f;
        float forwardIntent = this.lastClientInput.forward() == this.lastClientInput.backward() ? 0.0f : this.lastClientInput.forward() ? 1.0f : -1.0f;
        return getInputVector(new Vec3(leftIntent, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, forwardIntent), 1.0f, getYRot());
    }

    public void registerEnderPearl(final ThrownEnderpearl enderPearl) {
        this.enderPearls.add(enderPearl);
    }

    public void deregisterEnderPearl(final ThrownEnderpearl enderPearl) {
        this.enderPearls.remove(enderPearl);
    }

    public Set<ThrownEnderpearl> getEnderPearls() {
        return this.enderPearls;
    }

    public CompoundTag getShoulderEntityLeft() {
        return this.shoulderEntityLeft;
    }

    protected void setShoulderEntityLeft(final CompoundTag tag) {
        this.shoulderEntityLeft = tag;
        setShoulderParrotLeft(extractParrotVariant(tag));
    }

    public CompoundTag getShoulderEntityRight() {
        return this.shoulderEntityRight;
    }

    protected void setShoulderEntityRight(final CompoundTag tag) {
        this.shoulderEntityRight = tag;
        setShoulderParrotRight(extractParrotVariant(tag));
    }

    public long registerAndUpdateEnderPearlTicket(final ThrownEnderpearl enderpearl) {
        Level level = enderpearl.level();
        if (level instanceof ServerLevel) {
            ServerLevel enderPearlLevel = (ServerLevel) level;
            ChunkPos chunkPos = enderpearl.chunkPosition();
            registerEnderPearl(enderpearl);
            enderPearlLevel.resetEmptyTime();
            return placeEnderPearlTicket(enderPearlLevel, chunkPos) - 1;
        }
        return 0L;
    }

    public static long placeEnderPearlTicket(final ServerLevel level, final ChunkPos chunk) {
        level.getChunkSource().addTicketWithRadius(TicketType.ENDER_PEARL, chunk, 2);
        return TicketType.ENDER_PEARL.timeout();
    }

    public void requestDebugSubscriptions(final Set<DebugSubscription<?>> subscriptions) {
        this.requestedDebugSubscriptions = Set.copyOf(subscriptions);
    }

    public Set<DebugSubscription<?>> debugSubscriptions() {
        if (!this.server.debugSubscribers().hasRequiredPermissions(this)) {
            return Set.of();
        }
        return this.requestedDebugSubscriptions;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public void swingAndResetAttackStrength(final InteractionHand hand, final SwingAnimation animation, final boolean sendToSwingingEntity) {
        if (swing(hand, animation, sendToSwingingEntity)) {
            resetAttackStrengthTicker();
        }
    }

    /* loaded from: client (1).jar:net/minecraft/server/level/ServerPlayer$RespawnConfig.class */
    public static final class RespawnConfig extends Record {
        private final LevelData.RespawnData respawnData;
        private final boolean forced;
        public static final Codec<RespawnConfig> CODEC = RecordCodecBuilder.create(i -> {
            return i.group(LevelData.RespawnData.MAP_CODEC.forGetter((v0) -> {
                return v0.respawnData();
            }), Codec.BOOL.optionalFieldOf("forced", false).forGetter((v0) -> {
                return v0.forced();
            })).apply(i, (v1, v2) -> {
                return new RespawnConfig(v1, v2);
            });
        });

        /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.server.level.ServerPlayer.RespawnConfig.toString():java.lang.String
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final java.lang.String toString() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.server.level.ServerPlayer.RespawnConfig.toString():java.lang.String");
        }

        /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.server.level.ServerPlayer.RespawnConfig.hashCode():int
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final int hashCode() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.server.level.ServerPlayer.RespawnConfig.hashCode():int");
        }

        /*  JADX ERROR: Dependency scan failed at insn: 0x0002: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.server.level.ServerPlayer.RespawnConfig.equals(java.lang.Object):boolean
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final boolean equals(java.lang.Object r4) {
            /*
                r3 = this;
                r0 = r3
                r1 = r4
                // decode failed: Can't encode constant CLASS as encoded value
                r2 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.server.level.ServerPlayer.RespawnConfig.equals(java.lang.Object):boolean");
        }

        public RespawnConfig(LevelData.RespawnData respawnData, boolean forced) {
            this.respawnData = respawnData;
            this.forced = forced;
        }

        public LevelData.RespawnData respawnData() {
            return this.respawnData;
        }

        public boolean forced() {
            return this.forced;
        }

        private static ResourceKey<Level> getDimensionOrDefault(final RespawnConfig respawnConfig) {
            return respawnConfig != null ? respawnConfig.respawnData().dimension() : Level.OVERWORLD;
        }

        public boolean isSamePosition(final RespawnConfig other) {
            return other != null && this.respawnData.globalPos().equals(other.respawnData.globalPos());
        }
    }

    /* loaded from: client (1).jar:net/minecraft/server/level/ServerPlayer$SavedPosition.class */
    public static final class SavedPosition extends Record {
        private final Optional<ResourceKey<Level>> dimension;
        private final Optional<Vec3> position;
        private final Optional<Vec2> rotation;
        public static final MapCodec<SavedPosition> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> {
            return i.group(Level.RESOURCE_KEY_CODEC.optionalFieldOf(ServerPlayer.TAG_DIMENSION).forGetter((v0) -> {
                return v0.dimension();
            }), Vec3.CODEC.optionalFieldOf(Entity.TAG_POS).forGetter((v0) -> {
                return v0.position();
            }), Vec2.CODEC.optionalFieldOf(Entity.TAG_ROTATION).forGetter((v0) -> {
                return v0.rotation();
            })).apply(i, SavedPosition::new);
        });
        public static final SavedPosition EMPTY = new SavedPosition(Optional.empty(), Optional.empty(), Optional.empty());

        /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.server.level.ServerPlayer.SavedPosition.toString():java.lang.String
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final java.lang.String toString() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.server.level.ServerPlayer.SavedPosition.toString():java.lang.String");
        }

        /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.server.level.ServerPlayer.SavedPosition.hashCode():int
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final int hashCode() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.server.level.ServerPlayer.SavedPosition.hashCode():int");
        }

        /*  JADX ERROR: Dependency scan failed at insn: 0x0002: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.server.level.ServerPlayer.SavedPosition.equals(java.lang.Object):boolean
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final boolean equals(java.lang.Object r4) {
            /*
                r3 = this;
                r0 = r3
                r1 = r4
                // decode failed: Can't encode constant CLASS as encoded value
                r2 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.server.level.ServerPlayer.SavedPosition.equals(java.lang.Object):boolean");
        }

        public SavedPosition(Optional<ResourceKey<Level>> dimension, Optional<Vec3> position, Optional<Vec2> rotation) {
            this.dimension = dimension;
            this.position = position;
            this.rotation = rotation;
        }

        public Optional<ResourceKey<Level>> dimension() {
            return this.dimension;
        }

        public Optional<Vec3> position() {
            return this.position;
        }

        public Optional<Vec2> rotation() {
            return this.rotation;
        }
    }
}
