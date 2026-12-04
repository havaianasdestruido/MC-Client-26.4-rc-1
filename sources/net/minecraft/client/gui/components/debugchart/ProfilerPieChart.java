package net.minecraft.client.gui.components.debugchart;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.util.profiling.ProfileResults;
import net.minecraft.util.profiling.ResultField;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/debugchart/ProfilerPieChart.class */
public class ProfilerPieChart {
    public static final int RADIUS = 105;
    public static final int PIE_CHART_THICKNESS = 10;
    private static final DecimalFormat PERCENTAGE_FORMAT = new DecimalFormat("##0.00", DecimalFormatSymbols.getInstance(Locale.ROOT));
    private static final int MARGIN = 5;
    private static final int WIDTH = 260;
    private static final int SUBSEQUENT_LINES_INDENT = 10;
    private final Font font;
    private ProfileResults profilerPieChartResults;
    private String profilerTreePath = "root";
    private int bottomOffset = 0;

    public ProfilerPieChart(final Font font) {
        this.font = font;
    }

    public void setPieChartResults(final ProfileResults results) {
        this.profilerPieChartResults = results;
    }

    public void setBottomOffset(final int bottomOffset) {
        this.bottomOffset = bottomOffset;
    }

    public void extractRenderState(final GuiGraphicsExtractor graphics, final int scaledScreenWidth, final int scaledScreenHeight) {
        if (this.profilerPieChartResults == null) {
            return;
        }
        List<ResultField> list = this.profilerPieChartResults.getTimes(this.profilerTreePath);
        ResultField currentNode = (ResultField) list.removeFirst();
        int chartCenterX = (scaledScreenWidth - 130) - 10;
        int left = chartCenterX - 130;
        int right = chartCenterX + 130;
        int size = list.size();
        Objects.requireNonNull(this.font);
        int textUnderChartHeight = size * 9;
        int bottom = (scaledScreenHeight - this.bottomOffset) - 5;
        int textStartY = bottom - textUnderChartHeight;
        int chartCenterY = (textStartY - 62) - 5;
        String globalPercentage = PERCENTAGE_FORMAT.format(currentNode.globalPercentage) + "%";
        int globalPercentageWidth = this.font.width(globalPercentage);
        int zeroPrefixWidth = this.font.width("[0] ");
        int topTextMaxWidth = (((right - globalPercentageWidth) - 5) - left) - zeroPrefixWidth;
        String currentNodeName = ProfileResults.demanglePath(currentNode.name);
        List<String> currentNodeNameLines = splitNodeName(currentNodeName, topTextMaxWidth, topTextMaxWidth - 10);
        Objects.requireNonNull(this.font);
        int currentNodeNameTop = (chartCenterY - 62) - ((currentNodeNameLines.size() - 1) * 9);
        graphics.fill(left - 5, currentNodeNameTop - 5, right + 5, bottom + 5, -1873784752);
        graphics.profilerChart(list, left, (chartCenterY - 62) + 10, right, chartCenterY + 62);
        String firstLineText = LocalTime.ROOT_LOCALE;
        if (!"unspecified".equals(currentNodeName) && !"root".equals(currentNodeName)) {
            firstLineText = firstLineText + "[0] ";
        }
        graphics.text(this.font, firstLineText + ((String) currentNodeNameLines.getFirst()), left, currentNodeNameTop, -1);
        for (int i = 1; i < currentNodeNameLines.size(); i++) {
            Objects.requireNonNull(this.font);
            graphics.text(this.font, currentNodeNameLines.get(i), left + 10 + zeroPrefixWidth, currentNodeNameTop + (i * 9), -1);
        }
        graphics.text(this.font, globalPercentage, right - globalPercentageWidth, currentNodeNameTop, -1);
        for (int i2 = 0; i2 < list.size(); i2++) {
            ResultField result = list.get(i2);
            StringBuilder string = new StringBuilder();
            if ("unspecified".equals(result.name)) {
                string.append("[?] ");
            } else {
                string.append("[").append(i2 + 1).append("] ");
            }
            String msg = string.append(result.name).toString();
            Objects.requireNonNull(this.font);
            int textY = textStartY + (i2 * 9);
            graphics.text(this.font, msg, left, textY, result.getColor());
            String msg2 = PERCENTAGE_FORMAT.format(result.percentage) + "%";
            graphics.text(this.font, msg2, (right - 50) - this.font.width(msg2), textY, result.getColor());
            String msg3 = PERCENTAGE_FORMAT.format(result.globalPercentage) + "%";
            graphics.text(this.font, msg3, right - this.font.width(msg3), textY, result.getColor());
        }
    }

    private List<String> splitNodeName(final String nodeName, final int firstLineMaxWidth, final int maxWidth) {
        String[] nodeNameSplit = nodeName.split("\\.");
        List<String> lines = new ArrayList<>();
        String currentLine = LocalTime.ROOT_LOCALE;
        int nameIndex = 0;
        while (nameIndex < nodeNameSplit.length) {
            String currentName = nodeNameSplit[nameIndex];
            String currentNameWithPeriod = (nameIndex != 0 ? "." : LocalTime.ROOT_LOCALE) + currentName;
            String newLine = currentLine + currentNameWithPeriod;
            int newWidth = this.font.width(newLine);
            if (newWidth > (!lines.isEmpty() ? maxWidth : firstLineMaxWidth)) {
                if (currentLine.isEmpty()) {
                    lines.add(currentNameWithPeriod);
                    nameIndex++;
                } else {
                    lines.add(currentLine);
                    currentLine = LocalTime.ROOT_LOCALE;
                }
            } else {
                currentLine = newLine;
                nameIndex++;
            }
        }
        if (!currentLine.isEmpty()) {
            lines.add(currentLine);
        }
        return lines;
    }

    public void profilerPieChartKeyPress(int key) {
        int pos;
        if (this.profilerPieChartResults == null) {
            return;
        }
        List<ResultField> list = this.profilerPieChartResults.getTimes(this.profilerTreePath);
        if (list.isEmpty()) {
            return;
        }
        ResultField node = list.remove(0);
        if (key == 0) {
            if (!node.name.isEmpty() && (pos = this.profilerTreePath.lastIndexOf(30)) >= 0) {
                this.profilerTreePath = this.profilerTreePath.substring(0, pos);
                return;
            }
            return;
        }
        int key2 = key - 1;
        if (key2 < list.size() && !"unspecified".equals(list.get(key2).name)) {
            if (!this.profilerTreePath.isEmpty()) {
                this.profilerTreePath += "\u001e";
            }
            this.profilerTreePath += list.get(key2).name;
        }
    }
}
