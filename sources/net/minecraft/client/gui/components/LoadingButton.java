package net.minecraft.client.gui.components;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/LoadingButton.class */
public class LoadingButton extends Button {
    private static final Identifier BUTTON_DISABLED_SPRITE = Identifier.withDefaultNamespace("widget/button_disabled");
    private static final Identifier LOADING_SPRITE = Identifier.withDefaultNamespace("widget/loading");
    private static final Tooltip LOADING_TOOLTIP = Tooltip.create(Component.translatable("gui.loading"));
    private static final int LOADING_SPRITE_W = 5;
    private static final int LOADING_SPRITE_H = 2;
    private final boolean switchToLoadingAfterPress;
    private Tooltip defaultTooltip;
    private boolean loading;

    public LoadingButton(final int x, final int y, final int width, final int height, final Component message, final Button.OnPress onPress, final Tooltip tooltip, final Button.CreateNarration narration, final boolean switchToLoadingAfterPress) {
        super(x, y, width, height, message, onPress, narration);
        setTooltip(tooltip);
        this.switchToLoadingAfterPress = switchToLoadingAfterPress;
    }

    public void setLoading(final boolean loading) {
        setLoading(loading, LOADING_TOOLTIP);
    }

    public void setLoading(final boolean loading, final Tooltip loadingTooltip) {
        if (this.loading != loading) {
            this.loading = loading;
            super.setTooltip(loading ? loadingTooltip : this.defaultTooltip);
        }
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget
    public void setTooltip(final Tooltip tooltip) {
        this.defaultTooltip = tooltip;
        if (!this.loading) {
            super.setTooltip(tooltip);
        }
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget, net.minecraft.client.gui.narration.NarratableEntry
    public boolean isActive() {
        return super.isActive() && !this.loading;
    }

    @Override // net.minecraft.client.gui.components.Button, net.minecraft.client.gui.components.AbstractButton
    public void onPress(final InputWithModifiers input) {
        if (this.switchToLoadingAfterPress) {
            setLoading(true);
        }
        super.onPress(input);
    }

    @Override // net.minecraft.client.gui.components.AbstractButton
    protected void extractContents(final GuiGraphicsExtractor graphics) {
        if (extractLoadingStateIfLoading(graphics)) {
            return;
        }
        extractDefaultSprite(graphics);
        extractDefaultLabel(graphics.textRendererForWidget(this, GuiGraphicsExtractor.HoveredTextEffects.NONE));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean extractLoadingStateIfLoading(final GuiGraphicsExtractor graphics) {
        if (!this.loading) {
            return false;
        }
        graphics.blitSprite(GuiPipeline.TEXTURED, BUTTON_DISABLED_SPRITE, getX(), getY(), getWidth(), getHeight(), ARGB.white(this.alpha));
        graphics.blitSprite(GuiPipeline.TEXTURED, LOADING_SPRITE, getX() + ((getWidth() - 5) / 2), getY() + ((getHeight() - 2) / 2), 5, 2, ARGB.white(this.alpha));
        return true;
    }

    public static Builder<?> builder(final Component message, final Button.OnPress onPress) {
        return new Builder<>(message, onPress);
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/components/LoadingButton$Builder.class */
    public static class Builder<B extends Builder<B>> extends Button.Builder<B> {
        protected boolean switchToLoadingAfterPress;

        /* JADX INFO: Access modifiers changed from: protected */
        public Builder(final Component message, final Button.OnPress onPress) {
            super(message, onPress);
        }

        public B switchToLoadingAfterPress() {
            this.switchToLoadingAfterPress = true;
            return this;
        }

        @Override // net.minecraft.client.gui.components.Button.Builder
        public LoadingButton build() {
            return new LoadingButton(this.x, this.y, this.width, this.height, this.message, this.onPress, this.tooltip, this.createNarration, this.switchToLoadingAfterPress);
        }
    }
}
