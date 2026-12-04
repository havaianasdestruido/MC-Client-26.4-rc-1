package net.minecraft.network;

import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;

/* loaded from: client (1).jar:net/minecraft/network/PacketListener.class */
public interface PacketListener {
    PacketFlow flow();

    ConnectionProtocol protocol();

    void onDisconnect(DisconnectionDetails details);

    boolean isAcceptingMessages();

    default DisconnectionDetails createDisconnectionInfo(final Component reason, final Throwable cause) {
        return new DisconnectionDetails(reason);
    }

    default boolean shouldHandleMessage(final Packet<?> packet) {
        return isAcceptingMessages();
    }

    default void fillCrashReport(final CrashReport crashReport) {
        CrashReportCategory connection = crashReport.addCategory("Connection");
        connection.setDetail("Protocol", () -> {
            return protocol().id();
        });
        connection.setDetail("Flow", () -> {
            return flow().toString();
        });
        fillListenerSpecificCrashDetails(crashReport, connection);
    }

    default void fillListenerSpecificCrashDetails(final CrashReport report, final CrashReportCategory connectionDetails) {
    }
}
