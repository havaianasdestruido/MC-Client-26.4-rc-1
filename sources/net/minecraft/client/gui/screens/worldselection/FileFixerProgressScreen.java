package net.minecraft.client.gui.screens.worldselection;

import java.util.Objects;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.CommonColors;
import net.minecraft.util.Mth;
import net.minecraft.util.worldupdate.UpgradeProgress;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/worldselection/FileFixerProgressScreen.class */
public class FileFixerProgressScreen extends Screen {
    private static final int PROGRESS_BAR_WIDTH = 200;
    private static final int PROGRESS_BAR_HEIGHT = 2;
    private static final int LINE_SPACING = 3;
    private static final int SECTION_SPACING = 30;
    private static final Component SCANNING = Component.translatable("upgradeWorld.info.scanning");
    private final UpgradeProgress upgradeProgress;
    private Button cancelButton;

    public FileFixerProgressScreen(final UpgradeProgress upgradeProgress) {
        super(Component.translatable("upgradeWorld.title"));
        this.upgradeProgress = upgradeProgress;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Type inference failed for: r1v2, types: [net.minecraft.client.gui.components.Button$Builder] */
    @Override // net.minecraft.client.gui.screens.Screen
    public void init() {
        super.init();
        this.cancelButton = Button.builder(CommonComponents.GUI_CANCEL, button -> {
            this.upgradeProgress.setCanceled();
            button.active = false;
        }).bounds((this.width - 200) / 2, (this.height / 2) + 100, 200, 20).build();
        addRenderableWidget(this.cancelButton);
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override // net.minecraft.client.gui.screens.Screen, net.minecraft.client.gui.components.Renderable
    public void extractRenderState(final GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        int xCenter = this.width / 2;
        int yCenter = this.height / 2;
        int textTop = yCenter - 50;
        extractTitle(graphics, xCenter, textTop);
        int totalFiles = this.upgradeProgress.getTotalFileFixStats().totalOperations();
        if (totalFiles > 0) {
            extractProgress(graphics, xCenter, textTop);
        } else {
            extractScanning(graphics, xCenter, textTop);
        }
    }

    private void extractTitle(final GuiGraphicsExtractor graphics, final int xCenter, final int yTop) {
        graphics.centeredText(this.font, this.title, xCenter, yTop, -1);
    }

    private void extractProgress(final GuiGraphicsExtractor graphics, final int xCenter, final int textTop) {
        UpgradeProgress.FileFixStats typeFileStats = this.upgradeProgress.getTypeFileFixStats();
        UpgradeProgress.FileFixStats totalFileStats = this.upgradeProgress.getTotalFileFixStats();
        UpgradeProgress.FileFixStats runningFileFixerStats = this.upgradeProgress.getRunningFileFixerStats();
        Objects.requireNonNull(this.font);
        int y = textTop + 9 + 3;
        extractProgressBar(graphics, xCenter, y, runningFileFixerStats.getProgress());
        int y2 = y + 7;
        extractFileStats(graphics, xCenter, y2, totalFileStats.finishedOperations(), totalFileStats.totalOperations());
        Objects.requireNonNull(this.font);
        int y3 = y2 + (9 * 2) + 6;
        extractFileFixerCount(graphics, xCenter, y3, runningFileFixerStats.finishedOperations(), runningFileFixerStats.totalOperations());
        Objects.requireNonNull(this.font);
        int y4 = y3 + ((9 + 30) - 5);
        extractTypeText(graphics, xCenter, y4);
        Objects.requireNonNull(this.font);
        int y5 = y4 + 9 + 3;
        extractProgressBar(graphics, xCenter, y5, typeFileStats.getProgress());
        extractTypeProgress(graphics, xCenter, y5 + 7, typeFileStats.getProgress());
    }

    private void extractProgressBar(final GuiGraphicsExtractor graphics, final int xCenter, final int y, final float progress) {
        int barLeft = xCenter - 100;
        int barRight = barLeft + 200;
        int barBottom = y + 2;
        graphics.fill(barLeft, y, barRight, barBottom, -16777216);
        graphics.fill(barLeft, y, barLeft + Math.round(progress * 200.0f), barBottom, CommonColors.GREEN);
    }

    private void extractTypeText(final GuiGraphicsExtractor graphics, final int xCenter, final int y) {
        UpgradeProgress.Type upgradeProgressType = this.upgradeProgress.getType();
        if (upgradeProgressType != null) {
            graphics.centeredText(this.font, upgradeProgressType.label(), xCenter, y, CommonColors.LIGHT_GRAY);
        }
    }

    private void extractTypeProgress(final GuiGraphicsExtractor graphics, final int xCenter, final int y, final float progress) {
        Component percentageText = Component.translatable("upgradeWorld.progress.percentage", Integer.valueOf(Mth.floor(progress * 100.0f)));
        graphics.centeredText(this.font, percentageText, xCenter, y, CommonColors.LIGHT_GRAY);
    }

    private void extractFileStats(final GuiGraphicsExtractor graphics, final int xCenter, final int yStart, final int converted, final int total) {
        Objects.requireNonNull(this.font);
        int lineHeight = 9 + 3;
        graphics.centeredText(this.font, Component.translatable("upgradeWorld.info.converted", Integer.valueOf(converted)), xCenter, yStart, CommonColors.LIGHT_GRAY);
        graphics.centeredText(this.font, Component.translatable("upgradeWorld.info.total", Integer.valueOf(total)), xCenter, yStart + lineHeight, CommonColors.LIGHT_GRAY);
    }

    private void extractScanning(final GuiGraphicsExtractor graphics, final int xCenter, final int textTop) {
        Font font = this.font;
        Component component = SCANNING;
        Objects.requireNonNull(this.font);
        graphics.centeredText(font, component, xCenter, textTop + 9 + 3, CommonColors.LIGHT_GRAY);
    }

    private void extractFileFixerCount(final GuiGraphicsExtractor graphics, final int xCenter, final int y, final int current, final int total) {
        Component percentageText = Component.translatable("upgradeWorld.info.file_fix_stage", Integer.valueOf(current), Integer.valueOf(total));
        graphics.centeredText(this.font, percentageText, xCenter, y, CommonColors.LIGHT_GRAY);
    }
}
