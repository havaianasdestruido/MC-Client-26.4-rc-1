package net.minecraft.client.gui.screens.dialog;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.layouts.FrameLayout;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/dialog/WaitingForResponseScreen.class */
public class WaitingForResponseScreen extends Screen {
    private static final Component TITLE = Component.translatable("gui.waitingForResponse.title");
    private static final Component[] BUTTON_LABELS = {Component.empty(), Component.translatable("gui.waitingForResponse.button.inactive", 4), Component.translatable("gui.waitingForResponse.button.inactive", 3), Component.translatable("gui.waitingForResponse.button.inactive", 2), Component.translatable("gui.waitingForResponse.button.inactive", 1), CommonComponents.GUI_BACK};
    private static final int BUTTON_VISIBLE_AFTER = 1;
    private static final int BUTTON_ACTIVE_AFTER = 5;
    private final Screen previousScreen;
    private final HeaderAndFooterLayout layout;
    private final Button closeButton;
    private int ticks;

    /* JADX WARN: Type inference failed for: r1v5, types: [net.minecraft.client.gui.components.Button$Builder] */
    public WaitingForResponseScreen(final Screen nextScreen) {
        super(TITLE);
        this.previousScreen = nextScreen;
        this.layout = new HeaderAndFooterLayout(this, 33, 0);
        this.closeButton = Button.builder(CommonComponents.GUI_BACK, button -> {
            onClose();
        }).width(200).build();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.screens.Screen
    public void init() {
        super.init();
        this.layout.addTitleHeader(TITLE, this.font);
        this.layout.addToContents(this.closeButton);
        this.closeButton.setVisible(false);
        this.closeButton.active = false;
        this.layout.visitWidgets(x$0 -> {
            this.addRenderableWidget(x$0);
        });
        repositionElements();
    }

    @Override // net.minecraft.client.gui.screens.Screen
    protected void repositionElements() {
        this.layout.arrangeElements();
        FrameLayout.centerInRectangle(this.layout, getRectangle());
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void tick() {
        super.tick();
        if (!this.closeButton.active) {
            int i = this.ticks;
            this.ticks = i + 1;
            int secondsVisible = i / 20;
            this.closeButton.setVisible(secondsVisible >= 1);
            this.closeButton.setMessage(BUTTON_LABELS[secondsVisible]);
            if (secondsVisible == 5) {
                this.closeButton.active = true;
                triggerImmediateNarration(true);
            }
        }
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public boolean isPauseScreen() {
        return false;
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public boolean shouldCloseOnEsc() {
        return this.closeButton.active;
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void onClose() {
        this.minecraft.gui.setScreen(this.previousScreen);
    }

    public Screen previousScreen() {
        return this.previousScreen;
    }
}
