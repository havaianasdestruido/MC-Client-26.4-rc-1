package net.minecraft.server.network.config;

import java.util.function.Consumer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.configuration.ClientboundFinishConfigurationPacket;
import net.minecraft.server.network.ConfigurationTask;

/* loaded from: client (1).jar:net/minecraft/server/network/config/JoinWorldTask.class */
public class JoinWorldTask implements ConfigurationTask {
    public static final ConfigurationTask.Type TYPE = new ConfigurationTask.Type("join_world");

    @Override // net.minecraft.server.network.ConfigurationTask
    public void start(final Consumer<Packet<?>> connection) {
        connection.accept(ClientboundFinishConfigurationPacket.INSTANCE);
    }

    @Override // net.minecraft.server.network.ConfigurationTask
    public ConfigurationTask.Type type() {
        return TYPE;
    }
}
