package net.minecraft.client.gui.components.debugchart;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.backend.opengl.GlConst;
import java.util.Locale;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.Mth;
import net.minecraft.util.debugchart.SampleStorage;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/debugchart/BandwidthDebugChart.class */
public class BandwidthDebugChart extends AbstractDebugChart {
    private static final int MIN_COLOR = -16711681;
    private static final int MID_COLOR = -6250241;
    private static final int MAX_COLOR = -65536;
    private static final int KILOBYTE = 1024;
    private static final int MEGABYTE = 1048576;
    private static final int CHART_TOP_VALUE = 1048576;

    public BandwidthDebugChart(final Font font, final SampleStorage sampleStorage) {
        super(font, sampleStorage);
    }

    @Override // net.minecraft.client.gui.components.debugchart.AbstractDebugChart
    protected void extractAdditionalLinesAndLabels(final GuiGraphicsExtractor graphics, final int left, final int width, final int bottom) {
        extractLabeledLineAtValue(graphics, left, width, bottom, 64);
        extractLabeledLineAtValue(graphics, left, width, bottom, 1024);
        extractLabeledLineAtValue(graphics, left, width, bottom, GlConst.GL_COLOR_BUFFER_BIT);
        extractStringWithShade(graphics, toDisplayStringInternal(1048576.0d), left + 1, (bottom - getSampleHeightInternal(1048576.0d)) + 1);
    }

    private void extractLabeledLineAtValue(final GuiGraphicsExtractor graphics, final int left, final int width, final int bottom, final int bytesPerSecond) {
        extractLineWithLabel(graphics, left, width, bottom - getSampleHeightInternal(bytesPerSecond), toDisplayStringInternal(bytesPerSecond));
    }

    private void extractLineWithLabel(final GuiGraphicsExtractor graphics, final int x, final int width, final int y, final String label) {
        extractStringWithShade(graphics, label, x + 1, y + 1);
        graphics.horizontalLine(x, (x + width) - 1, y, -1);
    }

    @Override // net.minecraft.client.gui.components.debugchart.AbstractDebugChart
    protected String toDisplayString(final double bytesPerTick) {
        return toDisplayStringInternal(toBytesPerSecond(bytesPerTick));
    }

    private static String toDisplayStringInternal(final double bytesPerSecond) {
        return bytesPerSecond >= 1048576.0d ? String.format(Locale.ROOT, "%.1f MiB/s", Double.valueOf(bytesPerSecond / 1048576.0d)) : bytesPerSecond >= 1024.0d ? String.format(Locale.ROOT, "%.1f KiB/s", Double.valueOf(bytesPerSecond / 1024.0d)) : String.format(Locale.ROOT, "%d B/s", Integer.valueOf(Mth.floor(bytesPerSecond)));
    }

    @Override // net.minecraft.client.gui.components.debugchart.AbstractDebugChart
    protected int getSampleHeight(final double bytesPerTick) {
        return getSampleHeightInternal(toBytesPerSecond(bytesPerTick));
    }

    private static int getSampleHeightInternal(final double bytesPerSecond) {
        return (int) Math.round((Math.log(bytesPerSecond + 1.0d) * 60.0d) / Math.log(1048576.0d));
    }

    @Override // net.minecraft.client.gui.components.debugchart.AbstractDebugChart
    protected int getSampleColor(final long bytesPerTick) {
        return getSampleColor(toBytesPerSecond(bytesPerTick), RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, MIN_COLOR, 8192.0d, MID_COLOR, 1.048576E7d, -65536);
    }

    private static double toBytesPerSecond(final double bytesPerTick) {
        return bytesPerTick * 20.0d;
    }
}
