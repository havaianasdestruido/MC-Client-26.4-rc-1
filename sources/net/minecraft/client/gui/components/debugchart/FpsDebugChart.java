package net.minecraft.client.gui.components.debugchart;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.CommonColors;
import net.minecraft.util.debugchart.SampleStorage;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/debugchart/FpsDebugChart.class */
public class FpsDebugChart extends AbstractDebugChart {
    private static final int CHART_TOP_FPS = 30;
    private static final double CHART_TOP_VALUE = 33.333333333333336d;

    public FpsDebugChart(final Font font, final SampleStorage sampleStorage) {
        super(font, sampleStorage);
    }

    @Override // net.minecraft.client.gui.components.debugchart.AbstractDebugChart
    protected void extractAdditionalLinesAndLabels(final GuiGraphicsExtractor graphics, final int left, final int width, final int bottom) {
        extractStringWithShade(graphics, "30 fps", left + 1, (bottom - 60) + 1);
        extractStringWithShade(graphics, "60 fps", left + 1, (bottom - 30) + 1);
        graphics.horizontalLine(left, (left + width) - 1, bottom - 30, -1);
        int framerateLimit = Minecraft.getInstance().options.framerateLimit().get().intValue();
        if (framerateLimit > 0 && framerateLimit <= 250) {
            graphics.horizontalLine(left, (left + width) - 1, (bottom - getSampleHeight(1.0E9d / framerateLimit)) - 1, -16711681);
        }
    }

    @Override // net.minecraft.client.gui.components.debugchart.AbstractDebugChart
    protected String toDisplayString(final double nanos) {
        return String.format(Locale.ROOT, "%d ms", Integer.valueOf((int) Math.round(toMilliseconds(nanos))));
    }

    @Override // net.minecraft.client.gui.components.debugchart.AbstractDebugChart
    protected int getSampleHeight(final double nanos) {
        return (int) Math.round((toMilliseconds(nanos) * 60.0d) / CHART_TOP_VALUE);
    }

    @Override // net.minecraft.client.gui.components.debugchart.AbstractDebugChart
    protected int getSampleColor(final long nanos) {
        return getSampleColor(toMilliseconds(nanos), RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, CommonColors.GREEN, 28.0d, CommonColors.YELLOW, 56.0d, CommonColors.RED);
    }

    private static double toMilliseconds(final double nanos) {
        return nanos / 1000000.0d;
    }
}
