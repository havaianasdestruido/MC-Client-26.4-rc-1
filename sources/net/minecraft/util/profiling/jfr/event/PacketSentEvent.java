package net.minecraft.util.profiling.jfr.event;

import java.net.SocketAddress;
import jdk.jfr.EventType;
import jdk.jfr.Label;
import jdk.jfr.Name;

@Name(PacketSentEvent.NAME)
@Label("Network Packet Sent")
/* loaded from: client (1).jar:net/minecraft/util/profiling/jfr/event/PacketSentEvent.class */
public class PacketSentEvent extends PacketEvent {
    public static final String NAME = "minecraft.PacketSent";
    public static final EventType TYPE = EventType.getEventType(PacketSentEvent.class);

    public PacketSentEvent(final String protocolId, final String packetDirection, final String packetId, final SocketAddress remoteAddress, final int writtenBytes) {
        super(protocolId, packetDirection, packetId, remoteAddress, writtenBytes);
    }
}
