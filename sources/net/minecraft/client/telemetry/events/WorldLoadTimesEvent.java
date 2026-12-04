package net.minecraft.client.telemetry.events;

import java.time.Duration;
import net.minecraft.client.telemetry.TelemetryEventSender;
import net.minecraft.client.telemetry.TelemetryEventType;
import net.minecraft.client.telemetry.TelemetryProperty;

/* loaded from: client (1).jar:net/minecraft/client/telemetry/events/WorldLoadTimesEvent.class */
public class WorldLoadTimesEvent {
    private final boolean newWorld;
    private final Duration worldLoadDuration;

    public WorldLoadTimesEvent(final boolean newWorld, final Duration worldLoadDuration) {
        this.worldLoadDuration = worldLoadDuration;
        this.newWorld = newWorld;
    }

    public void send(final TelemetryEventSender eventSender) {
        if (this.worldLoadDuration != null) {
            eventSender.send(TelemetryEventType.WORLD_LOAD_TIMES, event -> {
                event.put(TelemetryProperty.WORLD_LOAD_TIME_MS, Integer.valueOf((int) this.worldLoadDuration.toMillis()));
                event.put(TelemetryProperty.NEW_WORLD, Boolean.valueOf(this.newWorld));
            });
        }
    }
}
