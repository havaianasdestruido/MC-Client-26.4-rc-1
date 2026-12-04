package net.minecraft.network.protocol;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;
import net.minecraft.network.PacketListener;

/* loaded from: client (1).jar:net/minecraft/network/protocol/BundlerInfo.class */
public interface BundlerInfo {
    public static final int BUNDLE_SIZE_LIMIT = 4096;

    /* loaded from: client (1).jar:net/minecraft/network/protocol/BundlerInfo$Bundler.class */
    public interface Bundler {
        Packet<?> addPacket(Packet<?> packet);
    }

    void unbundlePacket(Packet<?> packet, Consumer<Packet<?>> output);

    Bundler startPacketBundling(Packet<?> packet);

    static <T extends PacketListener, P extends BundlePacket<? super T>> BundlerInfo createForPacket(final PacketType<P> bundlePacketType, final Function<Iterable<Packet<? super T>>, P> constructor, final BundleDelimiterPacket<? super T> delimiterPacket) {
        return new BundlerInfo() { // from class: net.minecraft.network.protocol.BundlerInfo.1
            @Override // net.minecraft.network.protocol.BundlerInfo
            public void unbundlePacket(final Packet<?> packet, final Consumer<Packet<?>> output) {
                if (packet.type() == PacketType.this) {
                    output.accept(delimiterPacket);
                    ((BundlePacket) packet).subPackets().forEach(output);
                    output.accept(delimiterPacket);
                    return;
                }
                output.accept(packet);
            }

            @Override // net.minecraft.network.protocol.BundlerInfo
            public Bundler startPacketBundling(final Packet<?> packet) {
                if (packet == delimiterPacket) {
                    final BundleDelimiterPacket bundleDelimiterPacket = delimiterPacket;
                    final Function function = constructor;
                    return new Bundler(this) { // from class: net.minecraft.network.protocol.BundlerInfo.1.1
                        private final List<Packet<? super T>> bundlePackets;

                        {
                            Objects.requireNonNull(this);
                            this.bundlePackets = new ArrayList();
                        }

                        @Override // net.minecraft.network.protocol.BundlerInfo.Bundler
                        public Packet<?> addPacket(final Packet<?> packet2) {
                            if (packet2 == bundleDelimiterPacket) {
                                return (Packet) function.apply(this.bundlePackets);
                            }
                            if (this.bundlePackets.size() < 4096) {
                                this.bundlePackets.add(packet2);
                                return null;
                            }
                            throw new IllegalStateException("Too many packets in a bundle");
                        }
                    };
                }
                return null;
            }
        };
    }
}
