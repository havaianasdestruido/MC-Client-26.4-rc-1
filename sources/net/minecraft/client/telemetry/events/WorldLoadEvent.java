package net.minecraft.client.telemetry.events;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.telemetry.TelemetryEventSender;
import net.minecraft.client.telemetry.TelemetryEventType;
import net.minecraft.client.telemetry.TelemetryProperty;
import net.minecraft.client.telemetry.TelemetryPropertyMap;
import net.minecraft.world.level.GameType;

/* loaded from: client (1).jar:net/minecraft/client/telemetry/events/WorldLoadEvent.class */
public class WorldLoadEvent {
    private boolean eventSent;
    private TelemetryProperty.GameMode gameMode;
    private String serverBrand;
    private final String minigameName;

    public WorldLoadEvent(final String minigameName) {
        this.minigameName = minigameName;
    }

    public void addProperties(final TelemetryPropertyMap.Builder properties) {
        if (this.serverBrand != null) {
            properties.put(TelemetryProperty.SERVER_MODDED, Boolean.valueOf(!this.serverBrand.equals("vanilla")));
        }
        properties.put(TelemetryProperty.SERVER_TYPE, getServerType());
    }

    private TelemetryProperty.ServerType getServerType() {
        ServerData server = Minecraft.getInstance().getCurrentServer();
        if (server != null && server.isRealm()) {
            return TelemetryProperty.ServerType.REALM;
        }
        if (Minecraft.getInstance().hasSingleplayerServer()) {
            return TelemetryProperty.ServerType.LOCAL;
        }
        return TelemetryProperty.ServerType.OTHER;
    }

    public boolean send(final TelemetryEventSender eventSender, final boolean lastChance) {
        if (this.eventSent || this.gameMode == null) {
            return false;
        }
        if (this.serverBrand == null && !lastChance) {
            return false;
        }
        this.eventSent = true;
        eventSender.send(TelemetryEventType.WORLD_LOADED, properties -> {
            properties.put(TelemetryProperty.GAME_MODE, this.gameMode);
            if (this.minigameName != null) {
                properties.put(TelemetryProperty.REALMS_MAP_CONTENT, this.minigameName);
            }
        });
        return true;
    }

    public boolean wasSent() {
        return this.eventSent;
    }

    public void setGameMode(final GameType type, final boolean hardcore) {
        TelemetryProperty.GameMode gameMode;
        switch (type) {
            case SURVIVAL:
                if (!hardcore) {
                    gameMode = TelemetryProperty.GameMode.SURVIVAL;
                    break;
                } else {
                    gameMode = TelemetryProperty.GameMode.HARDCORE;
                    break;
                }
            case CREATIVE:
                gameMode = TelemetryProperty.GameMode.CREATIVE;
                break;
            case ADVENTURE:
                gameMode = TelemetryProperty.GameMode.ADVENTURE;
                break;
            case SPECTATOR:
                gameMode = TelemetryProperty.GameMode.SPECTATOR;
                break;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
        this.gameMode = gameMode;
    }

    public void setServerBrand(final String serverBrand) {
        this.serverBrand = serverBrand;
    }
}
