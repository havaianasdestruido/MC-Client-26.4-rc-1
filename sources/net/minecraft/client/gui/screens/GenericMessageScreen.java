package net.minecraft.client.gui.screens;

import java.util.Objects;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.FocusableTextWidget;
import net.minecraft.network.chat.Component;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/GenericMessageScreen.class */
public class GenericMessageScreen extends Screen {
    private FocusableTextWidget textWidget;

    public GenericMessageScreen(final Component title) {
        super(title);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.screens.Screen
    public void init() {
        this.textWidget = (FocusableTextWidget) addRenderableWidget(FocusableTextWidget.builder(this.title, this.font, 12).textWidth(this.font.width(this.title)).build());
        repositionElements();
    }

    @Override // net.minecraft.client.gui.screens.Screen
    protected void repositionElements() {
        if (this.textWidget != null) {
            Objects.requireNonNull(this.font);
            this.textWidget.setPosition((this.width / 2) - (this.textWidget.getWidth() / 2), (this.height / 2) - (9 / 2));
        }
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override // net.minecraft.client.gui.screens.Screen
    protected boolean shouldNarrateNavigation() {
        return false;
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void extractBackground(final GuiGraphicsExtractor graphics) {
        extractPanorama(graphics);
        extractBlurredBackground(graphics);
        extractMenuBackground(graphics);
    }
}
