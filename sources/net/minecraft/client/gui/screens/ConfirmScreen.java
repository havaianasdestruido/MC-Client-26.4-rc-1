package net.minecraft.client.gui.screens;

import it.unimi.dsi.fastutil.booleans.BooleanConsumer;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineTextWidget;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.layouts.FrameLayout;
import net.minecraft.client.gui.layouts.LayoutElement;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/ConfirmScreen.class */
public class ConfirmScreen extends Screen {
    protected final Component message;
    protected final LinearLayout layout;
    protected Component yesButtonComponent;
    protected Component noButtonComponent;
    protected Button yesButton;
    protected Button noButton;
    private int delayTicker;
    protected final BooleanConsumer callback;

    public ConfirmScreen(final BooleanConsumer callback, final Component title, final Component message) {
        this(callback, title, message, CommonComponents.GUI_YES, CommonComponents.GUI_NO);
    }

    public ConfirmScreen(final BooleanConsumer callback, final Component title, final Component message, final Component yesButtonComponent, final Component noButtonComponent) {
        super(title);
        this.layout = LinearLayout.vertical().spacing(8);
        this.callback = callback;
        this.message = message;
        this.yesButtonComponent = yesButtonComponent;
        this.noButtonComponent = noButtonComponent;
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public Component getNarrationMessage() {
        return CommonComponents.joinForNarration(super.getNarrationMessage(), this.message);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.screens.Screen
    public void init() {
        super.init();
        this.layout.defaultCellSetting().alignHorizontallyCenter();
        this.layout.addChild(new StringWidget(this.title, this.font));
        this.layout.addChild(addMessage());
        addAdditionalText();
        LinearLayout buttonLayout = (LinearLayout) this.layout.addChild(LinearLayout.horizontal().spacing(4));
        buttonLayout.defaultCellSetting().paddingTop(16);
        addButtons(buttonLayout);
        this.layout.visitWidgets((v1) -> {
            addRenderableWidget(v1);
        });
        repositionElements();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.screens.Screen
    public void repositionElements() {
        this.layout.arrangeElements();
        FrameLayout.centerInRectangle(this.layout, getRectangle());
    }

    protected void addAdditionalText() {
    }

    protected LayoutElement addMessage() {
        return new MultiLineTextWidget(this.message, this.font).setMaxWidth(this.width - 50).setMaxRows(15).setCentered(true);
    }

    protected void addButtons(final LinearLayout buttonLayout) {
        this.yesButton = (Button) buttonLayout.addChild(Button.builder(this.yesButtonComponent, button -> {
            this.callback.accept(true);
        }).build());
        this.noButton = (Button) buttonLayout.addChild(Button.builder(this.noButtonComponent, button2 -> {
            this.callback.accept(false);
        }).build());
    }

    public void setDelay(final int delay) {
        this.delayTicker = delay;
        this.yesButton.active = false;
        this.noButton.active = false;
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void tick() {
        super.tick();
        int i = this.delayTicker - 1;
        this.delayTicker = i;
        if (i == 0) {
            this.yesButton.active = true;
            this.noButton.active = true;
        }
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override // net.minecraft.client.gui.screens.Screen, net.minecraft.client.gui.components.events.ContainerEventHandler, net.minecraft.client.gui.components.events.GuiEventListener
    public boolean keyPressed(final KeyEvent event) {
        if (hasPressedEscape(event)) {
            this.callback.accept(false);
            return true;
        }
        return super.keyPressed(event);
    }

    public boolean hasPressedEscape(final KeyEvent event) {
        return this.delayTicker <= 0 && event.isEscape();
    }
}
