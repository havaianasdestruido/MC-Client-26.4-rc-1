package net.minecraft.client.gui.screens.reporting;

import java.util.function.Consumer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.FocusableTextWidget;
import net.minecraft.client.gui.components.SpriteIconButton;
import net.minecraft.client.gui.layouts.FrameLayout;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/reporting/DiscardReportWarningScreen.class */
public class DiscardReportWarningScreen extends Screen {
    private static final Identifier DRAFT_REPORT_SPRITE = Identifier.withDefaultNamespace("icon/draft_report");
    private static final int HEADER_HEIGHT = 21;
    private static final int HEADER_CONTENT_MARGIN = -2;
    private static final int FOOTER_HEIGHT = 33;
    private static final int SEPARATOR_HEIGHT = 2;
    private static final int MESSAGE_WIDTH = 300;
    private final Screen lastScreen;
    private final Component message;
    private final Consumer<Builder> buttonBuilder;
    private final HeaderAndFooterLayout layout;
    private LinearLayout contents;

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/reporting/DiscardReportWarningScreen$Builder.class */
    public interface Builder {
        Button addButton(Component message, boolean hasDraftSprite, Button.OnPress onPress);
    }

    public DiscardReportWarningScreen(final Screen lastScreen, final Component title, final Component message, final Consumer<Builder> buttonBuilder) {
        super(title);
        this.layout = new HeaderAndFooterLayout(this, 21, 33);
        this.lastScreen = lastScreen;
        this.message = message;
        this.buttonBuilder = buttonBuilder;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Type inference failed for: r1v18, types: [net.minecraft.client.gui.components.Button$Builder] */
    @Override // net.minecraft.client.gui.screens.Screen
    public void init() {
        this.layout.setContentMarginTop(-2);
        this.layout.addTitleHeader(this.title, this.font);
        this.contents = (LinearLayout) this.layout.addToContents(LinearLayout.vertical().spacing(8));
        this.contents.defaultCellSetting().alignVerticallyMiddle().alignHorizontallyCenter();
        this.contents.addChild(FocusableTextWidget.builder(this.message, this.font).maxWidth(300).alwaysShowBorder(false).backgroundFill(FocusableTextWidget.BackgroundFill.NEVER).build());
        this.buttonBuilder.accept(this::addButton);
        this.layout.addToFooter(Button.builder(CommonComponents.GUI_BACK, button -> {
            onClose();
        }).width(200).build());
        this.layout.visitWidgets(x$0 -> {
            this.addRenderableWidget(x$0);
        });
        repositionElements();
    }

    private Button addButton(final Component message, final boolean hasDraftSprite, final Button.OnPress onPress) {
        Button.Builder builder;
        if (hasDraftSprite) {
            builder = SpriteIconButton.builder(message, onPress, SpriteIconButton.DisplayState.TEXT_AND_ICON).sprite(DRAFT_REPORT_SPRITE, 15, 15);
        } else {
            builder = Button.builder(message, onPress);
        }
        return (Button) this.contents.addChild(builder.width(200).build());
    }

    @Override // net.minecraft.client.gui.screens.Screen
    protected void repositionElements() {
        this.layout.arrangeElements();
        if (this.contents != null) {
            FrameLayout.centerInRectangle(this.contents, this.layout.getX(), this.layout.getY() + this.layout.getHeaderHeight(), this.layout.getWidth(), this.layout.getContentHeight());
        }
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void onClose() {
        this.minecraft.gui.setScreen(this.lastScreen);
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public boolean shouldCloseOnEsc() {
        return false;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.screens.Screen
    public void extractMenuBackground(final GuiGraphicsExtractor graphics) {
        super.extractMenuBackground(graphics);
        boolean inWorld = this.minecraft.level != null;
        Identifier menuListBackground = inWorld ? Screen.INWORLD_MENU_LIST_BACKGROUND : Screen.MENU_LIST_BACKGROUND;
        graphics.blit(GuiPipeline.TEXTURED, menuListBackground, this.layout.getX(), this.layout.getHeaderHeight(), this.width, this.height - this.layout.getFooterHeight(), this.width, this.layout.getContentHeight(), 32, 32);
    }

    @Override // net.minecraft.client.gui.screens.Screen, net.minecraft.client.gui.components.Renderable
    public void extractRenderState(final GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        extractListSeparators(graphics, this.layout, 2);
    }
}
