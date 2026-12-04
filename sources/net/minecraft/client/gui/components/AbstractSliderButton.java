package net.minecraft.client.gui.components;

import com.mojang.blaze3d.platform.cursor.CursorTypes;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.InputType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/AbstractSliderButton.class */
public abstract class AbstractSliderButton extends AbstractWidget.WithInactiveMessage {
    private static final Identifier SLIDER_SPRITE = Identifier.withDefaultNamespace("widget/slider");
    private static final Identifier HIGHLIGHTED_SPRITE = Identifier.withDefaultNamespace("widget/slider_highlighted");
    private static final Identifier SLIDER_HANDLE_SPRITE = Identifier.withDefaultNamespace("widget/slider_handle");
    private static final Identifier SLIDER_HANDLE_HIGHLIGHTED_SPRITE = Identifier.withDefaultNamespace("widget/slider_handle_highlighted");
    protected static final int TEXT_MARGIN = 2;
    public static final int DEFAULT_HEIGHT = 20;
    protected static final int HANDLE_WIDTH = 8;
    private static final int HANDLE_HALF_WIDTH = 4;
    protected double value;
    protected boolean canChangeValue;
    private boolean dragging;

    protected abstract void updateMessage();

    protected abstract void applyValue();

    public AbstractSliderButton(final int x, final int y, final int width, final int height, final Component message, final double initialValue) {
        super(x, y, width, height, message);
        this.value = initialValue;
    }

    private Identifier getSprite() {
        if (isActive() && isFocused() && !this.canChangeValue && Minecraft.getInstance().getLastInputType().isKeyboard()) {
            return HIGHLIGHTED_SPRITE;
        }
        return SLIDER_SPRITE;
    }

    private Identifier getHandleSprite() {
        if (isActive() && (this.isHovered || (this.canChangeValue && Minecraft.getInstance().getLastInputType().isKeyboard()))) {
            return SLIDER_HANDLE_HIGHLIGHTED_SPRITE;
        }
        return SLIDER_HANDLE_SPRITE;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.components.AbstractWidget
    public MutableComponent createNarrationMessage() {
        return Component.translatable("gui.narrate.slider", getMessage());
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget
    public void updateWidgetNarration(final NarrationElementOutput output) {
        output.add(NarratedElementType.TITLE, createNarrationMessage());
        if (this.active) {
            if (isFocused()) {
                if (this.canChangeValue) {
                    output.add(NarratedElementType.USAGE, Component.translatable("narration.slider.usage.focused"));
                    return;
                } else {
                    output.add(NarratedElementType.USAGE, Component.translatable("narration.slider.usage.focused.keyboard_cannot_change_value"));
                    return;
                }
            }
            output.add(NarratedElementType.USAGE, Component.translatable("narration.slider.usage.hovered"));
        }
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget
    public void extractWidgetRenderState(final GuiGraphicsExtractor graphics) {
        graphics.blitSprite(GuiPipeline.TEXTURED, getSprite(), getX(), getY(), getWidth(), getHeight(), ARGB.white(this.alpha));
        graphics.blitSprite(GuiPipeline.TEXTURED, getHandleSprite(), getX() + ((int) (this.value * (this.width - 8))), getY(), 8, getHeight(), ARGB.white(this.alpha));
        extractScrollingStringOverContents(graphics.textRendererForWidget(this, GuiGraphicsExtractor.HoveredTextEffects.NONE), getMessage(), 2);
        handleCursor(graphics);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.components.AbstractWidget
    public void handleCursor(final GuiGraphicsExtractor graphics) {
        if (isHovered()) {
            graphics.requestCursor(isActive() ? this.dragging ? CursorTypes.RESIZE_EW : CursorTypes.POINTING_HAND : CursorTypes.NOT_ALLOWED);
        }
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget
    public void onClick(final MouseButtonEvent event, final boolean doubleClick) {
        this.dragging = this.active;
        setValueFromMouse(event);
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget, net.minecraft.client.gui.components.events.GuiEventListener, net.minecraft.client.gui.components.events.ContainerEventHandler
    public void setFocused(final boolean focused) {
        super.setFocused(focused);
        if (!focused) {
            this.canChangeValue = false;
            return;
        }
        InputType lastInputType = Minecraft.getInstance().getLastInputType();
        if (lastInputType == InputType.MOUSE || lastInputType == InputType.KEYBOARD_TAB) {
            this.canChangeValue = true;
        }
    }

    public boolean keyPressed(final KeyEvent event) {
        if (event.isSelection()) {
            this.canChangeValue = !this.canChangeValue;
            return true;
        } else if (this.canChangeValue) {
            boolean left = event.isLeft();
            boolean right = event.isRight();
            if (left || right) {
                float direction = left ? -1.0f : 1.0f;
                setValue(this.value + (direction / (this.width - 8)));
                return true;
            }
            return false;
        } else {
            return false;
        }
    }

    private void setValueFromMouse(final MouseButtonEvent event) {
        setValue((event.x() - (getX() + 4)) / (this.width - 8));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void setValue(final double newValue) {
        double oldValue = this.value;
        this.value = Math.clamp(newValue, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 1.0d);
        if (oldValue != this.value) {
            applyValue();
        }
        updateMessage();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.components.AbstractWidget
    public void onDrag(final MouseButtonEvent event, final double dx, final double dy) {
        setValueFromMouse(event);
        super.onDrag(event, dx, dy);
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget
    public void playDownSound(final SoundManager soundManager) {
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget
    public void onRelease(final MouseButtonEvent event) {
        this.dragging = false;
        super.playDownSound(Minecraft.getInstance().getSoundManager());
    }
}
