package net.minecraft.client.gui.components.debugchart;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Locale;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.CommonColors;
import net.minecraft.util.debugchart.SampleStorage;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/debugchart/PingDebugChart.class */
public class PingDebugChart extends AbstractDebugChart {
    private static final int CHART_TOP_VALUE = 500;

    public PingDebugChart(final Font font, final SampleStorage sampleStorage) {
        super(font, sampleStorage);
    }

    @Override // net.minecraft.client.gui.components.debugchart.AbstractDebugChart
    protected void extractAdditionalLinesAndLabels(final GuiGraphicsExtractor graphics, final int left, final int width, final int bottom) {
        extractStringWithShade(graphics, "500 ms", left + 1, (bottom - 60) + 1);
    }

    @Override // net.minecraft.client.gui.components.debugchart.AbstractDebugChart
    protected String toDisplayString(final double millis) {
        return String.format(Locale.ROOT, "%d ms", Integer.valueOf((int) Math.round(millis)));
    }

    @Override // net.minecraft.client.gui.components.debugchart.AbstractDebugChart
    protected int getSampleHeight(final double millis) {
        return (int) Math.round((millis * 60.0d) / 500.0d);
    }

    @Override // net.minecraft.client.gui.components.debugchart.AbstractDebugChart
    protected int getSampleColor(final long millis) {
        return getSampleColor(millis, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, CommonColors.GREEN, 250.0d, CommonColors.YELLOW, 500.0d, CommonColors.RED);
    }
}
