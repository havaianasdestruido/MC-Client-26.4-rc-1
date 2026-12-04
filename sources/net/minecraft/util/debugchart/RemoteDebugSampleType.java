package net.minecraft.util.debugchart;

import net.minecraft.util.debug.DebugSubscription;
import net.minecraft.util.debug.DebugSubscriptions;

/* loaded from: client (1).jar:net/minecraft/util/debugchart/RemoteDebugSampleType.class */
public enum RemoteDebugSampleType {
    TICK_TIME(DebugSubscriptions.DEDICATED_SERVER_TICK_TIME);
    
    private final DebugSubscription<?> subscription;

    RemoteDebugSampleType(final DebugSubscription subscription) {
        this.subscription = subscription;
    }

    public DebugSubscription<?> subscription() {
        return this.subscription;
    }
}
