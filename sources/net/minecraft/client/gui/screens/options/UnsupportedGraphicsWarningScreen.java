package net.minecraft.client.gui.screens.options;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.UnmodifiableIterator;
import java.util.List;
import java.util.Objects;
import net.minecraft.client.gui.ActiveTextCollector;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.TextAlignment;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineLabel;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/options/UnsupportedGraphicsWarningScreen.class */
public class UnsupportedGraphicsWarningScreen extends Screen {
    private static final int BUTTON_PADDING = 20;
    private static final int BUTTON_MARGIN = 5;
    private static final int BUTTON_HEIGHT = 20;
    private final Component narrationMessage;
    private final List<Component> message;
    private final ImmutableList<ButtonOption> buttonOptions;
    private MultiLineLabel messageLines;
    private int contentTop;
    private int buttonWidth;

    /* JADX INFO: Access modifiers changed from: protected */
    public UnsupportedGraphicsWarningScreen(final Component title, final List<Component> message, final ImmutableList<ButtonOption> buttonOptions) {
        super(title);
        this.messageLines = MultiLineLabel.EMPTY;
        this.message = message;
        this.narrationMessage = CommonComponents.joinForNarration(title, ComponentUtils.formatList(message, CommonComponents.EMPTY));
        this.buttonOptions = buttonOptions;
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public Component getNarrationMessage() {
        return this.narrationMessage;
    }

    /* JADX WARN: Type inference failed for: r1v32, types: [net.minecraft.client.gui.components.Button$Builder] */
    @Override // net.minecraft.client.gui.screens.Screen
    public void init() {
        UnmodifiableIterator it = this.buttonOptions.iterator();
        while (it.hasNext()) {
            this.buttonWidth = Math.max(this.buttonWidth, 20 + this.font.width(((ButtonOption) it.next()).message) + 20);
        }
        int buttonAdvance = 5 + this.buttonWidth + 5;
        int contentWidth = buttonAdvance * this.buttonOptions.size();
        this.messageLines = MultiLineLabel.create(this.font, contentWidth, (Component[]) this.message.toArray(new Component[0]));
        int lineCount = this.messageLines.getLineCount();
        Objects.requireNonNull(this.font);
        int messageHeight = lineCount * 9;
        this.contentTop = (int) ((this.height / 2.0d) - (messageHeight / 2.0d));
        Objects.requireNonNull(this.font);
        int buttonTop = this.contentTop + messageHeight + (9 * 2);
        int x = (int) ((this.width / 2.0d) - (contentWidth / 2.0d));
        UnmodifiableIterator it2 = this.buttonOptions.iterator();
        while (it2.hasNext()) {
            ButtonOption buttonOption = (ButtonOption) it2.next();
            addRenderableWidget(Button.builder(buttonOption.message, buttonOption.onPress).bounds(x, buttonTop, this.buttonWidth, 20).build());
            x += buttonAdvance;
        }
    }

    @Override // net.minecraft.client.gui.screens.Screen, net.minecraft.client.gui.components.Renderable
    public void extractRenderState(final GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        ActiveTextCollector textRenderer = graphics.textRenderer();
        int i = this.contentTop;
        Objects.requireNonNull(this.font);
        graphics.centeredText(this.font, this.title, this.width / 2, i - (9 * 2), -1);
        int i2 = this.contentTop;
        Objects.requireNonNull(this.font);
        this.messageLines.visitLines(TextAlignment.CENTER, this.width / 2, i2, 9, textRenderer);
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public boolean shouldCloseOnEsc() {
        return false;
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/options/UnsupportedGraphicsWarningScreen$ButtonOption.class */
    public static final class ButtonOption {
        private final Component message;
        private final Button.OnPress onPress;

        public ButtonOption(final Component message, final Button.OnPress onPress) {
            this.message = message;
            this.onPress = onPress;
        }
    }
}
