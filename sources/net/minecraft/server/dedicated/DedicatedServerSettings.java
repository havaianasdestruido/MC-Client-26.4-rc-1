package net.minecraft.server.dedicated;

import java.nio.file.Path;
import java.util.function.UnaryOperator;

/* loaded from: client (1).jar:net/minecraft/server/dedicated/DedicatedServerSettings.class */
public class DedicatedServerSettings {
    private final Path source;
    private DedicatedServerProperties properties;

    public DedicatedServerSettings(final Path source) {
        this.source = source;
        this.properties = DedicatedServerProperties.fromFile(source);
    }

    public DedicatedServerProperties getProperties() {
        return this.properties;
    }

    public void forceSave() {
        this.properties.store(this.source);
    }

    public DedicatedServerSettings update(final UnaryOperator<DedicatedServerProperties> mutator) {
        DedicatedServerProperties dedicatedServerProperties = (DedicatedServerProperties) mutator.apply(this.properties);
        this.properties = dedicatedServerProperties;
        dedicatedServerProperties.store(this.source);
        return this;
    }
}
