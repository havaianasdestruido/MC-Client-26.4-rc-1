package net.minecraft.client.gui.screens;

import net.minecraft.client.GameNarrator;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ProgressListener;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/ProgressScreen.class */
public class ProgressScreen extends Screen implements ProgressListener {
    private Component header;
    private Component stage;
    private int progress;
    private boolean stop;
    private final boolean clearScreenAfterStop;

    public ProgressScreen(final boolean clearScreenAfterStop) {
        super(GameNarrator.NO_TITLE);
        this.clearScreenAfterStop = clearScreenAfterStop;
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override // net.minecraft.client.gui.screens.Screen
    protected boolean shouldNarrateNavigation() {
        return false;
    }

    @Override // net.minecraft.util.ProgressListener
    public void progressStartNoAbort(final Component string) {
        progressStart(string);
    }

    @Override // net.minecraft.util.ProgressListener
    public void progressStart(final Component string) {
        this.header = string;
        progressStage(Component.translatable("menu.working"));
    }

    @Override // net.minecraft.util.ProgressListener
    public void progressStage(final Component string) {
        this.stage = string;
        progressStagePercentage(0);
    }

    @Override // net.minecraft.util.ProgressListener
    public void progressStagePercentage(final int i) {
        this.progress = i;
    }

    @Override // net.minecraft.util.ProgressListener
    public void stop() {
        this.stop = true;
    }

    @Override // net.minecraft.client.gui.screens.Screen, net.minecraft.client.gui.components.Renderable
    public void extractRenderState(final GuiGraphicsExtractor graphics) {
        if (this.stop) {
            if (this.clearScreenAfterStop) {
                this.minecraft.gui.setScreen(null);
                return;
            }
            return;
        }
        super.extractRenderState(graphics);
        if (this.header != null) {
            graphics.centeredText(this.font, this.header, this.width / 2, 70, -1);
        }
        if (this.stage != null && this.progress != 0) {
            graphics.centeredText(this.font, Component.empty().append(this.stage).append(" " + this.progress + "%"), this.width / 2, 90, -1);
        }
    }
}
