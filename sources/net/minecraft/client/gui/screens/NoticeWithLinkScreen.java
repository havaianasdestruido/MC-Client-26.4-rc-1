package net.minecraft.client.gui.screens;

import com.mojang.blaze3d.Blaze3D;
import java.net.URI;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineTextWidget;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.layouts.FrameLayout;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.CommonLinks;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/NoticeWithLinkScreen.class */
public class NoticeWithLinkScreen extends Screen {
    private static final Component SYMLINK_WORLD_TITLE = Component.translatable("symlink_warning.title.world").withStyle(ChatFormatting.BOLD);
    private static final Component SYMLINK_WORLD_MESSAGE_TEXT = Component.translatable("symlink_warning.message.world", Component.translationArg(CommonLinks.SYMLINK_HELP));
    private static final Component SYMLINK_PACK_TITLE = Component.translatable("symlink_warning.title.pack").withStyle(ChatFormatting.BOLD);
    private static final Component SYMLINK_PACK_MESSAGE_TEXT = Component.translatable("symlink_warning.message.pack", Component.translationArg(CommonLinks.SYMLINK_HELP));
    private final Component message;
    private final URI uri;
    private final Runnable onClose;
    private final GridLayout layout;

    public NoticeWithLinkScreen(final Component title, final Component message, final URI uri, final Runnable onClose) {
        super(title);
        this.layout = new GridLayout().rowSpacing(10);
        this.message = message;
        this.uri = uri;
        this.onClose = onClose;
    }

    public static Screen createWorldSymlinkWarningScreen(final Runnable onClose) {
        return new NoticeWithLinkScreen(SYMLINK_WORLD_TITLE, SYMLINK_WORLD_MESSAGE_TEXT, CommonLinks.SYMLINK_HELP, onClose);
    }

    public static Screen createPackSymlinkWarningScreen(final Runnable onClose) {
        return new NoticeWithLinkScreen(SYMLINK_PACK_TITLE, SYMLINK_PACK_MESSAGE_TEXT, CommonLinks.SYMLINK_HELP, onClose);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Type inference failed for: r1v10, types: [net.minecraft.client.gui.components.Button$Builder] */
    /* JADX WARN: Type inference failed for: r1v14, types: [net.minecraft.client.gui.components.Button$Builder] */
    /* JADX WARN: Type inference failed for: r1v18, types: [net.minecraft.client.gui.components.Button$Builder] */
    @Override // net.minecraft.client.gui.screens.Screen
    public void init() {
        super.init();
        this.layout.defaultCellSetting().alignHorizontallyCenter();
        GridLayout.RowHelper rowHelper = this.layout.createRowHelper(1);
        rowHelper.addChild(new StringWidget(this.title, this.font));
        rowHelper.addChild(new MultiLineTextWidget(this.message, this.font).setMaxWidth(this.width - 50).setCentered(true));
        GridLayout buttonGrid = new GridLayout().columnSpacing(5);
        GridLayout.RowHelper buttonRow = buttonGrid.createRowHelper(3);
        buttonRow.addChild(Button.builder(CommonComponents.GUI_OPEN_IN_BROWSER, button -> {
            Blaze3D.openUri(this.uri);
        }).size(120, 20).build());
        buttonRow.addChild(Button.builder(CommonComponents.GUI_COPY_LINK_TO_CLIPBOARD, button2 -> {
            this.minecraft.keyboardHandler.setClipboard(this.uri.toString());
        }).size(120, 20).build());
        buttonRow.addChild(Button.builder(CommonComponents.GUI_BACK, button3 -> {
            onClose();
        }).size(120, 20).build());
        rowHelper.addChild(buttonGrid);
        repositionElements();
        this.layout.visitWidgets((v1) -> {
            addRenderableWidget(v1);
        });
    }

    @Override // net.minecraft.client.gui.screens.Screen
    protected void repositionElements() {
        this.layout.arrangeElements();
        FrameLayout.centerInRectangle(this.layout, getRectangle());
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public Component getNarrationMessage() {
        return CommonComponents.joinForNarration(super.getNarrationMessage(), this.message);
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void onClose() {
        this.onClose.run();
    }
}
