package net.minecraft.util.debug;

import net.minecraft.server.level.ServerLevel;

/* loaded from: client (1).jar:net/minecraft/util/debug/DebugValueSource.class */
public interface DebugValueSource {

    /* loaded from: client (1).jar:net/minecraft/util/debug/DebugValueSource$Registration.class */
    public interface Registration {
        <T> void register(DebugSubscription<T> subscription, ValueGetter<T> getter);
    }

    /* loaded from: client (1).jar:net/minecraft/util/debug/DebugValueSource$ValueGetter.class */
    public interface ValueGetter<T> {
        T get();
    }

    void registerDebugValues(ServerLevel level, Registration registration);
}
