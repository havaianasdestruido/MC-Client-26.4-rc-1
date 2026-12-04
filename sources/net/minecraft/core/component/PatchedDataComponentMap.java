package net.minecraft.core.component;

import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.Reference2ObjectArrayMap;
import it.unimi.dsi.fastutil.objects.Reference2ObjectMap;
import it.unimi.dsi.fastutil.objects.Reference2ObjectMaps;
import it.unimi.dsi.fastutil.objects.ReferenceArraySet;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.network.chat.ComponentUtils;

/* loaded from: client (1).jar:net/minecraft/core/component/PatchedDataComponentMap.class */
public final class PatchedDataComponentMap implements DataComponentMap {
    private final DataComponentMap prototype;
    private Reference2ObjectMap<DataComponentType<?>, Object> patch;
    private boolean copyOnWrite;

    public PatchedDataComponentMap(final DataComponentMap prototype) {
        this(prototype, Reference2ObjectMaps.emptyMap(), true);
    }

    private PatchedDataComponentMap(final DataComponentMap prototype, final Reference2ObjectMap<DataComponentType<?>, Object> patch, final boolean copyOnWrite) {
        this.prototype = prototype;
        this.patch = patch;
        this.copyOnWrite = copyOnWrite;
    }

    public static PatchedDataComponentMap fromPatch(final DataComponentMap prototype, final DataComponentPatch patch) {
        if (isPatchSanitized(prototype, patch.map)) {
            return new PatchedDataComponentMap(prototype, patch.map, true);
        }
        PatchedDataComponentMap map = new PatchedDataComponentMap(prototype);
        map.applyPatch(patch);
        return map;
    }

    private static boolean isPatchSanitized(final DataComponentMap prototype, final Reference2ObjectMap<DataComponentType<?>, Object> patch) {
        ObjectIterator it = Reference2ObjectMaps.fastIterable(patch).iterator();
        while (it.hasNext()) {
            Map.Entry<DataComponentType<?>, Object> entry = (Map.Entry) it.next();
            Object defaultValue = prototype.get(entry.getKey());
            Object value = entry.getValue();
            if (value.equals(defaultValue)) {
                return false;
            }
            if (Removed.isRemoved(value) && defaultValue == null) {
                return false;
            }
        }
        return true;
    }

    @Override // net.minecraft.core.component.DataComponentGetter
    public <T> T get(final DataComponentType<? extends T> type) {
        return (T) DataComponentPatch.getFromPatchAndPrototype(this.patch, this.prototype, type);
    }

    public boolean hasNonDefault(final DataComponentType<?> type) {
        return this.patch.containsKey(type);
    }

    public <T> T set(final DataComponentType<T> type, final T value) {
        Object lastValue;
        ensureMapOwnership();
        T defaultValue = (T) this.prototype.get(type);
        if (Objects.equals(value, defaultValue)) {
            lastValue = this.patch.remove(type);
        } else {
            lastValue = this.patch.put(type, Removed.nullToRemoved(value));
        }
        if (lastValue != null) {
            return (T) Objects.requireNonNullElse(Removed.removedToNull(lastValue), defaultValue);
        }
        return defaultValue;
    }

    public <T> T set(final TypedDataComponent<T> value) {
        return (T) set(value.type(), value.value());
    }

    public <T> T remove(final DataComponentType<? extends T> type) {
        Object lastValue;
        ensureMapOwnership();
        T defaultValue = (T) this.prototype.get(type);
        if (defaultValue != null) {
            lastValue = this.patch.put(type, Removed.INSTANCE);
        } else {
            lastValue = this.patch.remove(type);
        }
        if (lastValue != null) {
            return (T) Removed.removedToNull(lastValue);
        }
        return defaultValue;
    }

    public void applyPatch(final DataComponentPatch patch) {
        ensureMapOwnership();
        ObjectIterator it = Reference2ObjectMaps.fastIterable(patch.map).iterator();
        while (it.hasNext()) {
            Map.Entry<DataComponentType<?>, Object> entry = (Map.Entry) it.next();
            applyPatch(entry.getKey(), entry.getValue());
        }
    }

    private void applyPatch(final DataComponentType<?> type, final Object value) {
        Object defaultValue = this.prototype.get(type);
        if (Removed.isNotRemoved(value)) {
            if (value.equals(defaultValue)) {
                this.patch.remove(type);
            } else {
                this.patch.put(type, value);
            }
        } else if (defaultValue != null) {
            this.patch.put(type, Removed.INSTANCE);
        } else {
            this.patch.remove(type);
        }
    }

    public void restorePatch(final DataComponentPatch patch) {
        ensureMapOwnership();
        this.patch.clear();
        this.patch.putAll(patch.map);
    }

    public void clearPatch() {
        ensureMapOwnership();
        this.patch.clear();
    }

    public void setAll(final DataComponentMap components) {
        for (TypedDataComponent<?> entry : components) {
            entry.applyTo(this);
        }
    }

    private void ensureMapOwnership() {
        if (this.copyOnWrite) {
            this.patch = new Reference2ObjectArrayMap(this.patch);
            this.copyOnWrite = false;
        }
    }

    @Override // net.minecraft.core.component.DataComponentMap
    public Set<DataComponentType<?>> keySet() {
        if (this.patch.isEmpty()) {
            return this.prototype.keySet();
        }
        ReferenceArraySet referenceArraySet = new ReferenceArraySet(this.prototype.keySet());
        ObjectIterator it = Reference2ObjectMaps.fastIterable(this.patch).iterator();
        while (it.hasNext()) {
            Reference2ObjectMap.Entry<DataComponentType<?>, Object> entry = (Reference2ObjectMap.Entry) it.next();
            Object value = entry.getValue();
            if (Removed.isNotRemoved(value)) {
                referenceArraySet.add((DataComponentType) entry.getKey());
            } else {
                referenceArraySet.remove(entry.getKey());
            }
        }
        return referenceArraySet;
    }

    @Override // net.minecraft.core.component.DataComponentMap, java.lang.Iterable
    public Iterator<TypedDataComponent<?>> iterator() {
        if (this.patch.isEmpty()) {
            return this.prototype.iterator();
        }
        List<TypedDataComponent<?>> components = new ArrayList<>(this.patch.size() + this.prototype.size());
        ObjectIterator it = Reference2ObjectMaps.fastIterable(this.patch).iterator();
        while (it.hasNext()) {
            Reference2ObjectMap.Entry<DataComponentType<?>, Object> entry = (Reference2ObjectMap.Entry) it.next();
            Object value = entry.getValue();
            if (Removed.isNotRemoved(value)) {
                components.add(TypedDataComponent.createUnchecked((DataComponentType) entry.getKey(), value));
            }
        }
        for (TypedDataComponent<?> component : this.prototype) {
            if (!this.patch.containsKey(component.type())) {
                components.add(component);
            }
        }
        return components.iterator();
    }

    @Override // net.minecraft.core.component.DataComponentMap
    public int size() {
        int size = this.prototype.size();
        ObjectIterator it = Reference2ObjectMaps.fastIterable(this.patch).iterator();
        while (it.hasNext()) {
            Reference2ObjectMap.Entry<DataComponentType<?>, Object> entry = (Reference2ObjectMap.Entry) it.next();
            boolean inPatch = Removed.isNotRemoved(entry.getValue());
            boolean inPrototype = this.prototype.has((DataComponentType) entry.getKey());
            if (inPatch != inPrototype) {
                size += inPatch ? 1 : -1;
            }
        }
        return size;
    }

    public DataComponentPatch asPatch() {
        if (this.patch.isEmpty()) {
            return DataComponentPatch.EMPTY;
        }
        this.copyOnWrite = true;
        return new DataComponentPatch(this.patch);
    }

    public PatchedDataComponentMap copy() {
        this.copyOnWrite = true;
        return new PatchedDataComponentMap(this.prototype, this.patch, true);
    }

    public DataComponentMap toImmutableMap() {
        if (this.patch.isEmpty()) {
            return this.prototype;
        }
        return copy();
    }

    public boolean equals(final Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj instanceof PatchedDataComponentMap) {
            PatchedDataComponentMap otherMap = (PatchedDataComponentMap) obj;
            if (this.prototype.equals(otherMap.prototype) && this.patch.equals(otherMap.patch)) {
                return true;
            }
        }
        return false;
    }

    public int hashCode() {
        return this.prototype.hashCode() + (this.patch.hashCode() * 31);
    }

    public String toString() {
        return "{" + ((String) stream().map((v0) -> {
            return v0.toString();
        }).collect(Collectors.joining(ComponentUtils.DEFAULT_SEPARATOR_TEXT))) + "}";
    }
}
