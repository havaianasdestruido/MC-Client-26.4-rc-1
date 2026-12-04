package net.minecraft.world.entity.ai.memory;

import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.world.entity.ai.Brain;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/memory/MemorySlot.class */
public class MemorySlot<T> {
    private static final long NEVER_EXPIRE = Long.MAX_VALUE;
    private T value;
    private long timeToLive;

    private MemorySlot(final T value, final long timeToLive) {
        this.value = value;
        this.timeToLive = timeToLive;
    }

    public void tick() {
        if (hasValue() && canExpire()) {
            if (hasExpired()) {
                clear();
            } else {
                this.timeToLive--;
            }
        }
    }

    public static <T> MemorySlot<T> create() {
        return new MemorySlot<>(null, Long.MAX_VALUE);
    }

    public void set(final T value, final long timeToLive) {
        this.value = value;
        this.timeToLive = timeToLive;
    }

    public void set(final T value) {
        set(value, Long.MAX_VALUE);
    }

    public void clear() {
        this.value = null;
        this.timeToLive = Long.MAX_VALUE;
    }

    public boolean hasValue() {
        return this.value != null;
    }

    public T value() {
        return this.value;
    }

    public boolean canExpire() {
        return this.timeToLive != Long.MAX_VALUE;
    }

    public boolean hasExpired() {
        return this.timeToLive <= 0;
    }

    public long timeToLive() {
        return this.timeToLive;
    }

    public String toString() {
        if (this.value == null) {
            return "<empty>";
        }
        return String.valueOf(this.value) + (canExpire() ? " (ttl: " + this.timeToLive + ")" : LocalTime.ROOT_LOCALE);
    }

    public void visit(final MemoryModuleType<T> type, final Brain.Visitor visitor) {
        if (this.value != null) {
            if (canExpire()) {
                visitor.accept(type, this.value, this.timeToLive);
                return;
            } else {
                visitor.accept(type, this.value);
                return;
            }
        }
        visitor.acceptEmpty(type);
    }
}
