package net.minecraft.world.level.block.entity;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ProblemReporter;
import net.minecraft.util.RandomSource;
import net.minecraft.util.VisibleForDebug;
import net.minecraft.util.debug.DebugHiveInfo;
import net.minecraft.util.debug.DebugSubscriptions;
import net.minecraft.util.debug.DebugValueSource;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityProcessor;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.bee.Bee;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.component.Bees;
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/world/level/block/entity/BeehiveBlockEntity.class */
public class BeehiveBlockEntity extends BlockEntity {
    private static final String TAG_FLOWER_POS = "flower_pos";
    private static final String BEES = "bees";
    public static final int MAX_OCCUPANTS = 3;
    private static final int MIN_TICKS_BEFORE_REENTERING_HIVE = 400;
    private static final int MIN_OCCUPATION_TICKS_NECTAR = 2400;
    public static final int MIN_OCCUPATION_TICKS_NECTARLESS = 600;
    private final List<BeeData> stored;
    private BlockPos savedFlowerPos;
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final List<String> IGNORED_BEE_TAGS = Arrays.asList(Entity.TAG_AIR, Mob.TAG_DROP_CHANCES, LivingEntity.TAG_EQUIPMENT, LivingEntity.TAG_BRAIN, Mob.TAG_CAN_PICK_UP_LOOT, LivingEntity.TAG_DEATH_TIME, Entity.TAG_FALL_DISTANCE, LivingEntity.TAG_FALL_FLYING, Entity.TAG_FIRE, LivingEntity.TAG_HURT_TIME, Mob.TAG_LEFT_HANDED, Entity.TAG_MOTION, Entity.TAG_NO_GRAVITY, Entity.TAG_ON_GROUND, Entity.TAG_PORTAL_COOLDOWN, Entity.TAG_POS, Entity.TAG_ROTATION, LivingEntity.TAG_SLEEPING_POS, Bee.TAG_CANNOT_ENTER_HIVE_TICKS, Bee.TAG_TICKS_SINCE_POLLINATION, Bee.TAG_CROPS_GROWN_SINCE_POLLINATION, Bee.TAG_HIVE_POS, Entity.TAG_PASSENGERS, Leashable.LEASH_TAG, Entity.TAG_UUID);

    /* loaded from: client (1).jar:net/minecraft/world/level/block/entity/BeehiveBlockEntity$BeeReleaseStatus.class */
    public enum BeeReleaseStatus {
        HONEY_DELIVERED,
        BEE_RELEASED,
        EMERGENCY
    }

    public BeehiveBlockEntity(final BlockPos worldPosition, final BlockState blockState) {
        super(BlockEntityTypes.BEEHIVE, worldPosition, blockState);
        this.stored = new ArrayList();
    }

    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public void setChanged() {
        if (isFireNearby()) {
            emptyAllLivingFromHive(null, this.level.getBlockState(getBlockPos()), BeeReleaseStatus.EMERGENCY);
        }
        super.setChanged();
    }

    public boolean isFireNearby() {
        if (this.level == null) {
            return false;
        }
        return this.level.findBlocksIn(this.worldPosition.offset(-1, -1, -1), this.worldPosition.offset(1, 1, 1)).filterState(state -> {
            return state.getBlock() instanceof FireBlock;
        }).anyMatched();
    }

    public boolean isEmpty() {
        return this.stored.isEmpty();
    }

    public boolean isFull() {
        return this.stored.size() == 3;
    }

    public void emptyAllLivingFromHive(final Player player, final BlockState state, final BeeReleaseStatus releaseReason) {
        List<Entity> releasedFromHive = releaseAllOccupants(state, releaseReason);
        if (player != null) {
            for (Entity released : releasedFromHive) {
                if (released instanceof Bee) {
                    Bee bee = (Bee) released;
                    if (player.position().distanceToSqr(released.position()) <= 16.0d) {
                        if (!isSedated()) {
                            bee.setTarget(player);
                        } else {
                            bee.setStayOutOfHiveCountdown(400);
                        }
                    }
                }
            }
        }
    }

    private List<Entity> releaseAllOccupants(final BlockState state, final BeeReleaseStatus releaseStatus) {
        List<Entity> spawned = new ArrayList<>();
        this.stored.removeIf(occupantEntry -> {
            return releaseOccupant(this.level, this.worldPosition, state, occupantEntry.toOccupant(), spawned, releaseStatus, this.savedFlowerPos);
        });
        if (!spawned.isEmpty()) {
            super.setChanged();
        }
        return spawned;
    }

    @VisibleForDebug
    public int getOccupantCount() {
        return this.stored.size();
    }

    public static int getHoneyLevel(final BlockState blockState) {
        return ((Integer) blockState.getValue(BeehiveBlock.HONEY_LEVEL)).intValue();
    }

    @VisibleForDebug
    public boolean isSedated() {
        return CampfireBlock.isSmokeyPos(this.level, getBlockPos());
    }

    public void addOccupant(final Bee bee) {
        if (this.stored.size() >= 3) {
            return;
        }
        bee.stopRiding();
        bee.ejectPassengers();
        bee.dropLeash();
        storeBee(Occupant.of(bee));
        if (this.level != null) {
            if (bee.hasSavedFlowerPos() && (!hasSavedFlowerPos() || this.level.getRandom().nextBoolean())) {
                this.savedFlowerPos = bee.getSavedFlowerPos();
            }
            BlockPos blockPos = getBlockPos();
            this.level.playSound((Entity) null, blockPos.getX(), blockPos.getY(), blockPos.getZ(), SoundEvents.BEEHIVE_ENTER, SoundSource.BLOCKS);
            this.level.gameEvent(GameEvent.BLOCK_CHANGE, blockPos, GameEvent.Context.of(bee, getBlockState()));
        }
        bee.discard();
        super.setChanged();
    }

    public void storeBee(final Occupant occupant) {
        this.stored.add(new BeeData(occupant));
    }

    private static boolean releaseOccupant(final Level level, final BlockPos blockPos, final BlockState state, final Occupant beeData, final List<Entity> spawned, final BeeReleaseStatus releaseStatus, final BlockPos savedFlowerPos) {
        Entity entity;
        int honeyLevel;
        if (((Boolean) level.environmentAttributes().getValue(EnvironmentAttributes.BEES_STAY_IN_HIVE, blockPos)).booleanValue() && releaseStatus != BeeReleaseStatus.EMERGENCY) {
            return false;
        }
        Direction facing = (Direction) state.getValue(BeehiveBlock.FACING);
        BlockPos facingPos = blockPos.relative(facing);
        boolean frontBlocked = !level.getBlockState(facingPos).getCollisionShape(level, facingPos).isEmpty();
        if ((!frontBlocked || releaseStatus == BeeReleaseStatus.EMERGENCY) && (entity = beeData.createEntity(level, blockPos)) != null) {
            if (entity instanceof Bee) {
                Bee bee = (Bee) entity;
                RandomSource random = level.getRandom();
                if (savedFlowerPos != null && !bee.hasSavedFlowerPos() && random.nextFloat() < 0.9f) {
                    bee.setSavedFlowerPos(savedFlowerPos);
                }
                if (releaseStatus == BeeReleaseStatus.HONEY_DELIVERED) {
                    bee.dropOffNectar();
                    if (state.is(BlockTags.BEEHIVES, s -> {
                        return s.hasProperty(BeehiveBlock.HONEY_LEVEL);
                    }) && (honeyLevel = getHoneyLevel(state)) < 5) {
                        int levelIncrease = random.nextInt(100) == 0 ? 2 : 1;
                        if (honeyLevel + levelIncrease > 5) {
                            levelIncrease--;
                        }
                        level.setBlockAndUpdate(blockPos, state.setValue(BeehiveBlock.HONEY_LEVEL, Integer.valueOf(honeyLevel + levelIncrease)));
                    }
                }
                if (spawned != null) {
                    spawned.add(bee);
                }
                float bbWidth = entity.getBbWidth();
                double delta = frontBlocked ? RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE : 0.55d + (bbWidth / 2.0f);
                double spawnX = blockPos.getX() + 0.5d + (delta * facing.getStepX());
                double spawnY = (blockPos.getY() + 0.5d) - (entity.getBbHeight() / 2.0f);
                double spawnZ = blockPos.getZ() + 0.5d + (delta * facing.getStepZ());
                entity.snapTo(spawnX, spawnY, spawnZ, entity.getYRot(), entity.getXRot());
            }
            level.playSound((Entity) null, blockPos, SoundEvents.BEEHIVE_EXIT, SoundSource.BLOCKS);
            level.gameEvent(GameEvent.BLOCK_CHANGE, blockPos, GameEvent.Context.of(entity, level.getBlockState(blockPos)));
            return level.addFreshEntity(entity);
        }
        return false;
    }

    private boolean hasSavedFlowerPos() {
        return this.savedFlowerPos != null;
    }

    private static void tickOccupants(final Level level, final BlockPos pos, final BlockState state, final List<BeeData> stored, final BlockPos savedFlowerPos) {
        boolean changed = false;
        Iterator<BeeData> iterator = stored.iterator();
        while (iterator.hasNext()) {
            BeeData data = iterator.next();
            if (data.tick()) {
                BeeReleaseStatus releaseStatus = data.hasNectar() ? BeeReleaseStatus.HONEY_DELIVERED : BeeReleaseStatus.BEE_RELEASED;
                if (releaseOccupant(level, pos, state, data.toOccupant(), null, releaseStatus, savedFlowerPos)) {
                    changed = true;
                    iterator.remove();
                }
            }
        }
        if (changed) {
            setChanged(level, pos, state);
        }
    }

    public static void serverTick(final Level level, final BlockPos blockPos, final BlockState state, final BeehiveBlockEntity entity) {
        tickOccupants(level, blockPos, state, entity.stored, entity.savedFlowerPos);
        if (!entity.stored.isEmpty() && level.getRandom().nextDouble() < 0.005d) {
            double x = blockPos.getX() + 0.5d;
            double y = blockPos.getY();
            double z = blockPos.getZ() + 0.5d;
            level.playSound((Entity) null, x, y, z, SoundEvents.BEEHIVE_WORK, SoundSource.BLOCKS);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public void loadAdditional(final ValueInput input) {
        super.loadAdditional(input);
        this.stored.clear();
        ((List) input.read(BEES, Occupant.LIST_CODEC).orElse(List.of())).forEach(this::storeBee);
        this.savedFlowerPos = (BlockPos) input.read("flower_pos", BlockPos.CODEC).orElse(null);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public void saveAdditional(final ValueOutput output) {
        super.saveAdditional(output);
        output.store(BEES, Occupant.LIST_CODEC, getBees());
        output.storeNullable("flower_pos", BlockPos.CODEC, this.savedFlowerPos);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public void applyImplicitComponents(final DataComponentGetter components) {
        super.applyImplicitComponents(components);
        this.stored.clear();
        List<Occupant> bees = ((Bees) components.getOrDefault(DataComponents.BEES, Bees.EMPTY)).bees();
        bees.forEach(this::storeBee);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public void collectImplicitComponents(final DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        components.set(DataComponents.BEES, new Bees(getBees()));
    }

    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public void removeComponentsFromTag(final ValueOutput output) {
        super.removeComponentsFromTag(output);
        output.discard(BEES);
    }

    private List<Occupant> getBees() {
        return this.stored.stream().map((v0) -> {
            return v0.toOccupant();
        }).toList();
    }

    @Override // net.minecraft.world.level.block.entity.BlockEntity, net.minecraft.util.debug.DebugValueSource
    public void registerDebugValues(final ServerLevel level, final DebugValueSource.Registration registration) {
        registration.register(DebugSubscriptions.BEE_HIVES, () -> {
            return DebugHiveInfo.pack(this);
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/world/level/block/entity/BeehiveBlockEntity$BeeData.class */
    public static class BeeData {
        private final Occupant occupant;
        private int ticksInHive;

        private BeeData(final Occupant occupant) {
            this.occupant = occupant;
            this.ticksInHive = occupant.ticksInHive();
        }

        public boolean tick() {
            int i = this.ticksInHive;
            this.ticksInHive = i + 1;
            return i > this.occupant.minTicksInHive;
        }

        public Occupant toOccupant() {
            return new Occupant(this.occupant.entityData, this.ticksInHive, this.occupant.minTicksInHive);
        }

        public boolean hasNectar() {
            return this.occupant.entityData.getUnsafe().getBooleanOr(Bee.TAG_HAS_NECTAR, false);
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/block/entity/BeehiveBlockEntity$Occupant.class */
    public static final class Occupant extends Record {
        private final TypedEntityData<EntityType<?>> entityData;
        private final int ticksInHive;
        private final int minTicksInHive;
        public static final Codec<Occupant> CODEC = RecordCodecBuilder.create(i -> {
            return i.group(TypedEntityData.codec(EntityType.CODEC).fieldOf("entity_data").forGetter((v0) -> {
                return v0.entityData();
            }), Codec.INT.fieldOf("ticks_in_hive").forGetter((v0) -> {
                return v0.ticksInHive();
            }), Codec.INT.fieldOf("min_ticks_in_hive").forGetter((v0) -> {
                return v0.minTicksInHive();
            })).apply(i, (v1, v2, v3) -> {
                return new Occupant(v1, v2, v3);
            });
        });
        public static final Codec<List<Occupant>> LIST_CODEC = CODEC.listOf();
        public static final StreamCodec<RegistryFriendlyByteBuf, Occupant> STREAM_CODEC = StreamCodec.composite(TypedEntityData.streamCodec(EntityType.STREAM_CODEC), (v0) -> {
            return v0.entityData();
        }, ByteBufCodecs.VAR_INT, (v0) -> {
            return v0.ticksInHive();
        }, ByteBufCodecs.VAR_INT, (v0) -> {
            return v0.minTicksInHive();
        }, (v1, v2, v3) -> {
            return new Occupant(v1, v2, v3);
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.block.entity.BeehiveBlockEntity.Occupant.toString():java.lang.String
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.block.entity.BeehiveBlockEntity.Occupant.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.block.entity.BeehiveBlockEntity.Occupant.hashCode():int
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.block.entity.BeehiveBlockEntity.Occupant.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.world.level.block.entity.BeehiveBlockEntity.Occupant.equals(java.lang.Object):boolean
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.block.entity.BeehiveBlockEntity.Occupant.equals(java.lang.Object):boolean");
        }

        public Occupant(TypedEntityData<EntityType<?>> entityData, int ticksInHive, int minTicksInHive) {
            this.entityData = entityData;
            this.ticksInHive = ticksInHive;
            this.minTicksInHive = minTicksInHive;
        }

        public TypedEntityData<EntityType<?>> entityData() {
            return this.entityData;
        }

        public int ticksInHive() {
            return this.ticksInHive;
        }

        public int minTicksInHive() {
            return this.minTicksInHive;
        }

        public static Occupant of(final Entity entity) {
            ProblemReporter.ScopedCollector reporter = new ProblemReporter.ScopedCollector(entity.problemPath(), BeehiveBlockEntity.LOGGER);
            try {
                TagValueOutput output = TagValueOutput.createWithContext(reporter, entity.registryAccess());
                entity.save(output);
                List<String> list = BeehiveBlockEntity.IGNORED_BEE_TAGS;
                Objects.requireNonNull(output);
                list.forEach(this::discard);
                CompoundTag entityTag = output.buildResult();
                boolean hasNectar = entityTag.getBooleanOr(Bee.TAG_HAS_NECTAR, false);
                Occupant occupant = new Occupant(TypedEntityData.of(entity.getType(), entityTag), 0, hasNectar ? 2400 : 600);
                reporter.close();
                return occupant;
            } catch (Throwable th) {
                try {
                    reporter.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
                throw th;
            }
        }

        public static Occupant create(final int ticksInHive) {
            return new Occupant(TypedEntityData.of(EntityTypes.BEE, new CompoundTag()), ticksInHive, 600);
        }

        public Entity createEntity(final Level level, final BlockPos hivePos) {
            CompoundTag entityTag = this.entityData.copyTagWithoutId();
            List<String> list = BeehiveBlockEntity.IGNORED_BEE_TAGS;
            Objects.requireNonNull(entityTag);
            list.forEach(this::remove);
            Entity entity = EntityType.loadEntityRecursive(this.entityData.type(), entityTag, level, EntitySpawnReason.LOAD, EntityProcessor.NOP);
            if (entity == null || !entity.is((TagKey) EntityTypeTags.BEEHIVE_INHABITORS)) {
                return null;
            }
            entity.setNoGravity(true);
            if (entity instanceof Bee) {
                Bee bee = (Bee) entity;
                bee.setHivePos(hivePos);
                setBeeReleaseData(this.ticksInHive, bee);
            }
            return entity;
        }

        private static void setBeeReleaseData(final int ticksInHive, final Bee bee) {
            updateBeeAge(ticksInHive, bee);
            bee.setInLoveTime(Math.max(0, bee.getInLoveTime() - ticksInHive));
        }

        private static void updateBeeAge(final int ticksInHive, final Bee bee) {
            if (bee.isAgeLocked()) {
                return;
            }
            int age = bee.getAge();
            if (age < 0) {
                bee.setAge(Math.min(0, age + ticksInHive));
            } else if (age > 0) {
                bee.setAge(Math.max(0, age - ticksInHive));
            }
        }
    }
}
