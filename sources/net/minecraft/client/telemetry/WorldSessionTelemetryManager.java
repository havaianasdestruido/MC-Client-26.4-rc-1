package net.minecraft.client.telemetry;

import java.time.Duration;
import java.util.UUID;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.client.telemetry.events.PerformanceMetricsEvent;
import net.minecraft.client.telemetry.events.WorldLoadEvent;
import net.minecraft.client.telemetry.events.WorldLoadTimesEvent;
import net.minecraft.client.telemetry.events.WorldUnloadEvent;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;

/* loaded from: client (1).jar:net/minecraft/client/telemetry/WorldSessionTelemetryManager.class */
public class WorldSessionTelemetryManager {
    private final TelemetryEventSender eventSender;
    private final WorldLoadEvent worldLoadEvent;
    private final WorldLoadTimesEvent worldLoadTimesEvent;
    private final UUID worldSessionId = UUID.randomUUID();
    private final WorldUnloadEvent worldUnloadEvent = new WorldUnloadEvent();
    private final PerformanceMetricsEvent performanceMetricsEvent = new PerformanceMetricsEvent();

    public WorldSessionTelemetryManager(final TelemetryEventSender eventSender, final boolean newWorld, final Duration worldLoadDuration, final String minigameName, final UUID sessionId) {
        this.worldLoadEvent = new WorldLoadEvent(minigameName);
        this.worldLoadTimesEvent = new WorldLoadTimesEvent(newWorld, worldLoadDuration);
        this.eventSender = eventSender.decorate(properties -> {
            this.worldLoadEvent.addProperties(properties);
            properties.put(TelemetryProperty.WORLD_SESSION_ID, this.worldSessionId);
            properties.put(TelemetryProperty.SERVER_SESSION_ID, sessionId);
        });
    }

    public void tick() {
        this.performanceMetricsEvent.tick(this.eventSender);
    }

    public void onPlayerInfoReceived(final GameType type, final boolean hardcore) {
        this.worldLoadEvent.setGameMode(type, hardcore);
        this.worldUnloadEvent.onPlayerInfoReceived();
        worldSessionStart();
    }

    public void onServerBrandReceived(final String serverBrand) {
        this.worldLoadEvent.setServerBrand(serverBrand);
        worldSessionStart();
    }

    public void setTime(final long gameTime) {
        this.worldUnloadEvent.setTime(gameTime);
    }

    public void worldSessionStart() {
        if (this.worldLoadEvent.send(this.eventSender, false)) {
            this.worldLoadTimesEvent.send(this.eventSender);
            this.performanceMetricsEvent.start();
        }
    }

    public void onDisconnect() {
        this.worldLoadEvent.send(this.eventSender, true);
        this.performanceMetricsEvent.stop();
        if (this.worldLoadEvent.wasSent()) {
            this.worldUnloadEvent.send(this.eventSender);
        }
    }

    public void onAdvancementDone(final Level level, final AdvancementHolder holder) {
        Identifier advancementId = holder.id();
        if (holder.value().sendsTelemetryEvent() && "minecraft".equals(advancementId.getNamespace())) {
            long gameTime = level.getGameTime();
            this.eventSender.send(TelemetryEventType.ADVANCEMENT_MADE, properties -> {
                properties.put(TelemetryProperty.ADVANCEMENT_ID, advancementId.toString());
                properties.put(TelemetryProperty.ADVANCEMENT_GAME_TIME, Long.valueOf(gameTime));
            });
        }
    }
}
