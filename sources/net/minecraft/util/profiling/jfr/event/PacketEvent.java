package net.minecraft.util.profiling.jfr.event;

import java.net.SocketAddress;
import jdk.jfr.Category;
import jdk.jfr.DataAmount;
import jdk.jfr.Enabled;
import jdk.jfr.Event;
import jdk.jfr.Label;
import jdk.jfr.Name;
import jdk.jfr.StackTrace;
import net.minecraft.util.profiling.jfr.JfrProfiler;

@Enabled(false)
@Category({JfrProfiler.ROOT_CATEGORY, JfrProfiler.NETWORK_CATEGORY})
@StackTrace(false)
/* loaded from: client (1).jar:net/minecraft/util/profiling/jfr/event/PacketEvent.class */
public abstract class PacketEvent extends Event {
    @Name(Fields.PROTOCOL_ID)
    @Label("Protocol Id")
    public final String protocolId;
    @Name(Fields.PACKET_DIRECTION)
    @Label("Packet Direction")
    public final String packetDirection;
    @Name(Fields.PACKET_ID)
    @Label("Packet Id")
    public final String packetId;
    @Name("remoteAddress")
    @Label("Remote Address")
    public final String remoteAddress;
    @DataAmount
    @Name("bytes")
    @Label("Bytes")
    public final int bytes;

    public PacketEvent(final String protocolId, final String packetDirection, final String packetId, final SocketAddress remoteAddress, final int bytes) {
        this.protocolId = protocolId;
        this.packetDirection = packetDirection;
        this.packetId = packetId;
        this.remoteAddress = remoteAddress.toString();
        this.bytes = bytes;
    }

    /* loaded from: client (1).jar:net/minecraft/util/profiling/jfr/event/PacketEvent$Fields.class */
    public static final class Fields {
        public static final String REMOTE_ADDRESS = "remoteAddress";
        public static final String PROTOCOL_ID = "protocolId";
        public static final String PACKET_DIRECTION = "packetDirection";
        public static final String PACKET_ID = "packetId";
        public static final String BYTES = "bytes";

        private Fields() {
        }
    }
}
