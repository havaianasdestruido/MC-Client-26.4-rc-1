package com.mojang.renderpearl.frontend;

import com.mojang.jtracy.GpuApi;
import com.mojang.jtracy.GpuContext;
import com.mojang.jtracy.TracyClient;
import com.mojang.renderpearl.api.commands.CommandEncoder;
import com.mojang.renderpearl.api.commands.GpuQueryPool;
import java.util.OptionalLong;
import net.minecraft.client.renderer.item.properties.select.LocalTime;

/* loaded from: client (1).jar:com/mojang/renderpearl/frontend/TracyGpuProfiler.class */
public class TracyGpuProfiler {
    private static final int MAX_QUERIES = 1024;
    private static final long TIME_BETWEEN_CALIBRATION = 5000000000L;
    private final GpuQueryPool queries;
    private final double period;
    private final FrontendGpuDevice device;
    private long calibrationOffset;
    private int head = 0;
    private int tail = 0;
    private final GpuContext context = TracyClient.createGpuContext(GpuApi.OPENGL, System.nanoTime(), 1.0f);
    private long lastCalibrationTime = System.nanoTime();

    public TracyGpuProfiler(final FrontendGpuDevice device) {
        this.queries = device.createTimestampQueryPool(1024);
        this.period = device.getDeviceInfo().timestampPeriod();
        this.device = device;
        this.calibrationOffset = device.getTimestampCalibrationOffset();
    }

    public void close() {
        this.queries.close();
    }

    public void pushZone(final CommandEncoder encoder, final String name) {
        int queryId = nextQueryId();
        encoder.writeTimestamp(this.queries, queryId);
        this.context.beginZone(queryId, name, LocalTime.ROOT_LOCALE, LocalTime.ROOT_LOCALE, 0);
    }

    public void popZone(final CommandEncoder encoder) {
        int queryId = nextQueryId();
        encoder.writeTimestamp(this.queries, queryId);
        this.context.endZone(queryId);
    }

    public void endFrame() {
        if (System.nanoTime() - this.lastCalibrationTime > TIME_BETWEEN_CALIBRATION) {
            this.calibrationOffset = this.device.getTimestampCalibrationOffset();
            this.lastCalibrationTime = System.nanoTime();
        }
        if (this.head < this.tail) {
            OptionalLong[] timestamps = this.queries.getValues(this.tail, 1024 - this.tail);
            for (OptionalLong timestamp : timestamps) {
                if (timestamp.isPresent()) {
                    this.context.submitQueryTimestamp(this.tail, ((long) (timestamp.getAsLong() * this.period)) + this.calibrationOffset);
                    this.tail = (this.tail + 1) % 1024;
                } else {
                    return;
                }
            }
        }
        if (this.tail < this.head) {
            OptionalLong[] timestamps2 = this.queries.getValues(this.tail, this.head - this.tail);
            for (OptionalLong timestamp2 : timestamps2) {
                if (timestamp2.isPresent()) {
                    this.context.submitQueryTimestamp(this.tail, ((long) (timestamp2.getAsLong() * this.period)) + this.calibrationOffset);
                    this.tail = (this.tail + 1) % 1024;
                } else {
                    return;
                }
            }
        }
    }

    private int nextQueryId() {
        int id = this.head;
        this.head = (this.head + 1) % 1024;
        return id;
    }
}
