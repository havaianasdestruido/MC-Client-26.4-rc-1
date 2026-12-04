package net.minecraft.client.gui.components.debugchart;

import java.util.Objects;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.ARGB;
import net.minecraft.util.debugchart.SampleStorage;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/debugchart/AbstractDebugChart.class */
public abstract class AbstractDebugChart {
    protected static final int CHART_HEIGHT = 60;
    protected static final int LINE_WIDTH = 1;
    protected final Font font;
    protected final SampleStorage sampleStorage;

    protected abstract String toDisplayString(double sample);

    protected abstract int getSampleHeight(double sample);

    protected abstract int getSampleColor(long sample);

    /* JADX INFO: Access modifiers changed from: protected */
    public AbstractDebugChart(final Font font, final SampleStorage sampleStorage) {
        this.font = font;
        this.sampleStorage = sampleStorage;
    }

    public int getWidth(final int maxWidth) {
        return Math.min(this.sampleStorage.capacity() + 2, maxWidth);
    }

    public int getFullHeight() {
        Objects.requireNonNull(this.font);
        return 60 + 9;
    }

    public void extractRenderState(final GuiGraphicsExtractor graphics, final int left, final int width, final int bottom) {
        graphics.fill(left, bottom - 60, left + width, bottom, -1873784752);
        long avg = 0;
        long min = 2147483647L;
        long max = -2147483648L;
        int startIndex = Math.max(0, this.sampleStorage.capacity() - (width - 2));
        int sampleCount = this.sampleStorage.size() - startIndex;
        for (int i = 0; i < sampleCount; i++) {
            int currentX = left + i + 1;
            int sampleIndex = startIndex + i;
            long valueForAggregation = getValueForAggregation(sampleIndex);
            min = Math.min(min, valueForAggregation);
            max = Math.max(max, valueForAggregation);
            avg += valueForAggregation;
            extractSampleBars(graphics, bottom, currentX, sampleIndex);
        }
        graphics.horizontalLine(left, (left + width) - 1, bottom - 60, -1);
        graphics.horizontalLine(left, (left + width) - 1, bottom - 1, -1);
        graphics.verticalLine(left, bottom - 60, bottom, -1);
        graphics.verticalLine((left + width) - 1, bottom - 60, bottom, -1);
        if (sampleCount > 0) {
            String minText = toDisplayString(min) + " min";
            String avgText = toDisplayString(avg / sampleCount) + " avg";
            String maxText = toDisplayString(max) + " max";
            Objects.requireNonNull(this.font);
            graphics.text(this.font, minText, left + 2, (bottom - 60) - 9, -2039584);
            Objects.requireNonNull(this.font);
            graphics.centeredText(this.font, avgText, left + (width / 2), (bottom - 60) - 9, -2039584);
            Objects.requireNonNull(this.font);
            graphics.text(this.font, maxText, ((left + width) - this.font.width(maxText)) - 2, (bottom - 60) - 9, -2039584);
        }
        extractAdditionalLinesAndLabels(graphics, left, width, bottom);
    }

    protected void extractSampleBars(final GuiGraphicsExtractor graphics, final int bottom, final int currentX, final int sampleIndex) {
        extractMainSampleBar(graphics, bottom, currentX, sampleIndex);
        extractAdditionalSampleBars(graphics, bottom, currentX, sampleIndex);
    }

    protected void extractMainSampleBar(final GuiGraphicsExtractor graphics, final int bottom, final int currentX, final int sampleIndex) {
        long value = this.sampleStorage.get(sampleIndex);
        int sampleHeight = getSampleHeight(value);
        int color = getSampleColor(value);
        graphics.fill(currentX, bottom - sampleHeight, currentX + 1, bottom, color);
    }

    protected void extractAdditionalSampleBars(final GuiGraphicsExtractor graphics, final int bottom, final int currentX, final int sampleIndex) {
    }

    protected long getValueForAggregation(final int sampleIndex) {
        return this.sampleStorage.get(sampleIndex);
    }

    protected void extractAdditionalLinesAndLabels(final GuiGraphicsExtractor graphics, final int left, final int width, final int bottom) {
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void extractStringWithShade(final GuiGraphicsExtractor graphics, final String str, final int x, final int y) {
        Objects.requireNonNull(this.font);
        graphics.fill(x, y, x + this.font.width(str) + 1, y + 9, -1873784752);
        graphics.text(this.font, str, x + 1, y + 1, -2039584, false);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public int getSampleColor(double sample, final double min, final int minColor, final double mid, final int midColor, final double max, final int maxColor) {
        double sample2 = Math.clamp(sample, min, max);
        if (sample2 < mid) {
            return ARGB.srgbLerp((float) ((sample2 - min) / (mid - min)), minColor, midColor);
        }
        return ARGB.srgbLerp((float) ((sample2 - mid) / (max - mid)), midColor, maxColor);
    }
}
