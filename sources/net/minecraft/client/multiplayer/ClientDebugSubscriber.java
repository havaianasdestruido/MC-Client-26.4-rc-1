package net.minecraft.client.multiplayer;

import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.Predicate;
import net.minecraft.SharedConstants;
import net.minecraft.client.gui.components.DebugScreenOverlay;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ServerboundDebugSubscriptionRequestPacket;
import net.minecraft.util.debug.DebugSubscription;
import net.minecraft.util.debug.DebugSubscriptions;
import net.minecraft.util.debug.DebugValueAccess;
import net.minecraft.util.debugchart.RemoteDebugSampleType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;

/* loaded from: client (1).jar:net/minecraft/client/multiplayer/ClientDebugSubscriber.class */
public class ClientDebugSubscriber {
    private final ClientPacketListener connection;
    private final DebugScreenOverlay debugScreenOverlay;
    private Set<DebugSubscription<?>> remoteSubscriptions = Set.of();
    private final Map<DebugSubscription<?>, ValueMaps<?>> valuesBySubscription = new HashMap();

    /* JADX INFO: Access modifiers changed from: private */
    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/client/multiplayer/ClientDebugSubscriber$ValueMapType.class */
    public interface ValueMapType<K, V> {
        ValueMap<K, V> get(ValueMaps<V> maps);
    }

    public ClientDebugSubscriber(final ClientPacketListener connection, final DebugScreenOverlay debugScreenOverlay) {
        this.debugScreenOverlay = debugScreenOverlay;
        this.connection = connection;
    }

    private static void addFlag(final Set<DebugSubscription<?>> output, final DebugSubscription<?> subscription, final boolean flag) {
        if (flag) {
            output.add(subscription);
        }
    }

    private Set<DebugSubscription<?>> requestedSubscriptions() {
        ReferenceOpenHashSet referenceOpenHashSet = new ReferenceOpenHashSet();
        addFlag(referenceOpenHashSet, RemoteDebugSampleType.TICK_TIME.subscription(), this.debugScreenOverlay.showFpsCharts());
        if (SharedConstants.DEBUG_ENABLED) {
            addFlag(referenceOpenHashSet, DebugSubscriptions.BEES, SharedConstants.DEBUG_BEES);
            addFlag(referenceOpenHashSet, DebugSubscriptions.BEE_HIVES, SharedConstants.DEBUG_BEES);
            addFlag(referenceOpenHashSet, DebugSubscriptions.BRAINS, SharedConstants.DEBUG_BRAIN);
            addFlag(referenceOpenHashSet, DebugSubscriptions.BREEZES, SharedConstants.DEBUG_BREEZE_MOB);
            addFlag(referenceOpenHashSet, DebugSubscriptions.ENTITY_BLOCK_INTERSECTIONS, SharedConstants.DEBUG_ENTITY_BLOCK_INTERSECTION);
            addFlag(referenceOpenHashSet, DebugSubscriptions.ENTITY_PATHS, SharedConstants.DEBUG_PATHFINDING);
            addFlag(referenceOpenHashSet, DebugSubscriptions.GAME_EVENTS, SharedConstants.DEBUG_GAME_EVENT_LISTENERS);
            addFlag(referenceOpenHashSet, DebugSubscriptions.GAME_EVENT_LISTENERS, SharedConstants.DEBUG_GAME_EVENT_LISTENERS);
            addFlag(referenceOpenHashSet, DebugSubscriptions.GOAL_SELECTORS, SharedConstants.DEBUG_GOAL_SELECTOR || SharedConstants.DEBUG_BEES);
            addFlag(referenceOpenHashSet, DebugSubscriptions.NEIGHBOR_UPDATES, SharedConstants.DEBUG_NEIGHBORSUPDATE);
            addFlag(referenceOpenHashSet, DebugSubscriptions.POIS, SharedConstants.DEBUG_POI);
            addFlag(referenceOpenHashSet, DebugSubscriptions.RAIDS, SharedConstants.DEBUG_RAIDS);
            addFlag(referenceOpenHashSet, DebugSubscriptions.REDSTONE_WIRE_ORIENTATIONS, SharedConstants.DEBUG_EXPERIMENTAL_REDSTONEWIRE_UPDATE_ORDER);
            addFlag(referenceOpenHashSet, DebugSubscriptions.STRUCTURES, SharedConstants.DEBUG_STRUCTURES);
            addFlag(referenceOpenHashSet, DebugSubscriptions.VILLAGE_SECTIONS, SharedConstants.DEBUG_VILLAGE_SECTIONS);
        }
        return referenceOpenHashSet;
    }

    public void clear() {
        this.remoteSubscriptions = Set.of();
        dropLevel();
    }

    public void tick(final long gameTime) {
        Set<DebugSubscription<?>> newSubscriptions = requestedSubscriptions();
        if (!newSubscriptions.equals(this.remoteSubscriptions)) {
            this.remoteSubscriptions = newSubscriptions;
            onSubscriptionsChanged(newSubscriptions);
        }
        this.valuesBySubscription.forEach(subscription, valueMaps -> {
            if (subscription.expireAfterTicks() != 0) {
                valueMaps.purgeExpired(gameTime);
            }
        });
    }

    private void onSubscriptionsChanged(final Set<DebugSubscription<?>> newSubscriptions) {
        this.valuesBySubscription.keySet().retainAll(newSubscriptions);
        initializeSubscriptions(newSubscriptions);
        this.connection.send(new ServerboundDebugSubscriptionRequestPacket(newSubscriptions));
    }

    private void initializeSubscriptions(final Set<DebugSubscription<?>> newSubscriptions) {
        for (DebugSubscription<?> subscription : newSubscriptions) {
            this.valuesBySubscription.computeIfAbsent(subscription, s -> {
                return new ValueMaps();
            });
        }
    }

    private <V> ValueMaps<V> getValueMaps(final DebugSubscription<V> subscription) {
        return (ValueMaps<V>) this.valuesBySubscription.get(subscription);
    }

    private <K, V> ValueMap<K, V> getValueMap(final DebugSubscription<V> subscription, final ValueMapType<K, V> mapType) {
        ValueMaps<V> maps = getValueMaps(subscription);
        if (maps != null) {
            return mapType.get(maps);
        }
        return null;
    }

    private <K, V> V getValue(final DebugSubscription<V> subscription, final K key, final ValueMapType<K, V> type) {
        ValueMap<K, V> values = getValueMap(subscription, type);
        if (values != null) {
            return values.getValue(key);
        }
        return null;
    }

    public DebugValueAccess createDebugValueAccess(final Level level) {
        return new DebugValueAccess(this) { // from class: net.minecraft.client.multiplayer.ClientDebugSubscriber.1
            final /* synthetic */ ClientDebugSubscriber this$0;

            {
                Objects.requireNonNull(this);
                this.this$0 = this;
            }

            @Override // net.minecraft.util.debug.DebugValueAccess
            public <T> void forEachChunk(final DebugSubscription<T> subscription, final BiConsumer<ChunkPos, T> consumer) {
                this.this$0.forEachValue(subscription, ClientDebugSubscriber.chunks(), consumer);
            }

            @Override // net.minecraft.util.debug.DebugValueAccess
            public <T> T getChunkValue(final DebugSubscription<T> subscription, final ChunkPos chunkPos) {
                return (T) this.this$0.getValue(subscription, chunkPos, ClientDebugSubscriber.chunks());
            }

            @Override // net.minecraft.util.debug.DebugValueAccess
            public <T> void forEachBlock(final DebugSubscription<T> subscription, final BiConsumer<BlockPos, T> consumer) {
                this.this$0.forEachValue(subscription, ClientDebugSubscriber.blocks(), consumer);
            }

            @Override // net.minecraft.util.debug.DebugValueAccess
            public <T> T getBlockValue(final DebugSubscription<T> subscription, final BlockPos blockPos) {
                return (T) this.this$0.getValue(subscription, blockPos, ClientDebugSubscriber.blocks());
            }

            @Override // net.minecraft.util.debug.DebugValueAccess
            public <T> void forEachEntity(final DebugSubscription<T> subscription, final BiConsumer<Entity, T> consumer) {
                ClientDebugSubscriber clientDebugSubscriber = this.this$0;
                ValueMapType entities = ClientDebugSubscriber.entities();
                Level level2 = level;
                clientDebugSubscriber.forEachValue(subscription, entities, entityId, value -> {
                    Entity entity = level2.getEntity(entityId);
                    if (entity != null) {
                        consumer.accept(entity, value);
                    }
                });
            }

            @Override // net.minecraft.util.debug.DebugValueAccess
            public <T> T getEntityValue(final DebugSubscription<T> subscription, final Entity entity) {
                return (T) this.this$0.getValue(subscription, entity.getUUID(), ClientDebugSubscriber.entities());
            }

            /* JADX WARN: Multi-variable type inference failed */
            @Override // net.minecraft.util.debug.DebugValueAccess
            public <T> void forEachEvent(final DebugSubscription<T> subscription, final DebugValueAccess.EventVisitor<T> visitor) {
                ValueMaps<T> values = this.this$0.getValueMaps(subscription);
                if (values == null) {
                    return;
                }
                long gameTime = level.getGameTime();
                Iterator it = ((ValueMaps) values).events.iterator();
                while (it.hasNext()) {
                    ValueWrapper<T> event = (ValueWrapper) it.next();
                    int remainingTicks = (int) (event.expiresAfterTime() - gameTime);
                    int totalLifetime = subscription.expireAfterTicks();
                    visitor.accept(event.value(), remainingTicks, totalLifetime);
                }
            }
        };
    }

    public <T> void updateChunk(final long gameTime, final ChunkPos chunkPos, final DebugSubscription.Update<T> update) {
        updateMap(gameTime, chunkPos, update, chunks());
    }

    public <T> void updateBlock(final long gameTime, final BlockPos blockPos, final DebugSubscription.Update<T> update) {
        updateMap(gameTime, blockPos, update, blocks());
    }

    public <T> void updateEntity(final long gameTime, final Entity entity, final DebugSubscription.Update<T> update) {
        updateMap(gameTime, entity.getUUID(), update, entities());
    }

    public <T> void pushEvent(final long gameTime, final DebugSubscription.Event<T> event) {
        ValueMaps<T> values = getValueMaps(event.subscription());
        if (values != null) {
            ((ValueMaps) values).events.add(new ValueWrapper(event.value(), gameTime + event.subscription().expireAfterTicks()));
        }
    }

    private <K, V> void updateMap(final long gameTime, final K key, final DebugSubscription.Update<V> update, final ValueMapType<K, V> type) {
        ValueMap<K, V> values = getValueMap(update.subscription(), type);
        if (values != null) {
            values.apply(gameTime, key, update);
        }
    }

    private <K, V> void forEachValue(final DebugSubscription<V> subscription, final ValueMapType<K, V> type, final BiConsumer<K, V> consumer) {
        ValueMap<K, V> values = getValueMap(subscription, type);
        if (values != null) {
            values.forEach(consumer);
        }
    }

    public void dropLevel() {
        this.valuesBySubscription.clear();
        initializeSubscriptions(this.remoteSubscriptions);
    }

    public void dropChunk(final ChunkPos chunkPos) {
        if (this.valuesBySubscription.isEmpty()) {
            return;
        }
        for (ValueMaps<?> values : this.valuesBySubscription.values()) {
            values.dropChunkAndBlocks(chunkPos);
        }
    }

    public void dropEntity(final Entity entity) {
        if (this.valuesBySubscription.isEmpty()) {
            return;
        }
        for (ValueMaps<?> values : this.valuesBySubscription.values()) {
            ((ValueMaps) values).entityValues.removeKey(entity.getUUID());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/multiplayer/ClientDebugSubscriber$ValueMap.class */
    public static class ValueMap<K, V> {
        private final Map<K, ValueWrapper<V>> values = new HashMap();

        private ValueMap() {
        }

        public void removeValues(final Predicate<ValueWrapper<V>> predicate) {
            this.values.values().removeIf(predicate);
        }

        public void removeKey(final K key) {
            this.values.remove(key);
        }

        public void removeKeys(final Predicate<K> predicate) {
            this.values.keySet().removeIf(predicate);
        }

        public V getValue(final K key) {
            ValueWrapper<V> result = this.values.get(key);
            if (result != null) {
                return result.value();
            }
            return null;
        }

        public void apply(final long gameTime, final K key, final DebugSubscription.Update<V> update) {
            if (update.value().isPresent()) {
                this.values.put(key, new ValueWrapper<>(update.value().get(), gameTime + update.subscription().expireAfterTicks()));
            } else {
                this.values.remove(key);
            }
        }

        public void forEach(final BiConsumer<K, V> output) {
            this.values.forEach(k, v -> {
                output.accept(k, v.value());
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/multiplayer/ClientDebugSubscriber$ValueMaps.class */
    public static class ValueMaps<V> {
        private final ValueMap<ChunkPos, V> chunkValues = new ValueMap<>();
        private final ValueMap<BlockPos, V> blockValues = new ValueMap<>();
        private final ValueMap<UUID, V> entityValues = new ValueMap<>();
        private final List<ValueWrapper<V>> events = new ArrayList();

        private ValueMaps() {
        }

        public void purgeExpired(final long gameTime) {
            Predicate<ValueWrapper<V>> expiredPredicate = v -> {
                return v.hasExpired(gameTime);
            };
            this.chunkValues.removeValues(expiredPredicate);
            this.blockValues.removeValues(expiredPredicate);
            this.entityValues.removeValues(expiredPredicate);
            this.events.removeIf(expiredPredicate);
        }

        public void dropChunkAndBlocks(final ChunkPos chunkPos) {
            this.chunkValues.removeKey(chunkPos);
            ValueMap<BlockPos, V> valueMap = this.blockValues;
            Objects.requireNonNull(chunkPos);
            valueMap.removeKeys(this::contains);
        }
    }

    private static <T> ValueMapType<UUID, T> entities() {
        return v -> {
            return v.entityValues;
        };
    }

    private static <T> ValueMapType<BlockPos, T> blocks() {
        return v -> {
            return v.blockValues;
        };
    }

    private static <T> ValueMapType<ChunkPos, T> chunks() {
        return v -> {
            return v.chunkValues;
        };
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/multiplayer/ClientDebugSubscriber$ValueWrapper.class */
    public static final class ValueWrapper<T> extends Record {
        private final T value;
        private final long expiresAfterTime;
        private static final long NO_EXPIRY = -1;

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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.multiplayer.ClientDebugSubscriber.ValueWrapper.toString():java.lang.String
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
                r1 = 0
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.multiplayer.ClientDebugSubscriber.ValueWrapper.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.multiplayer.ClientDebugSubscriber.ValueWrapper.hashCode():int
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
                r1 = 0
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.multiplayer.ClientDebugSubscriber.ValueWrapper.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.client.multiplayer.ClientDebugSubscriber.ValueWrapper.equals(java.lang.Object):boolean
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
                r2 = 0
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.multiplayer.ClientDebugSubscriber.ValueWrapper.equals(java.lang.Object):boolean");
        }

        private ValueWrapper(T value, long expiresAfterTime) {
            this.value = value;
            this.expiresAfterTime = expiresAfterTime;
        }

        public T value() {
            return this.value;
        }

        public long expiresAfterTime() {
            return this.expiresAfterTime;
        }

        public boolean hasExpired(final long gameTime) {
            return this.expiresAfterTime != -1 && gameTime >= this.expiresAfterTime;
        }
    }
}
