package net.minecraft.util.parsing.packrat;

import com.google.common.annotations.VisibleForTesting;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.util.Util;

/* loaded from: client (1).jar:net/minecraft/util/parsing/packrat/Scope.class */
public final class Scope {
    private static final int NOT_FOUND = -1;
    private static final Object FRAME_START_MARKER;
    private static final int ENTRY_STRIDE = 2;
    private Object[] stack = new Object[128];
    private int topEntryKeyIndex = 0;
    private int topMarkerKeyIndex = 0;
    static final /* synthetic */ boolean $assertionsDisabled;

    static {
        $assertionsDisabled = !Scope.class.desiredAssertionStatus();
        FRAME_START_MARKER = new Object() { // from class: net.minecraft.util.parsing.packrat.Scope.1
            public String toString() {
                return "frame";
            }
        };
    }

    public Scope() {
        this.stack[0] = FRAME_START_MARKER;
        this.stack[1] = null;
    }

    private int valueIndex(final Atom<?> atom) {
        for (int i = this.topEntryKeyIndex; i > this.topMarkerKeyIndex; i -= 2) {
            Object key = this.stack[i];
            if (!$assertionsDisabled && !(key instanceof Atom)) {
                throw new AssertionError();
            }
            if (key == atom) {
                return i + 1;
            }
        }
        return -1;
    }

    public int valueIndexForAny(final Atom<?>... atoms) {
        for (int i = this.topEntryKeyIndex; i > this.topMarkerKeyIndex; i -= 2) {
            Object key = this.stack[i];
            if (!$assertionsDisabled && !(key instanceof Atom)) {
                throw new AssertionError();
            }
            for (Atom<?> atom : atoms) {
                if (atom == key) {
                    return i + 1;
                }
            }
        }
        return -1;
    }

    private void ensureCapacity(final int additionalEntryCount) {
        int currentSize = this.stack.length;
        int currentLastValueIndex = this.topEntryKeyIndex + 1;
        int newLastValueIndex = currentLastValueIndex + (additionalEntryCount * 2);
        if (newLastValueIndex >= currentSize) {
            int newSize = Util.growByHalf(currentSize, newLastValueIndex + 1);
            Object[] newStack = new Object[newSize];
            System.arraycopy(this.stack, 0, newStack, 0, currentSize);
            this.stack = newStack;
        }
        if (!$assertionsDisabled && !validateStructure()) {
            throw new AssertionError();
        }
    }

    private void setupNewFrame() {
        this.topEntryKeyIndex += 2;
        this.stack[this.topEntryKeyIndex] = FRAME_START_MARKER;
        this.stack[this.topEntryKeyIndex + 1] = Integer.valueOf(this.topMarkerKeyIndex);
        this.topMarkerKeyIndex = this.topEntryKeyIndex;
    }

    public void pushFrame() {
        ensureCapacity(1);
        setupNewFrame();
        if (!$assertionsDisabled && !validateStructure()) {
            throw new AssertionError();
        }
    }

    private int getPreviousMarkerIndex(final int markerKeyIndex) {
        return ((Integer) this.stack[markerKeyIndex + 1]).intValue();
    }

    public void popFrame() {
        if (!$assertionsDisabled && this.topMarkerKeyIndex == 0) {
            throw new AssertionError();
        }
        this.topEntryKeyIndex = this.topMarkerKeyIndex - 2;
        this.topMarkerKeyIndex = getPreviousMarkerIndex(this.topMarkerKeyIndex);
        if (!$assertionsDisabled && !validateStructure()) {
            throw new AssertionError();
        }
    }

    public void splitFrame() {
        int currentFrameMarkerIndex = this.topMarkerKeyIndex;
        int nonMarkerEntriesInFrame = (this.topEntryKeyIndex - this.topMarkerKeyIndex) / 2;
        ensureCapacity(nonMarkerEntriesInFrame + 1);
        setupNewFrame();
        int sourceCursor = currentFrameMarkerIndex + 2;
        int targetCursor = this.topEntryKeyIndex;
        for (int i = 0; i < nonMarkerEntriesInFrame; i++) {
            targetCursor += 2;
            Object key = this.stack[sourceCursor];
            if (!$assertionsDisabled && key == null) {
                throw new AssertionError();
            }
            this.stack[targetCursor] = key;
            this.stack[targetCursor + 1] = null;
            sourceCursor += 2;
        }
        this.topEntryKeyIndex = targetCursor;
        if (!$assertionsDisabled && !validateStructure()) {
            throw new AssertionError();
        }
    }

    public void clearFrameValues() {
        for (int i = this.topEntryKeyIndex; i > this.topMarkerKeyIndex; i -= 2) {
            if (!$assertionsDisabled && !(this.stack[i] instanceof Atom)) {
                throw new AssertionError();
            }
            this.stack[i + 1] = null;
        }
        if (!$assertionsDisabled && !validateStructure()) {
            throw new AssertionError();
        }
    }

    public void mergeFrame() {
        int previousMarkerIndex = getPreviousMarkerIndex(this.topMarkerKeyIndex);
        int previousFrameCursor = previousMarkerIndex;
        int currentFrameCursor = this.topMarkerKeyIndex;
        while (currentFrameCursor < this.topEntryKeyIndex) {
            previousFrameCursor += 2;
            currentFrameCursor += 2;
            Object newKey = this.stack[currentFrameCursor];
            if (!$assertionsDisabled && !(newKey instanceof Atom)) {
                throw new AssertionError();
            }
            Object newValue = this.stack[currentFrameCursor + 1];
            Object oldKey = this.stack[previousFrameCursor];
            if (oldKey != newKey) {
                this.stack[previousFrameCursor] = newKey;
                this.stack[previousFrameCursor + 1] = newValue;
            } else if (newValue != null) {
                this.stack[previousFrameCursor + 1] = newValue;
            }
        }
        this.topEntryKeyIndex = previousFrameCursor;
        this.topMarkerKeyIndex = previousMarkerIndex;
        if (!$assertionsDisabled && !validateStructure()) {
            throw new AssertionError();
        }
    }

    public <T> void put(final Atom<T> name, final T value) {
        int valueIndex = valueIndex(name);
        if (valueIndex != -1) {
            this.stack[valueIndex] = value;
        } else {
            ensureCapacity(1);
            this.topEntryKeyIndex += 2;
            this.stack[this.topEntryKeyIndex] = name;
            this.stack[this.topEntryKeyIndex + 1] = value;
        }
        if (!$assertionsDisabled && !validateStructure()) {
            throw new AssertionError();
        }
    }

    public <T> T get(final Atom<T> name) {
        int valueIndex = valueIndex(name);
        if (valueIndex != -1) {
            return (T) this.stack[valueIndex];
        }
        return null;
    }

    public <T> T getOrThrow(final Atom<T> name) {
        int valueIndex = valueIndex(name);
        if (valueIndex == -1) {
            throw new IllegalArgumentException("No value for atom " + String.valueOf(name));
        }
        return (T) this.stack[valueIndex];
    }

    public <T> T getOrDefault(final Atom<T> name, final T fallback) {
        int valueIndex = valueIndex(name);
        return valueIndex != -1 ? (T) this.stack[valueIndex] : fallback;
    }

    @SafeVarargs
    public final <T> T getAny(final Atom<? extends T>... names) {
        int valueIndex = valueIndexForAny(names);
        if (valueIndex != -1) {
            return (T) this.stack[valueIndex];
        }
        return null;
    }

    @SafeVarargs
    public final <T> T getAnyOrThrow(final Atom<? extends T>... names) {
        int valueIndex = valueIndexForAny(names);
        if (valueIndex == -1) {
            throw new IllegalArgumentException("No value for atoms " + Arrays.toString(names));
        }
        return (T) this.stack[valueIndex];
    }

    public String toString() {
        StringBuilder result = new StringBuilder();
        boolean afterFrame = true;
        for (int i = 0; i <= this.topEntryKeyIndex; i += 2) {
            Object key = this.stack[i];
            Object value = this.stack[i + 1];
            if (key == FRAME_START_MARKER) {
                result.append('|');
                afterFrame = true;
            } else {
                if (!afterFrame) {
                    result.append(',');
                }
                afterFrame = false;
                result.append(key).append(':').append(value);
            }
        }
        return result.toString();
    }

    @VisibleForTesting
    public Map<Atom<?>, ?> lastFrame() {
        HashMap<Atom<?>, Object> result = new HashMap<>();
        for (int i = this.topEntryKeyIndex; i > this.topMarkerKeyIndex; i -= 2) {
            Object key = this.stack[i];
            Object value = this.stack[i + 1];
            result.put((Atom) key, value);
        }
        return result;
    }

    public boolean hasOnlySingleFrame() {
        for (int i = this.topEntryKeyIndex; i > 0; i--) {
            if (this.stack[i] == FRAME_START_MARKER) {
                return false;
            }
        }
        if (this.stack[0] != FRAME_START_MARKER) {
            throw new IllegalStateException("Corrupted stack");
        }
        return true;
    }

    private boolean validateStructure() {
        if (!$assertionsDisabled && this.topMarkerKeyIndex < 0) {
            throw new AssertionError();
        }
        if (!$assertionsDisabled && this.topEntryKeyIndex < this.topMarkerKeyIndex) {
            throw new AssertionError();
        }
        for (int i = 0; i <= this.topEntryKeyIndex; i += 2) {
            Object key = this.stack[i];
            if (key != FRAME_START_MARKER && !(key instanceof Atom)) {
                return false;
            }
        }
        int i2 = this.topMarkerKeyIndex;
        while (true) {
            int marker = i2;
            if (marker != 0) {
                if (this.stack[marker] != FRAME_START_MARKER) {
                    return false;
                }
                i2 = getPreviousMarkerIndex(marker);
            } else {
                return true;
            }
        }
    }
}
