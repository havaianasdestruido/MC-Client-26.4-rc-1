package net.minecraft.client.telemetry.events;

import java.time.Duration;
import java.time.Instant;
import net.minecraft.client.telemetry.TelemetryEventSender;

/* loaded from: client (1).jar:net/minecraft/client/telemetry/events/AggregatedTelemetryEvent.class */
public abstract class AggregatedTelemetryEvent {
    private static final int SAMPLE_INTERVAL_MS = 60000;
    private static final int SAMPLES_PER_EVENT = 10;
    private int sampleCount;
    private boolean ticking = false;
    private Instant lastSampleTime;

    public abstract void takeSample();

    public abstract void sendEvent(TelemetryEventSender eventSender);

    public void start() {
        this.ticking = true;
        this.lastSampleTime = Instant.now();
        this.sampleCount = 0;
    }

    public void tick(final TelemetryEventSender eventSender) {
        if (shouldTakeSample()) {
            takeSample();
            this.sampleCount++;
            this.lastSampleTime = Instant.now();
        }
        if (shouldSentEvent()) {
            sendEvent(eventSender);
            this.sampleCount = 0;
        }
    }

    public boolean shouldTakeSample() {
        return this.ticking && this.lastSampleTime != null && Duration.between(this.lastSampleTime, Instant.now()).toMillis() > 60000;
    }

    public boolean shouldSentEvent() {
        return this.sampleCount >= 10;
    }

    public void stop() {
        this.ticking = false;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public int getSampleCount() {
        return this.sampleCount;
    }
}
