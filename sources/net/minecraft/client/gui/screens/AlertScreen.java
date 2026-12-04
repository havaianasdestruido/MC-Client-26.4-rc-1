package net.minecraft.client.gui.screens;

import java.util.Objects;
import net.minecraft.client.gui.ActiveTextCollector;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.TextAlignment;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineLabel;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/AlertScreen.class */
public class AlertScreen extends Screen {
    private static final int LABEL_Y = 90;
    private final Component messageText;
    private MultiLineLabel message;
    private final Runnable callback;
    private final Component okButton;
    private final boolean shouldCloseOnEsc;

    public AlertScreen(final Runnable callback, final Component title, final Component messageText) {
        this(callback, title, messageText, CommonComponents.GUI_BACK, true);
    }

    public AlertScreen(final Runnable callback, final Component title, final Component messageText, final Component okButton, final boolean shouldCloseOnEsc) {
        super(title);
        this.message = MultiLineLabel.EMPTY;
        this.callback = callback;
        this.messageText = messageText;
        this.okButton = okButton;
        this.shouldCloseOnEsc = shouldCloseOnEsc;
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public Component getNarrationMessage() {
        return CommonComponents.joinForNarration(super.getNarrationMessage(), this.messageText);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Type inference failed for: r1v16, types: [net.minecraft.client.gui.components.Button$Builder] */
    @Override // net.minecraft.client.gui.screens.Screen
    public void init() {
        super.init();
        this.message = MultiLineLabel.create(this.font, this.messageText, this.width - 50);
        int lineCount = this.message.getLineCount();
        Objects.requireNonNull(this.font);
        int textHeight = lineCount * 9;
        int buttonY = Math.clamp(90 + textHeight + 12, (this.height / 6) + 96, this.height - 24);
        addRenderableWidget(Button.builder(this.okButton, button -> {
            this.callback.run();
        }).bounds((this.width - 150) / 2, buttonY, 150, 20).build());
    }

    @Override // net.minecraft.client.gui.screens.Screen, net.minecraft.client.gui.components.Renderable
    public void extractRenderState(final GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        ActiveTextCollector textRenderer = graphics.textRenderer();
        graphics.centeredText(this.font, this.title, this.width / 2, 70, -1);
        Objects.requireNonNull(this.font);
        this.message.visitLines(TextAlignment.CENTER, this.width / 2, 90, 9, textRenderer);
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public boolean shouldCloseOnEsc() {
        return this.shouldCloseOnEsc;
    }
}
