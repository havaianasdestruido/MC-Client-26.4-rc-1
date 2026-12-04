package net.minecraft.client.gui.screens;

import java.util.Objects;
import net.minecraft.client.gui.ActiveTextCollector;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.TextAlignment;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineLabel;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.CommonColors;
import net.minecraft.util.Util;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/GenericWaitingScreen.class */
public class GenericWaitingScreen extends Screen {
    private static final int TITLE_Y = 80;
    private static final int MESSAGE_Y = 120;
    private static final int MESSAGE_MAX_WIDTH = 360;
    private final boolean showLoadingDots;
    private final Component messageText;
    private final Component buttonLabel;
    private final Runnable buttonCallback;
    private final boolean showButton;
    private final boolean closeOnEscape;
    private final MultiLineLabel message;
    private Button button;
    private int disableButtonTicks;

    public static GenericWaitingScreen createWaitingWithoutButton(final Component title, final Component messageText) {
        return new GenericWaitingScreen(title, true, messageText, Component.empty(), () -> {
        }, 0, false, false);
    }

    public static GenericWaitingScreen createWaiting(final Component title, final Component buttonLabel, final Runnable buttonCallback) {
        return new GenericWaitingScreen(title, true, Component.empty(), buttonLabel, buttonCallback, 0, true, false);
    }

    public static GenericWaitingScreen createCompleted(final Component title, final Component messageText, final Component buttonLabel, final Runnable buttonCallback) {
        return new GenericWaitingScreen(title, false, messageText, buttonLabel, buttonCallback, 20, true, true);
    }

    protected GenericWaitingScreen(final Component title, final boolean showLoadingDots, final Component messageText, final Component buttonLabel, final Runnable buttonCallback, final int disableButtonTicks, final boolean showButton, final boolean closeOnEscape) {
        super(title);
        this.showLoadingDots = showLoadingDots;
        this.messageText = messageText;
        this.buttonLabel = buttonLabel;
        this.buttonCallback = buttonCallback;
        this.disableButtonTicks = disableButtonTicks;
        this.showButton = showButton;
        this.closeOnEscape = closeOnEscape;
        this.message = MultiLineLabel.create(this.font, messageText, (int) MESSAGE_MAX_WIDTH);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Type inference failed for: r2v4, types: [net.minecraft.client.gui.components.Button$Builder] */
    @Override // net.minecraft.client.gui.screens.Screen
    public void init() {
        super.init();
        int lineCount = this.message.getLineCount() + 1;
        int max = Math.max(lineCount, 5);
        Objects.requireNonNull(this.font);
        int messageButtonSpacing = max * 9;
        int buttonY = Math.min(120 + messageButtonSpacing, this.height - 40);
        if (this.showButton) {
            this.button = (Button) addRenderableWidget(Button.builder(this.buttonLabel, b -> {
                onClose();
            }).bounds((this.width - 150) / 2, buttonY, 150, 20).build());
        }
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void tick() {
        if (this.disableButtonTicks > 0) {
            this.disableButtonTicks--;
        }
        if (this.button != null) {
            this.button.active = this.disableButtonTicks == 0;
        }
    }

    @Override // net.minecraft.client.gui.screens.Screen, net.minecraft.client.gui.components.Renderable
    public void extractRenderState(final GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        ActiveTextCollector textRenderer = graphics.textRenderer();
        graphics.centeredText(this.font, this.title, this.width / 2, 80, -1);
        int messageY = 120;
        if (this.showLoadingDots) {
            String loadingDots = LoadingDotsText.get(Util.getMillis());
            graphics.centeredText(this.font, loadingDots, this.width / 2, 120, CommonColors.LIGHT_GRAY);
            Objects.requireNonNull(this.font);
            messageY = 120 + 9 + 3;
        }
        Objects.requireNonNull(this.font);
        this.message.visitLines(TextAlignment.CENTER, this.width / 2, messageY, 9, textRenderer);
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public boolean shouldCloseOnEsc() {
        return this.closeOnEscape && this.button != null && this.button.active;
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void onClose() {
        this.buttonCallback.run();
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public Component getNarrationMessage() {
        return CommonComponents.joinForNarration(this.title, this.messageText);
    }
}
