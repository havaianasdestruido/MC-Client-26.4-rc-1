package net.minecraft.client;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.Holder;
import net.minecraft.util.Mth;
import net.minecraft.world.clock.ClockInstance;
import net.minecraft.world.clock.ClockManager;
import net.minecraft.world.clock.ClockNetworkState;
import net.minecraft.world.clock.WorldClock;

/* loaded from: client (1).jar:net/minecraft/client/ClientClockManager.class */
public class ClientClockManager implements ClockManager {
    private final Map<Holder<WorldClock>, ClientClockInstance> clocks = new HashMap();
    private long lastTickGameTime;

    @Override // net.minecraft.world.clock.ClockManager
    public /* bridge */ /* synthetic */ ClockInstance getInstance(final Holder definition) {
        return getInstance((Holder<WorldClock>) definition);
    }

    @Override // net.minecraft.world.clock.ClockManager
    public ClientClockInstance getInstance(final Holder<WorldClock> definition) {
        return this.clocks.computeIfAbsent(definition, holder -> {
            return new ClientClockInstance();
        });
    }

    public void tick(final long gameTime) {
        long gameTimeDelta = gameTime - this.lastTickGameTime;
        this.lastTickGameTime = gameTime;
        for (ClientClockInstance instance : this.clocks.values()) {
            double newPartialTicks = instance.partialTick + (gameTimeDelta * instance.rate);
            long fullTicks = Mth.floor(newPartialTicks);
            instance.partialTick = (float) (newPartialTicks - fullTicks);
            instance.totalTicks += fullTicks;
        }
    }

    public void handleUpdates(final long gameTime, final Map<Holder<WorldClock>, ClockNetworkState> updates) {
        tick(gameTime);
        updates.forEach(definition, state -> {
            ClientClockInstance clock = getInstance((Holder<WorldClock>) definition);
            clock.totalTicks = state.totalTicks();
            clock.partialTick = state.partialTick();
            clock.rate = state.rate();
        });
    }

    /* loaded from: client (1).jar:net/minecraft/client/ClientClockManager$ClientClockInstance.class */
    public static class ClientClockInstance implements ClockInstance {
        private long totalTicks;
        private float partialTick;
        private float rate = 1.0f;

        @Override // net.minecraft.world.clock.ClockInstance
        public long totalTicks() {
            return this.totalTicks;
        }

        @Override // net.minecraft.world.clock.ClockInstance
        public float partialTick() {
            return this.partialTick;
        }

        @Override // net.minecraft.world.clock.ClockInstance
        public float rate() {
            return this.rate;
        }

        @Override // net.minecraft.world.clock.ClockInstance
        public boolean isPaused() {
            return this.rate == 0.0f;
        }
    }
}
