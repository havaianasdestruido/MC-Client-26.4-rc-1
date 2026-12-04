package net.minecraft.client.gui.components;

import java.util.Objects;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.client.gui.screens.LoadingDotsText;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;
import net.minecraft.util.CommonColors;
import net.minecraft.util.Util;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/LoadingDotsWidget.class */
public class LoadingDotsWidget extends AbstractWidget {
    private static final int Y_PADDING = 2;
    private final Font font;

    /* JADX WARN: Illegal instructions before constructor call */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public LoadingDotsWidget(final net.minecraft.client.gui.Font r8, final net.minecraft.network.chat.Component r9) {
        /*
            r7 = this;
            r0 = r7
            r1 = 0
            r2 = 0
            r3 = r8
            r4 = r9
            int r3 = r3.width(r4)
            r4 = 2
            r5 = r8
            java.lang.Object r5 = java.util.Objects.requireNonNull(r5)
            r5 = 9
            int r4 = r4 + r5
            r5 = 6
            int r4 = r4 + r5
            r5 = r8
            java.lang.Object r5 = java.util.Objects.requireNonNull(r5)
            r5 = 9
            int r4 = r4 + r5
            r5 = 2
            int r4 = r4 + r5
            r5 = r9
            r0.<init>(r1, r2, r3, r4, r5)
            r0 = r7
            r1 = r8
            r0.font = r1
            return
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.gui.components.LoadingDotsWidget.<init>(net.minecraft.client.gui.Font, net.minecraft.network.chat.Component):void");
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget
    protected void extractWidgetRenderState(final GuiGraphicsExtractor graphics) {
        int centerX = getX() + (getWidth() / 2);
        Component message = getMessage();
        graphics.text(this.font, message, centerX - (this.font.width(message) / 2), getY() + 2, -1);
        String dots = LoadingDotsText.get(Util.getMillis());
        Font font = this.font;
        int width = centerX - (this.font.width(dots) / 2);
        int bottom = getBottom();
        Objects.requireNonNull(this.font);
        graphics.text(font, dots, width, (bottom - 9) - 2, CommonColors.GRAY);
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget
    protected void updateWidgetNarration(final NarrationElementOutput output) {
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget
    public void playDownSound(final SoundManager soundManager) {
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget, net.minecraft.client.gui.narration.NarratableEntry
    public boolean isActive() {
        return false;
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget, net.minecraft.client.gui.components.events.GuiEventListener, net.minecraft.client.gui.components.events.ContainerEventHandler
    public ComponentPath nextFocusPath(final FocusNavigationEvent navigationEvent) {
        return null;
    }
}
