package net.minecraft.world.level.block.entity.trialspawner;

import com.google.common.annotations.VisibleForTesting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.dispenser.DropItemDispenseBehavior;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Mth;
import net.minecraft.util.ProblemReporter;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentTable;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.SpawnData;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.TrialSpawnerBlock;
import net.minecraft.world.level.block.entity.trialspawner.PlayerDetector;
import net.minecraft.world.level.block.entity.trialspawner.TrialSpawnerStateData;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/world/level/block/entity/trialspawner/TrialSpawner.class */
public final class TrialSpawner {
    public static final int DETECT_PLAYER_SPAWN_BUFFER = 40;
    private static final int DEFAULT_TARGET_COOLDOWN_LENGTH = 36000;
    private static final int DEFAULT_PLAYER_SCAN_RANGE = 14;
    private static final int MAX_MOB_TRACKING_DISTANCE = 47;
    private static final float SPAWNING_AMBIENT_SOUND_CHANCE = 0.02f;
    private final TrialSpawnerStateData data = new TrialSpawnerStateData();
    private FullConfig config;
    private final StateAccessor stateAccessor;
    private PlayerDetector playerDetector;
    private final PlayerDetector.EntitySelector entitySelector;
    private boolean overridePeacefulAndMobSpawnRule;
    private boolean isOminous;
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int MAX_MOB_TRACKING_DISTANCE_SQR = Mth.square(47);

    /* loaded from: client (1).jar:net/minecraft/world/level/block/entity/trialspawner/TrialSpawner$StateAccessor.class */
    public interface StateAccessor {
        void setState(Level level, TrialSpawnerState state);

        TrialSpawnerState getState();

        void markUpdated();
    }

    public TrialSpawner(final FullConfig config, final StateAccessor stateAccessor, final PlayerDetector playerDetector, final PlayerDetector.EntitySelector entitySelector) {
        this.config = config;
        this.stateAccessor = stateAccessor;
        this.playerDetector = playerDetector;
        this.entitySelector = entitySelector;
    }

    public TrialSpawnerConfig activeConfig() {
        return this.isOminous ? this.config.ominous().value() : this.config.normal.value();
    }

    public TrialSpawnerConfig normalConfig() {
        return this.config.normal.value();
    }

    public TrialSpawnerConfig ominousConfig() {
        return this.config.ominous.value();
    }

    public void load(final ValueInput input) {
        Optional read = input.read(TrialSpawnerStateData.Packed.MAP_CODEC);
        TrialSpawnerStateData trialSpawnerStateData = this.data;
        Objects.requireNonNull(trialSpawnerStateData);
        read.ifPresent(this::apply);
        this.config = (FullConfig) input.read(FullConfig.MAP_CODEC).orElse(FullConfig.DEFAULT);
    }

    public void store(final ValueOutput output) {
        output.store(TrialSpawnerStateData.Packed.MAP_CODEC, this.data.pack());
        output.store(FullConfig.MAP_CODEC, this.config);
    }

    public void applyOminous(final ServerLevel level, final BlockPos spawnerPos) {
        level.setBlockAndUpdate(spawnerPos, level.getBlockState(spawnerPos).setValue(TrialSpawnerBlock.OMINOUS, true));
        level.levelEvent(LevelEvent.PARTICLES_TRIAL_SPAWNER_BECOME_OMINOUS, spawnerPos, 1);
        this.isOminous = true;
        this.data.resetAfterBecomingOminous(this, level);
    }

    public void removeOminous(final ServerLevel level, final BlockPos spawnerPos) {
        level.setBlockAndUpdate(spawnerPos, level.getBlockState(spawnerPos).setValue(TrialSpawnerBlock.OMINOUS, false));
        this.isOminous = false;
    }

    public boolean isOminous() {
        return this.isOminous;
    }

    public int getTargetCooldownLength() {
        return this.config.targetCooldownLength;
    }

    public int getRequiredPlayerRange() {
        return this.config.requiredPlayerRange;
    }

    public TrialSpawnerState getState() {
        return this.stateAccessor.getState();
    }

    public TrialSpawnerStateData getStateData() {
        return this.data;
    }

    public void setState(final Level level, final TrialSpawnerState state) {
        this.stateAccessor.setState(level, state);
    }

    public void markUpdated() {
        this.stateAccessor.markUpdated();
    }

    public PlayerDetector getPlayerDetector() {
        return this.playerDetector;
    }

    public PlayerDetector.EntitySelector getEntitySelector() {
        return this.entitySelector;
    }

    public boolean canSpawnInLevel(final ServerLevel level) {
        if (!((Boolean) level.getGameRules().get(GameRules.SPAWNER_BLOCKS_WORK)).booleanValue()) {
            return false;
        }
        if (this.overridePeacefulAndMobSpawnRule) {
            return true;
        }
        if (level.getDifficulty() == Difficulty.PEACEFUL) {
            return false;
        }
        return ((Boolean) level.getGameRules().get(GameRules.SPAWN_MOBS)).booleanValue();
    }

    public Optional<UUID> spawnMob(final ServerLevel level, final BlockPos spawnerPos) {
        RandomSource random = level.getRandom();
        SpawnData nextSpawnData = this.data.getOrCreateNextSpawnData(this, level.getRandom());
        ProblemReporter.ScopedCollector reporter = new ProblemReporter.ScopedCollector(() -> {
            return "spawner@" + String.valueOf(spawnerPos);
        }, LOGGER);
        try {
            ValueInput input = TagValueInput.create(reporter, level.registryAccess(), nextSpawnData.entityToSpawn());
            Optional<EntityType<?>> entityType = EntityType.by(input);
            if (entityType.isEmpty()) {
                Optional<UUID> empty = Optional.empty();
                reporter.close();
                return empty;
            }
            Vec3 spawnPos = (Vec3) input.read(Entity.TAG_POS, Vec3.CODEC).orElseGet(() -> {
                TrialSpawnerConfig activeConfig = activeConfig();
                return new Vec3(spawnerPos.getX() + ((random.nextDouble() - random.nextDouble()) * activeConfig.spawnRange()) + 0.5d, (spawnerPos.getY() + random.nextInt(3)) - 1, spawnerPos.getZ() + ((random.nextDouble() - random.nextDouble()) * activeConfig.spawnRange()) + 0.5d);
            });
            if (!level.noCollision(entityType.get().getSpawnAABB(spawnPos.x, spawnPos.y, spawnPos.z))) {
                Optional<UUID> empty2 = Optional.empty();
                reporter.close();
                return empty2;
            } else if (!inLineOfSight(level, Vec3.atCenterOf(spawnerPos), spawnPos)) {
                Optional<UUID> empty3 = Optional.empty();
                reporter.close();
                return empty3;
            } else {
                BlockPos spawnBlockPos = BlockPos.containing(spawnPos);
                if (!SpawnPlacements.checkSpawnRules(entityType.get(), level, EntitySpawnReason.TRIAL_SPAWNER, spawnBlockPos, level.getRandom())) {
                    Optional<UUID> empty4 = Optional.empty();
                    reporter.close();
                    return empty4;
                }
                if (nextSpawnData.getCustomSpawnRules().isPresent()) {
                    SpawnData.CustomSpawnRules customSpawnRules = nextSpawnData.getCustomSpawnRules().get();
                    if (!customSpawnRules.isValidPosition(spawnBlockPos, level)) {
                        Optional<UUID> empty5 = Optional.empty();
                        reporter.close();
                        return empty5;
                    }
                }
                Entity entity = EntityType.loadEntityRecursive(input, level, EntitySpawnReason.TRIAL_SPAWNER, e -> {
                    e.snapTo(spawnPos.x, spawnPos.y, spawnPos.z, random.nextFloat() * 360.0f, 0.0f);
                    return e;
                });
                if (entity == null) {
                    Optional<UUID> empty6 = Optional.empty();
                    reporter.close();
                    return empty6;
                }
                if (entity instanceof Mob) {
                    Mob mob = (Mob) entity;
                    if (!mob.checkSpawnObstruction(level)) {
                        Optional<UUID> empty7 = Optional.empty();
                        reporter.close();
                        return empty7;
                    }
                    boolean hasNoConfiguration = nextSpawnData.getEntityToSpawn().size() == 1 && nextSpawnData.getEntityToSpawn().getString("id").isPresent();
                    if (hasNoConfiguration) {
                        mob.finalizeSpawn(level, level.getCurrentDifficultyAt(mob.blockPosition()), EntitySpawnReason.TRIAL_SPAWNER, null);
                    }
                    mob.setPersistenceRequired();
                    Optional<EquipmentTable> equipment = nextSpawnData.getEquipment();
                    Objects.requireNonNull(mob);
                    equipment.ifPresent(this::equip);
                }
                if (!level.tryAddFreshEntityWithPassengers(entity)) {
                    Optional<UUID> empty8 = Optional.empty();
                    reporter.close();
                    return empty8;
                }
                FlameParticle flameParticle = this.isOminous ? FlameParticle.OMINOUS : FlameParticle.NORMAL;
                level.levelEvent(LevelEvent.PARTICLES_TRIAL_SPAWNER_SPAWN, spawnerPos, flameParticle.encode());
                level.levelEvent(LevelEvent.PARTICLES_TRIAL_SPAWNER_SPAWN_MOB_AT, spawnBlockPos, flameParticle.encode());
                level.gameEvent(entity, GameEvent.ENTITY_PLACE, spawnBlockPos);
                Optional<UUID> of = Optional.of(entity.getUUID());
                reporter.close();
                return of;
            }
        } catch (Throwable th) {
            try {
                reporter.close();
            } catch (Throwable th2) {
                th.addSuppressed(th2);
            }
            throw th;
        }
    }

    public void ejectReward(final ServerLevel level, final BlockPos pos, final ResourceKey<LootTable> ejectingLootTable) {
        LootTable lootTable = level.getServer().reloadableRegistries().getLootTable(ejectingLootTable);
        LootParams params = new LootParams.Builder(level).create(LootContextParamSets.EMPTY);
        ObjectArrayList<ItemStack> lootDrops = lootTable.getRandomItems(params);
        if (!lootDrops.isEmpty()) {
            ObjectListIterator it = lootDrops.iterator();
            while (it.hasNext()) {
                ItemStack item = (ItemStack) it.next();
                DropItemDispenseBehavior.spawnItem(level, item, 2, Direction.UP, Vec3.atBottomCenterOf(pos).relative(Direction.UP, 1.2d));
            }
            level.levelEvent(LevelEvent.ANIMATION_TRIAL_SPAWNER_EJECT_ITEM, pos, 0);
        }
    }

    public void tickClient(final Level level, final BlockPos spawnerPos, final boolean isOminous) {
        TrialSpawnerState currentState = getState();
        currentState.emitParticles(level, spawnerPos, isOminous);
        if (currentState.hasSpinningMob()) {
            double spawnDelay = Math.max(0L, this.data.nextMobSpawnsAt - level.getGameTime());
            this.data.oSpin = this.data.spin;
            this.data.spin = (this.data.spin + (currentState.spinningMobSpeed() / (spawnDelay + 200.0d))) % 360.0d;
        }
        if (currentState.isCapableOfSpawning()) {
            RandomSource random = level.getRandom();
            if (random.nextFloat() <= 0.02f) {
                SoundEvent ambientSound = isOminous ? SoundEvents.TRIAL_SPAWNER_AMBIENT_OMINOUS : SoundEvents.TRIAL_SPAWNER_AMBIENT;
                level.playLocalSound(spawnerPos, ambientSound, SoundSource.BLOCKS, (random.nextFloat() * 0.25f) + 0.75f, random.nextFloat() + 0.5f, false);
            }
        }
    }

    public void tickServer(final ServerLevel serverLevel, final BlockPos spawnerPos, final boolean isOminous) {
        this.isOminous = isOminous;
        TrialSpawnerState currentState = getState();
        if (this.data.currentMobs.removeIf(id -> {
            return shouldMobBeUntracked(serverLevel, spawnerPos, id);
        })) {
            this.data.nextMobSpawnsAt = serverLevel.getGameTime() + activeConfig().ticksBetweenSpawn();
        }
        TrialSpawnerState nextState = currentState.tickAndGetNext(spawnerPos, this, serverLevel);
        if (nextState != currentState) {
            setState(serverLevel, nextState);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean shouldMobBeUntracked(final ServerLevel serverLevel, final BlockPos spawnerPos, final UUID id) {
        Entity entity = serverLevel.getEntity(id);
        return entity == null || !entity.isAlive() || !entity.level().dimension().equals(serverLevel.dimension()) || entity.blockPosition().distSqr(spawnerPos) > ((double) MAX_MOB_TRACKING_DISTANCE_SQR);
    }

    private static boolean inLineOfSight(final Level level, final Vec3 origin, final Vec3 dest) {
        BlockHitResult hitResult = level.clip(new ClipContext(dest, origin, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, CollisionContext.empty()));
        return hitResult.getBlockPos().equals(BlockPos.containing(origin)) || hitResult.getType() == HitResult.Type.MISS;
    }

    public static void addSpawnParticles(final Level level, final BlockPos pos, final RandomSource random, final SimpleParticleType particleType) {
        for (int i = 0; i < 20; i++) {
            double xP = pos.getX() + 0.5d + ((random.nextDouble() - 0.5d) * 2.0d);
            double yP = pos.getY() + 0.5d + ((random.nextDouble() - 0.5d) * 2.0d);
            double zP = pos.getZ() + 0.5d + ((random.nextDouble() - 0.5d) * 2.0d);
            level.addParticle(ParticleTypes.SMOKE, xP, yP, zP, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
            level.addParticle(particleType, xP, yP, zP, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
        }
    }

    public static void addBecomeOminousParticles(final Level level, final BlockPos pos, final RandomSource random) {
        for (int i = 0; i < 20; i++) {
            double xP = pos.getX() + 0.5d + ((random.nextDouble() - 0.5d) * 2.0d);
            double yP = pos.getY() + 0.5d + ((random.nextDouble() - 0.5d) * 2.0d);
            double zP = pos.getZ() + 0.5d + ((random.nextDouble() - 0.5d) * 2.0d);
            double xa = random.nextGaussian() * 0.02d;
            double ya = random.nextGaussian() * 0.02d;
            double za = random.nextGaussian() * 0.02d;
            level.addParticle(ParticleTypes.TRIAL_OMEN, xP, yP, zP, xa, ya, za);
            level.addParticle(ParticleTypes.SOUL_FIRE_FLAME, xP, yP, zP, xa, ya, za);
        }
    }

    public static void addDetectPlayerParticles(final Level level, final BlockPos pos, final RandomSource random, final int data, final ParticleOptions type) {
        for (int i = 0; i < 30 + (Math.min(data, 10) * 5); i++) {
            double spreadX = ((2.0f * random.nextFloat()) - 1.0f) * 0.65d;
            double spreadZ = ((2.0f * random.nextFloat()) - 1.0f) * 0.65d;
            double xP = pos.getX() + 0.5d + spreadX;
            double yP = pos.getY() + 0.1d + (random.nextFloat() * 0.8d);
            double zP = pos.getZ() + 0.5d + spreadZ;
            level.addParticle(type, xP, yP, zP, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
        }
    }

    public static void addEjectItemParticles(final Level level, final BlockPos pos, final RandomSource random) {
        for (int i = 0; i < 20; i++) {
            double xp = pos.getX() + 0.4d + (random.nextDouble() * 0.2d);
            double yp = pos.getY() + 0.4d + (random.nextDouble() * 0.2d);
            double zp = pos.getZ() + 0.4d + (random.nextDouble() * 0.2d);
            double xa = random.nextGaussian() * 0.02d;
            double ya = random.nextGaussian() * 0.02d;
            double za = random.nextGaussian() * 0.02d;
            level.addParticle(ParticleTypes.SMALL_FLAME, xp, yp, zp, xa, ya, za * 0.25d);
            level.addParticle(ParticleTypes.SMOKE, xp, yp, zp, xa, ya, za);
        }
    }

    public void overrideEntityToSpawn(final EntityType<?> type, final Level level) {
        this.data.reset();
        this.config = this.config.overrideEntity(type);
        setState(level, TrialSpawnerState.INACTIVE);
    }

    public void overrideEntityToSpawn(final TypedEntityData<EntityType<?>> entityData, final Level level) {
        this.data.reset();
        this.config = this.config.overrideEntityData(entityData);
        setState(level, TrialSpawnerState.INACTIVE);
    }

    @VisibleForTesting
    @Deprecated(forRemoval = true)
    public void setPlayerDetector(final PlayerDetector playerDetector) {
        this.playerDetector = playerDetector;
    }

    @VisibleForTesting
    @Deprecated(forRemoval = true)
    public void overridePeacefulAndMobSpawnRule() {
        this.overridePeacefulAndMobSpawnRule = true;
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/block/entity/trialspawner/TrialSpawner$FlameParticle.class */
    public enum FlameParticle {
        NORMAL(ParticleTypes.FLAME),
        OMINOUS(ParticleTypes.SOUL_FIRE_FLAME);
        
        public final SimpleParticleType particleType;

        FlameParticle(final SimpleParticleType particleType) {
            this.particleType = particleType;
        }

        public static FlameParticle decode(final int data) {
            FlameParticle[] values = values();
            if (data > values.length || data < 0) {
                return NORMAL;
            }
            return values[data];
        }

        public int encode() {
            return ordinal();
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/block/entity/trialspawner/TrialSpawner$FullConfig.class */
    public static final class FullConfig extends Record {
        private final Holder<TrialSpawnerConfig> normal;
        private final Holder<TrialSpawnerConfig> ominous;
        private final int targetCooldownLength;
        private final int requiredPlayerRange;
        public static final MapCodec<FullConfig> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> {
            return i.group(TrialSpawnerConfig.CODEC.optionalFieldOf("normal_config", Holder.direct(TrialSpawnerConfig.DEFAULT)).forGetter((v0) -> {
                return v0.normal();
            }), TrialSpawnerConfig.CODEC.optionalFieldOf("ominous_config", Holder.direct(TrialSpawnerConfig.DEFAULT)).forGetter((v0) -> {
                return v0.ominous();
            }), ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("target_cooldown_length", Integer.valueOf((int) TrialSpawner.DEFAULT_TARGET_COOLDOWN_LENGTH)).forGetter((v0) -> {
                return v0.targetCooldownLength();
            }), Codec.intRange(1, 128).optionalFieldOf("required_player_range", 14).forGetter((v0) -> {
                return v0.requiredPlayerRange();
            })).apply(i, (v1, v2, v3, v4) -> {
                return new FullConfig(v1, v2, v3, v4);
            });
        });
        public static final FullConfig DEFAULT = new FullConfig(Holder.direct(TrialSpawnerConfig.DEFAULT), Holder.direct(TrialSpawnerConfig.DEFAULT), TrialSpawner.DEFAULT_TARGET_COOLDOWN_LENGTH, 14);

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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.block.entity.trialspawner.TrialSpawner.FullConfig.toString():java.lang.String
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.block.entity.trialspawner.TrialSpawner.FullConfig.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.block.entity.trialspawner.TrialSpawner.FullConfig.hashCode():int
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.block.entity.trialspawner.TrialSpawner.FullConfig.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.world.level.block.entity.trialspawner.TrialSpawner.FullConfig.equals(java.lang.Object):boolean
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.block.entity.trialspawner.TrialSpawner.FullConfig.equals(java.lang.Object):boolean");
        }

        public FullConfig(Holder<TrialSpawnerConfig> normal, Holder<TrialSpawnerConfig> ominous, int targetCooldownLength, int requiredPlayerRange) {
            this.normal = normal;
            this.ominous = ominous;
            this.targetCooldownLength = targetCooldownLength;
            this.requiredPlayerRange = requiredPlayerRange;
        }

        public Holder<TrialSpawnerConfig> normal() {
            return this.normal;
        }

        public Holder<TrialSpawnerConfig> ominous() {
            return this.ominous;
        }

        public int targetCooldownLength() {
            return this.targetCooldownLength;
        }

        public int requiredPlayerRange() {
            return this.requiredPlayerRange;
        }

        public FullConfig overrideEntity(final EntityType<?> type) {
            return new FullConfig(Holder.direct(this.normal.value().withSpawning(type)), Holder.direct(this.ominous.value().withSpawning(type)), this.targetCooldownLength, this.requiredPlayerRange);
        }

        public FullConfig overrideEntityData(final TypedEntityData<EntityType<?>> entityData) {
            return new FullConfig(Holder.direct(this.normal.value().withSpawning(entityData)), Holder.direct(this.ominous.value().withSpawning(entityData)), this.targetCooldownLength, this.requiredPlayerRange);
        }
    }
}
