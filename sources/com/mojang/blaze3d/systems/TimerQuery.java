package com.mojang.blaze3d.systems;

import com.mojang.renderpearl.api.commands.CommandEncoder;
import com.mojang.renderpearl.api.commands.GpuQueryPool;
import java.util.OptionalLong;

/* loaded from: client (1).jar:com/mojang/blaze3d/systems/TimerQuery.class */
public class TimerQuery implements AutoCloseable {
    private static final int ROTATIONS = 3;
    private CommandEncoder activeEncoder;
    private int currentRotationIndex;
    private Status status = Status.NOT_RECORDING;
    private final long[] results = new long[3];
    private final GpuQueryPool queryPool = RenderSystem.getDevice().createTimestampQueryPool(6);

    /* loaded from: client (1).jar:com/mojang/blaze3d/systems/TimerQuery$Status.class */
    public enum Status {
        NOT_RECORDING,
        STARTED,
        AWAITING_VALUES
    }

    public void beginProfile() {
        if (this.status != Status.NOT_RECORDING) {
            throw new IllegalStateException("Current profile not ended");
        }
        this.currentRotationIndex++;
        this.currentRotationIndex %= 3;
        this.activeEncoder = RenderSystem.getDevice().createCommandEncoder();
        this.activeEncoder.writeTimestamp(this.queryPool, this.currentRotationIndex * 2);
        this.status = Status.STARTED;
    }

    public void endProfile() {
        if (this.status != Status.STARTED || this.activeEncoder == null) {
            throw new IllegalStateException("endProfile called before beginProfile");
        }
        this.activeEncoder.writeTimestamp(this.queryPool, (this.currentRotationIndex * 2) + 1);
        this.activeEncoder = null;
        this.status = Status.AWAITING_VALUES;
    }

    public long get() {
        long average = 0;
        for (int i = 0; i < this.results.length; i++) {
            average += this.results[i];
        }
        return average / this.results.length;
    }

    @Override // java.lang.AutoCloseable
    public void close() {
        this.queryPool.close();
    }

    public Status getStatus() {
        if (this.status == Status.AWAITING_VALUES) {
            OptionalLong[] timestamps = this.queryPool.getValues(this.currentRotationIndex * 2, 2);
            OptionalLong startValue = timestamps[0];
            OptionalLong endValue = timestamps[1];
            if (startValue.isPresent() && endValue.isPresent()) {
                long delta = endValue.getAsLong() - startValue.getAsLong();
                this.results[this.currentRotationIndex] = ((float) delta) * RenderSystem.getDevice().getDeviceInfo().timestampPeriod();
                this.status = Status.NOT_RECORDING;
            }
        }
        return this.status;
    }
}
