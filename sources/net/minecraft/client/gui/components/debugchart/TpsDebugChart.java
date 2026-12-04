package net.minecraft.client.gui.components.debugchart;

import java.util.Locale;
import java.util.function.Supplier;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.CommonColors;
import net.minecraft.util.TimeUtil;
import net.minecraft.util.debugchart.SampleStorage;
import net.minecraft.util.debugchart.TpsDebugDimensions;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/debugchart/TpsDebugChart.class */
public class TpsDebugChart extends AbstractDebugChart {
    private static final int TICK_METHOD_COLOR = -6745839;
    private static final int TASK_COLOR = -4548257;
    private static final int OTHER_COLOR = -10547572;
    private final Supplier<Float> msptSupplier;

    public TpsDebugChart(final Font font, final SampleStorage sampleStorage, final Supplier<Float> msptSupplier) {
        super(font, sampleStorage);
        this.msptSupplier = msptSupplier;
    }

    @Override // net.minecraft.client.gui.components.debugchart.AbstractDebugChart
    protected void extractAdditionalLinesAndLabels(final GuiGraphicsExtractor graphics, final int left, final int width, final int bottom) {
        float tps = ((float) TimeUtil.MILLISECONDS_PER_SECOND) / this.msptSupplier.get().floatValue();
        extractStringWithShade(graphics, String.format(Locale.ROOT, "%.1f tps", Float.valueOf(tps)), left + 1, (bottom - 60) + 1);
    }

    @Override // net.minecraft.client.gui.components.debugchart.AbstractDebugChart
    protected void extractAdditionalSampleBars(final GuiGraphicsExtractor graphics, final int bottom, final int currentX, final int sampleIndex) {
        long tickMethodTime = this.sampleStorage.get(sampleIndex, TpsDebugDimensions.TICK_SERVER_METHOD.ordinal());
        int tickMethodHeight = getSampleHeight(tickMethodTime);
        graphics.fill(currentX, bottom - tickMethodHeight, currentX + 1, bottom, TICK_METHOD_COLOR);
        long tasksTime = this.sampleStorage.get(sampleIndex, TpsDebugDimensions.SCHEDULED_TASKS.ordinal());
        int tasksHeight = getSampleHeight(tasksTime);
        graphics.fill(currentX, (bottom - tickMethodHeight) - tasksHeight, currentX + 1, bottom - tickMethodHeight, TASK_COLOR);
        long otherTime = ((this.sampleStorage.get(sampleIndex) - this.sampleStorage.get(sampleIndex, TpsDebugDimensions.IDLE.ordinal())) - tickMethodTime) - tasksTime;
        int otherHeight = getSampleHeight(otherTime);
        graphics.fill(currentX, ((bottom - otherHeight) - tasksHeight) - tickMethodHeight, currentX + 1, (bottom - tasksHeight) - tickMethodHeight, OTHER_COLOR);
    }

    @Override // net.minecraft.client.gui.components.debugchart.AbstractDebugChart
    protected long getValueForAggregation(final int sampleIndex) {
        return this.sampleStorage.get(sampleIndex) - this.sampleStorage.get(sampleIndex, TpsDebugDimensions.IDLE.ordinal());
    }

    @Override // net.minecraft.client.gui.components.debugchart.AbstractDebugChart
    protected String toDisplayString(final double nanos) {
        return String.format(Locale.ROOT, "%d ms", Integer.valueOf((int) Math.round(toMilliseconds(nanos))));
    }

    @Override // net.minecraft.client.gui.components.debugchart.AbstractDebugChart
    protected int getSampleHeight(final double nanos) {
        return (int) Math.round((toMilliseconds(nanos) * 60.0d) / this.msptSupplier.get().floatValue());
    }

    @Override // net.minecraft.client.gui.components.debugchart.AbstractDebugChart
    protected int getSampleColor(final long nanos) {
        float mspt = this.msptSupplier.get().floatValue();
        return getSampleColor(toMilliseconds(nanos), mspt, CommonColors.GREEN, mspt * 1.125d, CommonColors.YELLOW, mspt * 1.25d, CommonColors.RED);
    }

    private static double toMilliseconds(final double nanos) {
        return nanos / 1000000.0d;
    }
}
