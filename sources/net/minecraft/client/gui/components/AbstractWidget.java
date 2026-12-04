package net.minecraft.client.gui.components;

import com.mojang.blaze3d.platform.cursor.CursorTypes;
import java.time.Duration;
import java.util.function.Consumer;
import net.minecraft.client.InputType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ActiveTextCollector;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.layouts.LayoutElement;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.narration.NarrationTrigger;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.CommonColors;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/AbstractWidget.class */
public abstract class AbstractWidget implements LayoutElement, Renderable, GuiEventListener, NarratableEntry {
    protected int width;
    protected int height;
    private int x;
    private int y;
    protected Component message;
    protected boolean isHovered;
    private int tabOrderGroup;
    private boolean focused;
    public boolean active = true;
    protected boolean visible = true;
    protected float alpha = 1.0f;
    private final WidgetTooltipHolder tooltip = new WidgetTooltipHolder();

    protected abstract void extractWidgetRenderState(GuiGraphicsExtractor graphics);

    protected abstract void updateWidgetNarration(final NarrationElementOutput output);

    public AbstractWidget(final int x, final int y, final int width, final int height, final Component message) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.message = message;
    }

    @Override // net.minecraft.client.gui.layouts.LayoutElement
    public int getHeight() {
        return this.height;
    }

    @Override // net.minecraft.client.gui.components.Renderable
    public final void extractRenderState(final GuiGraphicsExtractor graphics) {
        if (!isVisible()) {
            return;
        }
        boolean previouslyHovered = this.isHovered;
        this.isHovered = graphics.containsPointInScissor(graphics.mouseX(), graphics.mouseY()) && Minecraft.getInstance().getLastInputType().isMouse() && areCoordinatesInRectangle((double) graphics.mouseX(), (double) graphics.mouseY());
        if (previouslyHovered && !this.isHovered) {
            onStopHovering();
        }
        extractWidgetRenderState(graphics);
        extractTooltipForNextRenderPass(graphics);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void extractTooltipForNextRenderPass(final GuiGraphicsExtractor graphics) {
        this.tooltip.refreshTooltipForNextRenderPass(graphics, graphics.mouseX(), graphics.mouseY(), isHovered(), isFocused(), getRectangle());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void handleCursor(final GuiGraphicsExtractor graphics) {
        if (isHovered()) {
            graphics.requestCursor(isActive() ? CursorTypes.POINTING_HAND : CursorTypes.NOT_ALLOWED);
        }
    }

    public void setTooltip(final Tooltip tooltip) {
        this.tooltip.set(tooltip);
    }

    public void setTooltipDelay(final Duration delay) {
        this.tooltip.setDelay(delay);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public MutableComponent createNarrationMessage() {
        return wrapDefaultNarrationMessage(getMessage());
    }

    public static MutableComponent wrapDefaultNarrationMessage(final Component message) {
        return Component.translatable("gui.narrate.button", message);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void extractScrollingStringOverContents(final ActiveTextCollector output, final Component message, final int margin) {
        int left = getX() + margin;
        int right = (getX() + getWidth()) - margin;
        int top = getY();
        int bottom = getY() + getHeight();
        output.acceptScrollingWithDefaultCenter(message, left, right, top, bottom);
    }

    public void onClick(final MouseButtonEvent event, final boolean doubleClick) {
    }

    public void onRelease(final MouseButtonEvent event) {
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void onDrag(final MouseButtonEvent event, final double dx, final double dy) {
    }

    protected void onStopHovering() {
    }

    public boolean mouseClicked(final MouseButtonEvent event, final boolean doubleClick) {
        if (isActive() && isValidClickButton(event.buttonInfo())) {
            boolean isMouseOver = isMouseOver(event.x(), event.y());
            if (isMouseOver) {
                playDownSound(Minecraft.getInstance().getSoundManager());
                onClick(event, doubleClick);
                return true;
            }
            return false;
        }
        return false;
    }

    public boolean mouseReleased(final MouseButtonEvent event) {
        if (isValidClickButton(event.buttonInfo())) {
            onRelease(event);
            return true;
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean isValidClickButton(final MouseButtonInfo buttonInfo) {
        return buttonInfo.isLeftMouse();
    }

    public boolean mouseDragged(final MouseButtonEvent event, final double dx, final double dy) {
        if (isValidClickButton(event.buttonInfo())) {
            onDrag(event, dx, dy);
            return true;
        }
        return false;
    }

    public ComponentPath nextFocusPath(final FocusNavigationEvent navigationEvent) {
        if (isActive() && !isFocused()) {
            return ComponentPath.leaf(this);
        }
        return null;
    }

    public boolean isMouseOver(final double mouseX, final double mouseY) {
        return isActive() && areCoordinatesInRectangle(mouseX, mouseY) && Minecraft.getInstance().getLastInputType().isMouse();
    }

    public void playDownSound(final SoundManager soundManager) {
        playButtonClickSound(soundManager);
    }

    public static void playButtonClickSound(final SoundManager soundManager) {
        soundManager.play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK));
    }

    @Override // net.minecraft.client.gui.layouts.LayoutElement
    public int getWidth() {
        return this.width;
    }

    public void setWidth(final int width) {
        this.width = width;
    }

    public void setHeight(final int height) {
        this.height = height;
    }

    public void setAlpha(final float alpha) {
        this.alpha = alpha;
    }

    public float getAlpha() {
        return this.alpha;
    }

    public void setMessage(final Component message) {
        this.message = message;
    }

    public Component getMessage() {
        return this.message;
    }

    public boolean isFocused() {
        return this.focused;
    }

    public boolean isHovered() {
        return this.isHovered;
    }

    public boolean isHighlighted() {
        InputType lastInputType = Minecraft.getInstance().getLastInputType();
        if (lastInputType.isMouse()) {
            return isHovered();
        }
        if (lastInputType.isKeyboard()) {
            return isFocused();
        }
        return false;
    }

    public boolean isActive() {
        return isVisible() && this.active;
    }

    public boolean isVisible() {
        return this.visible;
    }

    public void setVisible(final boolean visible) {
        this.visible = visible;
    }

    public void setFocused(final boolean focused) {
        this.focused = focused;
    }

    public NarratableEntry.NarrationPriority narrationPriority(final NarrationTrigger narrationTrigger) {
        return NarratableEntry.NarrationPriority.of(isFocused(), isHovered(), narrationTrigger);
    }

    @Override // net.minecraft.client.gui.narration.NarrationSupplier
    public final void updateNarration(final NarrationElementOutput output) {
        updateWidgetNarration(output);
        updateTooltipNarration(output);
    }

    protected void updateTooltipNarration(final NarrationElementOutput output) {
        this.tooltip.updateNarration(output);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void defaultButtonNarrationText(final NarrationElementOutput output) {
        output.add(NarratedElementType.TITLE, createNarrationMessage());
        if (this.active) {
            if (isFocused()) {
                output.add(NarratedElementType.USAGE, Component.translatable("narration.button.usage.focused"));
            } else {
                output.add(NarratedElementType.USAGE, Component.translatable("narration.button.usage.hovered"));
            }
        }
    }

    @Override // net.minecraft.client.gui.layouts.LayoutElement
    public int getX() {
        return this.x;
    }

    @Override // net.minecraft.client.gui.layouts.LayoutElement
    public void setX(final int x) {
        this.x = x;
    }

    @Override // net.minecraft.client.gui.layouts.LayoutElement
    public int getY() {
        return this.y;
    }

    @Override // net.minecraft.client.gui.layouts.LayoutElement
    public void setY(final int y) {
        this.y = y;
    }

    public int getRight() {
        return getX() + getWidth();
    }

    public int getBottom() {
        return getY() + getHeight();
    }

    @Override // net.minecraft.client.gui.layouts.LayoutElement
    public void visitWidgets(final Consumer<AbstractWidget> widgetVisitor) {
        widgetVisitor.accept(this);
    }

    public void setSize(final int width, final int height) {
        this.width = width;
        this.height = height;
    }

    @Override // net.minecraft.client.gui.layouts.LayoutElement, net.minecraft.client.gui.components.events.GuiEventListener
    public ScreenRectangle getRectangle() {
        return super.getRectangle();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean areCoordinatesInRectangle(final double x, final double y) {
        return x >= ((double) getX()) && y >= ((double) getY()) && x < ((double) getRight()) && y < ((double) getBottom());
    }

    public void setRectangle(final int width, final int height, final int x, final int y) {
        setSize(width, height);
        setPosition(x, y);
    }

    @Override // net.minecraft.client.gui.components.TabOrderedElement
    public int getTabOrderGroup() {
        return this.tabOrderGroup;
    }

    public void setTabOrderGroup(final int tabOrderGroup) {
        this.tabOrderGroup = tabOrderGroup;
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/components/AbstractWidget$WithInactiveMessage.class */
    public static abstract class WithInactiveMessage extends AbstractWidget {
        private Component inactiveMessage;

        public static Component defaultInactiveMessage(final Component activeMessage) {
            return ComponentUtils.mergeStyles(activeMessage, Style.EMPTY.withColor(CommonColors.LIGHT_GRAY));
        }

        public WithInactiveMessage(final int x, final int y, final int width, final int height, final Component message) {
            super(x, y, width, height, message);
            this.inactiveMessage = defaultInactiveMessage(message);
        }

        @Override // net.minecraft.client.gui.components.AbstractWidget
        public Component getMessage() {
            return this.active ? super.getMessage() : this.inactiveMessage;
        }

        @Override // net.minecraft.client.gui.components.AbstractWidget
        public void setMessage(final Component message) {
            super.setMessage(message);
            this.inactiveMessage = defaultInactiveMessage(message);
        }
    }
}
