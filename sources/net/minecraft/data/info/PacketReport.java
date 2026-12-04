package net.minecraft.data.info;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.nio.file.Path;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.network.ProtocolInfo;
import net.minecraft.network.protocol.configuration.ConfigurationProtocols;
import net.minecraft.network.protocol.game.GameProtocols;
import net.minecraft.network.protocol.handshake.HandshakeProtocols;
import net.minecraft.network.protocol.login.LoginProtocols;
import net.minecraft.network.protocol.status.StatusProtocols;

/* loaded from: client (1).jar:net/minecraft/data/info/PacketReport.class */
public class PacketReport implements DataProvider {
    private final PackOutput output;

    public PacketReport(final PackOutput output) {
        this.output = output;
    }

    @Override // net.minecraft.data.DataProvider
    public CompletableFuture<?> run(final CachedOutput cache) {
        Path path = this.output.getOutputFolder(PackOutput.Target.REPORTS).resolve("packets.json");
        return DataProvider.saveStable(cache, serializePackets(), path);
    }

    private JsonElement serializePackets() {
        JsonObject protocols = new JsonObject();
        ((Map) Stream.of((Object[]) new ProtocolInfo.DetailsProvider[]{HandshakeProtocols.SERVERBOUND_TEMPLATE, StatusProtocols.CLIENTBOUND_TEMPLATE, StatusProtocols.SERVERBOUND_TEMPLATE, LoginProtocols.CLIENTBOUND_TEMPLATE, LoginProtocols.SERVERBOUND_TEMPLATE, ConfigurationProtocols.CLIENTBOUND_TEMPLATE, ConfigurationProtocols.SERVERBOUND_TEMPLATE, GameProtocols.CLIENTBOUND_TEMPLATE, GameProtocols.SERVERBOUND_TEMPLATE}).map((v0) -> {
            return v0.details();
        }).collect(Collectors.groupingBy((v0) -> {
            return v0.id();
        }))).forEach(protocolId, flows -> {
            JsonObject protocolData = new JsonObject();
            protocols.add(protocolId.id(), protocolData);
            flows.forEach(flow -> {
                JsonObject protocolFlowData = new JsonObject();
                protocolData.add(flow.flow().id(), protocolFlowData);
                flow.listPackets(type, networkId -> {
                    JsonObject packetInfo = new JsonObject();
                    packetInfo.addProperty("protocol_id", Integer.valueOf(networkId));
                    protocolFlowData.add(type.id().toString(), packetInfo);
                });
            });
        });
        return protocols;
    }

    @Override // net.minecraft.data.DataProvider
    public String getName() {
        return "Packet Report";
    }
}
