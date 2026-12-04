package net.minecraft.client.gui.components.debug;

import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.network.Connection;
import net.minecraft.server.ServerTickRateManager;
import net.minecraft.world.TickRateManager;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/debug/DebugEntryTps.class */
public class DebugEntryTps implements DebugScreenEntry {
    @Override // net.minecraft.client.gui.components.debug.DebugScreenEntry
    public void display(final DebugScreenDisplayer displayer, final Level serverOrClientLevel, final LevelChunk clientChunk, final LevelChunk serverChunk) {
        Minecraft minecraft = Minecraft.getInstance();
        IntegratedServer server = minecraft.getSingleplayerServer();
        ClientPacketListener connectionListener = minecraft.getConnection();
        if (connectionListener == null || serverOrClientLevel == null) {
            return;
        }
        Connection connection = connectionListener.getConnection();
        float averageSentPackets = connection.getAverageSentPackets();
        float averageReceivedPackets = connection.getAverageReceivedPackets();
        displayer.addFactToGroup(DebugGroups.MISC, "Server", fact -> {
            String runStatus;
            TickRateManager tickRateManager = serverOrClientLevel.tickRateManager();
            if (tickRateManager.isSteppingForward()) {
                runStatus = "frozen - stepping";
            } else if (tickRateManager.isFrozen()) {
                runStatus = "frozen";
            } else {
                runStatus = LocalTime.ROOT_LOCALE;
            }
            if (server != null) {
                ServerTickRateManager serverTickRateManager = server.tickRateManager();
                boolean isSpriting = serverTickRateManager.isSprinting();
                if (isSpriting) {
                    runStatus = "sprinting";
                }
                String tpsTarget = isSpriting ? "-" : String.format(Locale.ROOT, "%.1f", Float.valueOf(tickRateManager.millisecondsPerTick()));
                fact.value("Integrated").text(" @ ").formattedValue("%.1f", Float.valueOf(server.getCurrentSmoothedTickTime())).text("/").value(tpsTarget).text(" ms");
            } else {
                fact.text("\"").value(connectionListener.serverBrand()).text("\"");
            }
            if (!runStatus.isEmpty()) {
                fact.text(" (").value(runStatus).text(")");
            }
        });
        displayer.addFactToGroup(DebugGroups.MISC, "Packets", fact2 -> {
            fact2.formattedValue("%.0f", Float.valueOf(averageSentPackets)).text(" tx, ").formattedValue("%.0f", Float.valueOf(averageReceivedPackets)).text(" rx");
        });
    }

    @Override // net.minecraft.client.gui.components.debug.DebugScreenEntry
    public boolean isAllowed(final boolean reducedDebugInfo) {
        return true;
    }
}
