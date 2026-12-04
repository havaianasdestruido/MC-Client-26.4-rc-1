package com.mojang.realmsclient.gui.screens;

import it.unimi.dsi.fastutil.booleans.BooleanConsumer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.realms.RealmsScreen;

/* loaded from: client (1).jar:com/mojang/realmsclient/gui/screens/RealmsConfirmScreen.class */
public class RealmsConfirmScreen extends RealmsScreen {
    protected final BooleanConsumer callback;
    private final Component title1;
    private final Component title2;

    public RealmsConfirmScreen(final BooleanConsumer callback, final Component title1, final Component title2) {
        super(title1);
        this.callback = callback;
        this.title1 = title1;
        this.title2 = title2;
    }

    /* JADX WARN: Type inference failed for: r1v2, types: [net.minecraft.client.gui.components.Button$Builder] */
    /* JADX WARN: Type inference failed for: r1v6, types: [net.minecraft.client.gui.components.Button$Builder] */
    @Override // net.minecraft.client.gui.screens.Screen
    public void init() {
        addRenderableWidget(Button.builder(CommonComponents.GUI_YES, button -> {
            this.callback.accept(true);
        }).bounds((this.width / 2) - 105, row(9), 100, 20).build());
        addRenderableWidget(Button.builder(CommonComponents.GUI_NO, button2 -> {
            this.callback.accept(false);
        }).bounds((this.width / 2) + 5, row(9), 100, 20).build());
    }

    @Override // net.minecraft.client.gui.screens.Screen, net.minecraft.client.gui.components.Renderable
    public void extractRenderState(final GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        graphics.centeredText(this.font, this.title1, this.width / 2, row(3), -1);
        graphics.centeredText(this.font, this.title2, this.width / 2, row(5), -1);
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public Component getNarrationMessage() {
        return CommonComponents.joinForNarration(super.getNarrationMessage(), this.title2);
    }
}
