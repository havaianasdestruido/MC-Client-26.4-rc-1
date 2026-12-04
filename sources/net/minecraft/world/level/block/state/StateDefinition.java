package net.minecraft.world.level.block.state;

import com.google.common.base.MoreObjects;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSortedMap;
import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;

/* loaded from: client (1).jar:net/minecraft/world/level/block/state/StateDefinition.class */
public class StateDefinition<O, S extends StateHolder<O, S>> {
    private static final Pattern NAME_PATTERN;
    private static final Comparable<?>[] EMPTY_VALUES;
    private static final Property<?>[] EMPTY_KEYS;
    private static final StateHolder<?, ?>[][] EMPTY_NEIGHBORS;
    private final O owner;
    private final ImmutableSortedMap<String, Property<?>> propertiesByName;
    private final ImmutableList<S> states;
    private final MapCodec<S> propertiesCodec;
    static final /* synthetic */ boolean $assertionsDisabled;

    /* loaded from: client (1).jar:net/minecraft/world/level/block/state/StateDefinition$Factory.class */
    public interface Factory<O, S> {
        S create(O type, Property<?>[] propertyKeys, Comparable<?>[] propertyValues);
    }

    /* JADX WARN: Type inference failed for: r0v11, types: [net.minecraft.world.level.block.state.StateHolder[], net.minecraft.world.level.block.state.StateHolder<?, ?>[][]] */
    static {
        $assertionsDisabled = !StateDefinition.class.desiredAssertionStatus();
        NAME_PATTERN = Pattern.compile("^[a-z0-9_]+$");
        EMPTY_VALUES = new Comparable[0];
        EMPTY_KEYS = new Property[0];
        EMPTY_NEIGHBORS = new StateHolder[0];
    }

    protected StateDefinition(final Function<O, S> defaultState, final O owner, final Factory<O, S> factory, final Map<String, Property<?>> properties) {
        this.owner = owner;
        int propertyCount = properties.size();
        if (propertyCount == 0) {
            this.propertiesByName = ImmutableSortedMap.of();
            this.propertiesCodec = createCodec(owner, defaultState, this.propertiesByName);
            this.states = createSingletonState(owner, factory);
            return;
        }
        this.propertiesByName = ImmutableSortedMap.copyOf(properties);
        this.propertiesCodec = createCodec(owner, defaultState, this.propertiesByName);
        if (propertyCount == 1) {
            this.states = createSinglePropertyStates((Object) owner, (Factory) factory, (Map<String, Property<?>>) this.propertiesByName);
        } else {
            this.states = createMultiPropertyStates(owner, factory, this.propertiesByName);
        }
    }

    private static <O, S extends StateHolder<O, S>> MapCodec<S> createCodec(final O owner, final Function<O, S> defaultState, final Map<String, Property<?>> propertiesByName) {
        Supplier<S> defaultSupplier = () -> {
            return (StateHolder) defaultState.apply(owner);
        };
        MapCodec<S> codec = MapCodec.unit(defaultSupplier);
        for (Map.Entry<String, Property<?>> entry : propertiesByName.entrySet()) {
            codec = appendPropertyCodec(codec, defaultSupplier, entry.getKey(), entry.getValue());
        }
        return codec;
    }

    private static <O, S extends StateHolder<O, S>> ImmutableList<S> createSingletonState(final O owner, final Factory<O, S> factory) {
        S singletonState = factory.create(owner, EMPTY_KEYS, EMPTY_VALUES);
        singletonState.initializeNeighbors(emptyNeighbors());
        return ImmutableList.of(singletonState);
    }

    private static <O, S extends StateHolder<O, S>> ImmutableList<S> createSinglePropertyStates(final O owner, final Factory<O, S> factory, final Map<String, Property<?>> propertiesByName) {
        return createSinglePropertyStates(owner, factory, (Property) Iterables.getOnlyElement(propertiesByName.values()));
    }

    /* JADX WARN: Multi-variable type inference failed */
    private static <O, S extends StateHolder<O, S>, T extends Comparable<T>> ImmutableList<S> createSinglePropertyStates(final O owner, final Factory<O, S> factory, final Property<T> property) {
        Property[] propertyArr = {property};
        List<T> propertyValues = property.getPossibleValues();
        int valueCount = propertyValues.size();
        ImmutableList.Builder<S> states = ImmutableList.builderWithExpectedSize(valueCount);
        StateHolder[] stateHolderArr = new StateHolder[valueCount];
        StateHolder[] stateHolderArr2 = {stateHolderArr};
        for (int i = 0; i < valueCount; i++) {
            T propertyValue = propertyValues.get(i);
            if (!$assertionsDisabled && property.getInternalIndex(propertyValue) != i) {
                throw new AssertionError();
            }
            StateHolder stateHolder = (StateHolder) factory.create(owner, propertyArr, new Comparable[]{propertyValue});
            states.add(stateHolder);
            stateHolderArr[i] = stateHolder;
            stateHolder.initializeNeighbors(stateHolderArr2);
        }
        return states.build();
    }

    private static <O, S extends StateHolder<O, S>> ImmutableList<S> createMultiPropertyStates(final O owner, final Factory<O, S> factory, final Map<String, Property<?>> propertiesByName) {
        Property<?>[] propertyKeys = (Property[]) propertiesByName.values().toArray(EMPTY_KEYS);
        ArrayList arrayList = new ArrayList(propertyKeys.length);
        for (Property<?> property : propertyKeys) {
            arrayList.add(property.getPossibleValues());
        }
        List<List<Comparable<?>>> stateValues = Lists.cartesianProduct(arrayList);
        Map<List<Comparable<?>>, S> statesByValues = new HashMap<>();
        ImmutableList.Builder<S> states = ImmutableList.builderWithExpectedSize(stateValues.size());
        for (List<Comparable<?>> values : stateValues) {
            List<Comparable<?>> valuesCopy = List.copyOf(values);
            S blockState = factory.create(owner, propertyKeys, (Comparable[]) valuesCopy.toArray(EMPTY_VALUES));
            statesByValues.put(valuesCopy, blockState);
            states.add(blockState);
        }
        StateCollection<S> stateCollection = new StateCollection<>(statesByValues, new HashMap());
        statesByValues.forEach(values2, state -> {
            state.initializeNeighbors(stateCollection.fillNeighborsForState(propertyKeys, values2));
        });
        return states.build();
    }

    private static <S extends StateHolder<?, ?>> S[][] emptyNeighbors() {
        return (S[][]) EMPTY_NEIGHBORS;
    }

    private static <S extends StateHolder<?, S>, T extends Comparable<T>> MapCodec<S> appendPropertyCodec(final MapCodec<S> codec, final Supplier<S> defaultSupplier, final String name, final Property<T> property) {
        return Codec.mapPair(codec, property.valueCodec().fieldOf(name).orElseGet(str -> {
        }, () -> {
            return property.value((StateHolder) defaultSupplier.get());
        })).xmap(pair -> {
            return (StateHolder) ((StateHolder) pair.getFirst()).setValue(property, ((Property.Value) pair.getSecond()).value());
        }, state -> {
            return Pair.of(state, property.value(state));
        });
    }

    public ImmutableList<S> getPossibleStates() {
        return this.states;
    }

    public S any() {
        return (S) this.states.getFirst();
    }

    public MapCodec<S> propertiesCodec() {
        return this.propertiesCodec;
    }

    public O getOwner() {
        return this.owner;
    }

    public Collection<Property<?>> getProperties() {
        return this.propertiesByName.values();
    }

    public String toString() {
        return MoreObjects.toStringHelper(this).add("block", this.owner).add(StateHolder.PROPERTIES_TAG, this.propertiesByName.values().stream().map((v0) -> {
            return v0.getName();
        }).collect(Collectors.toList())).toString();
    }

    public Property<?> getProperty(final String name) {
        return (Property) this.propertiesByName.get(name);
    }

    public boolean isSingletonState() {
        return this.propertiesByName.isEmpty();
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/block/state/StateDefinition$Builder.class */
    public static class Builder<O, S extends StateHolder<O, S>> {
        private final O owner;
        private final Map<String, Property<?>> properties = new HashMap();

        public Builder(final O owner) {
            this.owner = owner;
        }

        /* JADX WARN: Multi-variable type inference failed */
        public Builder<O, S> add(final Property<?>... properties) {
            for (BooleanProperty booleanProperty : properties) {
                validateProperty(booleanProperty);
                this.properties.put(booleanProperty.getName(), booleanProperty);
            }
            return this;
        }

        private <T extends Comparable<T>> void validateProperty(final Property<T> property) {
            String name = property.getName();
            if (!StateDefinition.NAME_PATTERN.matcher(name).matches()) {
                throw new IllegalArgumentException(String.valueOf(this.owner) + " has invalidly named property: " + name);
            }
            Collection<T> values = property.getPossibleValues();
            if (values.size() <= 1) {
                throw new IllegalArgumentException(String.valueOf(this.owner) + " attempted use property " + name + " with <= 1 possible values");
            }
            for (T comparable : values) {
                String valueName = property.getName(comparable);
                if (!StateDefinition.NAME_PATTERN.matcher(valueName).matches()) {
                    throw new IllegalArgumentException(String.valueOf(this.owner) + " has property: " + name + " with invalidly named value: " + valueName);
                }
            }
            if (this.properties.containsKey(name)) {
                throw new IllegalArgumentException(String.valueOf(this.owner) + " has duplicate property: " + name);
            }
        }

        public StateDefinition<O, S> create(final Function<O, S> defaultState, final Factory<O, S> factory) {
            return new StateDefinition<>(defaultState, this.owner, factory, this.properties);
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* loaded from: client (1).jar:net/minecraft/world/level/block/state/StateDefinition$StateCollection.class */
    public static final class StateCollection<S extends StateHolder<?, ?>> extends Record {
        private final Map<List<Comparable<?>>, S> statesByValues;
        private final Map<List<Comparable<?>>, S[]> statesByPivotCache;
        static final /* synthetic */ boolean $assertionsDisabled;

        /* JADX INFO: Access modifiers changed from: private */
        /* loaded from: client (1).jar:net/minecraft/world/level/block/state/StateDefinition$StateCollection$Wildcard.class */
        public enum Wildcard {
            INSTANCE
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.block.state.StateDefinition.StateCollection.toString():java.lang.String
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.block.state.StateDefinition.StateCollection.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.block.state.StateDefinition.StateCollection.hashCode():int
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.block.state.StateDefinition.StateCollection.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.world.level.block.state.StateDefinition.StateCollection.equals(java.lang.Object):boolean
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.block.state.StateDefinition.StateCollection.equals(java.lang.Object):boolean");
        }

        public Map<List<Comparable<?>>, S> statesByValues() {
            return this.statesByValues;
        }

        public Map<List<Comparable<?>>, S[]> statesByPivotCache() {
            return this.statesByPivotCache;
        }

        static {
            $assertionsDisabled = !StateDefinition.class.desiredAssertionStatus();
        }

        StateCollection(Map<List<Comparable<?>>, S> statesByValues, Map<List<Comparable<?>>, S[]> statesByPivotCache) {
            this.statesByValues = statesByValues;
            this.statesByPivotCache = statesByPivotCache;
        }

        /* JADX WARN: Multi-variable type inference failed */
        public S[][] fillNeighborsForState(final Property<?>[] propertyKeys, final List<Comparable<?>> propertyValues) {
            S[][] neighbors = (S[][]) new StateHolder[propertyKeys.length];
            List<Comparable<?>> valuesKey = new ArrayList<>(propertyValues);
            for (int i = 0; i < propertyKeys.length; i++) {
                neighbors[i] = fillStatesForPivot(valuesKey, propertyKeys[i], i);
            }
            return neighbors;
        }

        private <T extends Comparable<T>> S[] fillStatesForPivot(final List<Comparable<?>> valuesKey, final Property<T> pivot, final int pivotIndex) {
            Comparable<?> ownPivotValue = valuesKey.set(pivotIndex, Wildcard.INSTANCE);
            try {
                S[] cachedResult = this.statesByPivotCache.get(valuesKey);
                if (cachedResult != null) {
                    return cachedResult;
                }
                S[] neighbourStatesForPivot = computeStatesForPivot(valuesKey, pivot, pivotIndex);
                valuesKey.set(pivotIndex, Wildcard.INSTANCE);
                this.statesByPivotCache.put(List.copyOf(valuesKey), neighbourStatesForPivot);
                valuesKey.set(pivotIndex, ownPivotValue);
                return neighbourStatesForPivot;
            } finally {
                valuesKey.set(pivotIndex, ownPivotValue);
            }
        }

        /* JADX WARN: Multi-variable type inference failed */
        /* JADX WARN: Type inference failed for: r0v11, types: [java.lang.Comparable, java.lang.Object] */
        private <T extends Comparable<T>> S[] computeStatesForPivot(final List<Comparable<?>> valuesKey, final Property<T> pivot, final int pivotIndex) {
            List<T> possiblePivotValues = pivot.getPossibleValues();
            int pivotValuesCount = possiblePivotValues.size();
            S[] result = (S[]) new StateHolder[pivotValuesCount];
            for (int pivotValueIndex = 0; pivotValueIndex < pivotValuesCount; pivotValueIndex++) {
                T t = possiblePivotValues.get(pivotValueIndex);
                if (!$assertionsDisabled && pivot.getInternalIndex(t) != pivotValueIndex) {
                    throw new AssertionError();
                }
                valuesKey.set(pivotIndex, t);
                result[pivotValueIndex] = (StateHolder) Objects.requireNonNull(this.statesByValues.get(valuesKey));
            }
            return result;
        }
    }
}
