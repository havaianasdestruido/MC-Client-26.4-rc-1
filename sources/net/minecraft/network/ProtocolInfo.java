package net.minecraft.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.PacketListener;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.BundlerInfo;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.util.VisibleForDebug;

/* loaded from: client (1).jar:net/minecraft/network/ProtocolInfo.class */
public interface ProtocolInfo<T extends PacketListener> {

    /* loaded from: client (1).jar:net/minecraft/network/ProtocolInfo$Details.class */
    public interface Details {

        @FunctionalInterface
        /* loaded from: client (1).jar:net/minecraft/network/ProtocolInfo$Details$PacketVisitor.class */
        public interface PacketVisitor {
            void accept(PacketType<?> type, int networkId);
        }

        ConnectionProtocol id();

        PacketFlow flow();

        @VisibleForDebug
        void listPackets(PacketVisitor output);
    }

    /* loaded from: client (1).jar:net/minecraft/network/ProtocolInfo$DetailsProvider.class */
    public interface DetailsProvider {
        Details details();
    }

    ConnectionProtocol id();

    PacketFlow flow();

    StreamCodec<ByteBuf, Packet<? super T>> codec();

    BundlerInfo bundlerInfo();
}
