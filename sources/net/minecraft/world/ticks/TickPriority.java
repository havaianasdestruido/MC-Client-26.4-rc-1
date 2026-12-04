package net.minecraft.world.ticks;

import com.mojang.serialization.Codec;

/* loaded from: client (1).jar:net/minecraft/world/ticks/TickPriority.class */
public enum TickPriority {
    EXTREMELY_HIGH(-3),
    VERY_HIGH(-2),
    HIGH(-1),
    NORMAL(0),
    LOW(1),
    VERY_LOW(2),
    EXTREMELY_LOW(3);
    
    public static final Codec<TickPriority> CODEC = Codec.INT.xmap((v0) -> {
        return byValue(v0);
    }, (v0) -> {
        return v0.getValue();
    });
    private final int value;

    TickPriority(final int value) {
        this.value = value;
    }

    public static TickPriority byValue(final int value) {
        TickPriority[] values;
        for (TickPriority priority : values()) {
            if (priority.value == value) {
                return priority;
            }
        }
        if (value < EXTREMELY_HIGH.value) {
            return EXTREMELY_HIGH;
        }
        return EXTREMELY_LOW;
    }

    public int getValue() {
        return this.value;
    }
}
