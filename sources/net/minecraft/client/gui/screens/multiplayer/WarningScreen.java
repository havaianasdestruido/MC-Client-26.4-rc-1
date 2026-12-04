package net.minecraft.client.gui.screens.multiplayer;

import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.components.FittingMultiLineTextWidget;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.layouts.FrameLayout;
import net.minecraft.client.gui.layouts.Layout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/multiplayer/WarningScreen.class */
public abstract class WarningScreen extends Screen {
    private static final int MESSAGE_PADDING = 100;
    private final Component message;
    private final Component check;
    private final Component narration;
    protected Checkbox stopShowing;
    private FittingMultiLineTextWidget messageWidget;
    private final FrameLayout layout;

    protected abstract Layout addFooterButtons();

    protected WarningScreen(final Component title, final Component message, final Component narration) {
        this(title, message, null, narration);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public WarningScreen(final Component title, final Component message, final Component check, final Component narration) {
        super(title);
        this.message = message;
        this.check = check;
        this.narration = narration;
        this.layout = new FrameLayout(0, 0, this.width, this.height);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.screens.Screen
    public void init() {
        LinearLayout content = (LinearLayout) this.layout.addChild(LinearLayout.vertical().spacing(8));
        content.defaultCellSetting().alignHorizontallyCenter();
        content.addChild(new StringWidget(getTitle(), this.font));
        this.messageWidget = (FittingMultiLineTextWidget) content.addChild((LinearLayout) new FittingMultiLineTextWidget(0, 0, this.width - 100, this.height - 100, this.message, this.font), s -> {
            s.padding(12);
        });
        LinearLayout footer = (LinearLayout) content.addChild(LinearLayout.vertical().spacing(8));
        footer.defaultCellSetting().alignHorizontallyCenter();
        if (this.check != null) {
            this.stopShowing = (Checkbox) footer.addChild(Checkbox.builder(this.check, this.font).build());
        }
        footer.addChild(addFooterButtons());
        this.layout.visitWidgets(x$0 -> {
            this.addRenderableWidget(x$0);
        });
        repositionElements();
    }

    @Override // net.minecraft.client.gui.screens.Screen
    protected void repositionElements() {
        if (this.messageWidget != null) {
            this.messageWidget.setWidth(this.width - 100);
            this.messageWidget.setHeight(this.height - 100);
            this.messageWidget.minimizeHeight();
        }
        this.layout.arrangeElements();
        FrameLayout.centerInRectangle(this.layout, getRectangle());
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public Component getNarrationMessage() {
        return this.narration;
    }
}
