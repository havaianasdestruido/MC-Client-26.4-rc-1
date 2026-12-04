package net.minecraft.network;

import com.mojang.logging.LogUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.ClientboundDisconnectPacket;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/network/RateKickingConnection.class */
public class RateKickingConnection extends Connection {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Component EXCEED_REASON = Component.translatable("disconnect.exceeded_packet_rate");
    private final int rateLimitPacketsPerSecond;

    public RateKickingConnection(final int rateLimitPacketsPerSecond) {
        super(PacketFlow.SERVERBOUND);
        this.rateLimitPacketsPerSecond = rateLimitPacketsPerSecond;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.network.Connection
    public void tickSecond() {
        super.tickSecond();
        float averageReceivedPackets = getAverageReceivedPackets();
        if (averageReceivedPackets > this.rateLimitPacketsPerSecond) {
            LOGGER.warn("Player exceeded rate-limit (sent {} packets per second)", Float.valueOf(averageReceivedPackets));
            send(new ClientboundDisconnectPacket(EXCEED_REASON), PacketSendListener.thenRun(() -> {
                disconnect(EXCEED_REASON);
            }));
            setReadOnly();
        }
    }
}
