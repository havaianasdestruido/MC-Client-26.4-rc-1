package net.minecraft.util.profiling.jfr.event;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import jdk.jfr.Category;
import jdk.jfr.DataAmount;
import jdk.jfr.Event;
import jdk.jfr.EventType;
import jdk.jfr.Label;
import jdk.jfr.Name;
import jdk.jfr.Period;
import jdk.jfr.StackTrace;
import net.minecraft.util.profiling.jfr.JfrProfiler;

@Category({JfrProfiler.ROOT_CATEGORY, JfrProfiler.NETWORK_CATEGORY})
@Period("10 s")
@Label("Network Summary")
@StackTrace(false)
@Name(NetworkSummaryEvent.EVENT_NAME)
/* loaded from: client (1).jar:net/minecraft/util/profiling/jfr/event/NetworkSummaryEvent.class */
public class NetworkSummaryEvent extends Event {
    public static final String EVENT_NAME = "minecraft.NetworkSummary";
    public static final EventType TYPE = EventType.getEventType(NetworkSummaryEvent.class);
    @Name("remoteAddress")
    @Label("Remote Address")
    public final String remoteAddress;
    @DataAmount
    @Name(Fields.SENT_BYTES)
    @Label("Sent Bytes")
    public long sentBytes;
    @Name("sentPackets")
    @Label("Sent Packets")
    public int sentPackets;
    @DataAmount
    @Name(Fields.RECEIVED_BYTES)
    @Label("Received Bytes")
    public long receivedBytes;
    @Name("receivedPackets")
    @Label("Received Packets")
    public int receivedPackets;

    public NetworkSummaryEvent(final String remoteAddress) {
        this.remoteAddress = remoteAddress;
    }

    /* loaded from: client (1).jar:net/minecraft/util/profiling/jfr/event/NetworkSummaryEvent$Fields.class */
    public static final class Fields {
        public static final String REMOTE_ADDRESS = "remoteAddress";
        public static final String SENT_BYTES = "sentBytes";
        private static final String SENT_PACKETS = "sentPackets";
        public static final String RECEIVED_BYTES = "receivedBytes";
        private static final String RECEIVED_PACKETS = "receivedPackets";

        private Fields() {
        }
    }

    /* loaded from: client (1).jar:net/minecraft/util/profiling/jfr/event/NetworkSummaryEvent$SumAggregation.class */
    public static final class SumAggregation {
        private final AtomicLong sentBytes = new AtomicLong();
        private final AtomicInteger sentPackets = new AtomicInteger();
        private final AtomicLong receivedBytes = new AtomicLong();
        private final AtomicInteger receivedPackets = new AtomicInteger();
        private final NetworkSummaryEvent event;

        public SumAggregation(final String remoteAddress) {
            this.event = new NetworkSummaryEvent(remoteAddress);
            this.event.begin();
        }

        public void trackSentPacket(final int size) {
            this.sentPackets.incrementAndGet();
            this.sentBytes.addAndGet(size);
        }

        public void trackReceivedPacket(final int size) {
            this.receivedPackets.incrementAndGet();
            this.receivedBytes.addAndGet(size);
        }

        public void commitEvent() {
            this.event.sentBytes = this.sentBytes.get();
            this.event.sentPackets = this.sentPackets.get();
            this.event.receivedBytes = this.receivedBytes.get();
            this.event.receivedPackets = this.receivedPackets.get();
            this.event.commit();
        }
    }
}
