package net.minecraft.world.level.gameevent;

import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/level/gameevent/GameEventListener.class */
public interface GameEventListener {

    /* loaded from: client (1).jar:net/minecraft/world/level/gameevent/GameEventListener$DeliveryMode.class */
    public enum DeliveryMode {
        UNSPECIFIED,
        BY_DISTANCE
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/gameevent/GameEventListener$Provider.class */
    public interface Provider<T extends GameEventListener> {
        T getListener();
    }

    PositionSource getListenerSource();

    int getListenerRadius();

    boolean handleGameEvent(ServerLevel level, Holder<GameEvent> event, GameEvent.Context context, Vec3 sourcePosition);

    default DeliveryMode getDeliveryMode() {
        return DeliveryMode.UNSPECIFIED;
    }
}
