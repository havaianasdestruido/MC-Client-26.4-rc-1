package net.minecraft.client.telemetry;

import java.util.function.Consumer;
import net.minecraft.client.telemetry.TelemetryPropertyMap;

@FunctionalInterface
/* loaded from: client (1).jar:net/minecraft/client/telemetry/TelemetryEventSender.class */
public interface TelemetryEventSender {
    public static final TelemetryEventSender DISABLED = type, buildFunction -> {
    };

    void send(TelemetryEventType type, Consumer<TelemetryPropertyMap.Builder> buildFunction);

    default TelemetryEventSender decorate(final Consumer<TelemetryPropertyMap.Builder> decorator) {
        return type, buildFunction -> {
            send(type, properties -> {
                buildFunction.accept(properties);
                decorator.accept(properties);
            });
        };
    }
}
