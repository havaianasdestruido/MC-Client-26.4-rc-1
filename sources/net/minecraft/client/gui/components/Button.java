package net.minecraft.client.gui.components;

import java.util.function.Supplier;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/Button.class */
public abstract class Button extends AbstractButton {
    public static final int SMALL_WIDTH = 120;
    public static final int DEFAULT_WIDTH = 150;
    public static final int BIG_WIDTH = 200;
    public static final int DEFAULT_HEIGHT = 20;
    public static final int DEFAULT_SPACING = 8;
    protected static final CreateNarration DEFAULT_NARRATION = defaultNarrationSupplier -> {
        return (MutableComponent) defaultNarrationSupplier.get();
    };
    protected final OnPress onPress;
    protected final CreateNarration createNarration;

    /* loaded from: client (1).jar:net/minecraft/client/gui/components/Button$CreateNarration.class */
    public interface CreateNarration {
        MutableComponent createNarrationMessage(Supplier<MutableComponent> defaultNarrationSupplier);
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/components/Button$OnPress.class */
    public interface OnPress {
        void onPress(final Button button);
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/components/Button$Plain.class */
    public static class Plain extends Button {
        /* JADX INFO: Access modifiers changed from: protected */
        public Plain(final int x, final int y, final int width, final int height, final Component message, final OnPress onPress, final CreateNarration createNarration) {
            super(x, y, width, height, message, onPress, createNarration);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // net.minecraft.client.gui.components.AbstractButton
        public void extractContents(final GuiGraphicsExtractor graphics) {
            extractDefaultSprite(graphics);
            extractDefaultLabel(graphics.textRendererForWidget(this, GuiGraphicsExtractor.HoveredTextEffects.NONE));
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/components/Button$Builder.class */
    public static class Builder<B extends Builder<B>> {
        protected final Component message;
        protected final OnPress onPress;
        protected Tooltip tooltip;
        protected int x;
        protected int y;
        protected int width = 150;
        protected int height = 20;
        protected CreateNarration createNarration = Button.DEFAULT_NARRATION;

        /* JADX INFO: Access modifiers changed from: protected */
        public Builder(final Component message, final OnPress onPress) {
            this.message = message;
            this.onPress = onPress;
        }

        public B pos(final int x, final int y) {
            this.x = x;
            this.y = y;
            return this;
        }

        public B width(final int width) {
            this.width = width;
            return this;
        }

        public B size(final int width, final int height) {
            this.width = width;
            this.height = height;
            return this;
        }

        public B bounds(final int x, final int y, final int width, final int height) {
            return (B) pos(x, y).size(width, height);
        }

        public B tooltip(final Tooltip tooltip) {
            this.tooltip = tooltip;
            return this;
        }

        public B tooltip(final Component tooltip) {
            this.tooltip = Tooltip.create(tooltip);
            return this;
        }

        public B createNarration(final CreateNarration createNarration) {
            this.createNarration = createNarration;
            return this;
        }

        public Button build() {
            Button button = new Plain(this.x, this.y, this.width, this.height, this.message, this.onPress, this.createNarration);
            button.setTooltip(this.tooltip);
            return button;
        }
    }

    public static Builder<?> builder(final Component message, final OnPress onPress) {
        return new Builder<>(message, onPress);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public Button(final int x, final int y, final int width, final int height, final Component message, final OnPress onPress, final CreateNarration createNarration) {
        super(x, y, width, height, message);
        this.onPress = onPress;
        this.createNarration = createNarration;
    }

    @Override // net.minecraft.client.gui.components.AbstractButton
    public void onPress(final InputWithModifiers input) {
        this.onPress.onPress(this);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.components.AbstractWidget
    public MutableComponent createNarrationMessage() {
        return this.createNarration.createNarrationMessage(() -> {
            return super.createNarrationMessage();
        });
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget
    public void updateWidgetNarration(final NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}
