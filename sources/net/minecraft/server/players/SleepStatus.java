package net.minecraft.server.players;

import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;

/* loaded from: client (1).jar:net/minecraft/server/players/SleepStatus.class */
public class SleepStatus {
    private int activePlayers;
    private int sleepingPlayers;

    public boolean areEnoughSleeping(final int sleepPercentageNeeded) {
        return this.sleepingPlayers >= sleepersNeeded(sleepPercentageNeeded);
    }

    public boolean areEnoughDeepSleeping(final int sleepPercentageNeeded, final List<ServerPlayer> players) {
        int deepSleepers = (int) players.stream().filter((v0) -> {
            return v0.isSleepingLongEnough();
        }).count();
        return deepSleepers >= sleepersNeeded(sleepPercentageNeeded);
    }

    public int sleepersNeeded(final int sleepPercentageNeeded) {
        return Math.max(1, Mth.ceil((this.activePlayers * sleepPercentageNeeded) / 100.0f));
    }

    public void removeAllSleepers() {
        this.sleepingPlayers = 0;
    }

    public int amountSleeping() {
        return this.sleepingPlayers;
    }

    public boolean update(final List<ServerPlayer> players) {
        int oldActivePlayers = this.activePlayers;
        int oldSleepingPlayers = this.sleepingPlayers;
        this.activePlayers = 0;
        this.sleepingPlayers = 0;
        for (ServerPlayer player : players) {
            if (!player.isSpectator()) {
                this.activePlayers++;
                if (player.isSleeping()) {
                    this.sleepingPlayers++;
                }
            }
        }
        return (oldSleepingPlayers > 0 || this.sleepingPlayers > 0) && !(oldActivePlayers == this.activePlayers && oldSleepingPlayers == this.sleepingPlayers);
    }
}
