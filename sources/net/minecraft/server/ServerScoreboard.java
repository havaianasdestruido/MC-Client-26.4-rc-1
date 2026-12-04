package net.minecraft.server;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundResetScorePacket;
import net.minecraft.network.protocol.game.ClientboundSetDisplayObjectivePacket;
import net.minecraft.network.protocol.game.ClientboundSetObjectivePacket;
import net.minecraft.network.protocol.game.ClientboundSetPlayerTeamPacket;
import net.minecraft.network.protocol.game.ClientboundSetScorePacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerScoreEntry;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Score;
import net.minecraft.world.scores.ScoreHolder;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.ScoreboardSaveData;

/* loaded from: client (1).jar:net/minecraft/server/ServerScoreboard.class */
public class ServerScoreboard extends Scoreboard {
    private final MinecraftServer server;
    private final Set<Objective> trackedObjectives = new HashSet();
    private boolean dirty;

    public ServerScoreboard(final MinecraftServer server) {
        this.server = server;
    }

    public void load(final ScoreboardSaveData.Packed data) {
        data.objectives().forEach(x$0 -> {
            this.loadObjective(x$0);
        });
        data.scores().forEach(x$02 -> {
            this.loadPlayerScore(x$02);
        });
        data.displaySlots().forEach(slot, name -> {
            Objective objective = getObjective(name);
            setDisplayObjective(slot, objective);
        });
        data.teams().forEach(x$03 -> {
            this.loadPlayerTeam(x$03);
        });
    }

    private ScoreboardSaveData.Packed store() {
        return new ScoreboardSaveData.Packed(packObjectives(), packPlayerScores(), packDisplaySlots(), packPlayerTeams());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.scores.Scoreboard
    public void onScoreChanged(final ScoreHolder owner, final Objective objective, final Score score) {
        super.onScoreChanged(owner, objective, score);
        if (this.trackedObjectives.contains(objective)) {
            this.server.getPlayerList().broadcastAll(new ClientboundSetScorePacket(owner.getScoreboardName(), objective.getName(), score.value(), Optional.ofNullable(score.display()), Optional.ofNullable(score.numberFormat())));
        }
        setDirty();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.scores.Scoreboard
    public void onScoreLockChanged(final ScoreHolder owner, final Objective objective) {
        super.onScoreLockChanged(owner, objective);
        setDirty();
    }

    @Override // net.minecraft.world.scores.Scoreboard
    public void onPlayerRemoved(final ScoreHolder player) {
        super.onPlayerRemoved(player);
        if (!this.trackedObjectives.isEmpty()) {
            this.server.getPlayerList().broadcastAll(new ClientboundResetScorePacket(player.getScoreboardName(), null));
        }
        setDirty();
    }

    @Override // net.minecraft.world.scores.Scoreboard
    public void onPlayerScoreRemoved(final ScoreHolder player, final Objective objective) {
        super.onPlayerScoreRemoved(player, objective);
        if (this.trackedObjectives.contains(objective)) {
            this.server.getPlayerList().broadcastAll(new ClientboundResetScorePacket(player.getScoreboardName(), objective.getName()));
        }
        setDirty();
    }

    @Override // net.minecraft.world.scores.Scoreboard
    public void setDisplayObjective(final DisplaySlot slot, final Objective objective) {
        Objective old = getDisplayObjective(slot);
        super.setDisplayObjective(slot, objective);
        if (old != objective && old != null) {
            if (getObjectiveDisplaySlotCount(old) > 0) {
                this.server.getPlayerList().broadcastAll(new ClientboundSetDisplayObjectivePacket(slot, objective));
            } else {
                stopTrackingObjective(old);
            }
        }
        if (objective != null) {
            if (this.trackedObjectives.contains(objective)) {
                this.server.getPlayerList().broadcastAll(new ClientboundSetDisplayObjectivePacket(slot, objective));
            } else {
                startTrackingObjective(objective);
            }
        }
        setDirty();
    }

    @Override // net.minecraft.world.scores.Scoreboard
    public boolean addPlayerToTeam(final String player, final PlayerTeam team) {
        if (super.addPlayerToTeam(player, team)) {
            this.server.getPlayerList().broadcastAll(ClientboundSetPlayerTeamPacket.createPlayerPacket(team, player, ClientboundSetPlayerTeamPacket.Action.ADD));
            updatePlayerWaypoint(player);
            setDirty();
            return true;
        }
        return false;
    }

    @Override // net.minecraft.world.scores.Scoreboard
    public void removePlayerFromTeam(final String player, final PlayerTeam team) {
        super.removePlayerFromTeam(player, team);
        this.server.getPlayerList().broadcastAll(ClientboundSetPlayerTeamPacket.createPlayerPacket(team, player, ClientboundSetPlayerTeamPacket.Action.REMOVE));
        updatePlayerWaypoint(player);
        setDirty();
    }

    @Override // net.minecraft.world.scores.Scoreboard
    public void onObjectiveAdded(final Objective objective) {
        super.onObjectiveAdded(objective);
        setDirty();
    }

    @Override // net.minecraft.world.scores.Scoreboard
    public void onObjectiveChanged(final Objective objective) {
        super.onObjectiveChanged(objective);
        if (this.trackedObjectives.contains(objective)) {
            this.server.getPlayerList().broadcastAll(new ClientboundSetObjectivePacket(objective, 2));
        }
        setDirty();
    }

    @Override // net.minecraft.world.scores.Scoreboard
    public void onObjectiveRemoved(final Objective objective) {
        super.onObjectiveRemoved(objective);
        if (this.trackedObjectives.contains(objective)) {
            stopTrackingObjective(objective);
        }
        setDirty();
    }

    @Override // net.minecraft.world.scores.Scoreboard
    public void onTeamAdded(final PlayerTeam team) {
        super.onTeamAdded(team);
        this.server.getPlayerList().broadcastAll(ClientboundSetPlayerTeamPacket.createAddOrModifyPacket(team, true));
        setDirty();
    }

    @Override // net.minecraft.world.scores.Scoreboard
    public void onTeamChanged(final PlayerTeam team) {
        super.onTeamChanged(team);
        this.server.getPlayerList().broadcastAll(ClientboundSetPlayerTeamPacket.createAddOrModifyPacket(team, false));
        updateTeamWaypoints(team);
        setDirty();
    }

    @Override // net.minecraft.world.scores.Scoreboard
    public void onTeamRemoved(final PlayerTeam team) {
        super.onTeamRemoved(team);
        this.server.getPlayerList().broadcastAll(ClientboundSetPlayerTeamPacket.createRemovePacket(team));
        updateTeamWaypoints(team);
        setDirty();
    }

    protected void setDirty() {
        this.dirty = true;
    }

    public void storeToSaveDataIfDirty(final ScoreboardSaveData saveData) {
        if (this.dirty) {
            this.dirty = false;
            saveData.setData(store());
        }
    }

    public List<Packet<?>> getStartTrackingPackets(final Objective objective) {
        DisplaySlot[] values;
        List<Packet<?>> packets = new ArrayList<>();
        packets.add(new ClientboundSetObjectivePacket(objective, 0));
        for (DisplaySlot slot : DisplaySlot.values()) {
            if (getDisplayObjective(slot) == objective) {
                packets.add(new ClientboundSetDisplayObjectivePacket(slot, objective));
            }
        }
        for (PlayerScoreEntry score : listPlayerScores(objective)) {
            packets.add(new ClientboundSetScorePacket(score.owner(), objective.getName(), score.value(), Optional.ofNullable(score.display()), Optional.ofNullable(score.numberFormatOverride())));
        }
        return packets;
    }

    public void startTrackingObjective(final Objective objective) {
        List<Packet<?>> packets = getStartTrackingPackets(objective);
        for (ServerPlayer player : this.server.getPlayerList().getPlayers()) {
            for (Packet<?> packet : packets) {
                player.connection.send(packet);
            }
        }
        this.trackedObjectives.add(objective);
    }

    public List<Packet<?>> getStopTrackingPackets(final Objective objective) {
        DisplaySlot[] values;
        List<Packet<?>> packets = new ArrayList<>();
        packets.add(new ClientboundSetObjectivePacket(objective, 1));
        for (DisplaySlot slot : DisplaySlot.values()) {
            if (getDisplayObjective(slot) == objective) {
                packets.add(new ClientboundSetDisplayObjectivePacket(slot, objective));
            }
        }
        return packets;
    }

    public void stopTrackingObjective(final Objective objective) {
        List<Packet<?>> packets = getStopTrackingPackets(objective);
        for (ServerPlayer player : this.server.getPlayerList().getPlayers()) {
            for (Packet<?> packet : packets) {
                player.connection.send(packet);
            }
        }
        this.trackedObjectives.remove(objective);
    }

    public int getObjectiveDisplaySlotCount(final Objective objective) {
        DisplaySlot[] values;
        int count = 0;
        for (DisplaySlot slot : DisplaySlot.values()) {
            if (getDisplayObjective(slot) == objective) {
                count++;
            }
        }
        return count;
    }

    private void updatePlayerWaypoint(final String player) {
        ServerPlayer serverPlayer = this.server.getPlayerList().getPlayerByName(player);
        if (serverPlayer != null) {
            serverPlayer.level().getWaypointManager().remakeConnections(serverPlayer);
        }
    }

    private void updateTeamWaypoints(final PlayerTeam team) {
        for (ServerLevel level : this.server.getAllLevels()) {
            team.getPlayers().stream().map(name -> {
                return this.server.getPlayerList().getPlayerByName(name);
            }).filter((v0) -> {
                return Objects.nonNull(v0);
            }).forEach(player -> {
                level.getWaypointManager().remakeConnections(player);
            });
        }
    }
}
