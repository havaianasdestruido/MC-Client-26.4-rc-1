package net.minecraft.world.entity;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.UnmodifiableIterator;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import it.unimi.dsi.fastutil.doubles.DoubleList;
import it.unimi.dsi.fastutil.doubles.DoubleListIterator;
import it.unimi.dsi.fastutil.floats.FloatArraySet;
import it.unimi.dsi.fastutil.floats.FloatArrays;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.CrashReportUtil;
import net.minecraft.ReportedException;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.PositionAndRotation;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.SectionPos;
import net.minecraft.core.TypedInstance;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.numbers.StyledFormat;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundTeleportEntityPacket;
import net.minecraft.network.protocol.game.VecDeltaCodec;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.BlockUtil;
import net.minecraft.util.DevUtil;
import net.minecraft.util.Mth;
import net.minecraft.util.ProblemReporter;
import net.minecraft.util.RandomSource;
import net.minecraft.util.debug.DebugEntityBlockIntersection;
import net.minecraft.util.debug.DebugSubscriptions;
import net.minecraft.util.debug.DebugValueSource;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.Nameable;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageSources;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileDeflection;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.HoneyBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Portal;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.entity.EntityAccess;
import net.minecraft.world.level.entity.EntityInLevelCallback;
import net.minecraft.world.level.gameevent.DynamicGameEventListener;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidIds;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.portal.PortalShape;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.ReadOnlyScoreInfo;
import net.minecraft.world.scores.ScoreHolder;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.Team;
import net.minecraft.world.waypoints.WaypointTransmitter;
import org.jetbrains.annotations.Contract;
import org.joml.Quaternionf;
import org.joml.Vector4fc;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/world/entity/Entity.class */
public abstract class Entity implements Nameable, EntityAccess, ScoreHolder, SyncedDataHolder, DataComponentGetter, ItemOwner, SlotProvider, DebugValueSource, TypedInstance<EntityType<?>> {
    public static final String TAG_ID = "id";
    public static final String TAG_UUID = "UUID";
    public static final String TAG_PASSENGERS = "Passengers";
    public static final String TAG_DATA = "data";
    public static final String TAG_POS = "Pos";
    public static final String TAG_MOTION = "Motion";
    public static final String TAG_ROTATION = "Rotation";
    public static final String TAG_PORTAL_COOLDOWN = "PortalCooldown";
    public static final String TAG_NO_GRAVITY = "NoGravity";
    public static final String TAG_AIR = "Air";
    public static final String TAG_ON_GROUND = "OnGround";
    public static final String TAG_FALL_DISTANCE = "fall_distance";
    public static final String TAG_FIRE = "Fire";
    public static final String TAG_SILENT = "Silent";
    public static final String TAG_GLOWING = "Glowing";
    public static final String TAG_INVULNERABLE = "Invulnerable";
    public static final String TAG_INVULNERABLE_TIME = "invulnerable_time";
    public static final String TAG_CUSTOM_NAME = "CustomName";
    public static final int INVALID_ENTITY_ID = 0;
    public static final int CONTENTS_SLOT_INDEX = 0;
    public static final int BOARDING_COOLDOWN = 60;
    public static final int TOTAL_AIR_SUPPLY = 300;
    public static final int MAX_ENTITY_TAG_COUNT = 1024;
    public static final double DEFAULT_NAME_TAG_DISTANCE = 64.0d;
    public static final double DEFAULT_BELOW_NAME_DISTANCE = 10.0d;
    public static final double MAX_NAME_TAG_DISTANCE = 512.0d;
    public static final float DELTA_AFFECTED_BY_BLOCKS_BELOW_0_2 = 0.2f;
    public static final double DELTA_AFFECTED_BY_BLOCKS_BELOW_0_5 = 0.500001d;
    public static final double DELTA_AFFECTED_BY_BLOCKS_BELOW_1_0 = 0.999999d;
    public static final int BASE_TICKS_REQUIRED_TO_FREEZE = 140;
    public static final int FREEZE_HURT_FREQUENCY = 40;
    public static final int BASE_SAFE_FALL_DISTANCE = 3;
    private static final int MAX_BLOCK_ITERATIONS_ALONG_TRAVEL_PER_TICK = 16;
    private static final double MAX_MOVEMENT_RESETTING_TRACE_DISTANCE = 8.0d;
    private final EntityType<?> type;
    private boolean requiresPrecisePosition;
    private int id;
    public boolean blocksBuilding;
    protected int boardingCooldown;
    private Entity vehicle;
    private Level level;
    public double xo;
    public double yo;
    public double zo;
    private float yRot;
    private float xRot;
    public float yRotO;
    public float xRotO;
    private boolean onGround;
    public boolean horizontalCollision;
    public boolean verticalCollision;
    public boolean verticalCollisionBelow;
    public boolean minorHorizontalCollision;
    private RemovalReason removalReason;
    public static final float DEFAULT_BB_WIDTH = 0.6f;
    public static final float DEFAULT_BB_HEIGHT = 1.8f;
    public float moveDist;
    public float flyDist;
    public double fallDistance;
    public double xOld;
    public double yOld;
    public double zOld;
    public boolean noPhysics;
    public int tickCount;
    private int remainingFireTicks;
    private int invulnerableTime;
    protected final SynchedEntityData entityData;
    protected static final int FLAG_ONFIRE = 0;
    private static final int FLAG_SHIFT_KEY_DOWN = 1;
    private static final int FLAG_SPRINTING = 3;
    private static final int FLAG_SWIMMING = 4;
    private static final int FLAG_INVISIBLE = 5;
    protected static final int FLAG_GLOWING = 6;
    protected static final int FLAG_FALL_FLYING = 7;
    public boolean needsSync;
    public boolean syncPosition;
    public boolean syncVelocity;
    public PortalProcessor portalProcess;
    private int portalCooldown;
    private boolean permanentlyInvulnerable;
    private boolean hasGlowingTag;
    private long pistonDeltasGameTime;
    private EntityDimensions dimensions;
    private float eyeHeight;
    public boolean isInPowderSnow;
    public boolean wasInPowderSnow;
    private float crystalSoundIntensity;
    private int lastCrystalSoundPlayTick;
    private boolean hasVisualFire;
    private int extinguishSoundCooldown;
    private Vec3 lastKnownPosition;
    public static final int MAX_MOVEMENTS_HANDELED_PER_TICK = 100;
    protected final InterpolationHandler interpolationHandler;
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Codec<List<String>> TAG_LIST_CODEC = Codec.STRING.sizeLimitedListOf(1024);
    private static final AABB INITIAL_AABB = new AABB(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
    private static double viewScale = 1.0d;
    protected static final EntityDataAccessor<Byte> DATA_SHARED_FLAGS_ID = SynchedEntityData.defineId(Entity.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Integer> DATA_AIR_SUPPLY_ID = SynchedEntityData.defineId(Entity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Optional<Component>> DATA_CUSTOM_NAME = SynchedEntityData.defineId(Entity.class, EntityDataSerializers.OPTIONAL_COMPONENT);
    private static final EntityDataAccessor<Boolean> DATA_CUSTOM_NAME_VISIBLE = SynchedEntityData.defineId(Entity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_SILENT = SynchedEntityData.defineId(Entity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_NO_GRAVITY = SynchedEntityData.defineId(Entity.class, EntityDataSerializers.BOOLEAN);
    protected static final EntityDataAccessor<Pose> DATA_POSE = SynchedEntityData.defineId(Entity.class, EntityDataSerializers.POSE);
    private static final EntityDataAccessor<Integer> DATA_TICKS_FROZEN = SynchedEntityData.defineId(Entity.class, EntityDataSerializers.INT);
    private ImmutableList<Entity> passengers = ImmutableList.of();
    private Vec3 deltaMovement = Vec3.ZERO;
    private AABB bb = INITIAL_AABB;
    protected Vec3 stuckSpeedMultiplier = Vec3.ZERO;
    private float nextStep = 1.0f;
    protected final RandomSource random = RandomSource.create();
    protected final EntityFluidInteraction fluidInteraction = new EntityFluidInteraction();
    protected boolean firstTick = true;
    private EntityInLevelCallback levelCallback = EntityInLevelCallback.NULL;
    private final VecDeltaCodec packetPositionCodec = new VecDeltaCodec();
    protected UUID uuid = Mth.createInsecureUUID(this.random);
    protected String stringUUID = this.uuid.toString();
    private final Set<String> tags = new HashSet();
    private final double[] pistonDeltas = {RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE};
    public Optional<BlockPos> mainSupportingBlockPos = Optional.empty();
    private boolean onGroundNoBlocks = false;
    private Vec3 lastKnownSpeed = Vec3.ZERO;
    private BlockState inBlockState = null;
    private final ArrayDeque<Movement> movementThisTick = new ArrayDeque<>(100);
    private final List<Movement> finalMovementsThisTick = new ObjectArrayList();
    private final LongSet visitedBlocks = new LongOpenHashSet();
    protected final InsideBlockEffectApplier.StepBasedCollector insideEffectCollector = new InsideBlockEffectApplier.StepBasedCollector();
    private CustomData customData = CustomData.EMPTY;
    private Vec3 position = Vec3.ZERO;
    private BlockPos blockPosition = BlockPos.ZERO;
    private ChunkPos chunkPosition = ChunkPos.ZERO;

    @Target({ElementType.TYPE_USE})
    @Retention(RetentionPolicy.CLASS)
    /* loaded from: client (1).jar:net/minecraft/world/entity/Entity$Flags.class */
    public @interface Flags {
    }

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/world/entity/Entity$MoveFunction.class */
    public interface MoveFunction {
        void accept(Entity target, double x, double y, double z);
    }

    protected abstract void defineSynchedData(SynchedEntityData.Builder entityData);

    public abstract boolean hurtServer(ServerLevel level, DamageSource source, float damage);

    protected abstract void readAdditionalSaveData(ValueInput input);

    protected abstract void addAdditionalSaveData(ValueOutput output);

    /* JADX INFO: Access modifiers changed from: protected */
    /* loaded from: client (1).jar:net/minecraft/world/entity/Entity$Movement.class */
    public static final class Movement extends Record {
        private final Vec3 from;
        private final Vec3 to;
        private final Optional<Vec3> axisDependentOriginalMovement;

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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.entity.Entity.Movement.toString():java.lang.String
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.entity.Entity.Movement.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.entity.Entity.Movement.hashCode():int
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.entity.Entity.Movement.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.world.entity.Entity.Movement.equals(java.lang.Object):boolean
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.entity.Entity.Movement.equals(java.lang.Object):boolean");
        }

        protected Movement(Vec3 from, Vec3 to, Optional<Vec3> axisDependentOriginalMovement) {
            this.from = from;
            this.to = to;
            this.axisDependentOriginalMovement = axisDependentOriginalMovement;
        }

        public Vec3 from() {
            return this.from;
        }

        public Vec3 to() {
            return this.to;
        }

        public Optional<Vec3> axisDependentOriginalMovement() {
            return this.axisDependentOriginalMovement;
        }

        public Movement(final Vec3 from, final Vec3 to, final Vec3 axisDependentOriginalMovement) {
            this(from, to, Optional.of(axisDependentOriginalMovement));
        }

        public Movement(final Vec3 from, final Vec3 to) {
            this(from, to, Optional.empty());
        }
    }

    public Entity(final EntityType<?> type, final Level level) {
        this.id = 0;
        this.type = type;
        this.level = level;
        this.id = level.getNextEntityId();
        this.dimensions = type.getDimensions();
        SynchedEntityData.Builder entityDataBuilder = new SynchedEntityData.Builder(this);
        entityDataBuilder.define(DATA_SHARED_FLAGS_ID, (byte) 0);
        entityDataBuilder.define(DATA_AIR_SUPPLY_ID, Integer.valueOf(getMaxAirSupply()));
        entityDataBuilder.define(DATA_CUSTOM_NAME_VISIBLE, false);
        entityDataBuilder.define(DATA_CUSTOM_NAME, Optional.empty());
        entityDataBuilder.define(DATA_SILENT, false);
        entityDataBuilder.define(DATA_NO_GRAVITY, false);
        entityDataBuilder.define(DATA_POSE, Pose.STANDING);
        entityDataBuilder.define(DATA_TICKS_FROZEN, 0);
        defineSynchedData(entityDataBuilder);
        this.entityData = entityDataBuilder.build();
        this.interpolationHandler = createInterpolationHandler();
        setPos(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
        this.eyeHeight = this.dimensions.eyeHeight();
    }

    public boolean isColliding(final BlockPos pos, final BlockState state) {
        VoxelShape movedBlockShape = state.getCollisionShape(level(), pos, CollisionContext.of(this)).move(pos);
        return Shapes.joinIsNotEmpty(movedBlockShape, Shapes.create(getBoundingBox()), BooleanOp.AND);
    }

    public int getTeamColor() {
        Team team = getTeam();
        if (team != null && team.getColor().isPresent()) {
            return team.getColor().get().rgb();
        }
        return 16777215;
    }

    public boolean isSpectator() {
        return false;
    }

    public boolean canInteractWithLevel() {
        return (!isAlive() || isRemoved() || isSpectator()) ? false : true;
    }

    public final void unRide() {
        if (isVehicle()) {
            ejectPassengers();
        }
        if (isPassenger()) {
            stopRiding();
        }
    }

    public void syncPacketPositionCodec(final double x, final double y, final double z) {
        this.packetPositionCodec.setBase(new Vec3(x, y, z));
    }

    public VecDeltaCodec getPositionCodec() {
        return this.packetPositionCodec;
    }

    public EntityType<?> getType() {
        return this.type;
    }

    @Override // net.minecraft.core.TypedInstance
    public Holder<EntityType<?>> typeHolder() {
        return this.type.builtInRegistryHolder();
    }

    public boolean getRequiresPrecisePosition() {
        return this.requiresPrecisePosition;
    }

    public void setRequiresPrecisePosition(final boolean requiresPrecisePosition) {
        this.requiresPrecisePosition = requiresPrecisePosition;
    }

    @Override // net.minecraft.world.level.entity.EntityAccess
    public int getId() {
        if (this.id == 0) {
            throw new IllegalStateException("Tried to access entity ID before ID assignment");
        }
        return this.id;
    }

    public void setId(final int id) {
        this.id = id;
    }

    public Set<String> entityTags() {
        return this.tags;
    }

    public boolean addTag(final String tag) {
        if (this.tags.size() >= 1024) {
            return false;
        }
        return this.tags.add(tag);
    }

    public boolean removeTag(final String tag) {
        return this.tags.remove(tag);
    }

    public void kill(final ServerLevel level) {
        remove(RemovalReason.KILLED);
        gameEvent(GameEvent.ENTITY_DIE);
    }

    public final void discard() {
        remove(RemovalReason.DISCARDED);
    }

    public SynchedEntityData getEntityData() {
        return this.entityData;
    }

    public boolean equals(final Object obj) {
        if (obj instanceof Entity) {
            Entity entity = (Entity) obj;
            return entity.getId() == getId();
        }
        return false;
    }

    public int hashCode() {
        return getId();
    }

    public void remove(final RemovalReason reason) {
        setRemoved(reason);
    }

    public void onClientRemoval() {
    }

    public void onRemoval(final RemovalReason reason) {
    }

    public void setPose(final Pose pose) {
        this.entityData.set(DATA_POSE, pose);
    }

    public Pose getPose() {
        return (Pose) this.entityData.get(DATA_POSE);
    }

    public boolean hasPose(final Pose pose) {
        return getPose() == pose;
    }

    public boolean closerThan(final Entity other, final double distance) {
        return position().closerThan(other.position(), distance);
    }

    public boolean closerThan(final Entity other, final double distanceXZ, final double distanceY) {
        double dx = other.getX() - getX();
        double dy = other.getY() - getY();
        double dz = other.getZ() - getZ();
        return Mth.lengthSquared(dx, dz) < Mth.square(distanceXZ) && Mth.square(dy) < Mth.square(distanceY);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void setRot(final float yRot, final float xRot) {
        setYRot(yRot % 360.0f);
        setXRot(xRot % 360.0f);
    }

    public final void setPos(final Vec3 pos) {
        setPos(pos.x(), pos.y(), pos.z());
    }

    public void setPos(final double x, final double y, final double z) {
        setPosRaw(x, y, z);
        setBoundingBox(makeBoundingBox());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public final AABB makeBoundingBox() {
        return makeBoundingBox(this.position);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public AABB makeBoundingBox(final Vec3 position) {
        return this.dimensions.makeBoundingBox(position);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void reapplyPosition() {
        this.lastKnownPosition = null;
        setPos(this.position.x, this.position.y, this.position.z);
    }

    public void turn(final double xo, final double yo) {
        float xDelta = ((float) yo) * 0.15f;
        float yDelta = ((float) xo) * 0.15f;
        setXRot(getXRot() + xDelta);
        setYRot(getYRot() + yDelta);
        setXRot(Math.clamp(getXRot(), -90.0f, 90.0f));
        this.xRotO += xDelta;
        this.yRotO += yDelta;
        this.xRotO = Math.clamp(this.xRotO, -90.0f, 90.0f);
        if (this.vehicle != null) {
            this.vehicle.onPassengerTurned(this);
        }
    }

    public void updateDataBeforeSync() {
    }

    public void tick() {
        baseTick();
    }

    public final void commonTick() {
        if (this.invulnerableTime > 0) {
            this.invulnerableTime--;
        }
        setOldPosAndRot();
        if (level().isClientSide()) {
            getInterpolation().interpolate();
        }
        this.tickCount++;
    }

    public void baseTick() {
        ProfilerFiller profiler = Profiler.get();
        profiler.push("entityBaseTick");
        computeSpeed();
        this.inBlockState = null;
        if (isPassenger() && getVehicle().isRemoved()) {
            stopRiding();
        }
        if (this.boardingCooldown > 0) {
            this.boardingCooldown--;
        }
        handlePortal();
        if (canSpawnSprintParticle()) {
            spawnSprintParticle();
        }
        this.extinguishSoundCooldown--;
        this.wasInPowderSnow = this.isInPowderSnow;
        this.isInPowderSnow = false;
        updateFluidInteraction();
        updateSwimming();
        Level level = level();
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) level;
            if (this.remainingFireTicks > 0) {
                if (fireImmune()) {
                    clearFire();
                } else {
                    if (this.remainingFireTicks % 20 == 0 && !isInLava()) {
                        hurtServer(serverLevel, damageSources().onFire(), 1.0f);
                    }
                    setRemainingFireTicks(this.remainingFireTicks - 1);
                }
            }
        } else {
            clearFire();
        }
        checkBelowWorld();
        if (!level().isClientSide()) {
            setSharedFlagOnFire(this.remainingFireTicks > 0);
        }
        this.firstTick = false;
        Level level2 = level();
        if (level2 instanceof ServerLevel) {
            ServerLevel serverLevel2 = (ServerLevel) level2;
            if (this instanceof Leashable) {
                Leashable.tickLeash(serverLevel2, (Entity) ((Leashable) this));
            }
        }
        profiler.pop();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void computeSpeed() {
        if (this.lastKnownPosition == null) {
            this.lastKnownPosition = position();
        }
        this.lastKnownSpeed = position().subtract(this.lastKnownPosition);
        this.lastKnownPosition = position();
    }

    public void setSharedFlagOnFire(final boolean value) {
        setSharedFlag(0, value || this.hasVisualFire);
    }

    public void checkBelowWorld() {
        if (getY() < level().getMinY() - 64) {
            onBelowWorld();
        }
    }

    public void setPortalCooldown() {
        this.portalCooldown = getDimensionChangingDelay();
    }

    public void setPortalCooldown(final int portalCooldown) {
        this.portalCooldown = portalCooldown;
    }

    public int getPortalCooldown() {
        return this.portalCooldown;
    }

    public boolean isOnPortalCooldown() {
        return this.portalCooldown > 0;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void processPortalCooldown() {
        if (isOnPortalCooldown()) {
            this.portalCooldown--;
        }
    }

    public void lavaIgnite() {
        if (fireImmune()) {
            return;
        }
        igniteForSeconds(15.0f);
    }

    public void lavaHurt() {
        if (fireImmune()) {
            return;
        }
        Level level = level();
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) level;
            if (hurtServer(serverLevel, damageSources().lava(), 4.0f) && shouldPlayLavaHurtSound() && !isSilent()) {
                serverLevel.playSound((Entity) null, getX(), getY(), getZ(), SoundEvents.GENERIC_BURN, getSoundSource(), 0.4f, 2.0f + (this.random.nextFloat() * 0.4f));
            }
        }
    }

    protected boolean shouldPlayLavaHurtSound() {
        return true;
    }

    public final void igniteForSeconds(final float numberOfSeconds) {
        igniteForTicks(Mth.floor(numberOfSeconds * 20.0f));
    }

    public void igniteForTicks(final int numberOfTicks) {
        if (this.remainingFireTicks < numberOfTicks) {
            setRemainingFireTicks(numberOfTicks);
        }
        clearFreeze();
    }

    public void setRemainingFireTicks(final int remainingTicks) {
        this.remainingFireTicks = remainingTicks;
    }

    public int getRemainingFireTicks() {
        return this.remainingFireTicks;
    }

    public void clearFire() {
        setRemainingFireTicks(Math.min(0, getRemainingFireTicks()));
    }

    protected void onBelowWorld() {
        discard();
    }

    public boolean isFree(final double xa, final double ya, final double za) {
        return isFree(getBoundingBox().move(xa, ya, za));
    }

    private boolean isFree(final AABB box) {
        return level().noCollision(this, box) && !level().containsAnyLiquid(box);
    }

    public void setOnGround(final boolean onGround) {
        this.onGround = onGround;
        checkSupportingBlock(onGround, null);
    }

    public void setOnGroundWithMovement(final boolean onGround, final Vec3 movement) {
        setOnGroundWithMovement(onGround, this.horizontalCollision, movement);
    }

    public void setOnGroundWithMovement(final boolean onGround, final boolean horizontalCollision, final Vec3 movement) {
        this.onGround = onGround;
        this.horizontalCollision = horizontalCollision;
        checkSupportingBlock(onGround, movement);
    }

    public boolean isSupportedBy(final BlockPos pos) {
        return this.mainSupportingBlockPos.isPresent() && this.mainSupportingBlockPos.get().equals(pos);
    }

    protected void checkSupportingBlock(final boolean onGround, final Vec3 movement) {
        if (onGround) {
            AABB boundingBox = getBoundingBox();
            AABB testArea = new AABB(boundingBox.minX, boundingBox.minY - 1.0E-6d, boundingBox.minZ, boundingBox.maxX, boundingBox.minY, boundingBox.maxZ);
            Optional<BlockPos> supportingBlock = this.level.findSupportingBlock(this, testArea);
            if (supportingBlock.isPresent() || this.onGroundNoBlocks) {
                this.mainSupportingBlockPos = supportingBlock;
            } else if (movement != null) {
                AABB onGroundCollisionTestArea = testArea.move(-movement.x, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, -movement.z);
                supportingBlock = this.level.findSupportingBlock(this, onGroundCollisionTestArea);
                this.mainSupportingBlockPos = supportingBlock;
            }
            this.onGroundNoBlocks = supportingBlock.isEmpty();
            return;
        }
        this.onGroundNoBlocks = false;
        if (this.mainSupportingBlockPos.isPresent()) {
            this.mainSupportingBlockPos = Optional.empty();
        }
    }

    public boolean onGround() {
        return this.onGround;
    }

    public void move(final MoverType moverType, Vec3 delta) {
        if (DevUtil.IS_RUNNING_IN_IDE && !moverType.isServerAndClientSimulated() && !canSimulateMovement()) {
            throw ((IllegalStateException) DevUtil.pauseInIde(new IllegalStateException("Attempted to move entity on a logical side not permitted to simulate movement")));
        }
        if (this.noPhysics) {
            setPos(getX() + delta.x, getY() + delta.y, getZ() + delta.z);
            recordMovement(moverType, delta);
            this.horizontalCollision = false;
            this.verticalCollision = false;
            this.verticalCollisionBelow = false;
            this.minorHorizontalCollision = false;
            return;
        }
        if (moverType == MoverType.PISTON) {
            delta = limitPistonMovement(delta);
            if (delta.equals(Vec3.ZERO)) {
                return;
            }
        }
        ProfilerFiller profiler = Profiler.get();
        profiler.push("move");
        if (this.stuckSpeedMultiplier.lengthSqr() > 1.0E-7d) {
            if (moverType != MoverType.PISTON) {
                delta = delta.multiply(this.stuckSpeedMultiplier);
            }
            this.stuckSpeedMultiplier = Vec3.ZERO;
            setDeltaMovement(Vec3.ZERO);
        }
        Vec3 delta2 = maybeBackOffFromEdge(delta, moverType);
        Vec3 movement = collide(delta2);
        double movementLength = movement.lengthSqr();
        if (movementLength > 1.0E-7d || delta2.lengthSqr() - movementLength < 1.0E-7d) {
            Vec3 pos = position();
            Vec3 newPosition = pos.add(movement);
            addMovementThisTick(new Movement(pos, newPosition, delta2));
            setPos(newPosition);
            recordMovement(moverType, movement);
        }
        profiler.pop();
        profiler.push("rest");
        boolean xCollision = !Mth.equal(delta2.x, movement.x);
        boolean zCollision = !Mth.equal(delta2.z, movement.z);
        this.horizontalCollision = xCollision || zCollision;
        boolean movedVertically = Math.abs(delta2.y) > RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
        if (movedVertically || isLocalInstanceAuthoritative()) {
            this.verticalCollision = delta2.y != movement.y;
            this.verticalCollisionBelow = this.verticalCollision && delta2.y < RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
            setOnGroundWithMovement(this.verticalCollisionBelow, this.horizontalCollision, movement);
        }
        if (this.horizontalCollision) {
            this.minorHorizontalCollision = isHorizontalCollisionMinor(movement);
        } else {
            this.minorHorizontalCollision = false;
        }
        BlockPos effectPos = getOnPosLegacy();
        BlockState effectState = level().getBlockState(effectPos);
        if (canSimulateMovement() && ((movedVertically && this.verticalCollision) || this.horizontalCollision)) {
            restituteMovementAfterCollisions(effectState, xCollision, zCollision, movement);
        }
        if (!level().isClientSide() || isLocalInstanceAuthoritative()) {
            MovementEmission emission = getMovementEmission();
            if (emission.emitsAnything() && !isPassenger()) {
                applyMovementEmissionAndPlaySound(emission, movement, effectPos, effectState);
            }
        }
        float blockSpeedFactor = getBlockSpeedFactor();
        setDeltaMovement(getDeltaMovement().multiply(blockSpeedFactor, 1.0d, blockSpeedFactor));
        profiler.pop();
    }

    public void recordMovement(final MoverType moverType, final Vec3 movement) {
        if (!moverType.isServerAndClientSimulated() && getMoveSimulationType() != MoveSimulationType.SERVER_AND_CLIENT) {
            return;
        }
        this.interpolationHandler.applyPredictedMovement(movement);
    }

    private void restituteMovementAfterCollisions(final BlockState effectState, final boolean xCollision, final boolean zCollision, final Vec3 movement) {
        double gravityCompensation;
        double effectiveDrag;
        double restitution = isSuppressingBounce() ? RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE : getEntityBounciness();
        Vec3 currentMovement = getDeltaMovement();
        Vec3 movementAfterBounce = currentMovement;
        if (xCollision) {
            movementAfterBounce = movementAfterBounce.with(Direction.Axis.X, (-currentMovement.x) * restitution);
        }
        if (zCollision) {
            movementAfterBounce = movementAfterBounce.with(Direction.Axis.Z, (-currentMovement.z) * restitution);
        }
        boolean bounced = restitution > RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE && (xCollision || zCollision);
        if (this.verticalCollision) {
            if (this.verticalCollisionBelow) {
                restitution = ((-currentMovement.y) <= getEffectiveGravity() || isSuppressingBounce() || effectState.is((TagKey) BlockTags.SUPPRESSES_BOUNCE)) ? RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE : Math.max(restitution, getBlockBounciness(effectState.getBlock()));
            }
            if (restitution > RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
                double portionWithMovement = movement.y / currentMovement.y;
                gravityCompensation = portionWithMovement * getEffectiveGravity();
                effectiveDrag = Mth.lerp(portionWithMovement, 1.0d, getAirDrag());
                bounced = true;
            } else {
                gravityCompensation = 0.0d;
                effectiveDrag = 1.0d;
            }
            movementAfterBounce = movementAfterBounce.with(Direction.Axis.Y, (gravityCompensation - currentMovement.y) * effectiveDrag * restitution);
        }
        if (bounced) {
            effectState.getBlock().bounceOn(this.level, effectState, getBlockPosBelowThatAffectsMyMovement(), this, this.fallDistance);
            gameEvent(GameEvent.BOUNCE);
            this.syncPosition = true;
        }
        setDeltaMovement(movementAfterBounce);
    }

    private double getBlockBounciness(final Block onBlock) {
        float blockBounciness = onBlock.getBounceRestitution();
        if (!(this instanceof LivingEntity)) {
            blockBounciness *= 0.8f;
        }
        return blockBounciness;
    }

    protected double getEntityBounciness() {
        return RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
    }

    protected double getEffectiveGravity() {
        return getGravity();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean omnidirectionalAirMover() {
        return false;
    }

    private void applyMovementEmissionAndPlaySound(final MovementEmission emission, final Vec3 clippedMovement, final BlockPos effectPos, final BlockState effectState) {
        float movedDistance = (float) (clippedMovement.length() * 0.6000000238418579d);
        float horizontalMovedDistance = (float) (clippedMovement.horizontalDistance() * 0.6000000238418579d);
        BlockPos supportingPos = getOnPos();
        BlockState supportingState = level().getBlockState(supportingPos);
        boolean climbing = isStateClimbable(supportingState);
        this.moveDist += climbing ? movedDistance : horizontalMovedDistance;
        this.flyDist += movedDistance;
        if (this.moveDist <= this.nextStep || supportingState.isAir()) {
            if (supportingState.isAir()) {
                processFlappingMovement();
                return;
            }
            return;
        }
        boolean onlyEffectStateEmittions = supportingPos.equals(effectPos);
        boolean producedSideEffects = vibrationAndSoundEffectsFromBlock(effectPos, effectState, emission.emitsSounds(), onlyEffectStateEmittions, clippedMovement);
        if (!onlyEffectStateEmittions) {
            producedSideEffects |= vibrationAndSoundEffectsFromBlock(supportingPos, supportingState, false, emission.emitsEvents(), clippedMovement);
        }
        if (producedSideEffects) {
            this.nextStep = nextStep();
        } else if (isInWater()) {
            this.nextStep = nextStep();
            if (emission.emitsSounds()) {
                waterSwimSound();
            }
            if (emission.emitsEvents()) {
                gameEvent(GameEvent.SWIM);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void applyEffectsFromBlocks() {
        this.finalMovementsThisTick.clear();
        this.finalMovementsThisTick.addAll(this.movementThisTick);
        this.movementThisTick.clear();
        if (this.finalMovementsThisTick.isEmpty()) {
            this.finalMovementsThisTick.add(new Movement(oldPosition(), position()));
        } else if (((Movement) this.finalMovementsThisTick.getLast()).to.distanceToSqr(position()) > 9.999999439624929E-11d) {
            this.finalMovementsThisTick.add(new Movement(((Movement) this.finalMovementsThisTick.getLast()).to, position()));
        }
        applyEffectsFromBlocks(this.finalMovementsThisTick, true);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void applyEffectsFromBlocksForLastMovements() {
        applyEffectsFromBlocks(this.finalMovementsThisTick, true);
    }

    private void addMovementThisTick(final Movement movement) {
        if (this.movementThisTick.size() >= 100) {
            Movement first = this.movementThisTick.removeFirst();
            Movement second = this.movementThisTick.removeFirst();
            Movement combined = new Movement(first.from(), second.to());
            this.movementThisTick.addFirst(combined);
        }
        this.movementThisTick.add(movement);
    }

    public void removeLatestMovementRecording() {
        if (!this.movementThisTick.isEmpty()) {
            this.movementThisTick.removeLast();
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void clearMovementThisTick() {
        this.movementThisTick.clear();
    }

    public boolean hasMovedHorizontallyRecently() {
        return Math.abs(this.lastKnownSpeed.horizontalDistance()) > 9.999999747378752E-6d;
    }

    public void applyEffectsFromBlocks(final Vec3 from, final Vec3 to) {
        applyEffectsFromBlocks(List.of(new Movement(from, to)), true);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void applyEffectsFromBlocks(final List<Movement> movements, final boolean accumulateFallDistace) {
        if (!isAffectedByBlocks()) {
            return;
        }
        BlockPos effectPos = getOnPosLegacy();
        BlockState effectState = level().getBlockState(effectPos);
        if (onGround()) {
            effectState.getBlock().stepOn(level(), effectPos, effectState, this);
        }
        boolean wasOnFire = isOnFire();
        boolean wasFreezing = isFreezing();
        int previousRemainingFireTicks = getRemainingFireTicks();
        checkInsideBlocks(movements, this.insideEffectCollector);
        this.insideEffectCollector.applyAndClear(this);
        if (isLocalInstanceAuthoritative() && accumulateFallDistace) {
            double y = 0.0d;
            for (Movement movementPart : movements) {
                y += movementPart.to.y - movementPart.from.y;
            }
            updateFallDistanceAndCheckFallDamage(y, onGround(), effectState, effectPos);
        }
        if (isInRain()) {
            clearFire();
        }
        if ((wasOnFire && !isOnFire()) || (wasFreezing && !isFreezing())) {
            playEntityOnFireExtinguishedSound();
        }
        boolean wasIgnitedThisTick = getRemainingFireTicks() > previousRemainingFireTicks;
        if (!level().isClientSide() && !isOnFire() && !wasIgnitedThisTick) {
            setRemainingFireTicks(-getFireImmuneTicks());
        }
    }

    protected boolean isAffectedByBlocks() {
        return (isRemoved() || this.noPhysics) ? false : true;
    }

    private boolean isStateClimbable(final BlockState state) {
        return state.is((TagKey) BlockTags.CLIMBABLE) || state.is((BlockState) Blocks.POWDER_SNOW);
    }

    private boolean vibrationAndSoundEffectsFromBlock(final BlockPos pos, final BlockState blockState, final boolean shouldSound, final boolean shouldVibrate, final Vec3 clippedMovement) {
        if (blockState.isAir()) {
            return false;
        }
        boolean isClimbable = isStateClimbable(blockState);
        if ((onGround() || isClimbable || ((isCrouching() && clippedMovement.y == RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) || isOnRails())) && !isSwimming()) {
            if (shouldSound) {
                walkingStepSound(pos, blockState);
            }
            if (shouldVibrate) {
                level().gameEvent(GameEvent.STEP, position(), GameEvent.Context.of(this, blockState));
                return true;
            }
            return true;
        }
        return false;
    }

    protected boolean isHorizontalCollisionMinor(final Vec3 movement) {
        return false;
    }

    protected void playEntityOnFireExtinguishedSound() {
        if (!this.level.isClientSide() && this.extinguishSoundCooldown <= 0) {
            this.extinguishSoundCooldown = 20;
            if (!isSilent()) {
                level().playSound((Entity) null, getX(), getY(), getZ(), SoundEvents.GENERIC_EXTINGUISH_FIRE, getSoundSource(), 0.7f, 1.6f + ((this.random.nextFloat() - this.random.nextFloat()) * 0.4f));
            }
        }
    }

    public void extinguishFire() {
        if (isOnFire()) {
            playEntityOnFireExtinguishedSound();
        }
        clearFire();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void processFlappingMovement() {
        if (isFlapping()) {
            onFlap();
            if (getMovementEmission().emitsEvents()) {
                gameEvent(GameEvent.FLAP);
            }
        }
    }

    @Deprecated
    public BlockPos getOnPosLegacy() {
        return getOnPos(0.2f);
    }

    public BlockPos getBlockPosBelowThatAffectsMyMovement() {
        return getOnPos(0.500001f);
    }

    public BlockPos getOnPos() {
        return getOnPos(1.0E-5f);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public BlockPos getOnPos(final float offset) {
        if (this.mainSupportingBlockPos.isPresent()) {
            BlockPos getOnPos = this.mainSupportingBlockPos.get();
            if (offset > 1.0E-5f) {
                BlockState belowState = level().getBlockState(getOnPos);
                if ((offset <= 0.5d && belowState.is((TagKey) BlockTags.FENCES)) || belowState.is((TagKey) BlockTags.WALLS) || (belowState.getBlock() instanceof FenceGateBlock)) {
                    return getOnPos;
                }
                return getOnPos.atY(Mth.floor(this.position.y - offset));
            }
            return getOnPos;
        }
        int xTruncated = Mth.floor(this.position.x);
        int yTruncatedBelow = Mth.floor(this.position.y - offset);
        int zTruncated = Mth.floor(this.position.z);
        return new BlockPos(xTruncated, yTruncatedBelow, zTruncated);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public float getBlockJumpFactor() {
        float jumpFactorHere = level().getBlockState(blockPosition()).getBlock().getJumpFactor();
        float jumpFactorBelow = level().getBlockState(getBlockPosBelowThatAffectsMyMovement()).getBlock().getJumpFactor();
        return ((double) jumpFactorHere) == 1.0d ? jumpFactorBelow : jumpFactorHere;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public float getBlockSpeedFactor() {
        BlockState state = level().getBlockState(blockPosition());
        float speedFactorHere = state.getBlock().getSpeedFactor();
        if (state.is((BlockState) Blocks.WATER) || state.is((BlockState) Blocks.BUBBLE_COLUMN)) {
            return speedFactorHere;
        }
        return ((double) speedFactorHere) == 1.0d ? level().getBlockState(getBlockPosBelowThatAffectsMyMovement()).getBlock().getSpeedFactor() : speedFactorHere;
    }

    protected Vec3 maybeBackOffFromEdge(final Vec3 delta, final MoverType moverType) {
        return delta;
    }

    protected Vec3 limitPistonMovement(final Vec3 vec) {
        if (vec.lengthSqr() <= 1.0E-7d) {
            return vec;
        }
        long currentGameTime = level().getGameTime();
        if (currentGameTime != this.pistonDeltasGameTime) {
            Arrays.fill(this.pistonDeltas, (double) RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
            this.pistonDeltasGameTime = currentGameTime;
        }
        if (vec.x != RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
            double xa = applyPistonMovementRestriction(Direction.Axis.X, vec.x);
            return Math.abs(xa) <= 9.999999747378752E-6d ? Vec3.ZERO : new Vec3(xa, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
        } else if (vec.y != RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
            double ya = applyPistonMovementRestriction(Direction.Axis.Y, vec.y);
            return Math.abs(ya) <= 9.999999747378752E-6d ? Vec3.ZERO : new Vec3(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, ya, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
        } else if (vec.z != RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
            double za = applyPistonMovementRestriction(Direction.Axis.Z, vec.z);
            return Math.abs(za) <= 9.999999747378752E-6d ? Vec3.ZERO : new Vec3(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, za);
        } else {
            return Vec3.ZERO;
        }
    }

    private double applyPistonMovementRestriction(final Direction.Axis axis, double amount) {
        int ordinal = axis.ordinal();
        double min = Math.clamp(amount + this.pistonDeltas[ordinal], -0.51d, 0.51d);
        double amount2 = min - this.pistonDeltas[ordinal];
        this.pistonDeltas[ordinal] = min;
        return amount2;
    }

    public double getAvailableSpaceBelow(final double maxDistance) {
        AABB aabb = getBoundingBox();
        AABB below = aabb.setMinY(aabb.minY - maxDistance).setMaxY(aabb.minY);
        List<VoxelShape> colliders = collectAllColliders(this, this.level, below);
        if (colliders.isEmpty()) {
            return maxDistance;
        }
        return -Shapes.collide(Direction.Axis.Y, aabb, colliders, -maxDistance);
    }

    private Vec3 collide(final Vec3 movement) {
        AABB aabb = getBoundingBox();
        List<VoxelShape> entityColliders = level().getEntityCollisions(this, aabb.expandTowards(movement).expandTowards(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, maxUpStep(), RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE));
        Vec3 movementStep = movement.lengthSqr() == RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE ? movement : collideBoundingBox(this, movement, aabb, level(), entityColliders);
        boolean xCollision = movement.x != movementStep.x;
        boolean yCollision = movement.y != movementStep.y;
        boolean zCollision = movement.z != movementStep.z;
        boolean onGroundAfterCollision = yCollision && movement.y < RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
        if (maxUpStep() > 0.0f && ((onGroundAfterCollision || onGround()) && (xCollision || zCollision))) {
            AABB groundedAABB = onGroundAfterCollision ? aabb.move(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, movementStep.y, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) : aabb;
            AABB stepUpAABB = groundedAABB.expandTowards(movement.x, maxUpStep(), movement.z);
            if (!onGroundAfterCollision) {
                stepUpAABB = stepUpAABB.expandTowards(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, -9.999999747378752E-6d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
            }
            List<VoxelShape> colliders = collectCollidersIgnoringWorldBorder(this, this.level, entityColliders, stepUpAABB);
            float stepHeightToSkip = (float) movementStep.y;
            float[] candidateStepUpHeights = collectCandidateStepUpHeights(groundedAABB, colliders, maxUpStep(), stepHeightToSkip);
            for (float candidateStepUpHeight : candidateStepUpHeights) {
                Vec3 stepFromGround = collideWithShapes(new Vec3(movement.x, candidateStepUpHeight, movement.z), groundedAABB, colliders);
                if (stepFromGround.horizontalDistanceSqr() > movementStep.horizontalDistanceSqr()) {
                    double distanceToGround = aabb.minY - groundedAABB.minY;
                    return stepFromGround.subtract(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, distanceToGround, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
                }
            }
        }
        return movementStep;
    }

    private static float[] collectCandidateStepUpHeights(final AABB boundingBox, final List<VoxelShape> colliders, final float maxStepHeight, final float stepHeightToSkip) {
        FloatArraySet floatArraySet = new FloatArraySet(4);
        for (VoxelShape collider : colliders) {
            DoubleList coords = collider.getCoords(Direction.Axis.Y);
            DoubleListIterator it = coords.iterator();
            while (it.hasNext()) {
                double coord = ((Double) it.next()).doubleValue();
                float relativeCoord = (float) (coord - boundingBox.minY);
                if (relativeCoord >= 0.0f && relativeCoord != stepHeightToSkip) {
                    if (relativeCoord > maxStepHeight) {
                        break;
                    }
                    floatArraySet.add(relativeCoord);
                }
            }
        }
        float[] sortedCandidates = floatArraySet.toFloatArray();
        FloatArrays.unstableSort(sortedCandidates);
        return sortedCandidates;
    }

    public static Vec3 collideBoundingBox(final Entity source, final Vec3 movement, final AABB boundingBox, final Level level, final List<VoxelShape> entityColliders) {
        List<VoxelShape> colliders = collectCollidersIgnoringWorldBorder(source, level, entityColliders, boundingBox.expandTowards(movement));
        return collideWithShapes(movement, boundingBox, colliders);
    }

    public static Vec3 collideBoundingBox(final CollisionContext source, final Vec3 movement, final AABB boundingBox, final Level level, final List<VoxelShape> entityColliders) {
        List<VoxelShape> colliders = collectCollidersIgnoringWorldBorder(source, level, entityColliders, boundingBox.expandTowards(movement));
        return collideWithShapes(movement, boundingBox, colliders);
    }

    public static List<VoxelShape> collectAllColliders(final Entity source, final Level level, final AABB boundingBox) {
        List<VoxelShape> entityColliders = level.getEntityCollisions(source, boundingBox);
        return collectCollidersIgnoringWorldBorder(source, level, entityColliders, boundingBox);
    }

    private static List<VoxelShape> collectCollidersIgnoringWorldBorder(final Entity source, final Level level, final List<VoxelShape> entityColliders, final AABB boundingBox) {
        ImmutableList.Builder<VoxelShape> colliders = ImmutableList.builderWithExpectedSize(entityColliders.size() + 1);
        if (!entityColliders.isEmpty()) {
            colliders.addAll(entityColliders);
        }
        WorldBorder worldBorder = level.getWorldBorder();
        boolean isEntityInsideCloseToBorder = source != null && worldBorder.isInsideCloseToBorder(source, boundingBox);
        if (isEntityInsideCloseToBorder) {
            colliders.add(worldBorder.getCollisionShape());
        }
        colliders.addAll(level.getBlockCollisions(source, boundingBox));
        return colliders.build();
    }

    private static List<VoxelShape> collectCollidersIgnoringWorldBorder(final CollisionContext source, final Level level, final List<VoxelShape> entityColliders, final AABB boundingBox) {
        ImmutableList.Builder<VoxelShape> colliders = ImmutableList.builderWithExpectedSize(entityColliders.size() + 1);
        if (!entityColliders.isEmpty()) {
            colliders.addAll(entityColliders);
        }
        colliders.addAll(level.getBlockCollisionsFromContext(source, boundingBox));
        return colliders.build();
    }

    private static Vec3 collideWithShapes(final Vec3 movement, final AABB boundingBox, final List<VoxelShape> shapes) {
        if (shapes.isEmpty()) {
            return movement;
        }
        Vec3 resolvedMovement = Vec3.ZERO;
        UnmodifiableIterator it = Direction.axisStepOrder(movement).iterator();
        while (it.hasNext()) {
            Direction.Axis axis = (Direction.Axis) it.next();
            double axisMovement = movement.get(axis);
            if (axisMovement != RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
                double collision = Shapes.collide(axis, boundingBox.move(resolvedMovement), shapes, axisMovement);
                resolvedMovement = resolvedMovement.with(axis, collision);
            }
        }
        return resolvedMovement;
    }

    protected float nextStep() {
        return ((int) this.moveDist) + 1;
    }

    protected SoundEvent getSwimSound() {
        return SoundEvents.GENERIC_SWIM;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public SoundEvent getSwimSplashSound() {
        return SoundEvents.GENERIC_SPLASH;
    }

    protected SoundEvent getSwimHighSpeedSplashSound() {
        return SoundEvents.GENERIC_SPLASH;
    }

    private void checkInsideBlocks(final List<Movement> movements, final InsideBlockEffectApplier.StepBasedCollector effectCollector) {
        if (!isAffectedByBlocks()) {
            return;
        }
        LongSet visitedBlocks = this.visitedBlocks;
        for (Movement movement : movements) {
            Vec3 pos = movement.from;
            Vec3 delta = movement.to().subtract(movement.from());
            int maxMovementIterations = 16;
            if (movement.axisDependentOriginalMovement().isPresent() && delta.lengthSqr() > RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
                UnmodifiableIterator it = Direction.axisStepOrder(movement.axisDependentOriginalMovement().get()).iterator();
                while (it.hasNext()) {
                    Direction.Axis axis = (Direction.Axis) it.next();
                    double axisMove = delta.get(axis);
                    if (axisMove != RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
                        Vec3 to = pos.relative(axis.getPositive(), axisMove);
                        maxMovementIterations -= checkInsideBlocks(pos, to, effectCollector, visitedBlocks, maxMovementIterations);
                        pos = to;
                    }
                }
            } else {
                maxMovementIterations = 16 - checkInsideBlocks(movement.from(), movement.to(), effectCollector, visitedBlocks, 16);
            }
            if (maxMovementIterations <= 0) {
                checkInsideBlocks(movement.to(), movement.to(), effectCollector, visitedBlocks, 1);
            }
        }
        visitedBlocks.clear();
    }

    private int checkInsideBlocks(final Vec3 from, final Vec3 to, final InsideBlockEffectApplier.StepBasedCollector effectCollector, final LongSet visitedBlocks, final int maxMovementIterations) {
        boolean z;
        AABB deflatedBoundingBoxAtTarget = makeBoundingBox(to).deflate(9.999999747378752E-6d);
        boolean movedFar = from.distanceToSqr(to) > Mth.square(0.9999900000002526d);
        Level level = this.level;
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) level;
            if (serverLevel.getServer().debugSubscribers().hasAnySubscriberFor(DebugSubscriptions.ENTITY_BLOCK_INTERSECTIONS)) {
                z = true;
                boolean debugEntityBlockIntersections = z;
                AtomicInteger iterations = new AtomicInteger();
                BlockGetter.forEachBlockIntersectedBetween(from, to, deflatedBoundingBoxAtTarget, blockIntersection, iteration -> {
                    boolean z2;
                    if (!isAlive() || iteration >= maxMovementIterations) {
                        return false;
                    }
                    iterations.set(iteration);
                    BlockState state = level().getBlockState(blockIntersection);
                    if (state.isAir()) {
                        if (debugEntityBlockIntersections) {
                            debugBlockIntersection((ServerLevel) level(), blockIntersection.immutable(), false, false);
                            return true;
                        }
                        return true;
                    }
                    VoxelShape intersectShape = state.getEntityInsideCollisionShape(level(), blockIntersection, this);
                    boolean insideBlock = intersectShape == Shapes.block() || collidedWithShapeMovingFrom(from, to, intersectShape.move(new Vec3(blockIntersection)).toAabbs());
                    FluidState fluidState = state.getFluidState();
                    boolean insideFluid = collidedWithFluid(fluidState, blockIntersection, from, to);
                    if ((!insideBlock && !insideFluid) || !visitedBlocks.add(blockIntersection.asLong())) {
                        return true;
                    }
                    if (insideBlock) {
                        if (!movedFar) {
                            try {
                                if (!deflatedBoundingBoxAtTarget.intersects(blockIntersection)) {
                                    z2 = false;
                                    boolean isPrecise = z2;
                                    effectCollector.advanceStep(iteration);
                                    state.entityInside(level(), blockIntersection, this, effectCollector, isPrecise);
                                    BooleanSupplier centerPassedThroughBlock = () -> {
                                        return intersectShape.clip(from, to, blockIntersection) != null;
                                    };
                                    onInsideBlock(state, centerPassedThroughBlock);
                                }
                            } catch (Throwable t) {
                                CrashReport report = CrashReport.forThrowable(t, "Colliding entity with block");
                                CrashReportCategory category = report.addCategory("Block being collided with");
                                CrashReportUtil.populateBlockDetails(category, level(), blockIntersection, state);
                                CrashReportCategory entityCategory = report.addCategory("Entity being checked for collision");
                                fillCrashReportCategory(entityCategory);
                                throw new ReportedException(report);
                            }
                        }
                        z2 = true;
                        boolean isPrecise2 = z2;
                        effectCollector.advanceStep(iteration);
                        state.entityInside(level(), blockIntersection, this, effectCollector, isPrecise2);
                        BooleanSupplier centerPassedThroughBlock2 = () -> {
                            return intersectShape.clip(from, to, blockIntersection) != null;
                        };
                        onInsideBlock(state, centerPassedThroughBlock2);
                    }
                    if (insideFluid) {
                        effectCollector.advanceStep(iteration);
                        this.fluidInteraction.visitedFluidDuringMovement(fluidState.getType());
                        fluidState.entityInside(level(), blockIntersection, this, effectCollector);
                    }
                    if (debugEntityBlockIntersections) {
                        debugBlockIntersection((ServerLevel) level(), blockIntersection.immutable(), insideBlock, insideFluid);
                        return true;
                    }
                    return true;
                });
                return iterations.get() + 1;
            }
        }
        z = false;
        boolean debugEntityBlockIntersections2 = z;
        AtomicInteger iterations2 = new AtomicInteger();
        BlockGetter.forEachBlockIntersectedBetween(from, to, deflatedBoundingBoxAtTarget, blockIntersection2, iteration2 -> {
            boolean z2;
            if (!isAlive() || iteration2 >= maxMovementIterations) {
                return false;
            }
            iterations2.set(iteration2);
            BlockState state = level().getBlockState(blockIntersection2);
            if (state.isAir()) {
                if (debugEntityBlockIntersections2) {
                    debugBlockIntersection((ServerLevel) level(), blockIntersection2.immutable(), false, false);
                    return true;
                }
                return true;
            }
            VoxelShape intersectShape = state.getEntityInsideCollisionShape(level(), blockIntersection2, this);
            boolean insideBlock = intersectShape == Shapes.block() || collidedWithShapeMovingFrom(from, to, intersectShape.move(new Vec3(blockIntersection2)).toAabbs());
            FluidState fluidState = state.getFluidState();
            boolean insideFluid = collidedWithFluid(fluidState, blockIntersection2, from, to);
            if ((!insideBlock && !insideFluid) || !visitedBlocks.add(blockIntersection2.asLong())) {
                return true;
            }
            if (insideBlock) {
                if (!movedFar) {
                    try {
                        if (!deflatedBoundingBoxAtTarget.intersects(blockIntersection2)) {
                            z2 = false;
                            boolean isPrecise2 = z2;
                            effectCollector.advanceStep(iteration2);
                            state.entityInside(level(), blockIntersection2, this, effectCollector, isPrecise2);
                            BooleanSupplier centerPassedThroughBlock2 = () -> {
                                return intersectShape.clip(from, to, blockIntersection2) != null;
                            };
                            onInsideBlock(state, centerPassedThroughBlock2);
                        }
                    } catch (Throwable t) {
                        CrashReport report = CrashReport.forThrowable(t, "Colliding entity with block");
                        CrashReportCategory category = report.addCategory("Block being collided with");
                        CrashReportUtil.populateBlockDetails(category, level(), blockIntersection2, state);
                        CrashReportCategory entityCategory = report.addCategory("Entity being checked for collision");
                        fillCrashReportCategory(entityCategory);
                        throw new ReportedException(report);
                    }
                }
                z2 = true;
                boolean isPrecise22 = z2;
                effectCollector.advanceStep(iteration2);
                state.entityInside(level(), blockIntersection2, this, effectCollector, isPrecise22);
                BooleanSupplier centerPassedThroughBlock22 = () -> {
                    return intersectShape.clip(from, to, blockIntersection2) != null;
                };
                onInsideBlock(state, centerPassedThroughBlock22);
            }
            if (insideFluid) {
                effectCollector.advanceStep(iteration2);
                this.fluidInteraction.visitedFluidDuringMovement(fluidState.getType());
                fluidState.entityInside(level(), blockIntersection2, this, effectCollector);
            }
            if (debugEntityBlockIntersections2) {
                debugBlockIntersection((ServerLevel) level(), blockIntersection2.immutable(), insideBlock, insideFluid);
                return true;
            }
            return true;
        });
        return iterations2.get() + 1;
    }

    private void debugBlockIntersection(final ServerLevel level, final BlockPos pos, final boolean insideBlock, final boolean insideFluid) {
        DebugEntityBlockIntersection type;
        if (insideFluid) {
            type = DebugEntityBlockIntersection.IN_FLUID;
        } else if (insideBlock) {
            type = DebugEntityBlockIntersection.IN_BLOCK;
        } else {
            type = DebugEntityBlockIntersection.IN_AIR;
        }
        level.debugSynchronizers().sendBlockValue(pos, DebugSubscriptions.ENTITY_BLOCK_INTERSECTIONS, type);
    }

    public boolean collidedWithFluid(final FluidState fluidState, final BlockPos blockPos, final Vec3 from, final Vec3 to) {
        AABB fluidAABB = fluidState.getAABB(level(), blockPos);
        return fluidAABB != null && collidedWithShapeMovingFrom(from, to, List.of(fluidAABB));
    }

    public boolean collidedWithShapeMovingFrom(final Vec3 from, final Vec3 to, final List<AABB> aabbs) {
        AABB boundingBoxAtFrom = makeBoundingBox(from);
        Vec3 travelVector = to.subtract(from);
        return boundingBoxAtFrom.collidedAlongVector(travelVector, aabbs);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void onInsideBlock(final BlockState state, final BooleanSupplier centerInsideBlock) {
        if (state.is((TagKey) BlockTags.FALL_DAMAGE_RESETTING) && centerInsideBlock.getAsBoolean()) {
            resetFallDistance();
        }
    }

    public BlockPos adjustSpawnLocation(final ServerLevel level, final BlockPos spawnSuggestion) {
        BlockPos spawnBlockPos = level.getRespawnData().pos();
        Vec3 spawnPos = Vec3.atCenterOf(spawnBlockPos);
        int spawnHeight = level.getChunkAt(spawnBlockPos).getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, spawnBlockPos.getX(), spawnBlockPos.getZ()) + 1;
        return BlockPos.containing(spawnPos.x, spawnHeight, spawnPos.z);
    }

    public void gameEvent(final Holder<GameEvent> event, final Entity sourceEntity) {
        level().gameEvent(sourceEntity, event, this.position);
    }

    public void gameEvent(final Holder<GameEvent> event) {
        gameEvent(event, this);
    }

    private void walkingStepSound(final BlockPos onPos, final BlockState onState) {
        playStepSound(onPos, onState);
        if (shouldPlayAmethystStepSound(onState)) {
            playAmethystStepSound();
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void waterSwimSound() {
        Entity entity = (Entity) Objects.requireNonNullElse(getControllingPassenger(), this);
        float volumeModifier = entity == this ? 0.35f : 0.4f;
        Vec3 deltaMovement = entity.getDeltaMovement();
        float speed = Math.min(1.0f, ((float) Math.sqrt((deltaMovement.x * deltaMovement.x * 0.20000000298023224d) + (deltaMovement.y * deltaMovement.y) + (deltaMovement.z * deltaMovement.z * 0.20000000298023224d))) * volumeModifier);
        playSwimSound(speed);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public BlockPos getPrimaryStepSoundBlockPos(final BlockPos affectingPos) {
        BlockPos abovePos = affectingPos.above();
        BlockState aboveState = level().getBlockState(abovePos);
        if (aboveState.is((TagKey) BlockTags.INSIDE_STEP_SOUND_BLOCKS) || aboveState.is((TagKey) BlockTags.COMBINATION_STEP_SOUND_BLOCKS)) {
            return abovePos;
        }
        return affectingPos;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void playCombinationStepSounds(final BlockState primaryStepSound, final BlockState secondaryStepSound) {
        BlockSoundSet primaryStepSoundSet = primaryStepSound.getSounds(level());
        primaryStepSoundSet.stepSound().ifPresent(stepSound -> {
            playSound(stepSound, primaryStepSoundSet.volume() * 0.15f, primaryStepSoundSet.pitch());
        });
        playMuffledStepSound(secondaryStepSound);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void playMuffledStepSound(final BlockState blockState) {
        BlockSoundSet secondaryStepSoundSet = blockState.getSounds(level());
        secondaryStepSoundSet.stepSound().ifPresent(stepSound -> {
            playSound(stepSound, secondaryStepSoundSet.volume() * 0.05f, secondaryStepSoundSet.pitch() * 0.8f);
        });
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void playStepSound(final BlockPos pos, final BlockState blockState) {
        BlockSoundSet blockSoundSet = blockState.getSounds(level());
        blockSoundSet.stepSound().ifPresent(stepSound -> {
            playSound(stepSound, blockSoundSet.volume() * 0.15f, blockSoundSet.pitch());
        });
    }

    private boolean shouldPlayAmethystStepSound(final BlockState affectingState) {
        return affectingState.is((TagKey) BlockTags.CRYSTAL_SOUND_BLOCKS) && this.tickCount >= this.lastCrystalSoundPlayTick + 20;
    }

    private void playAmethystStepSound() {
        this.crystalSoundIntensity *= (float) Math.pow(0.997d, this.tickCount - this.lastCrystalSoundPlayTick);
        this.crystalSoundIntensity = Math.min(1.0f, this.crystalSoundIntensity + 0.07f);
        float pitch = 0.5f + (this.crystalSoundIntensity * this.random.nextFloat() * 1.2f);
        float volume = 0.1f + (this.crystalSoundIntensity * 1.2f);
        playSound(SoundEvents.AMETHYST_BLOCK_CHIME, volume, pitch);
        this.lastCrystalSoundPlayTick = this.tickCount;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void playSwimSound(final float volume) {
        playSound(getSwimSound(), volume, 1.0f + ((this.random.nextFloat() - this.random.nextFloat()) * 0.4f));
    }

    protected void onFlap() {
    }

    protected boolean isFlapping() {
        return false;
    }

    public void playSound(final SoundEvent sound, final float volume, final float pitch) {
        if (!isSilent()) {
            level().playSound((Entity) null, getX(), getY(), getZ(), sound, getSoundSource(), volume, pitch);
        }
    }

    public void playSound(final Holder<SoundEvent> sound, final float volume, final float pitch) {
        playSound(sound.value(), volume, pitch);
    }

    public void playSound(final SoundEvent sound) {
        if (!isSilent()) {
            playSound(sound, 1.0f, 1.0f);
        }
    }

    public void playSound(final Holder<SoundEvent> sound) {
        playSound(sound, 1.0f, 1.0f);
    }

    public boolean isSilent() {
        return ((Boolean) this.entityData.get(DATA_SILENT)).booleanValue();
    }

    public void setSilent(final boolean silent) {
        this.entityData.set(DATA_SILENT, Boolean.valueOf(silent));
    }

    public boolean isNoGravity() {
        return ((Boolean) this.entityData.get(DATA_NO_GRAVITY)).booleanValue();
    }

    public void setNoGravity(final boolean noGravity) {
        this.entityData.set(DATA_NO_GRAVITY, Boolean.valueOf(noGravity));
    }

    protected double getDefaultGravity() {
        return RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
    }

    public final double getGravity() {
        return isNoGravity() ? RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE : getDefaultGravity();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void applyGravity() {
        double gravity = getGravity();
        if (gravity != RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
            addDeltaMovement(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, -gravity, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public float getAirDrag() {
        return 0.98f;
    }

    protected MovementEmission getMovementEmission() {
        return MovementEmission.ALL;
    }

    public boolean dampensVibrations() {
        return false;
    }

    public void updateFallDistanceAndCheckFallDamageForClientControlledEntity(final Vec3 movement, final boolean onGround) {
        if (touchingUnloadedChunk()) {
            return;
        }
        checkSupportingBlock(onGround, movement);
        BlockPos pos = getOnPosLegacy();
        BlockState state = level().getBlockState(pos);
        updateFallDistanceAndCheckFallDamage(movement.y, onGround, state, pos);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public final void updateFallDistanceAndCheckFallDamage(final double movementY, final boolean onGround, final BlockState state, final BlockPos pos) {
        if (movementY < RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
            this.fallDistance -= movementY;
        }
        this.fallDistance *= this.fluidInteraction.getFallDistanceMultiplier();
        checkFallDamage(onGround, state, pos);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void checkFallDamage(final boolean onGround, final BlockState onState, final BlockPos pos) {
        if (onGround) {
            if (this.fallDistance > RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
                onState.getBlock().fallOn(level(), onState, pos, this, this.fallDistance);
                level().gameEvent(GameEvent.HIT_GROUND, this.position, GameEvent.Context.of(this, (BlockState) this.mainSupportingBlockPos.map(blockPos -> {
                    return level().getBlockState(blockPos);
                }).orElse(onState)));
            }
            resetFallDistance();
        }
    }

    public boolean fireImmune() {
        return getType().fireImmune();
    }

    public boolean causeFallDamage(final double fallDistance, final float damageModifier, final DamageSource damageSource) {
        if (is((TagKey) EntityTypeTags.FALL_DAMAGE_IMMUNE)) {
            return false;
        }
        propagateFallToPassengers(fallDistance, damageModifier, damageSource);
        return false;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void propagateFallToPassengers(final double fallDistance, final float damageModifier, final DamageSource damageSource) {
        if (isVehicle()) {
            for (Entity passenger : getPassengers()) {
                passenger.causeFallDamage(fallDistance, damageModifier, damageSource);
            }
        }
    }

    public boolean isInWater() {
        return this.fluidInteraction.isInFluid(FluidIds.WATER);
    }

    private boolean isInRain() {
        BlockPos pos = blockPosition();
        return level().isRainingAt(pos) || level().isRainingAt(BlockPos.containing((double) pos.getX(), getBoundingBox().maxY, (double) pos.getZ()));
    }

    public boolean isInWaterOrRain() {
        return isInWater() || isInRain();
    }

    public boolean isInLiquid() {
        return this.fluidInteraction.isInFluid();
    }

    public boolean isInSwimmableLiquid() {
        return this.fluidInteraction.isInFluid(FluidTags.SWIMMABLE);
    }

    public boolean isInFloatableFluid() {
        return this.fluidInteraction.isInFluid(FluidTags.ENTITY_FLOATABLE);
    }

    public boolean isInShallowWater() {
        return isInWater() && !isUnderWater();
    }

    public boolean isUnderWater() {
        return this.fluidInteraction.isEyeInFluid(FluidIds.WATER);
    }

    public boolean isEyeInFluid(final TagKey<Fluid> type) {
        return this.fluidInteraction.isEyeInFluid(type);
    }

    public boolean isInLava() {
        return this.fluidInteraction.isInFluid(FluidIds.LAVA);
    }

    public boolean isInClouds() {
        if (((Vector4fc) this.level.environmentAttributes().getValue(EnvironmentAttributes.CLOUD_COLOR, position())).w() == 0.0f) {
            return false;
        }
        float cloudBottom = ((Float) this.level.environmentAttributes().getValue(EnvironmentAttributes.CLOUD_HEIGHT, position())).floatValue();
        if (getY() + getBbHeight() < cloudBottom) {
            return false;
        }
        float cloudTop = cloudBottom + 4.0f;
        return getY() <= ((double) cloudTop);
    }

    public void updateSwimming() {
        if (isSwimming()) {
            setSwimming(isSprinting() && isInSwimmableLiquid() && !isPassenger());
        } else {
            setSwimming(isSprinting() && isEyeInFluid(FluidTags.SWIMMABLE) && !isPassenger() && level().getFluidState(this.blockPosition).is((TagKey) FluidTags.SWIMMABLE));
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean updateFluidInteraction() {
        boolean inAnyFluid = this.fluidInteraction.update(this, !isPushedByFluid());
        if (!this.firstTick) {
            this.fluidInteraction.forEnteredFluids(this::onEnterFluid);
        }
        if (isPushedByFluid()) {
            this.fluidInteraction.applyCurrentsTo(this);
        }
        return inAnyFluid;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void onEnterFluid(final Holder<Fluid> fluid) {
        if (fluid.is(FluidIds.WATER)) {
            doWaterSplashEffect();
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void doWaterSplashEffect() {
        Entity entity = (Entity) Objects.requireNonNullElse(getControllingPassenger(), this);
        float volumeModifier = entity == this ? 0.2f : 0.9f;
        Vec3 movement = entity.getDeltaMovement();
        float speed = Math.min(1.0f, ((float) Math.sqrt((movement.x * movement.x * 0.20000000298023224d) + (movement.y * movement.y) + (movement.z * movement.z * 0.20000000298023224d))) * volumeModifier);
        if (speed < 0.25f) {
            playSound(getSwimSplashSound(), speed, 1.0f + ((this.random.nextFloat() - this.random.nextFloat()) * 0.4f));
        } else {
            playSound(getSwimHighSpeedSplashSound(), speed, 1.0f + ((this.random.nextFloat() - this.random.nextFloat()) * 0.4f));
        }
        float width = this.dimensions.width();
        BlockPos fluidPos = this.fluidInteraction.getFluidPos(FluidTags.WATER);
        BlockPos checkPos = fluidPos != null ? fluidPos : this.blockPosition;
        float yt = Mth.floor(checkPos.getY()) + this.level.getFluidState(checkPos).getHeight(this.level, checkPos);
        for (int i = 0; i < 1.0f + (width * 20.0f); i++) {
            double xo = ((this.random.nextDouble() * 2.0d) - 1.0d) * width;
            double zo = ((this.random.nextDouble() * 2.0d) - 1.0d) * width;
            level().addParticle(ParticleTypes.BUBBLE, getX() + xo, yt, getZ() + zo, movement.x, movement.y - (this.random.nextDouble() * 0.20000000298023224d), movement.z);
        }
        for (int i2 = 0; i2 < 1.0f + (width * 20.0f); i2++) {
            double xo2 = ((this.random.nextDouble() * 2.0d) - 1.0d) * width;
            double zo2 = ((this.random.nextDouble() * 2.0d) - 1.0d) * width;
            level().addParticle(ParticleTypes.SPLASH, getX() + xo2, yt, getZ() + zo2, movement.x, movement.y, movement.z);
        }
        gameEvent(GameEvent.SPLASH);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Deprecated
    public BlockState getBlockStateOnLegacy() {
        return level().getBlockState(getOnPosLegacy());
    }

    public BlockState getBlockStateOn() {
        return level().getBlockState(getOnPos());
    }

    public boolean canSpawnSprintParticle() {
        return (!isSprinting() || isInLiquid() || isSpectator() || isCrouching() || !isAlive()) ? false : true;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void spawnSprintParticle() {
        BlockPos pos = getOnPosLegacy();
        BlockState blockState = level().getBlockState(pos);
        if (blockState.getRenderShape() != RenderShape.INVISIBLE) {
            Vec3 movement = getDeltaMovement();
            BlockPos entityPosition = blockPosition();
            double x = getX() + ((this.random.nextDouble() - 0.5d) * this.dimensions.width());
            double z = getZ() + ((this.random.nextDouble() - 0.5d) * this.dimensions.width());
            if (entityPosition.getX() != pos.getX()) {
                x = Math.clamp(x, pos.getX(), pos.getX() + 1.0d);
            }
            if (entityPosition.getZ() != pos.getZ()) {
                z = Math.clamp(z, pos.getZ(), pos.getZ() + 1.0d);
            }
            level().addParticle(new BlockParticleOption(ParticleTypes.BLOCK, blockState), x, getY() + 0.1d, z, movement.x * (-4.0d), 1.5d, movement.z * (-4.0d));
        }
    }

    public void moveRelative(final float speed, final Vec3 input) {
        Vec3 delta = getInputVector(input, speed, getYRot());
        addDeltaMovement(delta);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static Vec3 getInputVector(final Vec3 input, final float speed, final float yRot) {
        double length = input.lengthSqr();
        if (length < 1.0E-7d) {
            return Vec3.ZERO;
        }
        Vec3 movement = (length > 1.0d ? input.normalize() : input).scale(speed);
        float sin = Mth.sin(yRot * 0.017453292f);
        float cos = Mth.cos(yRot * 0.017453292f);
        return new Vec3((movement.x * cos) - (movement.z * sin), movement.y, (movement.z * cos) + (movement.x * sin));
    }

    @Deprecated
    public float getLightLevelDependentMagicValue() {
        if (level().hasChunkAt(getBlockX(), getBlockZ())) {
            return level().getLightLevelDependentMagicValue(BlockPos.containing(getX(), getEyeY(), getZ()));
        }
        return 0.0f;
    }

    public void absSnapTo(final double x, final double y, final double z, final float yRot, final float xRot) {
        absSnapTo(x, y, z);
        absSnapRotationTo(yRot, xRot);
    }

    public void absSnapRotationTo(final float yRot, final float xRot) {
        setYRot(yRot % 360.0f);
        setXRot(Math.clamp(xRot, -90.0f, 90.0f) % 360.0f);
        this.yRotO = getYRot();
        this.xRotO = getXRot();
    }

    public void absSnapTo(final double x, final double y, final double z) {
        double cx = Math.clamp(x, -3.0E7d, 3.0E7d);
        double cz = Math.clamp(z, -3.0E7d, 3.0E7d);
        this.xo = cx;
        this.yo = y;
        this.zo = cz;
        setPos(cx, y, cz);
    }

    public void snapTo(final Vec3 pos) {
        snapTo(pos.x, pos.y, pos.z);
    }

    public void snapTo(final double x, final double y, final double z) {
        snapTo(x, y, z, getYRot(), getXRot());
    }

    public void snapTo(final BlockPos spawnPos, final float yRot, final float xRot) {
        snapTo(Vec3.atBottomCenterOf(spawnPos), yRot, xRot);
    }

    public void snapTo(final Vec3 spawnPos, final float yRot, final float xRot) {
        snapTo(spawnPos.x, spawnPos.y, spawnPos.z, yRot, xRot);
    }

    public void snapTo(final double x, final double y, final double z, final float yRot, final float xRot) {
        setPosRaw(x, y, z);
        setYRot(yRot);
        setXRot(xRot);
        setOldPosAndRot();
        reapplyPosition();
    }

    public final void setOldPosAndRot() {
        setOldPos();
        setOldRot();
    }

    public final void setOldPosAndRot(final Vec3 position, final float yRot, final float xRot) {
        setOldPos(position);
        setOldRot(yRot, xRot);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void setOldPos() {
        setOldPos(this.position);
    }

    public void setOldRot() {
        setOldRot(getYRot(), getXRot());
    }

    private void setOldPos(final Vec3 position) {
        double d = position.x;
        this.xOld = d;
        this.xo = d;
        double d2 = position.y;
        this.yOld = d2;
        this.yo = d2;
        double d3 = position.z;
        this.zOld = d3;
        this.zo = d3;
    }

    private void setOldRot(final float yRot, final float xRot) {
        this.yRotO = yRot;
        this.xRotO = xRot;
    }

    public final Vec3 oldPosition() {
        return new Vec3(this.xOld, this.yOld, this.zOld);
    }

    public float distanceTo(final Entity entity) {
        float xd = (float) (getX() - entity.getX());
        float yd = (float) (getY() - entity.getY());
        float zd = (float) (getZ() - entity.getZ());
        return Mth.sqrt((xd * xd) + (yd * yd) + (zd * zd));
    }

    public double distanceToSqr(final double x2, final double y2, final double z2) {
        double xd = getX() - x2;
        double yd = getY() - y2;
        double zd = getZ() - z2;
        return (xd * xd) + (yd * yd) + (zd * zd);
    }

    public double distanceToSqr(final Entity entity) {
        return distanceToSqr(entity.position());
    }

    public double distanceToSqr(final Vec3 pos) {
        double xd = getX() - pos.x;
        double yd = getY() - pos.y;
        double zd = getZ() - pos.z;
        return (xd * xd) + (yd * yd) + (zd * zd);
    }

    public void playerTouch(final Player player) {
    }

    public void push(final Entity entity) {
        if (isPassengerOfSameVehicle(entity) || entity.noPhysics || this.noPhysics) {
            return;
        }
        double xa = entity.getX() - getX();
        double za = entity.getZ() - getZ();
        double dd = Mth.absMax(xa, za);
        if (dd >= 0.009999999776482582d) {
            double dd2 = Math.sqrt(dd);
            double xa2 = xa / dd2;
            double za2 = za / dd2;
            double pow = 1.0d / dd2;
            if (pow > 1.0d) {
                pow = 1.0d;
            }
            double xa3 = xa2 * pow;
            double za3 = za2 * pow;
            double xa4 = xa3 * 0.05000000074505806d;
            double za4 = za3 * 0.05000000074505806d;
            if (!isVehicle() && isPushable()) {
                push(-xa4, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, -za4);
            }
            if (!entity.isVehicle() && entity.isPushable()) {
                entity.push(xa4, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, za4);
            }
        }
    }

    public void push(final Vec3 impulse) {
        if (impulse.isFinite()) {
            push(impulse.x, impulse.y, impulse.z);
        }
    }

    public void pushFromExplosion(final Vec3 impulse) {
        push(impulse);
    }

    public void push(final double xa, final double ya, final double za) {
        if (Double.isFinite(xa) && Double.isFinite(ya) && Double.isFinite(za)) {
            addDeltaMovement(xa, ya, za);
            this.needsSync = true;
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void markHurt() {
        this.syncVelocity = true;
    }

    @Deprecated
    public final void hurt(final DamageSource source, final float damage) {
        Level level = this.level;
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) level;
            hurtServer(serverLevel, source, damage);
        }
    }

    @Deprecated
    public final boolean hurtOrSimulate(final DamageSource source, final float damage) {
        Level level = this.level;
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) level;
            return hurtServer(serverLevel, source, damage);
        }
        return hurtClient(source);
    }

    public boolean hurtClient(final DamageSource source) {
        return false;
    }

    public final Vec3 getViewVector(final float a) {
        return calculateViewVector(getViewXRot(a), getViewYRot(a));
    }

    public Direction getNearestViewDirection() {
        return Direction.getApproximateNearest(getViewVector(1.0f));
    }

    public float getViewXRot(final float a) {
        return getXRot(a);
    }

    public float getViewYRot(final float a) {
        return getYRot(a);
    }

    public float getXRot(final float partialTicks) {
        if (partialTicks == 1.0f) {
            return getXRot();
        }
        return Mth.lerp(partialTicks, this.xRotO, getXRot());
    }

    public float getYRot(final float partialTicks) {
        if (partialTicks == 1.0f) {
            return getYRot();
        }
        return Mth.rotLerp(partialTicks, this.yRotO, getYRot());
    }

    public static Vec3 calculateViewVector(final float xRot, final float yRot) {
        float realXRot = xRot * 0.017453292f;
        float realYRot = (-yRot) * 0.017453292f;
        float yCos = Mth.cos(realYRot);
        float ySin = Mth.sin(realYRot);
        float xCos = Mth.cos(realXRot);
        float xSin = Mth.sin(realXRot);
        return new Vec3(ySin * xCos, -xSin, yCos * xCos);
    }

    public static Quaternionf calculateViewQuaternion(final float xRot, final float yRot) {
        return new Quaternionf().rotationY((-yRot) * 0.017453292f).rotateX(xRot * 0.017453292f);
    }

    public final Vec3 getUpVector(final float a) {
        return calculateUpVector(getViewXRot(a), getViewYRot(a));
    }

    protected static Vec3 calculateUpVector(final float xRot, final float yRot) {
        return calculateViewVector(xRot - 90.0f, yRot);
    }

    public final Vec3 getEyePosition() {
        return new Vec3(getX(), getEyeY(), getZ());
    }

    public final Vec3 getEyePosition(final float partialTickTime) {
        double x = Mth.lerp(partialTickTime, this.xo, getX());
        double y = Mth.lerp(partialTickTime, this.yo, getY()) + getEyeHeight();
        double z = Mth.lerp(partialTickTime, this.zo, getZ());
        return new Vec3(x, y, z);
    }

    public Vec3 getLightProbePosition(final float partialTickTime) {
        return getEyePosition(partialTickTime);
    }

    public final Vec3 getPosition(final float partialTickTime) {
        double endX = Mth.lerp(partialTickTime, this.xo, getX());
        double endY = Mth.lerp(partialTickTime, this.yo, getY());
        double endZ = Mth.lerp(partialTickTime, this.zo, getZ());
        return new Vec3(endX, endY, endZ);
    }

    public HitResult pick(final double range, final float a, final boolean withLiquids) {
        Vec3 from = getEyePosition(a);
        Vec3 viewVector = getViewVector(a);
        Vec3 to = from.add(viewVector.x * range, viewVector.y * range, viewVector.z * range);
        return level().clip(new ClipContext(from, to, ClipContext.Block.OUTLINE, withLiquids ? ClipContext.Fluid.ANY : ClipContext.Fluid.NONE, this));
    }

    public boolean canBeHitByProjectile() {
        return isAlive() && isPickable();
    }

    public boolean isPickable() {
        return false;
    }

    public boolean canBePickedFromInside() {
        return true;
    }

    public boolean isPushable() {
        return false;
    }

    public void awardKillScore(final Entity victim, final DamageSource killingBlow) {
        if (victim instanceof ServerPlayer) {
            ServerPlayer serverPlayer = (ServerPlayer) victim;
            CriteriaTriggers.ENTITY_KILLED_PLAYER.trigger(serverPlayer, this, killingBlow);
        }
    }

    public boolean shouldRender(final double camX, final double camY, final double camZ) {
        double xd = getX() - camX;
        double yd = getY() - camY;
        double zd = getZ() - camZ;
        double distance = (xd * xd) + (yd * yd) + (zd * zd);
        return shouldRenderAtSqrDistance(distance);
    }

    public boolean shouldRenderAtSqrDistance(final double distance) {
        double size = getBoundingBox().getSize();
        if (Double.isNaN(size)) {
            size = 1.0d;
        }
        double size2 = size * 64.0d * viewScale;
        return distance < size2 * size2;
    }

    public boolean saveAsPassenger(final ValueOutput output) {
        String id;
        if ((this.removalReason != null && !this.removalReason.shouldSave()) || (id = getEncodeId()) == null) {
            return false;
        }
        output.putString("id", id);
        saveWithoutId(output);
        return true;
    }

    public boolean save(final ValueOutput output) {
        if (isPassenger()) {
            return false;
        }
        return saveAsPassenger(output);
    }

    public void saveWithoutId(final ValueOutput output) {
        try {
            if (this.vehicle != null) {
                output.store(TAG_POS, Vec3.CODEC, new Vec3(this.vehicle.getX(), getY(), this.vehicle.getZ()));
            } else {
                output.store(TAG_POS, Vec3.CODEC, position());
            }
            output.store(TAG_MOTION, Vec3.CODEC, getDeltaMovement());
            output.store(TAG_ROTATION, Vec2.CODEC, new Vec2(getYRot(), getXRot()));
            output.putDouble(TAG_FALL_DISTANCE, this.fallDistance);
            output.putShort(TAG_FIRE, (short) this.remainingFireTicks);
            output.putShort(TAG_AIR, (short) getAirSupply());
            output.putBoolean(TAG_ON_GROUND, onGround());
            output.putBoolean(TAG_INVULNERABLE, this.permanentlyInvulnerable);
            output.putInt(TAG_PORTAL_COOLDOWN, this.portalCooldown);
            if (this.invulnerableTime > 0) {
                output.putInt(TAG_INVULNERABLE_TIME, this.invulnerableTime);
            }
            output.store(TAG_UUID, UUIDUtil.CODEC, getUUID());
            output.storeNullable(TAG_CUSTOM_NAME, ComponentSerialization.CODEC, getCustomName());
            if (isCustomNameVisible()) {
                output.putBoolean("CustomNameVisible", isCustomNameVisible());
            }
            if (isSilent()) {
                output.putBoolean(TAG_SILENT, isSilent());
            }
            if (isNoGravity()) {
                output.putBoolean(TAG_NO_GRAVITY, isNoGravity());
            }
            if (this.hasGlowingTag) {
                output.putBoolean(TAG_GLOWING, true);
            }
            int ticksFrozen = getTicksFrozen();
            if (ticksFrozen > 0) {
                output.putInt("TicksFrozen", getTicksFrozen());
            }
            if (this.hasVisualFire) {
                output.putBoolean("HasVisualFire", this.hasVisualFire);
            }
            if (!this.tags.isEmpty()) {
                output.store("Tags", TAG_LIST_CODEC, List.copyOf(this.tags));
            }
            if (!this.customData.isEmpty()) {
                output.store("data", CustomData.CODEC, this.customData);
            }
            addAdditionalSaveData(output);
            if (isVehicle()) {
                ValueOutput.ValueOutputList passengersList = output.childrenList(TAG_PASSENGERS);
                for (Entity passenger : getPassengers()) {
                    ValueOutput passengerOutput = passengersList.addChild();
                    if (!passenger.saveAsPassenger(passengerOutput)) {
                        passengersList.discardLast();
                    }
                }
                if (passengersList.isEmpty()) {
                    output.discard(TAG_PASSENGERS);
                }
            }
        } catch (Throwable t) {
            CrashReport report = CrashReport.forThrowable(t, "Saving entity NBT");
            CrashReportCategory category = report.addCategory("Entity being saved");
            fillCrashReportCategory(category);
            throw new ReportedException(report);
        }
    }

    public void load(final ValueInput input) {
        try {
            Vec3 pos = (Vec3) input.read(TAG_POS, Vec3.CODEC).orElse(Vec3.ZERO);
            Vec3 motion = (Vec3) input.read(TAG_MOTION, Vec3.CODEC).orElse(Vec3.ZERO);
            Vec2 rotation = (Vec2) input.read(TAG_ROTATION, Vec2.CODEC).orElse(Vec2.ZERO);
            setDeltaMovement(Math.abs(motion.x) > 10.0d ? RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE : motion.x, Math.abs(motion.y) > 10.0d ? RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE : motion.y, Math.abs(motion.z) > 10.0d ? RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE : motion.z);
            this.needsSync = true;
            setPosRaw(Math.clamp(pos.x, -3.0000512E7d, 3.0000512E7d), Math.clamp(pos.y, -2.0E7d, 2.0E7d), Math.clamp(pos.z, -3.0000512E7d, 3.0000512E7d));
            setYRot(rotation.x);
            setXRot(rotation.y);
            setOldPosAndRot();
            setYHeadRot(getYRot());
            setYBodyRot(getYRot());
            this.fallDistance = input.getDoubleOr(TAG_FALL_DISTANCE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
            this.remainingFireTicks = input.getShortOr(TAG_FIRE, (short) 0);
            setAirSupply(input.getIntOr(TAG_AIR, getMaxAirSupply()));
            this.onGround = input.getBooleanOr(TAG_ON_GROUND, false);
            this.permanentlyInvulnerable = input.getBooleanOr(TAG_INVULNERABLE, false);
            this.invulnerableTime = input.getIntOr(TAG_INVULNERABLE_TIME, 0);
            this.portalCooldown = input.getIntOr(TAG_PORTAL_COOLDOWN, 0);
            input.read(TAG_UUID, UUIDUtil.CODEC).ifPresent(id -> {
                this.uuid = id;
                this.stringUUID = this.uuid.toString();
            });
            if (!Double.isFinite(getX()) || !Double.isFinite(getY()) || !Double.isFinite(getZ())) {
                throw new IllegalStateException("Entity has invalid position");
            }
            if (!Double.isFinite(getYRot()) || !Double.isFinite(getXRot())) {
                throw new IllegalStateException("Entity has invalid rotation");
            }
            reapplyPosition();
            setRot(getYRot(), getXRot());
            setCustomName((Component) input.read(TAG_CUSTOM_NAME, ComponentSerialization.CODEC).orElse(null));
            setCustomNameVisible(input.getBooleanOr("CustomNameVisible", false));
            setSilent(input.getBooleanOr(TAG_SILENT, false));
            setNoGravity(input.getBooleanOr(TAG_NO_GRAVITY, false));
            setGlowingTag(input.getBooleanOr(TAG_GLOWING, false));
            setTicksFrozen(input.getIntOr("TicksFrozen", 0));
            this.hasVisualFire = input.getBooleanOr("HasVisualFire", false);
            this.customData = (CustomData) input.read("data", CustomData.CODEC).orElse(CustomData.EMPTY);
            this.tags.clear();
            Optional read = input.read("Tags", TAG_LIST_CODEC);
            Set<String> set = this.tags;
            Objects.requireNonNull(set);
            read.ifPresent((v1) -> {
                r1.addAll(v1);
            });
            input.getString("Team").ifPresent(teamName -> {
                Scoreboard scoreboard = level().getScoreboard();
                PlayerTeam team = scoreboard.getPlayerTeam(teamName);
                boolean success = team != null && scoreboard.addPlayerToTeam(getStringUUID(), team);
                if (!success) {
                    LOGGER.warn("Unable to add entity to team \"{}\" (that team probably doesn't exist)", teamName);
                }
            });
            readAdditionalSaveData(input);
            if (repositionEntityAfterLoad()) {
                reapplyPosition();
            }
        } catch (Throwable t) {
            CrashReport report = CrashReport.forThrowable(t, "Loading entity NBT");
            CrashReportCategory category = report.addCategory("Entity being loaded");
            fillCrashReportCategory(category);
            throw new ReportedException(report);
        }
    }

    public void postDataManipulated() {
    }

    protected boolean repositionEntityAfterLoad() {
        return true;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public final String getEncodeId() {
        if (!getType().canSerialize()) {
            return null;
        }
        ResourceKey<EntityType<?>> typeId = typeHolder().unwrapKey().orElseThrow(() -> {
            return new IllegalStateException("Unregistered entity");
        });
        return typeId.identifier().toString();
    }

    public ItemEntity spawnAtLocation(final ServerLevel level, final ItemLike resource) {
        return spawnAtLocation(level, new ItemStack(resource), 0.0f);
    }

    public ItemEntity spawnAtLocation(final ServerLevel level, final ItemStack itemStack) {
        return spawnAtLocation(level, itemStack, 0.0f);
    }

    public ItemEntity spawnAtLocation(final ServerLevel level, final ItemStack itemStack, final Vec3 offset) {
        if (itemStack.isEmpty() || itemStack.isBroken()) {
            return null;
        }
        ItemEntity entity = new ItemEntity(level, getX() + offset.x, getY() + offset.y, getZ() + offset.z, itemStack);
        entity.setDefaultPickUpDelay();
        level.addFreshEntity(entity);
        return entity;
    }

    public ItemEntity spawnAtLocation(final ServerLevel level, final ItemStack itemStack, final float offset) {
        return spawnAtLocation(level, itemStack, new Vec3(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, offset, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE));
    }

    public boolean isAlive() {
        return !isRemoved();
    }

    public boolean isInWall() {
        if (this.noPhysics) {
            return false;
        }
        float checkWidth = this.dimensions.width() * 0.8f;
        AABB eyeBb = AABB.ofSize(getEyePosition(), checkWidth, 1.0E-6d, checkWidth);
        return BlockPos.betweenClosedStream(eyeBb).anyMatch(pos -> {
            BlockState state = level().getBlockState(pos);
            return !state.isAir() && state.isSuffocating(level(), pos) && Shapes.joinIsNotEmpty(state.getCollisionShape(level(), pos).move(pos), Shapes.create(eyeBb), BooleanOp.AND);
        });
    }

    /* JADX WARN: Code restructure failed: missing block: B:15:0x004b, code lost:
        if (r0.isBaby() == false) goto L15;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public net.minecraft.world.InteractionResult interact(final net.minecraft.world.entity.player.Player r6, final net.minecraft.world.InteractionHand r7, final net.minecraft.world.phys.Vec3 r8) {
        /*
            Method dump skipped, instructions count: 491
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.entity.Entity.interact(net.minecraft.world.entity.player.Player, net.minecraft.world.InteractionHand, net.minecraft.world.phys.Vec3):net.minecraft.world.InteractionResult");
    }

    public boolean shearOffAllLeashConnections(final Player player) {
        boolean dropped = dropAllLeashConnections(player);
        if (dropped) {
            Level level = level();
            if (level instanceof ServerLevel) {
                ServerLevel serverLevel = (ServerLevel) level;
                serverLevel.playSound((Entity) null, blockPosition(), SoundEvents.SHEARS_SNIP, player != null ? player.getSoundSource() : getSoundSource());
            }
        }
        return dropped;
    }

    public boolean dropAllLeashConnections(final Player player) {
        List<Leashable> leashables = Leashable.leashableLeashedTo(this);
        boolean dropped = !leashables.isEmpty();
        if (this instanceof Leashable) {
            Leashable leashableThis = (Leashable) this;
            if (leashableThis.isLeashed()) {
                leashableThis.dropLeash();
                dropped = true;
            }
        }
        for (Leashable leashable : leashables) {
            leashable.dropLeash();
        }
        if (dropped) {
            gameEvent(GameEvent.SHEAR, player);
            return true;
        }
        return false;
    }

    public boolean canCollideWith(final Entity entity) {
        return entity.canBeCollidedWith(this) && !isPassengerOfSameVehicle(entity);
    }

    public boolean canBeCollidedWith(final Entity other) {
        return false;
    }

    public void rideTick() {
        setDeltaMovement(Vec3.ZERO);
        tick();
        if (!isPassenger()) {
            return;
        }
        getVehicle().positionRider(this);
    }

    public final void positionRider(final Entity passenger) {
        if (!hasPassenger(passenger)) {
            return;
        }
        positionRider(passenger, (v0, v1, v2, v3) -> {
            v0.setPos(v1, v2, v3);
        });
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void positionRider(final Entity passenger, final MoveFunction moveFunction) {
        Vec3 position = getPassengerRidingPosition(passenger);
        Vec3 offset = passenger.getVehicleAttachmentPoint(this);
        moveFunction.accept(passenger, position.x - offset.x, position.y - offset.y, position.z - offset.z);
    }

    public void onPassengerTurned(final Entity passenger) {
    }

    public Vec3 getVehicleAttachmentPoint(final Entity vehicle) {
        return getAttachments().get(EntityAttachment.VEHICLE, 0, this.yRot);
    }

    public Vec3 getPassengerRidingPosition(final Entity passenger) {
        return position().add(getPassengerAttachmentPoint(passenger, this.dimensions, 1.0f));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public Vec3 getPassengerAttachmentPoint(final Entity passenger, final EntityDimensions dimensions, final float scale) {
        return getDefaultPassengerAttachmentPoint(this, passenger, dimensions.attachments());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static Vec3 getDefaultPassengerAttachmentPoint(final Entity vehicle, final Entity passenger, final EntityAttachments attachments) {
        int passengerIndex = vehicle.getPassengers().indexOf(passenger);
        return attachments.getClamped(EntityAttachment.PASSENGER, passengerIndex, vehicle.yRot);
    }

    public final boolean startRiding(final Entity entity) {
        return startRiding(entity, false, true);
    }

    public boolean showVehicleHealth() {
        return this instanceof LivingEntity;
    }

    public boolean startRiding(final Entity entityToRide, final boolean force, final boolean sendEventAndTriggers) {
        if (entityToRide == this.vehicle || !entityToRide.couldAcceptPassenger() || getSelfAndPassengers().anyMatch(e -> {
            return e == entityToRide;
        })) {
            return false;
        }
        if (!level().isClientSide() && !entityToRide.type.canSerialize()) {
            return false;
        }
        Entity entity = entityToRide;
        while (true) {
            Entity vehicleEntity = entity;
            if (vehicleEntity.vehicle != null) {
                if (vehicleEntity.vehicle == this) {
                    return false;
                }
                entity = vehicleEntity.vehicle;
            } else if (!force && (!canRide(entityToRide) || !entityToRide.canAddPassenger(this))) {
                return false;
            } else {
                if (isPassenger()) {
                    stopRiding();
                }
                setPose(Pose.STANDING);
                this.vehicle = entityToRide;
                this.vehicle.addPassenger(this);
                if (sendEventAndTriggers) {
                    level().gameEvent(this, GameEvent.ENTITY_MOUNT, this.vehicle.position);
                    entityToRide.getIndirectPassengersStream().filter(e2 -> {
                        return e2 instanceof ServerPlayer;
                    }).forEach(player -> {
                        CriteriaTriggers.START_RIDING_TRIGGER.trigger((ServerPlayer) player);
                    });
                    return true;
                }
                return true;
            }
        }
    }

    protected boolean canRide(final Entity vehicle) {
        return !isShiftKeyDown() && this.boardingCooldown <= 0;
    }

    public void ejectPassengers() {
        for (int i = this.passengers.size() - 1; i >= 0; i--) {
            ((Entity) this.passengers.get(i)).stopRiding();
        }
    }

    public final boolean doTeamsAllowDamage(final Entity other) {
        Team team = getTeam();
        Team otherTeam = other.getTeam();
        if (team == null || !team.isAlliedTo(otherTeam)) {
            return true;
        }
        return team.isAllowFriendlyFire();
    }

    public void removeVehicle() {
        if (this.vehicle != null) {
            Entity oldVehicle = this.vehicle;
            this.vehicle = null;
            oldVehicle.removePassenger(this);
            RemovalReason removalReason = getRemovalReason();
            if (removalReason == null || removalReason.shouldDestroy()) {
                level().gameEvent(this, GameEvent.ENTITY_DISMOUNT, oldVehicle.position);
            }
        }
    }

    public void stopRiding() {
        removeVehicle();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void addPassenger(final Entity passenger) {
        if (passenger.getVehicle() != this) {
            throw new IllegalStateException("Use x.startRiding(y), not y.addPassenger(x)");
        }
        if (this.passengers.isEmpty()) {
            this.passengers = ImmutableList.of(passenger);
            return;
        }
        List<Entity> newPassengers = new ArrayList<>((Collection<? extends Entity>) this.passengers);
        if (!level().isClientSide() && (passenger instanceof Player) && !(getFirstPassenger() instanceof Player)) {
            newPassengers.add(0, passenger);
        } else {
            newPassengers.add(passenger);
        }
        this.passengers = ImmutableList.copyOf(newPassengers);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void removePassenger(final Entity passenger) {
        if (passenger.getVehicle() == this) {
            throw new IllegalStateException("Use x.stopRiding(y), not y.removePassenger(x)");
        }
        if (this.passengers.size() == 1 && this.passengers.get(0) == passenger) {
            this.passengers = ImmutableList.of();
        } else {
            this.passengers = (ImmutableList) this.passengers.stream().filter(p -> {
                return p != passenger;
            }).collect(ImmutableList.toImmutableList());
        }
        passenger.boardingCooldown = 60;
    }

    protected boolean canAddPassenger(final Entity passenger) {
        return this.passengers.isEmpty();
    }

    protected boolean couldAcceptPassenger() {
        return true;
    }

    public final boolean isInterpolating() {
        return this.interpolationHandler.hasActiveInterpolation();
    }

    public final void moveOrInterpolateTo(final PositionPath position, final float yRot, final float xRot) {
        moveOrInterpolateTo(position, yRot, xRot, true);
    }

    public final void moveOrInterpolateTo(final Vec3 position, final float yRot, final float xRot) {
        moveOrInterpolateTo(PositionPath.of(position), yRot, xRot, true);
    }

    public final void moveOrInterpolateTo(final float yRot, final float xRot) {
        moveOrInterpolateTo(null, yRot, xRot, true);
    }

    public final void moveOrInterpolateTo(final PositionPath position) {
        moveOrInterpolateTo(position, 0.0f, 0.0f, false);
    }

    public final void moveOrInterpolateTo(final PositionPath position, final float yRot, final float xRot, final boolean hasRotation) {
        if (this.interpolationHandler.interpolateTo(position, yRot, xRot, hasRotation)) {
            return;
        }
        if (position != null) {
            setPos(position.endPosition());
        }
        if (hasRotation) {
            setRot(yRot, xRot);
        }
    }

    public void onInterpolationStart(final InterpolationHandler interpolation) {
    }

    protected InterpolationHandler createInterpolationHandler() {
        return InterpolationHandler.NO_OP;
    }

    public final InterpolationHandler getInterpolation() {
        return this.interpolationHandler;
    }

    public void lerpHeadTo(final float yRot) {
        setYHeadRot(yRot);
    }

    public float getPickRadius() {
        return 0.0f;
    }

    public Vec3 getLookAngle() {
        return calculateViewVector(getXRot(), getYRot());
    }

    public Quaternionf getLookQuaternion() {
        return calculateViewQuaternion(getXRot(), getYRot());
    }

    public Vec3 getHeadLookAngle() {
        return calculateViewVector(getXRot(), getYHeadRot());
    }

    public Vec3 getHandHoldingItemAngle(final Item item) {
        if (this instanceof Player) {
            Player player = (Player) this;
            boolean itemOnlyInOffhand = player.getOffhandItem().is((ItemStack) item) && !player.getMainHandItem().is((ItemStack) item);
            HumanoidArm itemArm = itemOnlyInOffhand ? player.getMainArm().getOpposite() : player.getMainArm();
            return calculateViewVector(0.0f, getYRot() + (itemArm == HumanoidArm.RIGHT ? 80 : -80)).scale(0.5d);
        }
        return Vec3.ZERO;
    }

    public Vec2 getRotationVector() {
        return new Vec2(getXRot(), getYRot());
    }

    public Vec3 getForward() {
        return Vec3.directionFromRotation(getRotationVector());
    }

    public void setAsInsidePortal(final Portal portal, final BlockPos pos) {
        if (isOnPortalCooldown()) {
            setPortalCooldown();
        } else if (this.portalProcess == null || !this.portalProcess.isSamePortal(portal)) {
            this.portalProcess = new PortalProcessor(portal, pos.immutable());
        } else if (!this.portalProcess.isInsidePortalThisTick()) {
            this.portalProcess.updateEntryPosition(pos.immutable());
            this.portalProcess.setAsInsidePortalThisTick(true);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void handlePortal() {
        Level level = level();
        if (!(level instanceof ServerLevel)) {
            return;
        }
        ServerLevel level2 = (ServerLevel) level;
        processPortalCooldown();
        if (this.portalProcess == null) {
            return;
        }
        if (!this.portalProcess.processPortalTeleportation(level2, this, canUsePortal(false))) {
            if (this.portalProcess.hasExpired()) {
                this.portalProcess = null;
                return;
            }
            return;
        }
        ProfilerFiller profiler = Profiler.get();
        profiler.push("portal");
        setPortalCooldown();
        TeleportTransition teleportTransition = this.portalProcess.getPortalDestination(level2, this);
        if (teleportTransition != null) {
            teleportToPortalDestination(level2, teleportTransition);
        }
        profiler.pop();
    }

    public void teleportToPortalDestination(final ServerLevel level, final TeleportTransition teleportTransition) {
        ServerLevel newLevel = teleportTransition.newLevel();
        if (level.isAllowedToEnterPortal(newLevel)) {
            if (newLevel.dimension() == level.dimension() || canTeleport(level, newLevel)) {
                teleport(teleportTransition);
            }
        }
    }

    public int getDimensionChangingDelay() {
        Entity firstPassenger = getFirstPassenger();
        if (firstPassenger instanceof ServerPlayer) {
            return firstPassenger.getDimensionChangingDelay();
        }
        return 300;
    }

    public void lerpMotion(final Vec3 movement) {
        setDeltaMovement(movement);
    }

    public void handleDamageEvent(final DamageSource source) {
    }

    public void handleEntityEvent(final byte id) {
        switch (id) {
            case 53:
                HoneyBlock.showSlideParticles(this);
                return;
            default:
                return;
        }
    }

    public void animateHurt(final float direction) {
    }

    public boolean isOnFire() {
        boolean isClientSide = level() != null && level().isClientSide();
        return !fireImmune() && (this.remainingFireTicks > 0 || (isClientSide && getSharedFlag(0)));
    }

    public boolean isPassenger() {
        return getVehicle() != null;
    }

    public boolean isVehicle() {
        return !this.passengers.isEmpty();
    }

    public boolean dismountsUnderwater() {
        return is((TagKey) EntityTypeTags.DISMOUNTS_UNDERWATER);
    }

    public boolean canControlVehicle() {
        return !is((TagKey) EntityTypeTags.NON_CONTROLLING_RIDER);
    }

    public void setShiftKeyDown(final boolean shiftKeyDown) {
        setSharedFlag(1, shiftKeyDown);
    }

    public boolean isShiftKeyDown() {
        return getSharedFlag(1);
    }

    public boolean isSteppingCarefully() {
        return isShiftKeyDown();
    }

    public boolean isSuppressingBounce() {
        return isShiftKeyDown();
    }

    public boolean isDiscrete() {
        return isShiftKeyDown();
    }

    public boolean isDescending() {
        return isShiftKeyDown();
    }

    public boolean isCrouching() {
        return hasPose(Pose.CROUCHING);
    }

    public boolean isSprinting() {
        return getSharedFlag(3);
    }

    public void setSprinting(final boolean isSprinting) {
        setSharedFlag(3, isSprinting);
    }

    public boolean isSwimming() {
        return getSharedFlag(4);
    }

    public boolean isVisuallySwimming() {
        return hasPose(Pose.SWIMMING);
    }

    public boolean isVisuallyCrawling() {
        return isVisuallySwimming() && !isInSwimmableLiquid();
    }

    public void setSwimming(final boolean swimming) {
        setSharedFlag(4, swimming);
    }

    public final boolean hasGlowingTag() {
        return this.hasGlowingTag;
    }

    public final void setGlowingTag(final boolean value) {
        this.hasGlowingTag = value;
        setSharedFlag(6, isCurrentlyGlowing());
    }

    public boolean isCurrentlyGlowing() {
        if (level().isClientSide()) {
            return getSharedFlag(6);
        }
        return this.hasGlowingTag;
    }

    public boolean isInvisible() {
        return getSharedFlag(5);
    }

    public boolean isInvisibleTo(final Player player) {
        if (player.isSpectator()) {
            return false;
        }
        Team team = getTeam();
        if (team != null && player != null && player.getTeam() == team && team.canSeeFriendlyInvisibles()) {
            return false;
        }
        return isInvisible();
    }

    public boolean isOnRails() {
        return false;
    }

    public void updateDynamicGameEventListener(final BiConsumer<DynamicGameEventListener<?>, ServerLevel> action) {
    }

    public PlayerTeam getTeam() {
        return level().getScoreboard().getPlayersTeam(getScoreboardName());
    }

    public final boolean isAlliedTo(final Entity other) {
        if (other == null) {
            return false;
        }
        return this == other || considersEntityAsAlly(other) || other.considersEntityAsAlly(this);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean considersEntityAsAlly(final Entity other) {
        return isAlliedTo(other.getTeam());
    }

    public boolean isAlliedTo(final Team other) {
        if (getTeam() != null) {
            return getTeam().isAlliedTo(other);
        }
        return false;
    }

    public void setInvisible(final boolean invisible) {
        setSharedFlag(5, invisible);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean getSharedFlag(final int flag) {
        return (((Byte) this.entityData.get(DATA_SHARED_FLAGS_ID)).byteValue() & (1 << flag)) != 0;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void setSharedFlag(final int flag, final boolean value) {
        byte currentValue = ((Byte) this.entityData.get(DATA_SHARED_FLAGS_ID)).byteValue();
        if (value) {
            this.entityData.set(DATA_SHARED_FLAGS_ID, Byte.valueOf((byte) (currentValue | (1 << flag))));
        } else {
            this.entityData.set(DATA_SHARED_FLAGS_ID, Byte.valueOf((byte) (currentValue & ((1 << flag) ^ (-1)))));
        }
    }

    public int getMaxAirSupply() {
        return 300;
    }

    public int getAirSupply() {
        return ((Integer) this.entityData.get(DATA_AIR_SUPPLY_ID)).intValue();
    }

    public void setAirSupply(final int supply) {
        this.entityData.set(DATA_AIR_SUPPLY_ID, Integer.valueOf(supply));
    }

    public void clearFreeze() {
        setTicksFrozen(0);
    }

    public int getTicksFrozen() {
        return ((Integer) this.entityData.get(DATA_TICKS_FROZEN)).intValue();
    }

    public void setTicksFrozen(final int ticks) {
        this.entityData.set(DATA_TICKS_FROZEN, Integer.valueOf(ticks));
    }

    public void freezeForTicks(final int numberOfTicks) {
        if (canFreeze()) {
            setTicksFrozen(Math.min(getTicksRequiredToFreeze(), getTicksFrozen() + numberOfTicks));
        }
    }

    public float getPercentFrozen() {
        int ticksToFreeze = getTicksRequiredToFreeze();
        return Math.min(getTicksFrozen(), ticksToFreeze) / ticksToFreeze;
    }

    public boolean isFullyFrozen() {
        return getTicksFrozen() >= getTicksRequiredToFreeze();
    }

    public int getTicksRequiredToFreeze() {
        return 140;
    }

    public void thunderHit(final ServerLevel level, final LightningBolt lightningBolt) {
        setRemainingFireTicks(this.remainingFireTicks + 1);
        if (this.remainingFireTicks == 0) {
            igniteForSeconds(8.0f);
        }
        hurtServer(level, damageSources().lightningBolt(), 5.0f);
    }

    public void onAboveBubbleColumn(final boolean dragDown, final BlockPos pos) {
        handleOnAboveBubbleColumn(this, dragDown, pos);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static void handleOnAboveBubbleColumn(final Entity entity, final boolean dragDown, final BlockPos pos) {
        double yd;
        if (entity.canSimulateMovement()) {
            Vec3 movement = entity.getDeltaMovement();
            if (dragDown) {
                yd = Math.max(-0.9d, movement.y - 0.03d);
            } else {
                yd = Math.min(1.8d, movement.y + 0.1d);
            }
            entity.setDeltaMovement(movement.x, yd, movement.z);
        }
        sendBubbleColumnParticles(entity.level, pos);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static void sendBubbleColumnParticles(final Level level, final BlockPos pos) {
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) level;
            RandomSource random = level.getRandom();
            for (int i = 0; i < 2; i++) {
                serverLevel.sendParticles(ParticleTypes.SPLASH, pos.getX() + random.nextDouble(), pos.getY() + 1, pos.getZ() + random.nextDouble(), 1, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 1.0d);
                serverLevel.sendParticles(ParticleTypes.BUBBLE, pos.getX() + random.nextDouble(), pos.getY() + 1, pos.getZ() + random.nextDouble(), 1, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.01d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.2d);
            }
        }
    }

    public void onInsideBubbleColumn(final boolean dragDown) {
        handleOnInsideBubbleColumn(this, dragDown);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static void handleOnInsideBubbleColumn(final Entity entity, final boolean dragDown) {
        double yd;
        if (entity.canSimulateMovement()) {
            Vec3 movement = entity.getDeltaMovement();
            if (dragDown) {
                yd = Math.max(-0.3d, movement.y - 0.03d);
            } else {
                yd = Math.min(0.7d, movement.y + 0.06d);
            }
            entity.setDeltaMovement(movement.x, yd, movement.z);
        }
        entity.resetFallDistance();
    }

    public boolean killedEntity(final ServerLevel level, final LivingEntity entity, final DamageSource source) {
        return true;
    }

    public boolean projectileReceivesSideEffectsOnHit(final boolean wasHurt) {
        return true;
    }

    public void checkFallDistanceAccumulation() {
        if (getDeltaMovement().y() > -0.5d && this.fallDistance > 1.0d) {
            this.fallDistance = 1.0d;
        }
    }

    public void resetFallDistance() {
        this.fallDistance = RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void moveTowardsClosestSpace(final double x, final double y, final double z) {
        Direction[] directionArr;
        BlockPos pos = BlockPos.containing(x, y, z);
        Vec3 delta = new Vec3(x - pos.getX(), y - pos.getY(), z - pos.getZ());
        BlockPos.MutableBlockPos neighborPos = new BlockPos.MutableBlockPos();
        Direction closestDirection = Direction.UP;
        double closest = Double.MAX_VALUE;
        for (Direction direction : new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.UP}) {
            neighborPos.setWithOffset(pos, direction);
            if (!level().getBlockState(neighborPos).isCollisionShapeFullBlock(level(), neighborPos)) {
                double d = delta.get(direction.getAxis());
                double orientedDelta = direction.getAxisDirection() == Direction.AxisDirection.POSITIVE ? 1.0d - d : d;
                if (orientedDelta < closest) {
                    closest = orientedDelta;
                    closestDirection = direction;
                }
            }
        }
        float speed = (this.random.nextFloat() * 0.2f) + 0.1f;
        float step = closestDirection.getAxisDirection().getStep();
        Vec3 scaledMovement = getDeltaMovement().scale(0.75d);
        if (closestDirection.getAxis() == Direction.Axis.X) {
            setDeltaMovement(step * speed, scaledMovement.y, scaledMovement.z);
        } else if (closestDirection.getAxis() == Direction.Axis.Y) {
            setDeltaMovement(scaledMovement.x, step * speed, scaledMovement.z);
        } else if (closestDirection.getAxis() == Direction.Axis.Z) {
            setDeltaMovement(scaledMovement.x, scaledMovement.y, step * speed);
        }
    }

    public void makeStuckInBlock(final BlockState blockState, final Vec3 speedMultiplier) {
        resetFallDistance();
        this.stuckSpeedMultiplier = speedMultiplier;
    }

    private static Component removeAction(final Component component) {
        MutableComponent result = component.plainCopy().setStyle(component.getStyle().withClickEvent(null));
        for (Component s : component.getSiblings()) {
            result.append(removeAction(s));
        }
        return result;
    }

    @Override // net.minecraft.world.Nameable
    public Component getName() {
        Component customName = getCustomName();
        if (customName != null) {
            return removeAction(customName);
        }
        return getTypeName();
    }

    protected Component getTypeName() {
        return this.type.getDescription();
    }

    public float getYHeadRot() {
        return 0.0f;
    }

    public void setYHeadRot(final float yHeadRot) {
    }

    public void setYBodyRot(final float yBodyRot) {
    }

    public boolean isAttackable() {
        return true;
    }

    public boolean skipAttackInteraction(final Entity source) {
        return false;
    }

    public String toString() {
        String levelId = level() == null ? "~NULL~" : level().toString();
        return this.removalReason != null ? String.format(Locale.ROOT, "%s['%s'/%d, l='%s', x=%.2f, y=%.2f, z=%.2f, removed=%s]", getClass().getSimpleName(), getPlainTextName(), Integer.valueOf(this.id), levelId, Double.valueOf(getX()), Double.valueOf(getY()), Double.valueOf(getZ()), this.removalReason) : String.format(Locale.ROOT, "%s['%s'/%d, l='%s', x=%.2f, y=%.2f, z=%.2f]", getClass().getSimpleName(), getPlainTextName(), Integer.valueOf(this.id), levelId, Double.valueOf(getX()), Double.valueOf(getY()), Double.valueOf(getZ()));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public final boolean isInvulnerableToBase(final DamageSource source) {
        return isRemoved() || !(!isInvulnerable() || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || source.isCreativePlayer()) || ((source.is(DamageTypeTags.IS_FIRE) && fireImmune()) || (source.is(DamageTypeTags.IS_FALL) && is((TagKey) EntityTypeTags.FALL_DAMAGE_IMMUNE)));
    }

    public boolean isInvulnerable() {
        return isPermanentlyInvulnerable() || isTemporarilyInvulnerable();
    }

    public boolean isPermanentlyInvulnerable() {
        return this.permanentlyInvulnerable;
    }

    public boolean isTemporarilyInvulnerable() {
        return this.invulnerableTime > 0;
    }

    public boolean isInvulnerableToPiercingWeapon() {
        return isInvulnerable();
    }

    public void setPermanentlyInvulnerable(final boolean permanentlyInvulnerable) {
        this.permanentlyInvulnerable = permanentlyInvulnerable;
    }

    public void copyPosition(final Entity target) {
        snapTo(target.getX(), target.getY(), target.getZ(), target.getYRot(), target.getXRot());
    }

    public void restoreFrom(final Entity oldEntity) {
        ProblemReporter.ScopedCollector reporter = new ProblemReporter.ScopedCollector(problemPath(), LOGGER);
        try {
            TagValueOutput entityData = TagValueOutput.createWithContext(reporter, oldEntity.registryAccess());
            oldEntity.saveWithoutId(entityData);
            load(TagValueInput.create(reporter, registryAccess(), entityData.buildResult()));
            reporter.close();
            this.portalCooldown = oldEntity.portalCooldown;
            this.portalProcess = oldEntity.portalProcess;
        } catch (Throwable th) {
            try {
                reporter.close();
            } catch (Throwable th2) {
                th.addSuppressed(th2);
            }
            throw th;
        }
    }

    public Entity teleport(final TeleportTransition transition) {
        Level level = level();
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) level;
            if (isRemoved()) {
                return null;
            }
            ServerLevel newLevel = transition.newLevel();
            boolean otherDimension = newLevel.dimension() != serverLevel.dimension();
            if (!transition.asPassenger()) {
                stopRiding();
            }
            if (otherDimension) {
                return teleportCrossDimension(serverLevel, newLevel, transition);
            }
            return teleportSameDimension(serverLevel, transition);
        }
        return null;
    }

    private Entity teleportSameDimension(final ServerLevel level, final TeleportTransition transition) {
        for (Entity passenger : getPassengers()) {
            passenger.teleport(calculatePassengerTransition(transition, passenger));
        }
        ProfilerFiller profiler = Profiler.get();
        profiler.push("teleportSameDimension");
        teleportSetPosition(PositionMoveRotation.of(transition), transition.relatives());
        if (!transition.asPassenger()) {
            sendTeleportTransitionToPlayers(level, transition);
        }
        transition.postTeleportTransition().onTransition(this);
        profiler.pop();
        return this;
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r0v12, types: [net.minecraft.world.entity.Entity] */
    private Entity teleportCrossDimension(final ServerLevel oldLevel, final ServerLevel newLevel, final TeleportTransition transition) {
        List<Entity> oldPassengers = getPassengers();
        List<Entity> newPassengers = new ArrayList<>(oldPassengers.size());
        ejectPassengers();
        for (Entity passenger : oldPassengers) {
            Entity newPassenger = passenger.teleport(calculatePassengerTransition(transition, passenger));
            if (newPassenger != null) {
                newPassengers.add(newPassenger);
            }
        }
        ProfilerFiller profiler = Profiler.get();
        profiler.push("teleportCrossDimension");
        ?? create = getType().create(newLevel, EntitySpawnReason.DIMENSION_TRAVEL);
        if (create == 0) {
            profiler.pop();
            return null;
        }
        create.restoreFrom(this);
        removeAfterChangingDimensions();
        create.teleportSetPosition(PositionMoveRotation.of(this), PositionMoveRotation.of(transition), transition.relatives());
        newLevel.addDuringTeleport(create);
        for (Entity newPassenger2 : newPassengers) {
            newPassenger2.startRiding(create, true, false);
        }
        newLevel.resetEmptyTime();
        transition.postTeleportTransition().onTransition(create);
        teleportSpectators(transition, oldLevel);
        profiler.pop();
        return create;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void teleportSpectators(final TeleportTransition transition, final ServerLevel oldLevel) {
        List<ServerPlayer> players = List.copyOf(oldLevel.players());
        for (ServerPlayer serverPlayer : players) {
            if (serverPlayer.getCamera() == this) {
                serverPlayer.teleport(transition);
                serverPlayer.setCamera(null);
            }
        }
    }

    private TeleportTransition calculatePassengerTransition(final TeleportTransition transition, final Entity passenger) {
        float passengerYRot = transition.yRot() + (transition.relatives().contains(Relative.Y_ROT) ? 0.0f : passenger.getYRot() - getYRot());
        float passengerXRot = transition.xRot() + (transition.relatives().contains(Relative.X_ROT) ? 0.0f : passenger.getXRot() - getXRot());
        Vec3 passengerOffset = passenger.position().subtract(position());
        Vec3 passengerPos = transition.position().add(transition.relatives().contains(Relative.X) ? RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE : passengerOffset.x(), transition.relatives().contains(Relative.Y) ? RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE : passengerOffset.y(), transition.relatives().contains(Relative.Z) ? RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE : passengerOffset.z());
        return transition.withPosition(passengerPos).withRotation(passengerYRot, passengerXRot).transitionAsPassenger();
    }

    private void sendTeleportTransitionToPlayers(final ServerLevel serverLevel, final TeleportTransition transition) {
        Entity controller = getControllingPassenger();
        List<Entity> passengers = getIndirectPassengersStream().toList();
        for (Entity passenger : passengers) {
            if (passenger instanceof ServerPlayer) {
                ServerPlayer player = (ServerPlayer) passenger;
                if (controller != null && player.getId() == controller.getId()) {
                    player.connection.send(ClientboundTeleportEntityPacket.teleport(getId(), PositionMoveRotation.of(transition), transition.relatives(), this.onGround));
                } else {
                    player.connection.send(ClientboundTeleportEntityPacket.teleport(getId(), PositionMoveRotation.of(this), Set.of(), this.onGround));
                }
            }
        }
        if (!this.type.hasUpdateInterval() || getMoveSimulationType() == MoveSimulationType.SERVER_AND_CLIENT) {
            serverLevel.getChunkSource().sendToTrackingPlayersFiltered(this, ClientboundTeleportEntityPacket.teleport(getId(), PositionMoveRotation.of(this), Set.of(), this.onGround), player2 -> {
                return !passengers.contains(player2);
            });
        }
    }

    public void teleportSetPosition(final PositionMoveRotation destination, final Set<Relative> relatives) {
        teleportSetPosition(PositionMoveRotation.of(this), destination, relatives);
    }

    public void teleportSetPosition(final PositionMoveRotation currentValues, final PositionMoveRotation destination, final Set<Relative> relatives) {
        PositionMoveRotation absoluteDestination = PositionMoveRotation.calculateAbsolute(currentValues, destination, relatives);
        setPosRaw(absoluteDestination.position().x, absoluteDestination.position().y, absoluteDestination.position().z);
        setYRot(absoluteDestination.yRot());
        setYHeadRot(absoluteDestination.yRot());
        setXRot(absoluteDestination.xRot());
        reapplyPosition();
        setOldPosAndRot();
        setDeltaMovement(absoluteDestination.deltaMovement());
        clearMovementThisTick();
    }

    public void forceSetRotation(final float yRot, final boolean relativeY, final float xRot, final boolean relativeX) {
        Set<Relative> relatives = Relative.rotation(relativeY, relativeX);
        PositionMoveRotation currentValues = PositionMoveRotation.of(this);
        PositionMoveRotation destination = currentValues.withRotation(yRot, xRot);
        PositionMoveRotation absoluteDestination = PositionMoveRotation.calculateAbsolute(currentValues, destination, relatives);
        setYRot(absoluteDestination.yRot());
        setYHeadRot(absoluteDestination.yRot());
        setXRot(absoluteDestination.xRot());
        setOldRot();
    }

    public void placePortalTicket(final BlockPos ticketPosition) {
        Level level = level();
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) level;
            serverLevel.getChunkSource().addTicketWithRadius(TicketType.PORTAL, ChunkPos.containing(ticketPosition), 3);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void removeAfterChangingDimensions() {
        setRemoved(RemovalReason.CHANGED_DIMENSION);
        if (this instanceof Leashable) {
            Leashable leashable = (Leashable) this;
            leashable.removeLeash();
        }
        if (this instanceof WaypointTransmitter) {
            WaypointTransmitter waypoint = (WaypointTransmitter) this;
            Level level = this.level;
            if (level instanceof ServerLevel) {
                ServerLevel serverLevel = (ServerLevel) level;
                serverLevel.getWaypointManager().untrackWaypoint(waypoint);
            }
        }
    }

    public Vec3 getRelativePortalPosition(final Direction.Axis axis, final BlockUtil.FoundRectangle portalArea) {
        return PortalShape.getRelativePosition(portalArea, axis, position(), getDimensions(getPose()));
    }

    public boolean canUsePortal(final boolean ignorePassenger) {
        return (ignorePassenger || !isPassenger()) && isAlive();
    }

    public boolean canTeleport(final Level from, final Level to) {
        if (from.dimension() == Level.END && to.dimension() == Level.OVERWORLD) {
            for (Entity passenger : getPassengers()) {
                if (passenger instanceof ServerPlayer) {
                    ServerPlayer player = (ServerPlayer) passenger;
                    if (!player.seenCredits) {
                        return false;
                    }
                }
            }
            return true;
        }
        return true;
    }

    public float getBlockExplosionResistance(final Explosion explosion, final BlockGetter level, final BlockPos pos, final BlockState block, final FluidState fluid, final float resistance) {
        return resistance;
    }

    public boolean shouldBlockExplode(final Explosion explosion, final BlockGetter level, final BlockPos pos, final BlockState state, final float power) {
        return true;
    }

    public int getMaxFallDistance() {
        return 3;
    }

    public boolean isIgnoringBlockTriggers() {
        return false;
    }

    public void fillCrashReportCategory(final CrashReportCategory category) {
        category.setDetail("Entity Type", () -> {
            return typeHolder().getRegisteredName() + " (" + getClass().getCanonicalName() + ")";
        });
        category.setDetail("Entity ID", Integer.valueOf(this.id));
        category.setDetail("Entity Name", () -> {
            return getPlainTextName();
        });
        category.setDetail("Entity's Exact location", String.format(Locale.ROOT, "%.2f, %.2f, %.2f", Double.valueOf(getX()), Double.valueOf(getY()), Double.valueOf(getZ())));
        category.setDetail("Entity's Block location", CrashReportUtil.formatLocation((LevelHeightAccessor) level(), Mth.floor(getX()), Mth.floor(getY()), Mth.floor(getZ())));
        Vec3 movement = getDeltaMovement();
        category.setDetail("Entity's Momentum", String.format(Locale.ROOT, "%.2f, %.2f, %.2f", Double.valueOf(movement.x), Double.valueOf(movement.y), Double.valueOf(movement.z)));
        category.setDetail("Entity's Passengers", () -> {
            return getPassengers().toString();
        });
        category.setDetail("Entity's Vehicle", () -> {
            return String.valueOf(getVehicle());
        });
    }

    public boolean displayFireAnimation() {
        return isOnFire() && !isSpectator();
    }

    public void setUUID(final UUID uuid) {
        this.uuid = uuid;
        this.stringUUID = this.uuid.toString();
    }

    @Override // net.minecraft.world.level.entity.UniquelyIdentifyable
    public UUID getUUID() {
        return this.uuid;
    }

    public String getStringUUID() {
        return this.stringUUID;
    }

    @Override // net.minecraft.world.scores.ScoreHolder
    public String getScoreboardName() {
        return this.stringUUID;
    }

    public boolean isPushedByFluid() {
        return true;
    }

    public boolean isPushedByExplosions() {
        return !isPassenger();
    }

    public static double getViewScale() {
        return viewScale;
    }

    public static void setViewScale(final double viewScale2) {
        viewScale = viewScale2;
    }

    @Override // net.minecraft.world.Nameable, net.minecraft.world.scores.ScoreHolder
    public Component getDisplayName() {
        return PlayerTeam.formatNameForTeam(getTeam(), getName()).withStyle(s -> {
            return s.withHoverEvent(createHoverEvent()).withInsertion(getStringUUID());
        });
    }

    public void setCustomName(final Component name) {
        this.entityData.set(DATA_CUSTOM_NAME, Optional.ofNullable(name));
    }

    @Override // net.minecraft.world.Nameable
    public Component getCustomName() {
        return (Component) ((Optional) this.entityData.get(DATA_CUSTOM_NAME)).orElse(null);
    }

    @Override // net.minecraft.world.Nameable
    public boolean hasCustomName() {
        return ((Optional) this.entityData.get(DATA_CUSTOM_NAME)).isPresent();
    }

    public void setCustomNameVisible(final boolean visible) {
        this.entityData.set(DATA_CUSTOM_NAME_VISIBLE, Boolean.valueOf(visible));
    }

    public boolean isCustomNameVisible() {
        return ((Boolean) this.entityData.get(DATA_CUSTOM_NAME_VISIBLE)).booleanValue();
    }

    public Component belowNameDisplay() {
        ReadOnlyScoreInfo score;
        Scoreboard scoreboard = level().getScoreboard();
        Objective objective = scoreboard.getDisplayObjective(DisplaySlot.BELOW_NAME);
        if (objective != null && (score = scoreboard.getPlayerScoreInfo(this, objective)) != null) {
            Component formattedValue = score.formatValue(objective.numberFormatOrDefault(StyledFormat.NO_STYLE));
            return Component.empty().append(formattedValue).append(CommonComponents.SPACE).append(objective.getDisplayName());
        }
        return null;
    }

    public boolean teleportTo(final ServerLevel level, final double x, final double y, final double z, final Set<Relative> relatives, final float newYRot, final float newXRot, final boolean resetCamera) {
        Entity newEntity = teleport(new TeleportTransition(level, new Vec3(x, y, z), Vec3.ZERO, newYRot, newXRot, relatives, TeleportTransition.DO_NOTHING));
        return newEntity != null;
    }

    public void dismountTo(final double x, final double y, final double z) {
        teleportTo(x, y, z);
    }

    public void teleportTo(final double x, final double y, final double z) {
        if (!(level() instanceof ServerLevel)) {
            return;
        }
        snapTo(x, y, z, getYRot(), getXRot());
        teleportPassengers();
    }

    private void teleportPassengers() {
        getSelfAndPassengers().forEach(entity -> {
            UnmodifiableIterator it = entity.passengers.iterator();
            while (it.hasNext()) {
                Entity passenger = (Entity) it.next();
                entity.positionRider(passenger, (v0, v1, v2, v3) -> {
                    v0.snapTo(v1, v2, v3);
                });
            }
        });
    }

    public void teleportRelative(final double dx, final double dy, final double dz) {
        teleportTo(getX() + dx, getY() + dy, getZ() + dz);
    }

    public boolean shouldShowName() {
        return isCustomNameVisible();
    }

    @Override // net.minecraft.network.syncher.SyncedDataHolder
    public void onSyncedDataUpdated(final List<SynchedEntityData.DataValue<?>> updatedItems) {
    }

    public void onSyncedDataUpdated(final EntityDataAccessor<?> accessor) {
        if (DATA_POSE.equals(accessor)) {
            refreshDimensions();
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Deprecated
    public void fixupDimensions() {
        Pose pose = getPose();
        EntityDimensions newDim = getDimensions(pose);
        this.dimensions = newDim;
        this.eyeHeight = newDim.eyeHeight();
    }

    public void refreshDimensions() {
        EntityDimensions oldDim = this.dimensions;
        Pose pose = getPose();
        EntityDimensions newDim = getDimensions(pose);
        this.dimensions = newDim;
        this.eyeHeight = newDim.eyeHeight();
        reapplyPosition();
        boolean isSmall = newDim.width() <= 4.0f && newDim.height() <= 4.0f;
        if (this.level.isClientSide() || this.firstTick || this.noPhysics || !isSmall) {
            return;
        }
        if ((newDim.width() > oldDim.width() || newDim.height() > oldDim.height()) && !(this instanceof Player)) {
            fudgePositionAfterSizeChange(oldDim);
        }
    }

    public boolean fudgePositionAfterSizeChange(final EntityDimensions previousDimensions) {
        EntityDimensions newDimensions = getDimensions(getPose());
        Vec3 oldCenter = position().add(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, previousDimensions.height() / 2.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
        double widthDelta = Math.max(0.0f, newDimensions.width() - previousDimensions.width()) + 1.0E-6d;
        double heightDelta = Math.max(0.0f, newDimensions.height() - previousDimensions.height()) + 1.0E-6d;
        VoxelShape allowedCenters = Shapes.create(AABB.ofSize(oldCenter, widthDelta, heightDelta, widthDelta));
        Optional<Vec3> freePosition = this.level.findFreePosition(this, allowedCenters, oldCenter, newDimensions.width(), newDimensions.height(), newDimensions.width());
        if (freePosition.isPresent()) {
            setPos(freePosition.get().add(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, (-newDimensions.height()) / 2.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE));
            return true;
        } else if (newDimensions.width() > previousDimensions.width() && newDimensions.height() > previousDimensions.height()) {
            VoxelShape allowedCentersIgnoringY = Shapes.create(AABB.ofSize(oldCenter, widthDelta, 1.0E-6d, widthDelta));
            Optional<Vec3> freePositionIgnoreVertical = this.level.findFreePosition(this, allowedCentersIgnoringY, oldCenter, newDimensions.width(), previousDimensions.height(), newDimensions.width());
            if (freePositionIgnoreVertical.isPresent()) {
                setPos(freePositionIgnoreVertical.get().add(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, ((-previousDimensions.height()) / 2.0d) + 1.0E-6d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE));
                return true;
            }
            return false;
        } else {
            return false;
        }
    }

    public Direction getDirection() {
        return Direction.fromYRot(getYRot());
    }

    public Direction getMotionDirection() {
        return getDirection();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public HoverEvent createHoverEvent() {
        return new HoverEvent.ShowEntity(new HoverEvent.EntityTooltipInfo(getType(), getUUID(), getName()));
    }

    public boolean broadcastToPlayer(final ServerPlayer player) {
        return true;
    }

    @Override // net.minecraft.world.level.entity.EntityAccess
    public final AABB getBoundingBox() {
        return this.bb;
    }

    public AABB getInterpolatedBoundingBox(final float partialTicks) {
        if (this.xOld == getX() && this.yOld == getY() && this.zOld == getZ()) {
            return this.bb;
        }
        return this.bb.move(Mth.lerp(partialTicks, this.xOld, getX()) - getX(), Mth.lerp(partialTicks, this.yOld, getY()) - getY(), Mth.lerp(partialTicks, this.zOld, getZ()) - getZ());
    }

    public final void setBoundingBox(final AABB bb) {
        this.bb = bb;
    }

    public final float getEyeHeight(final Pose pose) {
        return getDimensions(pose).eyeHeight();
    }

    public final float getEyeHeight() {
        return this.eyeHeight;
    }

    public SlotAccess getSlot(final int slot) {
        return null;
    }

    public boolean ignoreExplosion(final Explosion explosion) {
        return false;
    }

    public void startSeenByPlayer(final ServerPlayer player) {
    }

    public void stopSeenByPlayer(final ServerPlayer player) {
    }

    public float rotate(final Rotation rotation) {
        float angle = Mth.wrapDegrees(getYRot());
        switch (rotation) {
            case CLOCKWISE_180:
                return angle + 180.0f;
            case COUNTERCLOCKWISE_90:
                return angle + 270.0f;
            case CLOCKWISE_90:
                return angle + 90.0f;
            default:
                return angle;
        }
    }

    public float mirror(final Mirror mirror) {
        float angle = Mth.wrapDegrees(getYRot());
        switch (mirror) {
            case FRONT_BACK:
                return -angle;
            case LEFT_RIGHT:
                return 180.0f - angle;
            default:
                return angle;
        }
    }

    public ProjectileDeflection deflection(final Projectile projectile) {
        return is((TagKey) EntityTypeTags.DEFLECTS_PROJECTILES) ? ProjectileDeflection.REVERSE : ProjectileDeflection.NONE;
    }

    public LivingEntity getControllingPassenger() {
        return null;
    }

    public final boolean hasControllingPassenger() {
        return getControllingPassenger() != null;
    }

    public final List<Entity> getPassengers() {
        return this.passengers;
    }

    public Entity getFirstPassenger() {
        if (this.passengers.isEmpty()) {
            return null;
        }
        return (Entity) this.passengers.get(0);
    }

    public boolean hasPassenger(final Entity entity) {
        return this.passengers.contains(entity);
    }

    public boolean hasPassenger(final Predicate<Entity> test) {
        UnmodifiableIterator it = this.passengers.iterator();
        while (it.hasNext()) {
            Entity passenger = (Entity) it.next();
            if (test.test(passenger)) {
                return true;
            }
        }
        return false;
    }

    private Stream<Entity> getIndirectPassengersStream() {
        return this.passengers.stream().flatMap((v0) -> {
            return v0.getSelfAndPassengers();
        });
    }

    @Override // net.minecraft.world.level.entity.EntityAccess
    public Stream<Entity> getSelfAndPassengers() {
        return Stream.concat(Stream.of(this), getIndirectPassengersStream());
    }

    @Override // net.minecraft.world.level.entity.EntityAccess
    public Stream<Entity> getPassengersAndSelf() {
        return Stream.concat(this.passengers.stream().flatMap((v0) -> {
            return v0.getPassengersAndSelf();
        }), Stream.of(this));
    }

    public Iterable<Entity> getIndirectPassengers() {
        return () -> {
            return getIndirectPassengersStream().iterator();
        };
    }

    public int countPlayerPassengers() {
        return (int) getIndirectPassengersStream().filter(e -> {
            return e instanceof Player;
        }).count();
    }

    public boolean hasExactlyOnePlayerPassenger() {
        return countPlayerPassengers() == 1;
    }

    public boolean isPartOfSameEntityGraph(final Entity other) {
        return getGraphRoot() == other.getGraphRoot();
    }

    public Entity getGraphRoot() {
        return getRootVehicle();
    }

    public Entity getRootVehicle() {
        Entity entity = this;
        while (true) {
            Entity result = entity;
            if (result.isPassenger()) {
                entity = result.getVehicle();
            } else {
                return result;
            }
        }
    }

    public boolean isPassengerOfSameVehicle(final Entity other) {
        return getRootVehicle() == other.getRootVehicle();
    }

    public boolean hasIndirectPassenger(final Entity entity) {
        if (!entity.isPassenger()) {
            return false;
        }
        Entity ridden = entity.getVehicle();
        if (ridden == this) {
            return true;
        }
        return hasIndirectPassenger(ridden);
    }

    public final boolean isLocalInstanceAuthoritative() {
        if (this.level.isClientSide()) {
            return isLocalClientAuthoritative();
        }
        return !isClientAuthoritative();
    }

    protected boolean isLocalClientAuthoritative() {
        LivingEntity passenger = getControllingPassenger();
        return passenger != null && passenger.isLocalClientAuthoritative();
    }

    public boolean isClientAuthoritative() {
        LivingEntity passenger = getControllingPassenger();
        return passenger != null && passenger.isClientAuthoritative();
    }

    public Entity getControllingPassengerOrSelf() {
        LivingEntity passenger = getControllingPassenger();
        return passenger != null ? passenger : this;
    }

    public MoveSimulationType getMoveSimulationType() {
        return MoveSimulationType.AUTHORITATIVE_SIDE;
    }

    public final boolean canSimulateMovement() {
        switch (getMoveSimulationType()) {
            case SERVER_AND_CLIENT:
                return true;
            case AUTHORITATIVE_SIDE:
                return isLocalInstanceAuthoritative();
            case AUTHORITATIVE_SIDE_AND_SERVER:
                return !level().isClientSide() || isLocalClientAuthoritative();
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }

    public boolean isEffectiveAi() {
        return isLocalInstanceAuthoritative();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static Vec3 getCollisionHorizontalEscapeVector(final double colliderWidth, final double collidingWidth, final float directionDegrees) {
        double distance = ((colliderWidth + collidingWidth) + 9.999999747378752E-6d) / 2.0d;
        float directionX = -Mth.sin(directionDegrees * 0.017453292f);
        float directionZ = Mth.cos(directionDegrees * 0.017453292f);
        float scale = Math.max(Math.abs(directionX), Math.abs(directionZ));
        return new Vec3((directionX * distance) / scale, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, (directionZ * distance) / scale);
    }

    public Vec3 getDismountLocationForPassenger(final LivingEntity passenger) {
        return new Vec3(getX(), getBoundingBox().maxY, getZ());
    }

    public Entity getVehicle() {
        return this.vehicle;
    }

    public Entity getControlledVehicle() {
        if (this.vehicle == null || this.vehicle.getControllingPassenger() != this) {
            return null;
        }
        return this.vehicle;
    }

    public PushReaction getPistonPushReaction() {
        return PushReaction.PUSH_PULL;
    }

    public SoundSource getSoundSource() {
        return SoundSource.NEUTRAL;
    }

    protected int getFireImmuneTicks() {
        return 0;
    }

    public CommandSourceStack createCommandSourceStackForNameResolution(final ServerLevel level) {
        return new CommandSourceStack(CommandSource.NULL, position(), getRotationVector(), level, PermissionSet.NO_PERMISSIONS, level.getServer(), this);
    }

    public void lookAt(final EntityAnchorArgument.Anchor anchor, final Vec3 pos) {
        Vec3 from = anchor.apply(this);
        double xd = pos.x - from.x;
        double yd = pos.y - from.y;
        double zd = pos.z - from.z;
        double sd = Math.sqrt((xd * xd) + (zd * zd));
        setXRot(Mth.wrapDegrees((float) (-(Mth.atan2(yd, sd) * 57.2957763671875d))));
        setYRot(Mth.wrapDegrees(((float) (Mth.atan2(zd, xd) * 57.2957763671875d)) - 90.0f));
        setYHeadRot(getYRot());
        this.xRotO = getXRot();
        this.yRotO = getYRot();
    }

    public float getPreciseBodyRotation(final float partial) {
        return Mth.lerp(partial, this.yRotO, this.yRot);
    }

    public boolean touchingUnloadedChunk() {
        AABB box = getBoundingBox().inflate(1.0d);
        int x0 = Mth.floor(box.minX);
        int x1 = Mth.ceil(box.maxX);
        int z0 = Mth.floor(box.minZ);
        int z1 = Mth.ceil(box.maxZ);
        return !level().hasChunksAt(x0, z0, x1, z1);
    }

    public double getFluidHeight(final TagKey<Fluid> type) {
        return this.fluidInteraction.getFluidHeight(type);
    }

    public double getFluidJumpThreshold() {
        if (getEyeHeight() < 0.4d) {
            return RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
        }
        return 0.4d;
    }

    public final float getBbWidth() {
        return this.dimensions.width();
    }

    public final float getBbHeight() {
        return this.dimensions.height();
    }

    public Packet<ClientGamePacketListener> getAddEntityPacket(final ServerEntity serverEntity) {
        return new ClientboundAddEntityPacket(this, serverEntity);
    }

    public EntityDimensions getDimensions(final Pose pose) {
        return this.type.getDimensions();
    }

    public final EntityAttachments getAttachments() {
        return this.dimensions.attachments();
    }

    @Override // net.minecraft.world.entity.ItemOwner
    public Vec3 position() {
        return this.position;
    }

    public Vec3 trackingPosition() {
        return position();
    }

    @Override // net.minecraft.world.level.entity.EntityAccess
    public BlockPos blockPosition() {
        return this.blockPosition;
    }

    public BlockState getInBlockState() {
        if (this.inBlockState == null) {
            this.inBlockState = level().getBlockState(blockPosition());
        }
        return this.inBlockState;
    }

    public ChunkPos chunkPosition() {
        return this.chunkPosition;
    }

    public Vec3 getDeltaMovement() {
        return this.deltaMovement;
    }

    public void setDeltaMovement(final Vec3 deltaMovement) {
        if (deltaMovement.isFinite()) {
            this.deltaMovement = deltaMovement;
        }
    }

    public void addDeltaMovement(final Vec3 momentum) {
        if (momentum.isFinite()) {
            setDeltaMovement(getDeltaMovement().add(momentum));
        }
    }

    public void setDeltaMovement(final double xd, final double yd, final double zd) {
        setDeltaMovement(new Vec3(xd, yd, zd));
    }

    public void addDeltaMovement(final double xd, final double yd, final double zd) {
        addDeltaMovement(new Vec3(xd, yd, zd));
    }

    public final int getBlockX() {
        return this.blockPosition.getX();
    }

    public final double getX() {
        return this.position.x;
    }

    public double getX(final double progress) {
        return this.position.x + (getBbWidth() * progress);
    }

    public double getRandomX(final double spread) {
        return getX(((2.0d * this.random.nextDouble()) - 1.0d) * spread);
    }

    public final int getBlockY() {
        return this.blockPosition.getY();
    }

    public final double getY() {
        return this.position.y;
    }

    public double getY(final double progress) {
        return this.position.y + (getBbHeight() * progress);
    }

    public double getRandomY(final double spread) {
        return getY(((2.0d * this.random.nextDouble()) - 1.0d) * spread);
    }

    public double getRandomY() {
        return getY(this.random.nextDouble());
    }

    public double getEyeY() {
        return this.position.y + this.eyeHeight;
    }

    public final int getBlockZ() {
        return this.blockPosition.getZ();
    }

    public final double getZ() {
        return this.position.z;
    }

    public double getZ(final double progress) {
        return this.position.z + (getBbWidth() * progress);
    }

    public double getRandomZ(final double spread) {
        return getZ(((2.0d * this.random.nextDouble()) - 1.0d) * spread);
    }

    public final void setPosRaw(final double x, final double y, final double z) {
        if (this.position.x != x || this.position.y != y || this.position.z != z) {
            this.position = new Vec3(x, y, z);
            int fx = Mth.floor(x);
            int fy = Mth.floor(y);
            int fz = Mth.floor(z);
            if (fx != this.blockPosition.getX() || fy != this.blockPosition.getY() || fz != this.blockPosition.getZ()) {
                this.blockPosition = new BlockPos(fx, fy, fz);
                this.inBlockState = null;
                if (SectionPos.blockToSectionCoord(fx) != this.chunkPosition.x() || SectionPos.blockToSectionCoord(fz) != this.chunkPosition.z()) {
                    this.chunkPosition = ChunkPos.containing(this.blockPosition);
                }
            }
            this.levelCallback.onMove();
            if (this.firstTick) {
                return;
            }
            Level level = this.level;
            if (level instanceof ServerLevel) {
                ServerLevel serverLevel = (ServerLevel) level;
                if (!isRemoved()) {
                    if (this instanceof WaypointTransmitter) {
                        WaypointTransmitter waypoint = (WaypointTransmitter) this;
                        if (waypoint.isTransmittingWaypoint()) {
                            serverLevel.getWaypointManager().updateWaypoint(waypoint);
                        }
                    }
                    if (this instanceof ServerPlayer) {
                        ServerPlayer player = (ServerPlayer) this;
                        if (player.isReceivingWaypoints() && player.connection != null) {
                            serverLevel.getWaypointManager().updatePlayer(player);
                        }
                    }
                }
            }
        }
    }

    public void checkDespawn() {
    }

    public Vec3[] getQuadLeashHolderOffsets() {
        return Leashable.createQuadLeashOffsets(this, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.5d, 0.5d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
    }

    public boolean supportQuadLeashAsHolder() {
        return false;
    }

    public void notifyLeashHolder(final Leashable entity) {
    }

    public void notifyLeasheeRemoved(final Leashable entity) {
    }

    public Vec3 getRopeHoldPosition(final float partialTickTime) {
        return getPosition(partialTickTime).add(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, this.eyeHeight * 0.7d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
    }

    public void recreateFromPacket(final ClientboundAddEntityPacket packet) {
        int entityId = packet.getId();
        double x = packet.getX();
        double y = packet.getY();
        double z = packet.getZ();
        syncPacketPositionCodec(x, y, z);
        snapTo(x, y, z, packet.getYRot(), packet.getXRot());
        setId(entityId);
        setUUID(packet.getUUID());
        setDeltaMovement(packet.getMovement());
    }

    public ItemStack getPickResult() {
        return null;
    }

    public void setIsInPowderSnow(final boolean isInPowderSnow) {
        this.isInPowderSnow = isInPowderSnow;
    }

    public boolean canFreeze() {
        return (is((TagKey) EntityTypeTags.IMMUNE_TO_FREEZING) || isOnFire()) ? false : true;
    }

    public boolean isFreezing() {
        return getTicksFrozen() > 0;
    }

    public float getYRot() {
        return this.yRot;
    }

    public float getVisualRotationYInDegrees() {
        return getYRot();
    }

    public void setYRot(final float yRot) {
        if (!Float.isFinite(yRot)) {
            DevUtil.logAndPauseIfInIde("Invalid entity rotation: " + yRot + ", discarding.");
        } else {
            this.yRot = yRot;
        }
    }

    public float getXRot() {
        return this.xRot;
    }

    public void setXRot(final float xRot) {
        if (!Float.isFinite(xRot)) {
            DevUtil.logAndPauseIfInIde("Invalid entity rotation: " + xRot + ", discarding.");
        } else {
            this.xRot = Math.clamp(xRot % 360.0f, -90.0f, 90.0f);
        }
    }

    public PositionAndRotation storePositionAndRotation() {
        return PositionAndRotation.of(this.position, this.yRot, this.xRot);
    }

    public PositionAndRotation getClientPositionAndRotation() {
        return (PositionAndRotation) Objects.requireNonNullElseGet(this.interpolationHandler.target(), this::storePositionAndRotation);
    }

    public Vec3 getClientPosition() {
        PositionAndRotation target = this.interpolationHandler.target();
        return target != null ? target.position() : this.position;
    }

    public boolean canSprint() {
        return false;
    }

    public float maxUpStep() {
        return 0.0f;
    }

    public void onExplosionHit(final Entity explosionCausedBy) {
    }

    @Override // net.minecraft.world.level.entity.UniquelyIdentifyable
    public final boolean isRemoved() {
        return this.removalReason != null;
    }

    public RemovalReason getRemovalReason() {
        return this.removalReason;
    }

    @Override // net.minecraft.world.level.entity.EntityAccess
    public final void setRemoved(final RemovalReason reason) {
        if (this.removalReason == null) {
            this.removalReason = reason;
        }
        if (this.removalReason.shouldDestroy()) {
            stopRiding();
        }
        getPassengers().forEach((v0) -> {
            v0.stopRiding();
        });
        this.levelCallback.onRemove(reason);
        onRemoval(reason);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void unsetRemoved() {
        this.removalReason = null;
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/Entity$MovementEmission.class */
    public enum MovementEmission {
        NONE(false, false),
        SOUNDS(true, false),
        EVENTS(false, true),
        ALL(true, true);
        
        private final boolean sounds;
        private final boolean events;

        MovementEmission(final boolean sounds, final boolean events) {
            this.sounds = sounds;
            this.events = events;
        }

        public boolean emitsAnything() {
            return this.events || this.sounds;
        }

        public boolean emitsEvents() {
            return this.events;
        }

        public boolean emitsSounds() {
            return this.sounds;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/Entity$RemovalReason.class */
    public enum RemovalReason {
        KILLED(true, false),
        DISCARDED(true, false),
        UNLOADED_TO_CHUNK(false, true),
        UNLOADED_WITH_PLAYER(false, false),
        CHANGED_DIMENSION(false, false);
        
        private final boolean destroy;
        private final boolean save;

        RemovalReason(final boolean destroy, final boolean save) {
            this.destroy = destroy;
            this.save = save;
        }

        public boolean shouldDestroy() {
            return this.destroy;
        }

        public boolean shouldSave() {
            return this.save;
        }
    }

    @Override // net.minecraft.world.level.entity.EntityAccess
    public void setLevelCallback(final EntityInLevelCallback levelCallback) {
        this.levelCallback = levelCallback;
    }

    @Override // net.minecraft.world.level.entity.EntityAccess
    public boolean shouldBeSaved() {
        if ((this.removalReason == null || this.removalReason.shouldSave()) && !isPassenger()) {
            return (isVehicle() && hasExactlyOnePlayerPassenger()) ? false : true;
        }
        return false;
    }

    @Override // net.minecraft.world.level.entity.EntityAccess
    public boolean isAlwaysTicking() {
        return false;
    }

    public boolean mayInteract(final ServerLevel level, final BlockPos pos) {
        return true;
    }

    public boolean isFlyingVehicle() {
        return false;
    }

    public Level level() {
        return this.level;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void setLevel(final Level level) {
        this.level = level;
    }

    public DamageSources damageSources() {
        return level().damageSources();
    }

    public RegistryAccess registryAccess() {
        return level().registryAccess();
    }

    public RandomSource getRandom() {
        return this.random;
    }

    public void setSynchronizedRandomSeed(final RandomSource random) {
        random.setSeed(getUUID().getLeastSignificantBits() ^ level().getGameTime());
    }

    public Vec3 getKnownMovement() {
        LivingEntity controllingPassenger = getControllingPassenger();
        if (controllingPassenger instanceof Player) {
            Player controller = (Player) controllingPassenger;
            if (isAlive()) {
                return controller.getKnownMovement();
            }
        }
        return getDeltaMovement();
    }

    public Vec3 getKnownSpeed() {
        LivingEntity controllingPassenger = getControllingPassenger();
        if (controllingPassenger instanceof Player) {
            Player controller = (Player) controllingPassenger;
            if (isAlive()) {
                return controller.getKnownSpeed();
            }
        }
        return this.lastKnownSpeed;
    }

    public ItemStack getWeaponItem() {
        return null;
    }

    public Optional<ResourceKey<LootTable>> getLootTable() {
        return this.type.getDefaultLootTable();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void applyImplicitComponents(final DataComponentGetter components) {
        applyImplicitComponentIfPresent(components, DataComponents.CUSTOM_NAME);
        applyImplicitComponentIfPresent(components, DataComponents.CUSTOM_DATA);
    }

    public final void applyComponentsFromItemStack(final ItemStack stack) {
        applyImplicitComponents(stack.getComponents());
    }

    public <T> T get(final DataComponentType<? extends T> type) {
        if (type == DataComponents.CUSTOM_NAME) {
            return (T) castComponentValue(type, getCustomName());
        }
        if (type == DataComponents.CUSTOM_DATA) {
            return (T) castComponentValue(type, this.customData);
        }
        return (T) typeHolder().components().get(type);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Multi-variable type inference failed */
    @Contract("_,!null->!null;_,_->_")
    public static <T> T castComponentValue(final DataComponentType<T> type, final Object value) {
        return value;
    }

    public <T> void setComponent(final DataComponentType<T> type, final T value) {
        applyImplicitComponent(type, value);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public <T> boolean applyImplicitComponent(final DataComponentType<T> type, final T value) {
        if (type == DataComponents.CUSTOM_NAME) {
            setCustomName((Component) castComponentValue(DataComponents.CUSTOM_NAME, value));
            return true;
        } else if (type == DataComponents.CUSTOM_DATA) {
            this.customData = (CustomData) castComponentValue(DataComponents.CUSTOM_DATA, value);
            return true;
        } else {
            return false;
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Multi-variable type inference failed */
    public <T> boolean applyImplicitComponentIfPresent(final DataComponentGetter components, final DataComponentType<T> type) {
        Object obj = components.get(type);
        if (obj != null) {
            return applyImplicitComponent(type, obj);
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/world/entity/Entity$EntityPathElement.class */
    public static final class EntityPathElement extends Record implements ProblemReporter.PathElement {
        private final Entity entity;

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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.entity.Entity.EntityPathElement.toString():java.lang.String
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.entity.Entity.EntityPathElement.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.entity.Entity.EntityPathElement.hashCode():int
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.entity.Entity.EntityPathElement.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.world.entity.Entity.EntityPathElement.equals(java.lang.Object):boolean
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.entity.Entity.EntityPathElement.equals(java.lang.Object):boolean");
        }

        private EntityPathElement(Entity entity) {
            this.entity = entity;
        }

        public Entity entity() {
            return this.entity;
        }

        @Override // net.minecraft.util.ProblemReporter.PathElement
        public String get() {
            return this.entity.toString();
        }
    }

    public ProblemReporter.PathElement problemPath() {
        return new EntityPathElement(this);
    }

    @Override // net.minecraft.util.debug.DebugValueSource
    public void registerDebugValues(final ServerLevel level, final DebugValueSource.Registration registration) {
    }

    public AABB getFluidInteractionBox() {
        AABB box = getBoundingBox().deflate(0.001d);
        Entity vehicle = getVehicle();
        if (vehicle != null) {
            box = vehicle.modifyPassengerFluidInteractionBox(box);
        }
        return box;
    }

    public void setInvulnerableTime(final int invulnerableTime) {
        this.invulnerableTime = invulnerableTime;
    }

    public int getInvulnerableTime() {
        return this.invulnerableTime;
    }

    protected AABB modifyPassengerFluidInteractionBox(final AABB passengerBox) {
        return passengerBox;
    }
}
