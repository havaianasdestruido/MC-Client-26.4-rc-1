package net.minecraft.server.network.config;

import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.configuration.ClientboundCodeOfConductPacket;
import net.minecraft.server.network.ConfigurationTask;

/* loaded from: client (1).jar:net/minecraft/server/network/config/ServerCodeOfConductConfigurationTask.class */
public class ServerCodeOfConductConfigurationTask implements ConfigurationTask {
    public static final ConfigurationTask.Type TYPE = new ConfigurationTask.Type("server_code_of_conduct");
    private final Supplier<String> codeOfConduct;

    public ServerCodeOfConductConfigurationTask(final Supplier<String> codeOfConduct) {
        this.codeOfConduct = codeOfConduct;
    }

    @Override // net.minecraft.server.network.ConfigurationTask
    public void start(final Consumer<Packet<?>> connection) {
        connection.accept(new ClientboundCodeOfConductPacket(this.codeOfConduct.get()));
    }

    @Override // net.minecraft.server.network.ConfigurationTask
    public ConfigurationTask.Type type() {
        return TYPE;
    }
}
