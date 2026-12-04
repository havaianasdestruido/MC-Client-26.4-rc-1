package net.minecraft.world.entity.ai;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.UnmodifiableIterator;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.util.VisibleForDebug;
import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.world.attribute.EnvironmentAttributeSystem;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.entity.ai.memory.ExpirableValue;
import net.minecraft.world.entity.ai.memory.MemoryMap;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemorySlot;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.ai.sensing.SensorType;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/Brain.class */
public class Brain<E extends LivingEntity> {
    private static final int SCHEDULE_UPDATE_DELAY = 20;
    private EnvironmentAttribute<Activity> schedule;
    private final Map<MemoryModuleType<?>, MemorySlot<?>> memories = new HashMap();
    private final Map<SensorType<? extends Sensor<? super E>>, Sensor<? super E>> sensors = new LinkedHashMap();
    private final Map<Integer, Map<Activity, Set<BehaviorControl<? super E>>>> availableBehaviorsByPriority = new TreeMap();
    private final Map<Activity, Set<Pair<MemoryModuleType<?>, MemoryStatus>>> activityRequirements = new HashMap();
    private final Map<Activity, Set<MemoryModuleType<?>>> activityMemoriesToEraseWhenStopped = new HashMap();
    private Set<Activity> coreActivities = new HashSet();
    private final Set<Activity> activeActivities = new HashSet();
    private Activity defaultActivity = Activity.IDLE;
    private long lastScheduleUpdate = -9999;

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/world/entity/ai/Brain$ActivitySupplier.class */
    public interface ActivitySupplier<E extends LivingEntity> {
        List<ActivityData<E>> createActivities(E body);
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/ai/Brain$Visitor.class */
    public interface Visitor {
        <U> void acceptEmpty(MemoryModuleType<U> type);

        <U> void accept(MemoryModuleType<U> type, U value);

        <U> void accept(MemoryModuleType<U> type, U value, long timeToLive);
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/ai/Brain$Provider.class */
    public static final class Provider<E extends LivingEntity> {
        private final Collection<? extends MemoryModuleType<?>> memoryTypes;
        private final Collection<? extends SensorType<? extends Sensor<? super E>>> sensorTypes;
        private final ActivitySupplier<E> activities;

        private Provider(final Collection<? extends MemoryModuleType<?>> memoryTypes, final Collection<? extends SensorType<? extends Sensor<? super E>>> sensorTypes, final ActivitySupplier<E> activities) {
            this.memoryTypes = memoryTypes;
            this.sensorTypes = sensorTypes;
            this.activities = activities;
        }

        public Brain<E> makeBrain(final E body, final Packed packed) {
            List<ActivityData<E>> activities = this.activities.createActivities(body);
            return new Brain<>(this.memoryTypes, this.sensorTypes, activities, packed.memories, body.getRandom());
        }
    }

    public static <E extends LivingEntity> Provider<E> provider(final Collection<? extends SensorType<? extends Sensor<? super E>>> sensorTypes) {
        return new Provider<>(ImmutableList.of(), sensorTypes, livingEntity -> {
            return List.of();
        });
    }

    public static <E extends LivingEntity> Provider<E> provider(final Collection<? extends SensorType<? extends Sensor<? super E>>> sensorTypes, final ActivitySupplier<E> activities) {
        return new Provider<>(ImmutableList.of(), sensorTypes, activities);
    }

    @Deprecated
    public static <E extends LivingEntity> Provider<E> provider(final Collection<? extends MemoryModuleType<?>> memoryTypes, final Collection<? extends SensorType<? extends Sensor<? super E>>> sensorTypes, final ActivitySupplier<E> activities) {
        return new Provider<>(memoryTypes, sensorTypes, activities);
    }

    @VisibleForTesting
    protected Brain(final Collection<? extends MemoryModuleType<?>> memoryTypes, final Collection<? extends SensorType<? extends Sensor<? super E>>> sensorTypes, final List<ActivityData<E>> activities, final MemoryMap memories, final RandomSource randomSource) {
        for (MemoryModuleType<?> memoryType : memoryTypes) {
            registerMemory(memoryType);
        }
        for (SensorType<? extends Sensor<? super E>> sensorType : sensorTypes) {
            Sensor<? super E> newSensor = sensorType.create();
            newSensor.randomlyDelayStart(randomSource);
            this.sensors.put(sensorType, newSensor);
            for (MemoryModuleType<?> type : newSensor.requires()) {
                registerMemory(type);
            }
        }
        for (ActivityData<E> activity : activities) {
            addActivity(activity.activityType(), activity.behaviorPriorityPairs(), activity.conditions(), activity.memoriesToEraseWhenStopped());
        }
        Iterator<MemoryMap.Value<?>> it = memories.iterator();
        while (it.hasNext()) {
            setMemoryInternal(it.next());
        }
        setCoreActivities(ImmutableSet.of(Activity.CORE));
        useDefaultActivity();
    }

    private void registerMemory(final MemoryModuleType<?> memoryType) {
        this.memories.putIfAbsent(memoryType, MemorySlot.create());
    }

    public Brain() {
        setCoreActivities(ImmutableSet.of(Activity.CORE));
        useDefaultActivity();
    }

    public Packed pack() {
        final MemoryMap.Builder builder = new MemoryMap.Builder();
        forEach(new Visitor(this) { // from class: net.minecraft.world.entity.ai.Brain.1
            {
                Objects.requireNonNull(this);
            }

            @Override // net.minecraft.world.entity.ai.Brain.Visitor
            public <U> void acceptEmpty(final MemoryModuleType<U> type) {
            }

            @Override // net.minecraft.world.entity.ai.Brain.Visitor
            public <U> void accept(final MemoryModuleType<U> type, final U value, final long timeToLive) {
                if (type.canSerialize()) {
                    builder.add(type, ExpirableValue.of(value, timeToLive));
                }
            }

            @Override // net.minecraft.world.entity.ai.Brain.Visitor
            public <U> void accept(final MemoryModuleType<U> type, final U value) {
                if (type.canSerialize()) {
                    builder.add(type, ExpirableValue.of(value));
                }
            }
        });
        return new Packed(builder.build());
    }

    private <T> MemorySlot<T> getMemorySlotIfPresent(final MemoryModuleType<T> memoryType) {
        return (MemorySlot<T>) this.memories.get(memoryType);
    }

    private <T> MemorySlot<T> getMemorySlot(final MemoryModuleType<T> memoryType) {
        MemorySlot<T> result = getMemorySlotIfPresent(memoryType);
        if (result == null) {
            throw new IllegalStateException("Unregistered memory fetched: " + String.valueOf(memoryType));
        }
        return result;
    }

    public boolean hasMemoryValue(final MemoryModuleType<?> type) {
        return checkMemory(type, MemoryStatus.VALUE_PRESENT);
    }

    public void clearMemories() {
        this.memories.values().forEach((v0) -> {
            v0.clear();
        });
    }

    /* JADX WARN: Multi-variable type inference failed */
    public <U> void eraseMemory(final MemoryModuleType<U> type) {
        MemorySlot<T> memorySlotIfPresent = getMemorySlotIfPresent(type);
        if (memorySlotIfPresent != 0) {
            memorySlotIfPresent.clear();
        }
    }

    public <U> void setMemory(final MemoryModuleType<U> type, final U value) {
        setMemoryInternal(type, value);
    }

    public <U> void setMemoryWithExpiry(final MemoryModuleType<U> type, final U value, final long timeToLive) {
        setMemoryInternal(type, value, timeToLive);
    }

    public <U> void setMemory(final MemoryModuleType<U> type, final Optional<? extends U> optionalValue) {
        setMemoryInternal(type, optionalValue.orElse(null));
    }

    private <U> void setMemoryInternal(final MemoryMap.Value<U> value) {
        ExpirableValue<U> expirableValue = value.value();
        if (expirableValue.timeToLive().isPresent()) {
            setMemoryInternal(value.type(), expirableValue.value(), expirableValue.timeToLive().get().longValue());
        } else {
            setMemoryInternal(value.type(), expirableValue.value());
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    private <U> void setMemoryInternal(final MemoryModuleType<U> type, U value, final long tileToLive) {
        MemorySlot<T> memorySlotIfPresent = getMemorySlotIfPresent(type);
        if (memorySlotIfPresent != 0) {
            if (isEmptyCollection(value)) {
                value = null;
            }
            if (value == null) {
                memorySlotIfPresent.clear();
            } else {
                memorySlotIfPresent.set(value, tileToLive);
            }
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    private <U> void setMemoryInternal(final MemoryModuleType<U> type, U value) {
        MemorySlot<T> memorySlotIfPresent = getMemorySlotIfPresent(type);
        if (memorySlotIfPresent != 0) {
            if (value != null && isEmptyCollection(value)) {
                value = null;
            }
            if (value == null) {
                memorySlotIfPresent.clear();
            } else {
                memorySlotIfPresent.set(value);
            }
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    public <U> Optional<U> getMemory(final MemoryModuleType<U> type) {
        return Optional.ofNullable(getMemorySlot(type).value());
    }

    /* JADX WARN: Multi-variable type inference failed */
    public <U> Optional<U> getMemoryInternal(final MemoryModuleType<U> type) {
        MemorySlot<T> memorySlotIfPresent = getMemorySlotIfPresent(type);
        if (memorySlotIfPresent == 0) {
            return null;
        }
        return Optional.ofNullable(memorySlotIfPresent.value());
    }

    /* JADX WARN: Multi-variable type inference failed */
    public <U> long getTimeUntilExpiry(final MemoryModuleType<U> type) {
        return getMemorySlot(type).timeToLive();
    }

    public void forEach(final Visitor visitor) {
        this.memories.forEach(memoryModuleType, slot -> {
            callVisitor(visitor, memoryModuleType, slot);
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static <U> void callVisitor(final Visitor visitor, final MemoryModuleType<U> memoryModuleType, final MemorySlot<?> slot) {
        slot.visit(memoryModuleType, visitor);
    }

    /* JADX WARN: Multi-variable type inference failed */
    public <U> boolean isMemoryValue(final MemoryModuleType<U> memoryType, final U value) {
        MemorySlot<T> memorySlotIfPresent = getMemorySlotIfPresent(memoryType);
        return memorySlotIfPresent != 0 && Objects.equals(value, memorySlotIfPresent.value());
    }

    /* JADX WARN: Multi-variable type inference failed */
    public boolean checkMemory(final MemoryModuleType<?> type, final MemoryStatus status) {
        MemorySlot<T> memorySlotIfPresent = getMemorySlotIfPresent(type);
        if (memorySlotIfPresent == 0) {
            return false;
        }
        return status == MemoryStatus.REGISTERED || (status == MemoryStatus.VALUE_PRESENT && memorySlotIfPresent.hasValue()) || (status == MemoryStatus.VALUE_ABSENT && !memorySlotIfPresent.hasValue());
    }

    public void setSchedule(final EnvironmentAttribute<Activity> schedule) {
        this.schedule = schedule;
    }

    public void setCoreActivities(final Set<Activity> activities) {
        this.coreActivities = activities;
    }

    @VisibleForDebug
    @Deprecated
    public Set<Activity> getActiveActivities() {
        return this.activeActivities;
    }

    @VisibleForDebug
    @Deprecated
    public List<BehaviorControl<? super E>> getRunningBehaviors() {
        ObjectArrayList objectArrayList = new ObjectArrayList();
        for (Map<Activity, Set<BehaviorControl<? super E>>> behavioursByActivities : this.availableBehaviorsByPriority.values()) {
            for (Set<BehaviorControl<? super E>> behaviors : behavioursByActivities.values()) {
                for (BehaviorControl<? super E> behavior : behaviors) {
                    if (behavior.getStatus() == Behavior.Status.RUNNING) {
                        objectArrayList.add(behavior);
                    }
                }
            }
        }
        return objectArrayList;
    }

    public void useDefaultActivity() {
        setActiveActivity(this.defaultActivity);
    }

    public Optional<Activity> getActiveNonCoreActivity() {
        for (Activity activity : this.activeActivities) {
            if (!this.coreActivities.contains(activity)) {
                return Optional.of(activity);
            }
        }
        return Optional.empty();
    }

    public void setActiveActivityIfPossible(final Activity activity) {
        if (activityRequirementsAreMet(activity)) {
            setActiveActivity(activity);
        } else {
            useDefaultActivity();
        }
    }

    private void setActiveActivity(final Activity activity) {
        if (isActive(activity)) {
            return;
        }
        eraseMemoriesForOtherActivitesThan(activity);
        this.activeActivities.clear();
        this.activeActivities.addAll(this.coreActivities);
        this.activeActivities.add(activity);
    }

    private void eraseMemoriesForOtherActivitesThan(final Activity activity) {
        Set<MemoryModuleType<?>> memoryModuleTypes;
        for (Activity oldActivity : this.activeActivities) {
            if (oldActivity != activity && (memoryModuleTypes = this.activityMemoriesToEraseWhenStopped.get(oldActivity)) != null) {
                Iterator<MemoryModuleType<?>> it = memoryModuleTypes.iterator();
                while (it.hasNext()) {
                    eraseMemory(it.next());
                }
            }
        }
    }

    public void updateActivityFromSchedule(final EnvironmentAttributeSystem environmentAttributes, final long gameTime, final Vec3 pos) {
        if (gameTime - this.lastScheduleUpdate > 20) {
            this.lastScheduleUpdate = gameTime;
            Activity scheduledActivity = this.schedule != null ? (Activity) environmentAttributes.getValue(this.schedule, pos) : Activity.IDLE;
            if (!this.activeActivities.contains(scheduledActivity)) {
                setActiveActivityIfPossible(scheduledActivity);
            }
        }
    }

    public void setActiveActivityToFirstValid(final List<Activity> activities) {
        for (Activity activity : activities) {
            if (activityRequirementsAreMet(activity)) {
                setActiveActivity(activity);
                return;
            }
        }
    }

    public void setDefaultActivity(final Activity activity) {
        this.defaultActivity = activity;
    }

    public void addActivity(final Activity activity, final ImmutableList<? extends Pair<Integer, ? extends BehaviorControl<? super E>>> behaviorPriorityPairs, final Set<Pair<MemoryModuleType<?>, MemoryStatus>> conditions, final Set<MemoryModuleType<?>> memoriesToEraseWhenStopped) {
        this.activityRequirements.put(activity, conditions);
        if (!memoriesToEraseWhenStopped.isEmpty()) {
            this.activityMemoriesToEraseWhenStopped.put(activity, memoriesToEraseWhenStopped);
        }
        UnmodifiableIterator it = behaviorPriorityPairs.iterator();
        while (it.hasNext()) {
            Pair<Integer, ? extends BehaviorControl<? super E>> pair = (Pair) it.next();
            BehaviorControl<? super E> behavior = (BehaviorControl) pair.getSecond();
            for (MemoryModuleType<?> requiredMemory : behavior.getRequiredMemories()) {
                registerMemory(requiredMemory);
            }
            this.availableBehaviorsByPriority.computeIfAbsent((Integer) pair.getFirst(), key -> {
                return new HashMap();
            }).computeIfAbsent(activity, key2 -> {
                return new LinkedHashSet();
            }).add(behavior);
        }
    }

    @VisibleForTesting
    public void removeAllBehaviors() {
        this.availableBehaviorsByPriority.clear();
    }

    public boolean isActive(final Activity activity) {
        return this.activeActivities.contains(activity);
    }

    public void tick(final ServerLevel level, final E body) {
        forgetOutdatedMemories();
        tickSensors(level, body);
        startEachNonRunningBehavior(level, body);
        tickEachRunningBehavior(level, body);
    }

    private void tickSensors(final ServerLevel level, final E body) {
        for (Sensor<? super E> sensor : this.sensors.values()) {
            sensor.tick(level, body);
        }
    }

    private void forgetOutdatedMemories() {
        this.memories.values().forEach((v0) -> {
            v0.tick();
        });
    }

    public void stopAll(final ServerLevel level, final E body) {
        long timestamp = body.level().getGameTime();
        for (BehaviorControl<? super E> behavior : getRunningBehaviors()) {
            behavior.doStop(level, body, timestamp);
        }
    }

    private void startEachNonRunningBehavior(final ServerLevel level, final E body) {
        long time = level.getGameTime();
        for (Map<Activity, Set<BehaviorControl<? super E>>> behavioursByActivities : this.availableBehaviorsByPriority.values()) {
            for (Map.Entry<Activity, Set<BehaviorControl<? super E>>> behavioursForActivity : behavioursByActivities.entrySet()) {
                Activity activity = behavioursForActivity.getKey();
                if (this.activeActivities.contains(activity)) {
                    Set<BehaviorControl<? super E>> behaviors = behavioursForActivity.getValue();
                    for (BehaviorControl<? super E> behavior : behaviors) {
                        if (behavior.getStatus() == Behavior.Status.STOPPED) {
                            behavior.tryStart(level, body, time);
                        }
                    }
                }
            }
        }
    }

    private void tickEachRunningBehavior(final ServerLevel level, final E body) {
        long timestamp = level.getGameTime();
        for (BehaviorControl<? super E> behavior : getRunningBehaviors()) {
            behavior.tickOrStop(level, body, timestamp);
        }
    }

    private boolean activityRequirementsAreMet(final Activity activity) {
        if (!this.activityRequirements.containsKey(activity)) {
            return false;
        }
        for (Pair<MemoryModuleType<?>, MemoryStatus> memoryRequirement : this.activityRequirements.get(activity)) {
            MemoryModuleType<?> memoryType = (MemoryModuleType) memoryRequirement.getFirst();
            MemoryStatus memoryStatus = (MemoryStatus) memoryRequirement.getSecond();
            if (!checkMemory(memoryType, memoryStatus)) {
                return false;
            }
        }
        return true;
    }

    private static boolean isEmptyCollection(final Object object) {
        if (object instanceof Collection) {
            Collection<?> collection = (Collection) object;
            if (collection.isEmpty()) {
                return true;
            }
        }
        return false;
    }

    public boolean isBrainDead() {
        return this.memories.isEmpty() && this.sensors.isEmpty() && this.availableBehaviorsByPriority.isEmpty();
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/ai/Brain$Packed.class */
    public static final class Packed extends Record {
        private final MemoryMap memories;
        public static final Packed EMPTY = new Packed(MemoryMap.EMPTY);
        public static final Codec<Packed> CODEC = RecordCodecBuilder.create(i -> {
            return i.group(MemoryMap.CODEC.fieldOf("memories").forGetter((v0) -> {
                return v0.memories();
            })).apply(i, Packed::new);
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.entity.ai.Brain.Packed.toString():java.lang.String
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.entity.ai.Brain.Packed.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.entity.ai.Brain.Packed.hashCode():int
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.entity.ai.Brain.Packed.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.world.entity.ai.Brain.Packed.equals(java.lang.Object):boolean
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.entity.ai.Brain.Packed.equals(java.lang.Object):boolean");
        }

        public Packed(MemoryMap memories) {
            this.memories = memories;
        }

        public MemoryMap memories() {
            return this.memories;
        }
    }
}
