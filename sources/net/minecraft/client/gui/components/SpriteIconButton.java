package net.minecraft.client.gui.components;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ActiveTextCollector;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.LoadingButton;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/SpriteIconButton.class */
public class SpriteIconButton extends LoadingButton {
    protected static final int ICON_MARGIN = 2;
    protected final ScaledWidgetSprites sprite;
    protected DisplayState displayState;

    /* loaded from: client (1).jar:net/minecraft/client/gui/components/SpriteIconButton$DisplayState.class */
    public enum DisplayState {
        ICON_ONLY,
        TEXT_ONLY,
        TEXT_AND_OFFSET_ICON,
        TEXT_AND_ICON
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public SpriteIconButton(final int x, final int y, final int width, final int height, final Component message, final ScaledWidgetSprites sprite, final DisplayState displayState, final Button.OnPress onPress, final Tooltip tooltip, final Button.CreateNarration narration, final boolean switchToLoadingAfterPress) {
        super(x, y, width, height, message, onPress, tooltip, narration, switchToLoadingAfterPress);
        this.sprite = sprite;
        this.displayState = displayState;
    }

    public void setDisplayState(final DisplayState displayState) {
        this.displayState = displayState;
    }

    @Override // net.minecraft.client.gui.components.LoadingButton, net.minecraft.client.gui.components.AbstractButton
    public void extractContents(final GuiGraphicsExtractor graphics) {
        if (extractLoadingStateIfLoading(graphics)) {
            return;
        }
        extractDefaultSprite(graphics);
        if (this.displayState == DisplayState.ICON_ONLY) {
            this.sprite.extractCenteredSprite(this, graphics);
        } else if (this.displayState == DisplayState.TEXT_ONLY) {
            extractDefaultLabel(graphics.textRendererForWidget(this, GuiGraphicsExtractor.HoveredTextEffects.NONE));
        } else {
            extractTextAndIcon(graphics);
        }
    }

    protected void extractTextAndIcon(final GuiGraphicsExtractor graphics) {
        int messageWidth;
        int left = getX() + 2;
        int right = ((getX() + getWidth()) - this.sprite.width()) - 4;
        int centerX = getX() + (getWidth() / 2);
        ActiveTextCollector output = graphics.textRendererForWidget(this, GuiGraphicsExtractor.HoveredTextEffects.NONE);
        output.acceptScrolling(getMessage(), centerX, left, right, getY(), getY() + getHeight());
        int x = ((getX() + getWidth()) - this.sprite.width()) - 2;
        int y = (getY() + (getHeight() / 2)) - (this.sprite.height() / 2);
        if (this.displayState == DisplayState.TEXT_AND_ICON && (messageWidth = Minecraft.getInstance().font.width(getMessage())) < (right - left) + 2) {
            x = centerX + (messageWidth / 2) + 2 + 2;
        }
        this.sprite.extractSprite(this, graphics, x, y);
    }

    public static Builder<?> builder(final Component message, final Button.OnPress onPress, final DisplayState displayState) {
        return new Builder<>(message, onPress, displayState);
    }

    public static Builder<?> builder(final Component message, final Button.OnPress onPress, final boolean iconOnly) {
        return new Builder<>(message, onPress, iconOnly ? DisplayState.ICON_ONLY : DisplayState.TEXT_AND_OFFSET_ICON);
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/components/SpriteIconButton$Builder.class */
    public static class Builder<B extends Builder<B>> extends LoadingButton.Builder<B> {
        private final DisplayState displayState;
        private ScaledWidgetSprites sprite;

        protected Builder(final Component message, final Button.OnPress onPress, final DisplayState displayState) {
            super(message, onPress);
            this.displayState = displayState;
        }

        public B sprite(final Identifier sprite, final int spriteWidth, final int spriteHeight) {
            this.sprite = new ScaledWidgetSprites(sprite, spriteWidth, spriteHeight);
            return this;
        }

        public B sprite(final WidgetSprites sprite, final int spriteWidth, final int spriteHeight) {
            this.sprite = new ScaledWidgetSprites(sprite, spriteWidth, spriteHeight);
            return this;
        }

        public B withTootip() {
            this.tooltip = Tooltip.create(this.message);
            return this;
        }

        @Override // net.minecraft.client.gui.components.LoadingButton.Builder, net.minecraft.client.gui.components.Button.Builder
        public SpriteIconButton build() {
            if (this.sprite == null) {
                throw new IllegalStateException("Sprite not set");
            }
            return new SpriteIconButton(this.x, this.y, this.width, this.height, this.message, this.sprite, this.displayState, this.onPress, this.tooltip, this.createNarration, this.switchToLoadingAfterPress);
        }
    }
}
