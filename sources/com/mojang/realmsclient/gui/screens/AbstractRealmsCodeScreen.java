package com.mojang.realmsclient.gui.screens;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.realms.RealmsScreen;
import net.minecraft.resources.Identifier;

/* loaded from: client (1).jar:com/mojang/realmsclient/gui/screens/AbstractRealmsCodeScreen.class */
public abstract class AbstractRealmsCodeScreen extends RealmsScreen {
    private static final Identifier MENU_LIST_BACKGROUND = Identifier.withDefaultNamespace("textures/gui/menu_list_background.png");
    protected final HeaderAndFooterLayout layout;

    /* JADX INFO: Access modifiers changed from: protected */
    public AbstractRealmsCodeScreen(final Component title) {
        super(title);
        this.layout = new HeaderAndFooterLayout(this);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.screens.Screen
    public void repositionElements() {
        this.layout.arrangeElements();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.screens.Screen
    public void extractMenuBackground(final GuiGraphicsExtractor graphics) {
        super.extractMenuBackground(graphics, 0, 0, this.width, this.height);
        if (shouldRenderListBackgroundAndSeparators()) {
            graphics.blit(GuiPipeline.TEXTURED, MENU_LIST_BACKGROUND, 0, this.layout.getHeaderHeight(), 0.0f, 0.0f, this.width, this.layout.getContentHeight(), 32, 32);
        }
    }

    @Override // net.minecraft.client.gui.screens.Screen, net.minecraft.client.gui.components.Renderable
    public void extractRenderState(final GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        if (shouldRenderListBackgroundAndSeparators()) {
            graphics.blit(GuiPipeline.TEXTURED, Screen.HEADER_SEPARATOR, 0, this.layout.getHeaderHeight() - 2, 0.0f, 0.0f, this.width, 2, 32, 2);
            graphics.blit(GuiPipeline.TEXTURED, Screen.FOOTER_SEPARATOR, 0, this.height - this.layout.getFooterHeight(), 0.0f, 0.0f, this.width, 2, 32, 2);
        }
    }

    protected boolean shouldRenderListBackgroundAndSeparators() {
        return true;
    }
}
