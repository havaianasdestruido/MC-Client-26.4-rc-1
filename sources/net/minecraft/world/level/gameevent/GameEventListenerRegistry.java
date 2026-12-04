package net.minecraft.world.level.gameevent;

import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/level/gameevent/GameEventListenerRegistry.class */
public interface GameEventListenerRegistry {
    public static final GameEventListenerRegistry NOOP = new GameEventListenerRegistry() { // from class: net.minecraft.world.level.gameevent.GameEventListenerRegistry.1
        @Override // net.minecraft.world.level.gameevent.GameEventListenerRegistry
        public boolean isEmpty() {
            return true;
        }

        @Override // net.minecraft.world.level.gameevent.GameEventListenerRegistry
        public void register(final GameEventListener listener) {
        }

        @Override // net.minecraft.world.level.gameevent.GameEventListenerRegistry
        public void unregister(final GameEventListener listener) {
        }

        @Override // net.minecraft.world.level.gameevent.GameEventListenerRegistry
        public boolean visitInRangeListeners(final Holder<GameEvent> event, final Vec3 sourcePosition, final GameEvent.Context context, final ListenerVisitor action) {
            return false;
        }
    };

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/world/level/gameevent/GameEventListenerRegistry$ListenerVisitor.class */
    public interface ListenerVisitor {
        void visit(GameEventListener listener, Vec3 position);
    }

    boolean isEmpty();

    void register(GameEventListener listener);

    void unregister(GameEventListener listener);

    boolean visitInRangeListeners(Holder<GameEvent> event, Vec3 sourcePosition, GameEvent.Context context, ListenerVisitor action);
}
